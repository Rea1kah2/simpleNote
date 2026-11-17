package com.simplenote.app.data.local

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.simplenote.app.data.model.BookmarkPreset
import com.simplenote.app.data.model.BudgetConfig
import java.security.MessageDigest

class CloudPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("simplenote_cloud_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_CLOUD_URL = "key_cloud_url"
        private const val KEY_AUTO_SYNC = "key_auto_sync"
        private const val KEY_LAST_SYNC_TIME = "key_last_sync_time"
        private const val KEY_LAST_SYNC_STATUS = "key_last_sync_status"
        private const val KEY_DELETE_PASSWORD_HASH = "key_delete_password_hash"
        private const val KEY_BOOKMARKS_JSON = "key_bookmarks_json"
        private const val KEY_BUDGET_CONFIG_JSON = "key_budget_config_json"

        val DEFAULT_BOOKMARKS = listOf(
            BookmarkPreset("bm_coffee", "Kopi Pagi", 18000L, "cat_coffee", "Kopi & Jajan", "coffee", "Kopi Pagi", "expense"),
            BookmarkPreset("bm_parking", "Parkir", 3000L, "cat_trans", "Transportasi", "car", "Parkir", "expense"),
            BookmarkPreset("bm_lunch", "Makan Siang", 25000L, "cat_food", "Makan & Minum", "utensils", "Makan Siang", "expense"),
            BookmarkPreset("bm_salary", "Gaji Bulanan", 5000000L, "inc_salary", "Gaji", "briefcase", "Gaji Bulanan", "income"),
            BookmarkPreset("bm_bonus", "Bonus / Proyek", 500000L, "inc_freelance", "Freelance", "zap", "Bonus / Proyek", "income")
        )

        fun hashSha256(input: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }

    var cloudUrl: String
        get() = prefs.getString(KEY_CLOUD_URL, "https://simple-note-umber.vercel.app") ?: "https://simple-note-umber.vercel.app"
        set(value) = prefs.edit().putString(KEY_CLOUD_URL, value.trim()).apply()

    var isAutoSyncEnabled: Boolean
        get() = prefs.getBoolean(KEY_AUTO_SYNC, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_SYNC, value).apply()

    var lastSyncTime: Long
        get() = prefs.getLong(KEY_LAST_SYNC_TIME, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_SYNC_TIME, value).apply()

    var lastSyncStatus: String
        get() = prefs.getString(KEY_LAST_SYNC_STATUS, "") ?: ""
        set(value) = prefs.edit().putString(KEY_LAST_SYNC_STATUS, value).apply()

    fun hasDeletePassword(): Boolean {
        return !prefs.getString(KEY_DELETE_PASSWORD_HASH, null).isNullOrBlank()
    }

    fun setDeletePassword(plainText: String) {
        val hash = hashSha256(plainText)
        prefs.edit().putString(KEY_DELETE_PASSWORD_HASH, hash).apply()
    }

    fun verifyDeletePassword(plainText: String): Boolean {
        val storedHash = prefs.getString(KEY_DELETE_PASSWORD_HASH, null) ?: return false
        return storedHash == hashSha256(plainText)
    }

    fun getBookmarks(): List<BookmarkPreset> {
        val raw = prefs.getString(KEY_BOOKMARKS_JSON, null)
        if (raw == null) {
            saveBookmarks(DEFAULT_BOOKMARKS)
            return DEFAULT_BOOKMARKS
        }
        return try {
            val type = object : TypeToken<List<BookmarkPreset>>() {}.type
            val list: List<BookmarkPreset>? = gson.fromJson(raw, type)
            list?.map {
                val safeType: String? = it.type
                val safeNote: String? = it.note
                it.copy(
                    type = if (safeType.isNullOrBlank()) "expense" else safeType,
                    note = safeNote ?: ""
                )
            } ?: emptyList()
        } catch (e: Exception) {
            DEFAULT_BOOKMARKS
        }
    }

    fun saveBookmarks(bookmarks: List<BookmarkPreset>) {
        prefs.edit().putString(KEY_BOOKMARKS_JSON, gson.toJson(bookmarks)).apply()
    }

    fun getBudgetConfig(): BudgetConfig {
        val raw = prefs.getString(KEY_BUDGET_CONFIG_JSON, null) ?: return BudgetConfig()
        return try {
            val parsed: BudgetConfig? = gson.fromJson(raw, BudgetConfig::class.java)
            val safeMap: Map<String, Long>? = parsed?.categoryBudgets
            parsed?.copy(categoryBudgets = safeMap ?: emptyMap()) ?: BudgetConfig()
        } catch (e: Exception) {
            BudgetConfig()
        }
    }

    fun saveBudgetConfig(config: BudgetConfig) {
        prefs.edit().putString(KEY_BUDGET_CONFIG_JSON, gson.toJson(config)).apply()
    }
}
