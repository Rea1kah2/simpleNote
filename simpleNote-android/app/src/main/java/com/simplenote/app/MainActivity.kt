package com.simplenote.app

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.simplenote.app.ui.components.AddExpenseSheet
import com.simplenote.app.ui.components.AppLockScreen
import com.simplenote.app.ui.components.BottomFloatingToastCard
import com.simplenote.app.ui.components.BudgetManagerDialog
import com.simplenote.app.ui.components.CategoryManagerDialog
import com.simplenote.app.ui.components.EditExpenseSheet
import com.simplenote.app.ui.components.LegacyMigrationDialog
import com.simplenote.app.ui.screens.auth.AuthScreen
import com.simplenote.app.ui.screens.auth.openCustomTab
import com.simplenote.app.ui.screens.history.HistoryScreen
import com.simplenote.app.ui.screens.income.IncomeScreen
import com.simplenote.app.ui.screens.settings.ProfileAvatarCircle
import com.simplenote.app.ui.screens.settings.SettingsScreen
import com.simplenote.app.ui.screens.stats.StatsScreen
import com.simplenote.app.ui.screens.today.TodayScreen
import com.simplenote.app.ui.theme.BorderBeige
import com.simplenote.app.ui.theme.CardSurface
import com.simplenote.app.ui.theme.CharcoalInk
import com.simplenote.app.ui.theme.EmeraldLight
import com.simplenote.app.ui.theme.EmeraldPrimary
import com.simplenote.app.ui.theme.InfoAmber
import com.simplenote.app.ui.theme.PaperBackground
import com.simplenote.app.ui.theme.SimpleNoteTheme
import com.simplenote.app.ui.theme.StoneMuted
import com.simplenote.app.ui.theme.SuccessGreen
import com.simplenote.app.ui.theme.TerracottaLight
import com.simplenote.app.ui.theme.TerracottaPrimary
import com.simplenote.app.viewmodel.AppLockFlowMode
import com.simplenote.app.viewmodel.MainViewModel
import com.simplenote.app.viewmodel.MainViewModelFactory

enum class AppSection {
    EXPENSE, INCOME
}

enum class AppTab(val title: String, val icon: ImageVector) {
    TODAY("Hari Ini", Icons.Outlined.Receipt),
    HISTORY("Riwayat", Icons.Outlined.CalendarMonth),
    STATS("Statistik", Icons.Outlined.BarChart),
    SETTINGS("Pengaturan", Icons.Outlined.Settings)
}

class MainActivity : FragmentActivity() {

    private val viewModel: MainViewModel by viewModels {
        MainViewModelFactory((application as SimpleNoteApplication).repository)
    }

    private var pausedAtMs: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        intent?.data?.let { uri ->
            if (uri.scheme == "almi") viewModel.handleAuthDeepLink(uri)
        }
        setContent {
            val themeMode by viewModel.themeMode.collectAsState()
            val hasPinLock by viewModel.hasPinLock.collectAsState()

            LaunchedEffect(hasPinLock) {
                if (hasPinLock) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            SimpleNoteTheme(themeMode = themeMode) {
                AlmiRoot(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.data?.let { uri ->
            if (uri.scheme == "almi") viewModel.handleAuthDeepLink(uri)
        }
    }

    override fun onPause() {
        super.onPause()
        pausedAtMs = System.currentTimeMillis()
    }

    override fun onResume() {
        super.onResume()
        if (pausedAtMs > 0L && System.currentTimeMillis() - pausedAtMs > 15_000L) {
            viewModel.triggerUnlockIfLocked()
        }
        viewModel.syncNow(isSilent = true)
    }
}

@Composable
fun AlmiRoot(viewModel: MainViewModel) {
    val context = LocalContext.current
    val authSession by viewModel.authSession.collectAsState()
    val isRecoveryMode by viewModel.isRecoveryMode.collectAsState()
    val authLoading by viewModel.authLoading.collectAsState()
    val authError by viewModel.authError.collectAsState()
    val authInfo by viewModel.authInfo.collectAsState()
    val pendingVerifyEmail by viewModel.pendingVerifyEmail.collectAsState()
    val appLockFlow by viewModel.appLockFlow.collectAsState()
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsState()
    val toastMessage by viewModel.toast.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        if (authSession == null || isRecoveryMode) {
            AuthScreen(
                isLiveSupabase = viewModel.isLiveSupabaseMode,
                isLoading = authLoading,
                isRecoveryMode = isRecoveryMode,
                pendingVerifyEmail = pendingVerifyEmail,
                errorMessage = authError,
                infoMessage = authInfo,
                onClearMessages = { viewModel.clearAuthMessages() },
                onGoogleClick = {
                    val oauthUrl = viewModel.buildGoogleOAuthUrl()
                    if (oauthUrl != null) {
                        openCustomTab(context, oauthUrl)
                    } else {
                        viewModel.signInWithGoogleDemo()
                    }
                },
                onSignInEmail = { email, pw -> viewModel.signInWithPassword(email, pw) },
                onSignUpEmail = { email, pw, name -> viewModel.signUp(email, pw, name) },
                onForgotPassword = { email -> viewModel.sendPasswordReset(email) },
                onCompleteRecovery = { newPw -> viewModel.completePasswordRecovery(newPw) },
                onResendVerify = { viewModel.resendVerificationEmail() },
                onDoneVerify = { viewModel.clearPendingVerify() }
            )

            BottomFloatingToastCard(
                toast = toastMessage,
                onDismiss = { viewModel.dismissToast() },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 8.dp)
            )
        } else {
            SimpleNoteApp(viewModel = viewModel)
        }

        if (appLockFlow != AppLockFlowMode.NONE) {
            AppLockScreen(
                mode = appLockFlow,
                biometricEnabled = isBiometricEnabled,
                onVerifyPin = { viewModel.verifyPin(it) },
                onSaveNewPin = { viewModel.saveNewPin(it) },
                onDisablePin = { viewModel.disablePinLock() },
                onUnlocked = { viewModel.onAppUnlocked() },
                onCancel = { viewModel.dismissAppLockOverlay() }
            )
        }
    }
}

@Composable
fun SimpleNoteApp(viewModel: MainViewModel) {
    var currentSection by remember { mutableStateOf(AppSection.EXPENSE) }
    var currentTab by remember { mutableStateOf(AppTab.TODAY) }

    val expenses by viewModel.expenses.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val expenseCategories by viewModel.expenseCategories.collectAsState()
    val incomeCategories by viewModel.incomeCategories.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()
    val budgetConfig by viewModel.budgetConfig.collectAsState()
    val toastMessage by viewModel.toast.collectAsState()
    val isAddSheetOpen by viewModel.isAddSheetOpen.collectAsState()
    val editingExpense by viewModel.editingExpense.collectAsState()
    val isCategoryManagerOpen by viewModel.isCategoryManagerOpen.collectAsState()
    val isBudgetManagerOpen by viewModel.isBudgetManagerOpen.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val syncState by viewModel.syncState.collectAsState()
    val dirtyCount by viewModel.dirtyCount.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val hasPinLock by viewModel.hasPinLock.collectAsState()
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsState()
    val deviceSessions by viewModel.deviceSessions.collectAsState()
    val adminStats by viewModel.adminStats.collectAsState()
    val legacyRecordCount by viewModel.legacyRecordCount.collectAsState()

    val syncDotColor = when (syncState) {
        "synced" -> SuccessGreen
        "offline" -> StoneMuted
        else -> InfoAmber
    }

    Scaffold(
        containerColor = PaperBackground,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PaperBackground)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left: 28dp circular avatar + 7dp sync dot (44dp tap target) + Almi title
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable { currentTab = AppTab.SETTINGS },
                            contentAlignment = Alignment.Center
                        ) {
                            ProfileAvatarCircle(
                                avatarUrl = userProfile?.avatarUrl,
                                displayName = userProfile?.displayName ?: "Almi",
                                sizeDp = 28
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(6.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(syncDotColor)
                                    .border(1.5.dp, PaperBackground, CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Almi",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CharcoalInk,
                            letterSpacing = (-0.4).sp
                        )
                    }

                    // Right: Global Switcher Pill [ Pengeluaran | Pemasukan ]
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(CardSurface)
                            .border(1.dp, BorderBeige, RoundedCornerShape(20.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        val isExpense = currentSection == AppSection.EXPENSE
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isExpense) TerracottaPrimary else Color.Transparent)
                                .clickable { currentSection = AppSection.EXPENSE }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Pengeluaran",
                                fontSize = 12.sp,
                                fontWeight = if (isExpense) FontWeight.Bold else FontWeight.Medium,
                                color = if (isExpense) Color.White else StoneMuted
                            )
                        }

                        val isIncome = currentSection == AppSection.INCOME
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isIncome) EmeraldPrimary else Color.Transparent)
                                .clickable { currentSection = AppSection.INCOME }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Pemasukan",
                                fontSize = 12.sp,
                                fontWeight = if (isIncome) FontWeight.Bold else FontWeight.Medium,
                                color = if (isIncome) Color.White else StoneMuted
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(BorderBeige.copy(alpha = 0.6f))
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = CardSurface,
                tonalElevation = 0.dp,
                modifier = Modifier.background(BorderBeige)
            ) {
                AppTab.values().forEach { tab ->
                    val isSelected = currentTab == tab
                    val activeColor = if (currentSection == AppSection.INCOME) EmeraldPrimary else TerracottaPrimary
                    val activeIndicator = if (currentSection == AppSection.INCOME) EmeraldLight else TerracottaLight
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentTab = tab },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                tint = if (isSelected) activeColor else StoneMuted
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) activeColor else StoneMuted
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = activeIndicator,
                            selectedIconColor = activeColor,
                            unselectedIconColor = StoneMuted
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (currentTab) {
                AppTab.TODAY -> {
                    if (currentSection == AppSection.INCOME) {
                        IncomeScreen(
                            expenses = expenses,
                            onAddIncomeClick = { viewModel.openAddIncome() },
                            onIncomeClick = { viewModel.editingExpense.value = it }
                        )
                    } else {
                        TodayScreen(
                            expenses = expenses,
                            budgetConfig = budgetConfig,
                            onAddExpenseClick = { viewModel.openAddExpense() },
                            onExpenseClick = { viewModel.editingExpense.value = it }
                        )
                    }
                }
                AppTab.HISTORY -> {
                    HistoryScreen(
                        expenses = expenses,
                        categories = categories,
                        activeSection = currentSection,
                        onExpenseClick = { viewModel.editingExpense.value = it },
                        onAddExpenseForDate = { date -> viewModel.openAddExpense(date) },
                        onAddIncomeForDate = { date -> viewModel.openAddIncome(date) }
                    )
                }
                AppTab.STATS -> {
                    StatsScreen(
                        expenses = expenses,
                        categories = categories,
                        budgetConfig = budgetConfig,
                        activeSection = currentSection,
                        onExpenseClick = { viewModel.editingExpense.value = it },
                        onSaveBudgetConfig = { updatedConfig -> viewModel.saveBudgetConfig(updatedConfig) }
                    )
                }
                AppTab.SETTINGS -> {
                    SettingsScreen(
                        userProfile = userProfile,
                        totalRecords = expenses.size,
                        syncState = syncState,
                        dirtyCount = dirtyCount,
                        isLiveSupabase = viewModel.isLiveSupabaseMode,
                        themeMode = themeMode,
                        hasPinLock = hasPinLock,
                        isBiometricEnabled = isBiometricEnabled,
                        deviceSessions = deviceSessions,
                        currentDeviceId = viewModel.currentDeviceId,
                        adminStats = adminStats,
                        onUploadAvatar = { viewModel.uploadAvatar(it) },
                        onUpdateDisplayName = { viewModel.updateDisplayName(it) },
                        onSyncNow = { viewModel.syncNow(isSilent = false) },
                        onOpenCategoryManager = { viewModel.isCategoryManagerOpen.value = true },
                        onOpenBudgetManager = { viewModel.isBudgetManagerOpen.value = true },
                        onSelectThemeMode = { viewModel.setThemeMode(it) },
                        onStartPinSetup = { viewModel.startPinSetup() },
                        onStartPinChange = { viewModel.startPinChange() },
                        onStartPinDisable = { viewModel.startPinDisable() },
                        onToggleBiometric = { viewModel.setBiometricEnabled(it) },
                        onRefreshDevices = { viewModel.refreshDeviceSessions() },
                        onRevokeDevice = { viewModel.revokeDeviceSession(it) },
                        onRevokeAllOtherDevices = { viewModel.revokeAllOtherDevices() },
                        onChangeAccountPassword = { c, n -> viewModel.changeAccountPassword(c, n) },
                        onVerifyAccountPassword = { viewModel.verifyAccountPassword(it) },
                        onExportJson = { viewModel.getExportJson() },
                        onImportJson = { viewModel.importBackup(it) },
                        onRefreshAdminStats = { viewModel.refreshAdminStats() },
                        onLogout = { viewModel.logoutAndWipeLocal() },
                        onClearAllTransactions = { viewModel.clearAllTransactions() },
                        onDeleteAccount = { viewModel.deleteAccountPermanently() }
                    )
                }
            }

            BottomFloatingToastCard(
                toast = toastMessage,
                onDismiss = { viewModel.dismissToast() },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 8.dp)
            )
        }

        if (isAddSheetOpen) {
            val targetAddDate by viewModel.targetAddDate.collectAsState()
            val addMode by viewModel.addMode.collectAsState()
            val activeCategories = if (addMode == "income") incomeCategories else expenseCategories

            AddExpenseSheet(
                categories = activeCategories,
                mode = addMode,
                initialDate = targetAddDate,
                bookmarks = bookmarks,
                onDismiss = { viewModel.closeAddExpense() },
                onSaveExpense = { amount, category, note, timestamp, type ->
                    viewModel.addExpense(amount, category, note, timestamp, type)
                },
                onSaveBookmark = { title, amount, category, note, type ->
                    viewModel.addBookmark(title, amount, category, note, type)
                },
                onDeleteBookmark = { bmId -> viewModel.deleteBookmark(bmId) }
            )
        }

        editingExpense?.let { expenseToEdit ->
            val relevantCategories = if (expenseToEdit.type == "income") {
                categories.filter { it.type == "income" }
            } else {
                categories.filter { it.type != "income" }
            }
            EditExpenseSheet(
                expense = expenseToEdit,
                categories = relevantCategories.ifEmpty { categories },
                onDismiss = { viewModel.editingExpense.value = null },
                onSaveEdit = { updated -> viewModel.updateExpense(updated) },
                onDeleteExpense = { toDelete -> viewModel.deleteExpense(toDelete) }
            )
        }

        if (isCategoryManagerOpen) {
            CategoryManagerDialog(
                categories = categories,
                onDismiss = { viewModel.isCategoryManagerOpen.value = false },
                onAddCategory = { name, icon, type -> viewModel.addCategory(name, icon, type) },
                onDeleteCategory = { cat -> viewModel.deleteCategory(cat) }
            )
        }

        if (isBudgetManagerOpen) {
            BudgetManagerDialog(
                currentConfig = budgetConfig,
                expenseCategories = expenseCategories,
                onDismiss = { viewModel.isBudgetManagerOpen.value = false },
                onSave = { updated ->
                    viewModel.saveBudgetConfig(updated)
                    viewModel.isBudgetManagerOpen.value = false
                }
            )
        }

        if (legacyRecordCount > 0) {
            LegacyMigrationDialog(
                recordCount = legacyRecordCount,
                onMigrate = { viewModel.migrateLegacyDataToAccount() },
                onDiscard = { viewModel.discardLegacyData() }
            )
        }
    }
}
