package com.simplenote.app.data.repository

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.simplenote.app.data.local.AuthPreferences
import com.simplenote.app.data.local.CategoryDao
import com.simplenote.app.data.local.CloudPreferences
import com.simplenote.app.data.local.ExpenseDao
import com.simplenote.app.data.local.SimpleNoteDatabase
import com.simplenote.app.data.model.BookmarkPreset
import com.simplenote.app.data.model.BudgetConfig
import com.simplenote.app.data.model.CategoryEntity
import com.simplenote.app.data.model.ExpenseEntity
import com.simplenote.app.data.remote.SupabaseClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

data class SyncOutcome(
    val revoked: Boolean = false,
    val pulledCount: Int = 0,
    val pushedCount: Int = 0
)

class ExpenseRepository(
    private val expenseDao: ExpenseDao,
    private val categoryDao: CategoryDao,
    val cloudPreferences: CloudPreferences,
    val authPreferences: AuthPreferences,
    val supabaseClient: SupabaseClient
) {
    val allExpenses: Flow<List<ExpenseEntity>> = expenseDao.getAllExpenses()
    val allCategories: Flow<List<CategoryEntity>> = categoryDao.getAllCategories()
    val expenseCategories: Flow<List<CategoryEntity>> = categoryDao.getCategoriesByType("expense")
    val incomeCategories: Flow<List<CategoryEntity>> = categoryDao.getCategoriesByType("income")

    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    suspend fun insertExpense(expense: ExpenseEntity) = withContext(Dispatchers.IO) {
        val nowIso = ExpenseEntity.nowUtcIso()
        expenseDao.insertExpense(expense.copy(updatedAt = nowIso, deletedAt = null, isDirty = true))
    }

    suspend fun updateExpense(expense: ExpenseEntity) = withContext(Dispatchers.IO) {
        val nowIso = ExpenseEntity.nowUtcIso()
        expenseDao.updateExpense(expense.copy(updatedAt = nowIso, isDirty = true))
    }

    suspend fun deleteExpense(expense: ExpenseEntity) = withContext(Dispatchers.IO) {
        val nowIso = ExpenseEntity.nowUtcIso()
        expenseDao.softDeleteExpense(expense.id, nowIso, nowIso)
    }

    suspend fun deleteAllExpenses() = withContext(Dispatchers.IO) {
        val nowIso = ExpenseEntity.nowUtcIso()
        expenseDao.softDeleteAllExpenses(nowIso, nowIso)
        runCatching { supabaseClient.softDeleteAllExpenses() }
    }

    suspend fun insertCategory(category: CategoryEntity) = withContext(Dispatchers.IO) {
        val nowIso = ExpenseEntity.nowUtcIso()
        categoryDao.insertCategory(category.copy(updatedAt = nowIso, deletedAt = null, isDirty = true))
    }

    suspend fun deleteCategory(category: CategoryEntity) = withContext(Dispatchers.IO) {
        val nowIso = ExpenseEntity.nowUtcIso()
        categoryDao.softDeleteCategory(category.id, nowIso, nowIso)
    }

    suspend fun getActiveExpenseCount(): Int = withContext(Dispatchers.IO) {
        expenseDao.getActiveExpenseCount()
    }

    suspend fun getDirtyCount(): Int = withContext(Dispatchers.IO) {
        var cnt = expenseDao.getDirtyExpenses().size
        cnt += categoryDao.getDirtyCategories().size
        cnt += cloudPreferences.getBookmarks().count { it.isDirty }
        cnt += authPreferences.getBookmarkTombstones().count { it.isDirty }
        if (cloudPreferences.getBudgetConfig().isDirty) cnt += 1
        cnt
    }

    suspend fun ensureDefaultCategories() = withContext(Dispatchers.IO) {
        val current = categoryDao.getAllActiveCategoriesOnce()
        if (current.isEmpty()) {
            val defaults = SimpleNoteDatabase.DEFAULT_CATEGORIES + SimpleNoteDatabase.DEFAULT_INCOME_CATEGORIES
            categoryDao.insertAll(defaults)
        } else {
            val hasIncome = current.any { it.type == "income" }
            if (!hasIncome) {
                categoryDao.insertAll(SimpleNoteDatabase.DEFAULT_INCOME_CATEGORIES)
            }
        }
    }

    // =========================================================================
    // LEGACY DATA MIGRATION & CROSS-USER WIPE
    // =========================================================================
    suspend fun detectUnclaimedLegacyRecordCount(): Int = withContext(Dispatchers.IO) {
        if (!authPreferences.ownerUserId.isNullOrBlank()) return@withContext 0
        expenseDao.getActiveExpenseCount()
    }

    suspend fun claimLegacyDataForUser(uid: String) = withContext(Dispatchers.IO) {
        val nowIso = ExpenseEntity.nowUtcIso()
        expenseDao.markAllActiveDirty(nowIso)
        categoryDao.markAllActiveDirty(nowIso)
        val bms = cloudPreferences.getBookmarks().map { it.copy(updatedAt = nowIso, isDirty = true) }
        cloudPreferences.saveBookmarks(bms)
        val budget = cloudPreferences.getBudgetConfig()
        if (budget.monthlyTotalBudget > 0L || budget.categoryBudgets.isNotEmpty()) {
            cloudPreferences.saveBudgetConfig(budget.copy(updatedAt = nowIso, isDirty = true))
        }
        authPreferences.ownerUserId = uid
    }

    suspend fun wipeLocalFinancialData(clearSession: Boolean, clearAppLock: Boolean) = withContext(Dispatchers.IO) {
        expenseDao.hardWipeAllExpenses()
        categoryDao.hardWipeAllCategories()
        cloudPreferences.saveBookmarks(CloudPreferences.DEFAULT_BOOKMARKS)
        cloudPreferences.saveBudgetConfig(BudgetConfig())
        cloudPreferences.lastSyncStatus = ""
        cloudPreferences.lastSyncTime = 0L
        if (clearSession) {
            authPreferences.clearUserScopedData(clearAppLock = clearAppLock)
        } else {
            authPreferences.lastSyncCursor = null
            authPreferences.saveBookmarkTombstones(emptyList())
        }
        ensureDefaultCategories()
    }

    // =========================================================================
    // SUPABASE OFFLINE-FIRST DELTA SYNC (LWW + Soft-Delete Tombstones)
    // =========================================================================
    suspend fun syncWithSupabase(): Result<SyncOutcome> = withContext(Dispatchers.IO) {
        val session = authPreferences.getSession() ?: return@withContext Result.failure(Exception("Belum masuk."))
        val uid = session.user.id

        try {
            // 1. Device heartbeat & revocation check
            val revoked = supabaseClient.heartbeatDeviceSession()
            if (revoked) {
                return@withContext Result.success(SyncOutcome(revoked = true))
            }

            var pushed = 0
            var pulled = 0

            // 2. Push dirty expenses
            val dirtyExpenses = expenseDao.getDirtyExpenses()
            if (dirtyExpenses.isNotEmpty()) {
                val rows = dirtyExpenses.map { e ->
                    mapOf(
                        "id" to e.id,
                        "user_id" to uid,
                        "amount" to e.amount,
                        "note" to e.note,
                        "timestamp" to e.timestamp,
                        "category_id" to e.categoryId,
                        "category_name" to e.categoryName,
                        "category_icon" to e.categoryIcon,
                        "type" to e.type.ifBlank { "expense" },
                        "updated_at" to (e.updatedAt ?: ExpenseEntity.nowUtcIso()),
                        "deleted_at" to e.deletedAt
                    )
                }
                val pushRes = supabaseClient.upsertTable("expenses", rows)
                if (pushRes.isFailure) return@withContext Result.failure(pushRes.exceptionOrNull()!!)
                expenseDao.markExpensesSynced(dirtyExpenses.map { it.id })
                pushed += dirtyExpenses.size
            }

            // 3. Push dirty categories
            val dirtyCats = categoryDao.getDirtyCategories()
            if (dirtyCats.isNotEmpty()) {
                val rows = dirtyCats.map { c ->
                    mapOf(
                        "id" to c.id,
                        "user_id" to uid,
                        "name" to c.name,
                        "icon" to c.icon,
                        "is_default" to c.isDefault,
                        "type" to c.type.ifBlank { "expense" },
                        "updated_at" to (c.updatedAt ?: ExpenseEntity.nowUtcIso()),
                        "deleted_at" to c.deletedAt
                    )
                }
                val pushRes = supabaseClient.upsertTable("categories", rows)
                if (pushRes.isFailure) return@withContext Result.failure(pushRes.exceptionOrNull()!!)
                categoryDao.markCategoriesSynced(dirtyCats.map { it.id })
                pushed += dirtyCats.size
            }

            // 4. Push dirty bookmarks + tombstones
            val activeBookmarks = cloudPreferences.getBookmarks()
            val bmTombs = authPreferences.getBookmarkTombstones()
            val dirtyBookmarks = activeBookmarks.filter { it.isDirty } + bmTombs.filter { it.isDirty }
            if (dirtyBookmarks.isNotEmpty()) {
                val rows = dirtyBookmarks.map { b ->
                    mapOf(
                        "id" to b.id,
                        "user_id" to uid,
                        "title" to b.title,
                        "amount" to b.amount,
                        "category_id" to b.categoryId,
                        "category_name" to b.categoryName,
                        "category_icon" to b.categoryIcon,
                        "note" to b.note,
                        "type" to b.type.ifBlank { "expense" },
                        "updated_at" to (b.updatedAt ?: ExpenseEntity.nowUtcIso()),
                        "deleted_at" to b.deletedAt
                    )
                }
                val pushRes = supabaseClient.upsertTable("bookmarks", rows)
                if (pushRes.isFailure) return@withContext Result.failure(pushRes.exceptionOrNull()!!)
                cloudPreferences.saveBookmarks(activeBookmarks.map { it.copy(isDirty = false) })
                authPreferences.saveBookmarkTombstones(bmTombs.map { it.copy(isDirty = false) })
                pushed += dirtyBookmarks.size
            }

            // 5. Push dirty budget
            val localBudget = cloudPreferences.getBudgetConfig()
            if (localBudget.isDirty) {
                val bUpdated = localBudget.updatedAt ?: ExpenseEntity.nowUtcIso()
                val pushRes = supabaseClient.upsertTable(
                    "user_budgets",
                    listOf(
                        mapOf(
                            "user_id" to uid,
                            "monthly_total_budget" to localBudget.monthlyTotalBudget,
                            "category_budgets" to localBudget.categoryBudgets,
                            "updated_at" to bUpdated
                        )
                    )
                )
                if (pushRes.isFailure) return@withContext Result.failure(pushRes.exceptionOrNull()!!)
                cloudPreferences.saveBudgetConfig(localBudget.copy(updatedAt = bUpdated, isDirty = false))
                pushed += 1
            }

            // 6. Pull delta updates since lastSyncCursor
            val cursor = authPreferences.lastSyncCursor
            val allUpdatedTs = mutableListOf<String>()

            val remExp = supabaseClient.pullDelta("expenses", cursor).getOrThrow()
            remExp.forEach { obj ->
                val id = obj.get("id")?.asString ?: return@forEach
                val remoteUpdated = obj.get("updated_at")?.takeIf { !it.isJsonNull }?.asString ?: ExpenseEntity.nowUtcIso()
                allUpdatedTs.add(remoteUpdated)
                val existing = expenseDao.getExpenseById(id)
                if (existing != null && existing.isDirty && (existing.updatedAt.orEmpty() > remoteUpdated)) return@forEach
                val entity = ExpenseEntity(
                    id = id,
                    amount = obj.get("amount")?.asLong ?: 0L,
                    note = obj.get("note")?.takeIf { !it.isJsonNull }?.asString.orEmpty(),
                    timestamp = obj.get("timestamp")?.asString ?: remoteUpdated,
                    categoryId = obj.get("category_id")?.asString ?: "cat_other",
                    categoryName = obj.get("category_name")?.asString ?: "Lainnya",
                    categoryIcon = obj.get("category_icon")?.takeIf { !it.isJsonNull }?.asString ?: "sparkles",
                    updatedAt = remoteUpdated,
                    type = obj.get("type")?.takeIf { !it.isJsonNull }?.asString ?: "expense",
                    deletedAt = obj.get("deleted_at")?.takeIf { !it.isJsonNull }?.asString,
                    isDirty = false
                )
                expenseDao.insertExpense(entity)
                pulled += 1
            }

            val remCat = supabaseClient.pullDelta("categories", cursor).getOrThrow()
            remCat.forEach { obj ->
                val id = obj.get("id")?.asString ?: return@forEach
                val remoteUpdated = obj.get("updated_at")?.takeIf { !it.isJsonNull }?.asString ?: ExpenseEntity.nowUtcIso()
                allUpdatedTs.add(remoteUpdated)
                val existing = categoryDao.getCategoryById(id)
                if (existing != null && existing.isDirty && (existing.updatedAt.orEmpty() > remoteUpdated)) return@forEach
                categoryDao.insertCategory(
                    CategoryEntity(
                        id = id,
                        name = obj.get("name")?.asString ?: "Kategori",
                        icon = obj.get("icon")?.takeIf { !it.isJsonNull }?.asString ?: "sparkles",
                        isDefault = obj.get("is_default")?.takeIf { !it.isJsonNull }?.asBoolean ?: false,
                        type = obj.get("type")?.takeIf { !it.isJsonNull }?.asString ?: "expense",
                        updatedAt = remoteUpdated,
                        deletedAt = obj.get("deleted_at")?.takeIf { !it.isJsonNull }?.asString,
                        isDirty = false
                    )
                )
                pulled += 1
            }

            val remBm = supabaseClient.pullDelta("bookmarks", cursor).getOrThrow()
            if (remBm.isNotEmpty()) {
                val bmMap = cloudPreferences.getBookmarks().associateBy { it.id }.toMutableMap()
                remBm.forEach { obj ->
                    val id = obj.get("id")?.asString ?: return@forEach
                    val remoteUpdated = obj.get("updated_at")?.takeIf { !it.isJsonNull }?.asString ?: ExpenseEntity.nowUtcIso()
                    allUpdatedTs.add(remoteUpdated)
                    val deletedAt = obj.get("deleted_at")?.takeIf { !it.isJsonNull }?.asString
                    if (deletedAt != null) {
                        bmMap.remove(id)
                    } else {
                        bmMap[id] = BookmarkPreset(
                            id = id,
                            title = obj.get("title")?.asString ?: "Favorit",
                            amount = obj.get("amount")?.asLong ?: 0L,
                            categoryId = obj.get("category_id")?.asString ?: "cat_other",
                            categoryName = obj.get("category_name")?.asString ?: "Lainnya",
                            categoryIcon = obj.get("category_icon")?.takeIf { !it.isJsonNull }?.asString ?: "sparkles",
                            note = obj.get("note")?.takeIf { !it.isJsonNull }?.asString.orEmpty(),
                            type = obj.get("type")?.takeIf { !it.isJsonNull }?.asString ?: "expense",
                            updatedAt = remoteUpdated,
                            deletedAt = null,
                            isDirty = false
                        )
                    }
                    pulled += 1
                }
                cloudPreferences.saveBookmarks(bmMap.values.toList())
            }

            val remBud = supabaseClient.pullDelta("user_budgets", cursor).getOrThrow()
            remBud.lastOrNull()?.let { obj ->
                val remoteUpdated = obj.get("updated_at")?.takeIf { !it.isJsonNull }?.asString ?: ExpenseEntity.nowUtcIso()
                allUpdatedTs.add(remoteUpdated)
                val curr = cloudPreferences.getBudgetConfig()
                if (!curr.isDirty && remoteUpdated >= curr.updatedAt.orEmpty()) {
                    val catMap = mutableMapOf<String, Long>()
                    obj.getAsJsonObject("category_budgets")?.entrySet()?.forEach { (k, v) ->
                        catMap[k] = v.asLong
                    }
                    cloudPreferences.saveBudgetConfig(
                        BudgetConfig(
                            monthlyTotalBudget = obj.get("monthly_total_budget")?.asLong ?: 0L,
                            categoryBudgets = catMap,
                            updatedAt = remoteUpdated,
                            isDirty = false
                        )
                    )
                    pulled += 1
                }
            }

            val nextCursor = allUpdatedTs.maxOrNull() ?: cursor ?: ExpenseEntity.nowUtcIso()
            authPreferences.lastSyncCursor = nextCursor
            cloudPreferences.lastSyncTime = System.currentTimeMillis()
            cloudPreferences.lastSyncStatus = "Tersinkron"
            ensureDefaultCategories()

            Result.success(SyncOutcome(revoked = false, pulledCount = pulled, pushedCount = pushed))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // =========================================================================
    // JSON EXPORT & IMPORT (Compatible with Web/iOS Almi 2.0)
    // =========================================================================
    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val expensesList = allExpenses.first()
        val categoriesList = allCategories.first()
        val payload = mapOf(
            "app" to "Almi",
            "version" to "2.0.0",
            "expenses" to expensesList,
            "categories" to categoriesList,
            "bookmarks" to cloudPreferences.getBookmarks(),
            "budgets" to cloudPreferences.getBudgetConfig(),
            "lastUpdated" to ExpenseEntity.nowUtcIso()
        )
        gson.toJson(payload)
    }

    suspend fun importBackupJson(jsonString: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val nowIso = ExpenseEntity.nowUtcIso()
            val jsonObject = gson.fromJson(jsonString, JsonObject::class.java)
            val expensesType = object : com.google.gson.reflect.TypeToken<List<ExpenseEntity>>() {}.type
            val importedExpenses: List<ExpenseEntity>? = gson.fromJson(jsonObject.get("expenses"), expensesType)

            if (jsonObject.has("categories")) {
                val categoriesType = object : com.google.gson.reflect.TypeToken<List<CategoryEntity>>() {}.type
                val importedCategories: List<CategoryEntity>? = gson.fromJson(jsonObject.get("categories"), categoriesType)
                if (!importedCategories.isNullOrEmpty()) {
                    val sanitizedCats = importedCategories.map { cat ->
                        val safeType: String? = cat.type
                        cat.copy(
                            type = if (safeType.isNullOrBlank()) "expense" else safeType,
                            updatedAt = nowIso,
                            deletedAt = null,
                            isDirty = true
                        )
                    }
                    categoryDao.insertAll(sanitizedCats)
                }
            }

            if (jsonObject.has("bookmarks") && !jsonObject.get("bookmarks").isJsonNull) {
                val bmType = object : com.google.gson.reflect.TypeToken<List<BookmarkPreset>>() {}.type
                val importedBookmarks: List<BookmarkPreset>? = gson.fromJson(jsonObject.get("bookmarks"), bmType)
                if (importedBookmarks != null) {
                    val sanitizedBm = importedBookmarks.map { bm ->
                        val safeType: String? = bm.type
                        val safeNote: String? = bm.note
                        bm.copy(
                            type = if (safeType.isNullOrBlank()) "expense" else safeType,
                            note = safeNote ?: "",
                            updatedAt = nowIso,
                            deletedAt = null,
                            isDirty = true
                        )
                    }
                    cloudPreferences.saveBookmarks(sanitizedBm)
                }
            }

            if (jsonObject.has("budgets") && !jsonObject.get("budgets").isJsonNull) {
                val importedBudget: BudgetConfig? = gson.fromJson(jsonObject.get("budgets"), BudgetConfig::class.java)
                if (importedBudget != null) {
                    val safeMap: Map<String, Long>? = importedBudget.categoryBudgets
                    cloudPreferences.saveBudgetConfig(
                        importedBudget.copy(
                            categoryBudgets = safeMap ?: emptyMap(),
                            updatedAt = nowIso,
                            isDirty = true
                        )
                    )
                }
            }

            if (importedExpenses.isNullOrEmpty()) {
                return@withContext Result.failure(Exception("File cadangan tidak berisi pengeluaran"))
            }

            val sanitizedExpenses = importedExpenses.map { exp ->
                val safeType: String? = exp.type
                exp.copy(
                    type = if (safeType.isNullOrBlank()) "expense" else safeType,
                    updatedAt = nowIso,
                    deletedAt = null,
                    isDirty = true
                )
            }

            expenseDao.insertAll(sanitizedExpenses)
            Result.success(sanitizedExpenses.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
