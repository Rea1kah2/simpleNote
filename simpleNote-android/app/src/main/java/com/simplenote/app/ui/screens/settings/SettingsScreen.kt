package com.simplenote.app.ui.screens.settings

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.simplenote.app.data.model.AdminStats
import com.simplenote.app.data.model.DeviceSessionInfo
import com.simplenote.app.data.model.UserProfile
import com.simplenote.app.data.remote.SupabaseConfig
import com.simplenote.app.ui.components.AccountDangerVerifyDialog
import com.simplenote.app.ui.components.AdminStatsDialog
import com.simplenote.app.ui.components.AppLockSettingsDialog
import com.simplenote.app.ui.components.ChangeAccountPasswordDialog
import com.simplenote.app.ui.components.DeviceSessionsDialog
import com.simplenote.app.ui.components.EditProfileNameDialog
import com.simplenote.app.ui.screens.auth.openCustomTab
import com.simplenote.app.ui.theme.BorderBeige
import com.simplenote.app.ui.theme.CardSurface
import com.simplenote.app.ui.theme.CharcoalInk
import com.simplenote.app.ui.theme.DangerRed
import com.simplenote.app.ui.theme.InfoAmber
import com.simplenote.app.ui.theme.NeutralCtaBg
import com.simplenote.app.ui.theme.NeutralCtaInk
import com.simplenote.app.ui.theme.PaperBackground
import com.simplenote.app.ui.theme.RaisedSurface
import com.simplenote.app.ui.theme.StoneMuted
import com.simplenote.app.ui.theme.SuccessGreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL

@Composable
fun SettingsScreen(
    userProfile: UserProfile?,
    totalRecords: Int,
    syncState: String,
    dirtyCount: Int,
    isLiveSupabase: Boolean,
    themeMode: String,
    hasPinLock: Boolean,
    isBiometricEnabled: Boolean,
    deviceSessions: List<DeviceSessionInfo>,
    currentDeviceId: String,
    adminStats: AdminStats?,
    onUploadAvatar: (Uri) -> Unit,
    onUpdateDisplayName: (String) -> Unit,
    onSyncNow: () -> Unit,
    onOpenCategoryManager: () -> Unit,
    onOpenBudgetManager: () -> Unit,
    onSelectThemeMode: (String) -> Unit,
    onStartPinSetup: () -> Unit,
    onStartPinChange: () -> Unit,
    onStartPinDisable: () -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onRefreshDevices: () -> Unit,
    onRevokeDevice: (String) -> Unit,
    onRevokeAllOtherDevices: () -> Unit,
    onChangeAccountPassword: suspend (String, String) -> Result<Unit>,
    onVerifyAccountPassword: suspend (String) -> Boolean,
    onExportJson: suspend () -> String,
    onImportJson: (String) -> Unit,
    onRefreshAdminStats: () -> Unit,
    onLogout: () -> Unit,
    onClearAllTransactions: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showEditName by remember { mutableStateOf(false) }
    var showAppLockModal by remember { mutableStateOf(false) }
    var showDevicesModal by remember { mutableStateOf(false) }
    var showChangePwModal by remember { mutableStateOf(false) }
    var showAdminModal by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var dangerActionMode by remember { mutableStateOf<String?>(null) } // "clear" | "delete_account"

    val canUseBiometric = remember(context) {
        BiometricManager.from(context).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
            BiometricManager.BIOMETRIC_SUCCESS
    }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) onUploadAvatar(uri)
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()?.let { onImportJson(it) }
        }
    }

    val displayName = userProfile?.displayName?.ifBlank { null } ?: "Pengguna"
    val email = userProfile?.email ?: "-"
    val isGoogle = userProfile?.authProvider == "google"
    val isAdmin = userProfile?.isAdmin == true
    val providerBadge = (if (isGoogle) "Google" else "Email") + (if (!isLiveSupabase) " · Uji Lokal" else "")

    val syncDotColor = when (syncState) {
        "synced" -> SuccessGreen
        "offline" -> StoneMuted
        else -> InfoAmber
    }
    val syncLabel = when (syncState) {
        "syncing" -> "Menyinkronkan..."
        "offline" -> if (dirtyCount > 0) "Mode offline ($dirtyCount menunggu)" else "Mode offline"
        "pending" -> "$dirtyCount perubahan menunggu sinkronisasi"
        else -> if (isLiveSupabase) "Cloud tersinkron" else "Cloud tersinkron (Lokal)"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PaperBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Top Account Profile Card
        item {
            Spacer(modifier = Modifier.height(8.dp))
            SettingsInsetCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clickable { avatarPicker.launch("image/*") }
                    ) {
                        ProfileAvatarCircle(
                            avatarUrl = userProfile?.avatarUrl,
                            displayName = displayName,
                            sizeDp = 56
                        )
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(NeutralCtaBg)
                                .border(2.dp, CardSurface, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.CameraAlt, contentDescription = "Ubah foto", tint = NeutralCtaInk, modifier = Modifier.size(12.dp))
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = displayName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = CharcoalInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(RaisedSurface)
                                    .clickable { showEditName = true }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("Ubah", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = StoneMuted)
                            }
                        }
                        Text(
                            text = email,
                            fontSize = 13.sp,
                            color = StoneMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(RaisedSurface)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(providerBadge, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = CharcoalInk)
                            }
                            Text("$totalRecords transaksi", fontSize = 12.sp, color = StoneMuted)
                        }
                    }
                }

                HorizontalDivider(color = BorderBeige)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(syncDotColor))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(syncLabel, fontSize = 13.sp, color = StoneMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Box(
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(RaisedSurface)
                            .border(1.dp, BorderBeige, RoundedCornerShape(10.dp))
                            .clickable { onSyncNow() }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Sinkronkan", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = CharcoalInk)
                    }
                }
            }
        }

        // Group 1: Jurnal & tampilan
        item {
            SettingsGroupHeader("Jurnal & tampilan")
            Spacer(modifier = Modifier.height(6.dp))
            SettingsInsetCard {
                SettingsRowItem(
                    icon = Icons.Outlined.LocalOffer,
                    title = "Kelola kategori",
                    onClick = onOpenCategoryManager
                )
                HorizontalDivider(color = BorderBeige)
                SettingsRowItem(
                    icon = Icons.Outlined.TrackChanges,
                    title = "Batas anggaran bulanan",
                    onClick = onOpenBudgetManager
                )
                HorizontalDivider(color = BorderBeige)
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.DarkMode, contentDescription = null, tint = StoneMuted, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Tema tampilan", fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = CharcoalInk)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(RaisedSurface)
                            .border(1.dp, BorderBeige, RoundedCornerShape(10.dp))
                            .padding(3.dp)
                    ) {
                        listOf("light" to "Terang", "dark" to "Malam", "system" to "Sistem").forEach { (key, label) ->
                            val active = themeMode == key
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) CardSurface else Color.Transparent)
                                    .clickable { onSelectThemeMode(key) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 13.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) CharcoalInk else StoneMuted
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = BorderBeige)
                SettingsRowItem(
                    icon = Icons.Outlined.CreditCard,
                    title = "Mata uang",
                    trailingValue = "IDR (Rp 75.000)",
                    showChevron = false,
                    onClick = null
                )
            }
        }

        // Group 2: Keamanan & perangkat
        item {
            SettingsGroupHeader("Keamanan & perangkat")
            Spacer(modifier = Modifier.height(6.dp))
            SettingsInsetCard {
                SettingsRowItem(
                    icon = Icons.Outlined.Lock,
                    title = "Kunci aplikasi (PIN & Biometrik)",
                    trailingValue = when {
                        hasPinLock && isBiometricEnabled -> "PIN & Biometrik"
                        hasPinLock -> "PIN Aktif"
                        else -> "Nonaktif"
                    },
                    onClick = { showAppLockModal = true }
                )
                HorizontalDivider(color = BorderBeige)
                SettingsRowItem(
                    icon = Icons.Outlined.Devices,
                    title = "Perangkat yang sedang login",
                    trailingValue = "${maxOf(1, deviceSessions.size)} aktif",
                    onClick = {
                        onRefreshDevices()
                        showDevicesModal = true
                    }
                )
                if (!isGoogle) {
                    HorizontalDivider(color = BorderBeige)
                    SettingsRowItem(
                        icon = Icons.Outlined.Key,
                        title = "Ubah sandi akun",
                        onClick = { showChangePwModal = true }
                    )
                }
                HorizontalDivider(color = BorderBeige)
                SettingsRowItem(
                    icon = Icons.Outlined.Download,
                    title = "Cadangkan data (Ekspor JSON)",
                    onClick = {
                        scope.launch {
                            val json = onExportJson()
                            shareJsonFile(context, json)
                        }
                    }
                )
                HorizontalDivider(color = BorderBeige)
                SettingsRowItem(
                    icon = Icons.Outlined.Upload,
                    title = "Pulihkan data (Impor JSON)",
                    onClick = { importLauncher.launch("*/*") }
                )
            }
        }

        // Group 3: Panel admin (ONLY if is_admin == true)
        if (isAdmin) {
            item {
                SettingsGroupHeader("Panel admin")
                Spacer(modifier = Modifier.height(6.dp))
                SettingsInsetCard {
                    SettingsRowItem(
                        icon = Icons.Outlined.AdminPanelSettings,
                        title = "Statistik pengguna Almi",
                        onClick = {
                            onRefreshAdminStats()
                            showAdminModal = true
                        }
                    )
                }
            }
        }

        // Group 4: Tentang & privasi
        item {
            SettingsGroupHeader("Tentang & privasi")
            Spacer(modifier = Modifier.height(6.dp))
            SettingsInsetCard {
                SettingsRowItem(
                    icon = null,
                    title = "Kebijakan Privasi",
                    onClick = { openCustomTab(context, "${SupabaseConfig.WEB_LEGAL_ORIGIN}/privacy") }
                )
                HorizontalDivider(color = BorderBeige)
                SettingsRowItem(
                    icon = null,
                    title = "Syarat Layanan",
                    onClick = { openCustomTab(context, "${SupabaseConfig.WEB_LEGAL_ORIGIN}/terms") }
                )
                HorizontalDivider(color = BorderBeige)
                SettingsRowItem(
                    icon = null,
                    title = "Versi aplikasi",
                    trailingValue = "Almi 2.0",
                    showChevron = false,
                    onClick = null
                )
            }
        }

        // Group 5: Sesi akun
        item {
            SettingsGroupHeader("Sesi akun")
            Spacer(modifier = Modifier.height(6.dp))
            SettingsInsetCard {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable { showLogoutConfirm = true },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Keluar dari Akun", fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = CharcoalInk)
                }
            }
        }

        // Group 6: Zona bahaya
        item {
            SettingsGroupHeader("Zona bahaya")
            Spacer(modifier = Modifier.height(6.dp))
            SettingsInsetCard {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable { dangerActionMode = "clear" },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Bersihkan Semua Transaksi", fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = DangerRed)
                }
                HorizontalDivider(color = BorderBeige)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable { dangerActionMode = "delete_account" },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Hapus Akun Permanen", fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = DangerRed)
                }
            }
            Spacer(modifier = Modifier.height(36.dp))
        }
    }

    // Dialogs
    if (showEditName) {
        EditProfileNameDialog(
            currentName = displayName,
            onDismiss = { showEditName = false },
            onSave = {
                showEditName = false
                onUpdateDisplayName(it)
            }
        )
    }

    if (showAppLockModal) {
        AppLockSettingsDialog(
            hasPinLock = hasPinLock,
            biometricEnabled = isBiometricEnabled,
            canUseBiometric = canUseBiometric,
            onTogglePin = { checked ->
                showAppLockModal = false
                if (checked) onStartPinSetup() else onStartPinDisable()
            },
            onToggleBiometric = onToggleBiometric,
            onChangePin = onStartPinChange,
            onDismiss = { showAppLockModal = false }
        )
    }

    if (showDevicesModal) {
        DeviceSessionsDialog(
            sessions = deviceSessions,
            currentDeviceId = currentDeviceId,
            onRevokeOne = onRevokeDevice,
            onRevokeAllOthers = onRevokeAllOtherDevices,
            onDismiss = { showDevicesModal = false }
        )
    }

    if (showChangePwModal) {
        ChangeAccountPasswordDialog(
            onSubmit = onChangeAccountPassword,
            onDismiss = { showChangePwModal = false }
        )
    }

    if (showAdminModal) {
        AdminStatsDialog(
            stats = adminStats,
            onRefresh = onRefreshAdminStats,
            onDismiss = { showAdminModal = false }
        )
    }

    if (showLogoutConfirm) {
        val hasUnsynced = dirtyCount > 0
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            containerColor = CardSurface,
            titleContentColor = CharcoalInk,
            textContentColor = StoneMuted,
            title = { Text(if (hasUnsynced) "Ada Catatan Belum Tersinkron" else "Keluar dari Akun?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (hasUnsynced)
                        "Masih ada $dirtyCount perubahan offline yang belum tersinkron ke cloud. Jika keluar sekarang, data lokal di perangkat ini akan dibersihkan dan perubahan tersebut bisa hilang."
                    else
                        "Seluruh salinan data lokal di perangkat ini akan dibersihkan demi privasi. Data di akun cloud tetap aman saat kamu masuk kembali."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirm = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hasUnsynced) DangerRed else NeutralCtaBg,
                        contentColor = if (hasUnsynced) Color.White else NeutralCtaInk
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(if (hasUnsynced) "Tetap Keluar" else "Keluar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text("Batal", color = CharcoalInk)
                }
            }
        )
    }

    if (dangerActionMode != null) {
        val isDeleteAcc = dangerActionMode == "delete_account"
        AccountDangerVerifyDialog(
            title = if (isDeleteAcc) "Hapus Akun Permanen" else "Bersihkan Semua Transaksi",
            description = if (isDeleteAcc)
                "Tindakan ini tidak dapat dibatalkan. Akun Almi, foto profil, kategori, anggaran, dan seluruh catatan transaksimu akan dihapus permanen."
            else
                "Seluruh catatan pengeluaran dan pemasukan di akunmu akan dihapus permanen dari perangkat dan cloud.",
            confirmLabel = if (isDeleteAcc) "Hapus Akun Selamanya" else "Hapus Semua Transaksi",
            isGoogleAccount = isGoogle,
            onVerifyPassword = onVerifyAccountPassword,
            onVerified = {
                if (isDeleteAcc) onDeleteAccount() else onClearAllTransactions()
            },
            onDismiss = { dangerActionMode = null }
        )
    }
}

@Composable
fun ProfileAvatarCircle(
    avatarUrl: String?,
    displayName: String,
    sizeDp: Int
) {
    var bitmap by remember(avatarUrl) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(avatarUrl) {
        bitmap = if (avatarUrl.isNullOrBlank()) null
        else withContext(Dispatchers.IO) {
            runCatching {
                val clean = avatarUrl.substringBefore("?")
                val bmp = if (clean.startsWith("file://")) {
                    BitmapFactory.decodeFile(clean.removePrefix("file://"))
                } else {
                    URL(avatarUrl).openStream().use { BitmapFactory.decodeStream(it) }
                }
                bmp?.asImageBitmap()
            }.getOrNull()
        }
    }

    val initial = displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "A"
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(RaisedSurface)
            .border(1.dp, BorderBeige, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initial,
                fontSize = (sizeDp * 0.4f).sp,
                fontWeight = FontWeight.Bold,
                color = CharcoalInk
            )
        }
    }
}

@Composable
private fun SettingsGroupHeader(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = StoneMuted,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun SettingsInsetCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardSurface)
            .border(1.dp, BorderBeige, RoundedCornerShape(16.dp))
    ) {
        content()
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector?,
    title: String,
    trailingValue: String? = null,
    showChevron: Boolean = true,
    onClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .let { mod -> if (onClick != null) mod.clickable(onClick = onClick) else mod }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = StoneMuted, modifier = Modifier.size(19.dp))
            Spacer(modifier = Modifier.width(12.dp))
        }
        Text(
            text = title,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Medium,
            color = CharcoalInk,
            modifier = Modifier.weight(1f)
        )
        if (!trailingValue.isNullOrBlank()) {
            Text(
                text = trailingValue,
                fontSize = 13.sp,
                color = StoneMuted
            )
            if (showChevron) Spacer(modifier = Modifier.width(4.dp))
        }
        if (showChevron) {
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = StoneMuted, modifier = Modifier.size(18.dp))
        }
    }
}

private fun shareJsonFile(context: Context, jsonContent: String) {
    try {
        val file = File(context.cacheDir, "almi_backup_${System.currentTimeMillis()}.json")
        file.writeText(jsonContent)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Cadangan Jurnal Almi")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Bagikan Cadangan JSON Almi"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
