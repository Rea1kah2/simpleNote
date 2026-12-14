package com.simplenote.app.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.simplenote.app.data.model.AdminStats
import com.simplenote.app.data.model.AuthSession
import com.simplenote.app.data.model.BookmarkPreset
import com.simplenote.app.data.model.BudgetConfig
import com.simplenote.app.data.model.CategoryEntity
import com.simplenote.app.data.model.DeviceSessionInfo
import com.simplenote.app.data.model.ExpenseEntity
import com.simplenote.app.data.model.UserProfile
import com.simplenote.app.data.repository.ExpenseRepository
import com.simplenote.app.ui.components.ToastMessage
import com.simplenote.app.ui.components.ToastType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Date

enum class AppLockFlowMode {
    NONE, UNLOCK, SETUP, CHANGE, DISABLE
}

class MainViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    val expenses: StateFlow<List<ExpenseEntity>> = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories: StateFlow<List<CategoryEntity>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenseCategories: StateFlow<List<CategoryEntity>> = repository.expenseCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val incomeCategories: StateFlow<List<CategoryEntity>> = repository.incomeCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _toast = MutableStateFlow<ToastMessage?>(null)
    val toast: StateFlow<ToastMessage?> = _toast.asStateFlow()
    private var toastJob: Job? = null

    // Modal & Navigation States
    var editingExpense = MutableStateFlow<ExpenseEntity?>(null)
    var isAddSheetOpen = MutableStateFlow(false)
    var addMode = MutableStateFlow("expense")
    var targetAddDate = MutableStateFlow<Date?>(null)
    var isCategoryManagerOpen = MutableStateFlow(false)
    var isBudgetManagerOpen = MutableStateFlow(false)

    // Bookmarks & Budgets
    private val _bookmarks = MutableStateFlow(repository.cloudPreferences.getBookmarks())
    val bookmarks: StateFlow<List<BookmarkPreset>> = _bookmarks.asStateFlow()

    private val _budgetConfig = MutableStateFlow(repository.cloudPreferences.getBudgetConfig())
    val budgetConfig: StateFlow<BudgetConfig> = _budgetConfig.asStateFlow()

    // Auth, Profile, Sync & Privacy States (Almi 2.0)
    private val _authSession = MutableStateFlow(repository.authPreferences.getSession())
    val authSession: StateFlow<AuthSession?> = _authSession.asStateFlow()

    private val _userProfile = MutableStateFlow(repository.authPreferences.getProfile())
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _isRecoveryMode = MutableStateFlow(false)
    val isRecoveryMode: StateFlow<Boolean> = _isRecoveryMode.asStateFlow()

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authInfo = MutableStateFlow<String?>(null)
    val authInfo: StateFlow<String?> = _authInfo.asStateFlow()

    private val _pendingVerifyEmail = MutableStateFlow<String?>(null)
    val pendingVerifyEmail: StateFlow<String?> = _pendingVerifyEmail.asStateFlow()

    private val _legacyRecordCount = MutableStateFlow(0)
    val legacyRecordCount: StateFlow<Int> = _legacyRecordCount.asStateFlow()

    private val _themeMode = MutableStateFlow(repository.authPreferences.themeMode)
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _syncState = MutableStateFlow("synced") // "synced" | "syncing" | "pending" | "offline"
    val syncState: StateFlow<String> = _syncState.asStateFlow()

    private val _dirtyCount = MutableStateFlow(0)
    val dirtyCount: StateFlow<Int> = _dirtyCount.asStateFlow()

    private val _deviceSessions = MutableStateFlow<List<DeviceSessionInfo>>(emptyList())
    val deviceSessions: StateFlow<List<DeviceSessionInfo>> = _deviceSessions.asStateFlow()

    private val _adminStats = MutableStateFlow<AdminStats?>(null)
    val adminStats: StateFlow<AdminStats?> = _adminStats.asStateFlow()

    private val _hasPinLock = MutableStateFlow(repository.authPreferences.hasPinLock())
    val hasPinLock: StateFlow<Boolean> = _hasPinLock.asStateFlow()

    private val _isBiometricEnabled = MutableStateFlow(repository.authPreferences.isBiometricEnabled)
    val isBiometricEnabled: StateFlow<Boolean> = _isBiometricEnabled.asStateFlow()

    private val _appLockFlow = MutableStateFlow(AppLockFlowMode.NONE)
    val appLockFlow: StateFlow<AppLockFlowMode> = _appLockFlow.asStateFlow()

    val isLiveSupabaseMode: Boolean
        get() = repository.supabaseClient.isLiveMode()

    val currentDeviceId: String
        get() = repository.authPreferences.getOrCreateDeviceId()

    private var syncJob: Job? = null

    init {
        val existing = _authSession.value
        if (existing != null) {
            if (_hasPinLock.value) {
                _appLockFlow.value = AppLockFlowMode.UNLOCK
            }
            viewModelScope.launch {
                bootstrapAuthenticatedUser(existing)
            }
        }
    }

    // =========================================================================
    // TOAST & SHEETS
    // =========================================================================
    fun showToast(type: ToastType, title: String, message: String) {
        toastJob?.cancel()
        _toast.value = ToastMessage(type, title, message)
        toastJob = viewModelScope.launch {
            delay(4000)
            _toast.value = null
        }
    }

    fun dismissToast() {
        toastJob?.cancel()
        _toast.value = null
    }

    fun openAddExpense(date: Date? = null) {
        addMode.value = "expense"
        targetAddDate.value = date
        isAddSheetOpen.value = true
    }

    fun openAddIncome(date: Date? = null) {
        addMode.value = "income"
        targetAddDate.value = date
        isAddSheetOpen.value = true
    }

    fun closeAddExpense() {
        targetAddDate.value = null
        isAddSheetOpen.value = false
    }

    // =========================================================================
    // THEME & APP LOCK
    // =========================================================================
    fun setThemeMode(mode: String) {
        val valid = if (mode in listOf("light", "dark", "system")) mode else "light"
        repository.authPreferences.themeMode = valid
        _themeMode.value = valid
    }

    fun startPinSetup() {
        _appLockFlow.value = AppLockFlowMode.SETUP
    }

    fun startPinChange() {
        _appLockFlow.value = AppLockFlowMode.CHANGE
    }

    fun startPinDisable() {
        _appLockFlow.value = AppLockFlowMode.DISABLE
    }

    fun triggerUnlockIfLocked() {
        if (_authSession.value != null && _hasPinLock.value) {
            _appLockFlow.value = AppLockFlowMode.UNLOCK
        }
    }

    fun dismissAppLockOverlay() {
        if (_appLockFlow.value != AppLockFlowMode.UNLOCK) {
            _appLockFlow.value = AppLockFlowMode.NONE
        }
    }

    fun onAppUnlocked() {
        _appLockFlow.value = AppLockFlowMode.NONE
    }

    fun verifyPin(pin4: String): Boolean = repository.authPreferences.verifyPinCode(pin4)

    fun saveNewPin(pin4: String) {
        repository.authPreferences.setPinCode(pin4)
        _hasPinLock.value = true
        _appLockFlow.value = AppLockFlowMode.NONE
        showToast(ToastType.SUCCESS, "Kunci PIN Aktif", "Almi kini dilindungi PIN 4 digit.")
    }

    fun disablePinLock() {
        repository.authPreferences.clearPinLock()
        _hasPinLock.value = false
        _isBiometricEnabled.value = false
        _appLockFlow.value = AppLockFlowMode.NONE
        showToast(ToastType.INFO, "Kunci PIN Nonaktif", "Almi tidak lagi meminta PIN saat dibuka.")
    }

    fun setBiometricEnabled(enabled: Boolean) {
        repository.authPreferences.isBiometricEnabled = enabled
        _isBiometricEnabled.value = enabled && _hasPinLock.value
    }

    // =========================================================================
    // AUTH FLOWS
    // =========================================================================
    fun clearAuthMessages() {
        _authError.value = null
        _authInfo.value = null
    }

    fun signInWithPassword(email: String, password: String) {
        viewModelScope.launch {
            clearAuthMessages()
            _authLoading.value = true
            val res = repository.supabaseClient.signInWithPassword(email, password)
            _authLoading.value = false
            res.onSuccess { session ->
                _authSession.value = session
                bootstrapAuthenticatedUser(session)
            }.onFailure { err ->
                _authError.value = err.message ?: "Gagal masuk."
            }
        }
    }

    fun signUp(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            clearAuthMessages()
            _authLoading.value = true
            val res = repository.supabaseClient.signUp(email, password, displayName)
            _authLoading.value = false
            res.onSuccess { outcome ->
                if (outcome.needsEmailVerification) {
                    _pendingVerifyEmail.value = outcome.email
                } else if (outcome.session != null) {
                    _authSession.value = outcome.session
                    bootstrapAuthenticatedUser(outcome.session)
                }
            }.onFailure { err ->
                _authError.value = err.message ?: "Gagal mendaftar."
            }
        }
    }

    fun resendVerificationEmail() {
        val email = _pendingVerifyEmail.value ?: return
        viewModelScope.launch {
            val res = repository.supabaseClient.resendConfirmation(email)
            if (res.isSuccess) {
                showToast(ToastType.SUCCESS, "Email Terkirim", "Cek kotak masuk atau folder spam.")
            } else {
                showToast(ToastType.DANGER, "Gagal Mengirim", res.exceptionOrNull()?.message ?: "Coba lagi.")
            }
        }
    }

    fun clearPendingVerify() {
        _pendingVerifyEmail.value = null
    }

    fun buildGoogleOAuthUrl(): String? {
        return if (isLiveSupabaseMode) repository.supabaseClient.buildGoogleAuthorizeUrl() else null
    }

    fun signInWithGoogleDemo() {
        viewModelScope.launch {
            clearAuthMessages()
            _authLoading.value = true
            val res = repository.supabaseClient.signInWithGoogleDemo()
            _authLoading.value = false
            res.onSuccess { session ->
                _authSession.value = session
                bootstrapAuthenticatedUser(session)
            }.onFailure { err ->
                _authError.value = err.message ?: "Login Google gagal."
            }
        }
    }

    fun handleAuthDeepLink(uri: Uri) {
        viewModelScope.launch {
            _authLoading.value = true
            val res = repository.supabaseClient.exchangeAuthCallbackUri(uri)
            _authLoading.value = false
            res.onSuccess { outcome ->
                if (outcome.handled) {
                    if (outcome.isRecovery) {
                        _isRecoveryMode.value = true
                    } else if (outcome.session != null) {
                        _authSession.value = outcome.session
                        bootstrapAuthenticatedUser(outcome.session)
                    }
                }
            }.onFailure { err ->
                showToast(ToastType.DANGER, "Autentikasi Gagal", err.message ?: "Tautan login tidak valid.")
            }
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            clearAuthMessages()
            _authLoading.value = true
            val res = repository.supabaseClient.sendPasswordReset(email)
            _authLoading.value = false
            res.onSuccess {
                _authInfo.value = "Tautan atur ulang sandi sudah dikirim ke emailmu."
            }.onFailure { err ->
                _authError.value = err.message ?: "Gagal mengirim tautan reset."
            }
        }
    }

    fun completePasswordRecovery(newPassword: String) {
        viewModelScope.launch {
            clearAuthMessages()
            _authLoading.value = true
            val res = repository.supabaseClient.updatePassword(newPassword)
            _authLoading.value = false
            res.onSuccess {
                _isRecoveryMode.value = false
                val sess = repository.authPreferences.getSession()
                if (sess != null) {
                    _authSession.value = sess
                    bootstrapAuthenticatedUser(sess)
                }
                showToast(ToastType.SUCCESS, "Sandi Diperbarui", "Kamu kini masuk dengan sandi baru.")
            }.onFailure { err ->
                _authError.value = err.message ?: "Gagal memperbarui sandi."
            }
        }
    }

    private suspend fun bootstrapAuthenticatedUser(session: AuthSession) {
        val currentOwner = repository.authPreferences.ownerUserId
        if (!currentOwner.isNullOrBlank() && currentOwner != session.user.id) {
            repository.wipeLocalFinancialData(clearSession = false, clearAppLock = true)
            _hasPinLock.value = false
            _isBiometricEnabled.value = false
            repository.authPreferences.ownerUserId = session.user.id
        } else if (currentOwner.isNullOrBlank()) {
            val legacyCount = repository.detectUnclaimedLegacyRecordCount()
            if (legacyCount > 0) {
                _legacyRecordCount.value = legacyCount
            } else {
                repository.authPreferences.ownerUserId = session.user.id
            }
        }

        _userProfile.value = repository.authPreferences.getProfile() ?: UserProfile(
            id = session.user.id,
            email = session.user.email,
            displayName = session.user.displayName.ifBlank { session.user.email.substringBefore("@") },
            avatarUrl = session.user.avatarUrl,
            authProvider = session.user.provider,
            isAdmin = false
        )
        _bookmarks.value = repository.cloudPreferences.getBookmarks()
        _budgetConfig.value = repository.cloudPreferences.getBudgetConfig()
        refreshDirtyCount()

        if (_legacyRecordCount.value == 0) {
            syncNow(isSilent = true)
        }
    }

    fun migrateLegacyDataToAccount() {
        val uid = _authSession.value?.user?.id ?: return
        viewModelScope.launch {
            repository.claimLegacyDataForUser(uid)
            _legacyRecordCount.value = 0
            showToast(ToastType.SUCCESS, "Catatan Lama Dipindahkan", "Seluruh catatan lama siap disinkronkan ke akunmu.")
            syncNow(isSilent = true)
        }
    }

    fun discardLegacyData() {
        val uid = _authSession.value?.user?.id ?: return
        viewModelScope.launch {
            repository.wipeLocalFinancialData(clearSession = false, clearAppLock = false)
            repository.authPreferences.ownerUserId = uid
            _legacyRecordCount.value = 0
            _bookmarks.value = repository.cloudPreferences.getBookmarks()
            _budgetConfig.value = repository.cloudPreferences.getBudgetConfig()
            syncNow(isSilent = true)
        }
    }

    // =========================================================================
    // PROFILE, DEVICES, ADMIN & ACCOUNT ACTIONS
    // =========================================================================
    fun updateDisplayName(newName: String) {
        viewModelScope.launch {
            val res = repository.supabaseClient.updateProfile(displayName = newName)
            res.onSuccess { prof ->
                _userProfile.value = prof
                showToast(ToastType.SUCCESS, "Profil Diperbarui", "Nama tampilan diubah menjadi ${prof.displayName}")
            }.onFailure { err ->
                showToast(ToastType.DANGER, "Gagal Menyimpan", err.message ?: "Coba lagi.")
            }
        }
    }

    fun uploadAvatar(imageUri: Uri) {
        viewModelScope.launch {
            showToast(ToastType.INFO, "Mengunggah Foto", "Memproses foto profil...")
            val res = repository.supabaseClient.uploadAvatar(imageUri)
            res.onSuccess { prof ->
                _userProfile.value = prof
                showToast(ToastType.SUCCESS, "Foto Profil Diperbarui", "Foto profil baru sudah aktif.")
            }.onFailure { err ->
                showToast(ToastType.DANGER, "Gagal Mengunggah", err.message ?: "Pilih gambar lain.")
            }
        }
    }

    fun refreshDeviceSessions() {
        viewModelScope.launch {
            _deviceSessions.value = repository.supabaseClient.listDeviceSessions()
        }
    }

    fun revokeDeviceSession(sessionId: String) {
        viewModelScope.launch {
            val res = repository.supabaseClient.revokeDeviceSession(sessionId)
            if (res.isSuccess) {
                showToast(ToastType.INFO, "Perangkat Dicabut", "Perangkat tersebut akan otomatis keluar.")
                refreshDeviceSessions()
            } else {
                showToast(ToastType.DANGER, "Gagal Mencabut", res.exceptionOrNull()?.message ?: "Coba lagi.")
            }
        }
    }

    fun revokeAllOtherDevices() {
        viewModelScope.launch {
            repository.supabaseClient.signOut("others")
            showToast(ToastType.SUCCESS, "Perangkat Lain Dicabut", "Hanya perangkat ini yang tetap masuk.")
            refreshDeviceSessions()
        }
    }

    fun refreshAdminStats() {
        viewModelScope.launch {
            val res = repository.supabaseClient.getAdminStats()
            res.onSuccess { _adminStats.value = it }
                .onFailure { err -> showToast(ToastType.DANGER, "Gagal Memuat Statistik", err.message ?: "Akses ditolak.") }
        }
    }

    suspend fun verifyAccountPassword(password: String): Boolean {
        return repository.supabaseClient.verifyPassword(password)
    }

    suspend fun changeAccountPassword(currentPassword: String, newPassword: String): Result<Unit> {
        val valid = repository.supabaseClient.verifyPassword(currentPassword)
        if (!valid) return Result.failure(Exception("Sandi saat ini tidak sesuai."))
        val res = repository.supabaseClient.updatePassword(newPassword)
        if (res.isSuccess) {
            showToast(ToastType.SUCCESS, "Sandi Diperbarui", "Sandi akun Almi berhasil diganti.")
        }
        return res
    }

    fun logoutAndWipeLocal() {
        viewModelScope.launch {
            runCatching { repository.supabaseClient.signOut("local") }
            repository.wipeLocalFinancialData(clearSession = true, clearAppLock = true)
            resetSessionState()
            showToast(ToastType.INFO, "Berhasil Keluar", "Data lokal di perangkat telah dibersihkan.")
        }
    }

    fun clearAllTransactions() {
        viewModelScope.launch {
            repository.deleteAllExpenses()
            refreshDirtyCount()
            showToast(ToastType.DANGER, "Transaksi Dibersihkan", "Seluruh riwayat transaksi telah dihapus.")
            scheduleDeltaSync()
        }
    }

    fun deleteAccountPermanently() {
        viewModelScope.launch {
            val res = repository.supabaseClient.deleteMyAccount()
            res.onSuccess {
                repository.wipeLocalFinancialData(clearSession = true, clearAppLock = true)
                resetSessionState()
                showToast(ToastType.DANGER, "Akun Dihapus Permanen", "Seluruh data akunmu telah dihapus.")
            }.onFailure { err ->
                showToast(ToastType.DANGER, "Gagal Menghapus Akun", err.message ?: "Periksa koneksi internetmu.")
            }
        }
    }

    private fun resetSessionState() {
        _authSession.value = null
        _userProfile.value = null
        _hasPinLock.value = false
        _isBiometricEnabled.value = false
        _appLockFlow.value = AppLockFlowMode.NONE
        _deviceSessions.value = emptyList()
        _adminStats.value = null
        _bookmarks.value = repository.cloudPreferences.getBookmarks()
        _budgetConfig.value = repository.cloudPreferences.getBudgetConfig()
        _dirtyCount.value = 0
    }

    // =========================================================================
    // FINANCIAL CRUD + DELTA SYNC
    // =========================================================================
    fun addExpense(amount: Long, category: CategoryEntity, note: String, timestamp: String, type: String = "expense") {
        viewModelScope.launch {
            val entity = ExpenseEntity(
                amount = amount,
                note = note,
                timestamp = timestamp,
                categoryId = category.id,
                categoryName = category.name,
                categoryIcon = category.icon,
                type = type
            )
            repository.insertExpense(entity)
            closeAddExpense()
            val label = if (type == "income") "Pemasukan Dicatat" else "Pengeluaran Dicatat"
            showToast(ToastType.SUCCESS, label, "${category.name} · Rp $amount")
            refreshDirtyCount()
            scheduleDeltaSync()
        }
    }

    fun updateExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.updateExpense(expense)
            editingExpense.value = null
            showToast(ToastType.INFO, "Perubahan Disimpan", "${expense.categoryName} diperbarui")
            refreshDirtyCount()
            scheduleDeltaSync()
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
            editingExpense.value = null
            showToast(ToastType.DANGER, "Catatan Dihapus", "${expense.categoryName} telah dihapus")
            refreshDirtyCount()
            scheduleDeltaSync()
        }
    }

    fun addCategory(name: String, icon: String, type: String = "expense") {
        viewModelScope.launch {
            val prefix = if (type == "income") "inc_custom_" else "cat_custom_"
            val newCat = CategoryEntity(
                id = prefix + System.currentTimeMillis(),
                name = name,
                icon = icon,
                isDefault = false,
                type = type
            )
            repository.insertCategory(newCat)
            showToast(ToastType.SUCCESS, "Kategori Ditambahkan", "Kategori \"$name\" siap digunakan")
            refreshDirtyCount()
            scheduleDeltaSync()
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.deleteCategory(category)
            showToast(ToastType.DANGER, "Kategori Dihapus", "Kategori \"${category.name}\" telah dihapus")
            refreshDirtyCount()
            scheduleDeltaSync()
        }
    }

    fun addBookmark(title: String, amount: Long, category: CategoryEntity, note: String, type: String) {
        viewModelScope.launch {
            val nowIso = ExpenseEntity.nowUtcIso()
            val newBm = BookmarkPreset(
                id = "bm_" + System.currentTimeMillis() + "_" + (100..999).random(),
                title = title.ifBlank { category.name },
                amount = amount,
                categoryId = category.id,
                categoryName = category.name,
                categoryIcon = category.icon,
                note = note,
                type = type,
                updatedAt = nowIso,
                isDirty = true
            )
            val updated = listOf(newBm) + _bookmarks.value
            _bookmarks.value = updated
            repository.cloudPreferences.saveBookmarks(updated)
            showToast(ToastType.SUCCESS, "Favorit Disimpan", "\"${newBm.title}\" siap digunakan 1 ketuk")
            refreshDirtyCount()
            scheduleDeltaSync()
        }
    }

    fun deleteBookmark(bookmarkId: String) {
        viewModelScope.launch {
            val target = _bookmarks.value.find { it.id == bookmarkId }
            val updated = _bookmarks.value.filterNot { it.id == bookmarkId }
            _bookmarks.value = updated
            repository.cloudPreferences.saveBookmarks(updated)
            if (target != null) {
                val nowIso = ExpenseEntity.nowUtcIso()
                val tombs = repository.authPreferences.getBookmarkTombstones().filterNot { it.id == bookmarkId } +
                    target.copy(deletedAt = nowIso, updatedAt = nowIso, isDirty = true)
                repository.authPreferences.saveBookmarkTombstones(tombs)
                showToast(ToastType.INFO, "Favorit Dihapus", "\"${target.title}\" dihapus dari preset")
            }
            refreshDirtyCount()
            scheduleDeltaSync()
        }
    }

    fun saveBudgetConfig(config: BudgetConfig) {
        viewModelScope.launch {
            val stamped = config.copy(updatedAt = ExpenseEntity.nowUtcIso(), isDirty = true)
            _budgetConfig.value = stamped
            repository.cloudPreferences.saveBudgetConfig(stamped)
            showToast(ToastType.SUCCESS, "Anggaran Disimpan", "Target anggaran bulanan telah diperbarui")
            refreshDirtyCount()
            scheduleDeltaSync()
        }
    }

    suspend fun getExportJson(): String = repository.exportBackupJson()

    fun importBackup(jsonString: String) {
        viewModelScope.launch {
            val result = repository.importBackupJson(jsonString)
            if (result.isSuccess) {
                _bookmarks.value = repository.cloudPreferences.getBookmarks()
                _budgetConfig.value = repository.cloudPreferences.getBudgetConfig()
                val count = result.getOrNull() ?: 0
                showToast(ToastType.SUCCESS, "Cadangan Dipulihkan", "$count transaksi berhasil dimuat")
                refreshDirtyCount()
                scheduleDeltaSync()
            } else {
                showToast(ToastType.DANGER, "Gagal Memulihkan", result.exceptionOrNull()?.message ?: "Format file salah")
            }
        }
    }

    private fun refreshDirtyCount() {
        viewModelScope.launch {
            val count = repository.getDirtyCount()
            _dirtyCount.value = count
            if (count > 0 && _syncState.value == "synced") {
                _syncState.value = "pending"
            }
        }
    }

    private fun scheduleDeltaSync() {
        if (_authSession.value == null) return
        syncJob?.cancel()
        syncJob = viewModelScope.launch {
            delay(450)
            syncNow(isSilent = true)
        }
    }

    fun syncNow(isSilent: Boolean = false) {
        if (_authSession.value == null || _syncState.value == "syncing") return
        viewModelScope.launch {
            _syncState.value = "syncing"
            val res = repository.syncWithSupabase()
            res.onSuccess { outcome ->
                if (outcome.revoked) {
                    repository.wipeLocalFinancialData(clearSession = true, clearAppLock = true)
                    resetSessionState()
                    showToast(ToastType.DANGER, "Sesi Dicabut", "Perangkat ini dikeluarkan dari perangkat lain.")
                    return@onSuccess
                }
                _bookmarks.value = repository.cloudPreferences.getBookmarks()
                _budgetConfig.value = repository.cloudPreferences.getBudgetConfig()
                repository.supabaseClient.getProfile()?.let { _userProfile.value = it }
                _deviceSessions.value = repository.supabaseClient.listDeviceSessions()
                val remainingDirty = repository.getDirtyCount()
                _dirtyCount.value = remainingDirty
                _syncState.value = if (remainingDirty > 0) "pending" else "synced"
                if (!isSilent) {
                    showToast(ToastType.SUCCESS, "Sinkronisasi Selesai", "Seluruh catatanmu sudah paling baru.")
                }
            }.onFailure { err ->
                val remainingDirty = repository.getDirtyCount()
                _dirtyCount.value = remainingDirty
                _syncState.value = "offline"
                if (!isSilent) {
                    showToast(ToastType.INFO, "Mode Offline", err.message ?: "Perubahan tersimpan aman di perangkat.")
                }
            }
        }
    }
}

class MainViewModelFactory(
    private val repository: ExpenseRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
