package com.simplenote.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simplenote.app.data.model.AdminStats
import com.simplenote.app.data.model.DeviceSessionInfo
import com.simplenote.app.ui.theme.BorderBeige
import com.simplenote.app.ui.theme.CardSurface
import com.simplenote.app.ui.theme.CharcoalInk
import com.simplenote.app.ui.theme.DangerRed
import com.simplenote.app.ui.theme.EmeraldLight
import com.simplenote.app.ui.theme.EmeraldPrimary
import com.simplenote.app.ui.theme.NeutralCtaBg
import com.simplenote.app.ui.theme.NeutralCtaInk
import com.simplenote.app.ui.theme.RaisedSurface
import com.simplenote.app.ui.theme.StoneMuted
import kotlinx.coroutines.launch

@Composable
fun LegacyMigrationDialog(
    recordCount: Int,
    onMigrate: () -> Unit,
    onDiscard: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {},
        containerColor = CardSurface,
        titleContentColor = CharcoalInk,
        textContentColor = StoneMuted,
        title = { Text("Pindahkan Catatan Lama?", fontWeight = FontWeight.Bold) },
        text = {
            Text(
                "Ditemukan $recordCount transaksi lama di perangkat ini sebelum pembaruan Almi 2.0. Pindahkan seluruh catatan tersebut ke akun barumu?",
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        },
        confirmButton = {
            Button(
                onClick = onMigrate,
                colors = ButtonDefaults.buttonColors(containerColor = NeutralCtaBg, contentColor = NeutralCtaInk),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Pindahkan ke Akun", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDiscard) {
                Text("Abaikan", color = CharcoalInk, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
fun EditProfileNameDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember(currentName) { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        titleContentColor = CharcoalInk,
        title = { Text("Ubah Nama Tampilan", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama tampilan") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CharcoalInk,
                    unfocusedBorderColor = BorderBeige,
                    focusedTextColor = CharcoalInk,
                    unfocusedTextColor = CharcoalInk
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onSave(name.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = NeutralCtaBg, contentColor = NeutralCtaInk),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Simpan Nama", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = CharcoalInk)
            }
        }
    )
}

@Composable
fun AppLockSettingsDialog(
    hasPinLock: Boolean,
    biometricEnabled: Boolean,
    canUseBiometric: Boolean,
    onTogglePin: (Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onChangePin: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        titleContentColor = CharcoalInk,
        title = { Text("Kunci Aplikasi", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Lindungi jurnal keuanganmu dengan PIN 4 digit (dan biometrik bila tersedia) saat aplikasi dibuka kembali.",
                    fontSize = 13.5.sp,
                    color = StoneMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Kunci PIN 4 digit", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = CharcoalInk)
                    Switch(
                        checked = hasPinLock,
                        onCheckedChange = onTogglePin,
                        colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary, checkedThumbColor = Color.White)
                    )
                }
                if (hasPinLock && canUseBiometric) {
                    HorizontalDivider(color = BorderBeige)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Buka dengan Biometrik", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = CharcoalInk)
                        Switch(
                            checked = biometricEnabled,
                            onCheckedChange = onToggleBiometric,
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary, checkedThumbColor = Color.White)
                        )
                    }
                }
                if (hasPinLock) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onChangePin()
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderBeige),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ubah Kode PIN 4 Digit", color = CharcoalInk, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = CharcoalInk, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun DeviceSessionsDialog(
    sessions: List<DeviceSessionInfo>,
    currentDeviceId: String,
    onRevokeOne: (String) -> Unit,
    onRevokeAllOthers: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        titleContentColor = CharcoalInk,
        title = { Text("Perangkat Aktif", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Daftar perangkat yang terhubung ke akun Almi milikmu. Cabut akses perangkat yang tidak dikenali.",
                    fontSize = 13.sp,
                    color = StoneMuted
                )
                if (sessions.isEmpty()) {
                    Text("Hanya perangkat ini yang aktif.", fontSize = 13.sp, color = StoneMuted)
                } else {
                    LazyColumn(
                        modifier = Modifier.height(220.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(sessions) { s ->
                            val isCurr = s.deviceId == currentDeviceId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(RaisedSurface)
                                    .border(1.dp, BorderBeige, RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.deviceName, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = CharcoalInk)
                                    Text("Platform: ${s.platform}", fontSize = 11.5.sp, color = StoneMuted)
                                }
                                if (isCurr) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(EmeraldLight)
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("Perangkat ini", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = EmeraldPrimary)
                                    }
                                } else {
                                    TextButton(onClick = { onRevokeOne(s.id.ifBlank { s.deviceId }) }) {
                                        Text("Cabut", color = DangerRed, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = onRevokeAllOthers,
                    border = androidx.compose.foundation.BorderStroke(1.dp, DangerRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Keluar dari Semua Perangkat Lain", color = DangerRed, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = CharcoalInk, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun ChangeAccountPasswordDialog(
    onSubmit: suspend (String, String) -> Result<Unit>,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var curr by remember { mutableStateOf("") }
    var next by remember { mutableStateOf("") }
    var conf by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    val tfColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CharcoalInk,
        unfocusedBorderColor = BorderBeige,
        focusedTextColor = CharcoalInk,
        unfocusedTextColor = CharcoalInk
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        titleContentColor = CharcoalInk,
        title = { Text("Ubah Sandi Akun", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = curr,
                    onValueChange = { curr = it; err = null },
                    label = { Text("Sandi saat ini") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = tfColors,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = next,
                    onValueChange = { next = it; err = null },
                    label = { Text("Sandi baru (min. 8 karakter)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = tfColors,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = conf,
                    onValueChange = { conf = it; err = null },
                    label = { Text("Ulangi sandi baru") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = tfColors,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (!err.isNullOrBlank()) {
                    Text(err!!, color = DangerRed, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !busy,
                onClick = {
                    if (curr.isBlank()) err = "Masukkan sandi saat ini."
                    else if (next.length < 8) err = "Sandi baru minimal 8 karakter."
                    else if (next != conf) err = "Konfirmasi sandi tidak cocok."
                    else {
                        busy = true
                        scope.launch {
                            val res = onSubmit(curr, next)
                            busy = false
                            if (res.isSuccess) onDismiss()
                            else err = res.exceptionOrNull()?.message ?: "Gagal memperbarui sandi."
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeutralCtaBg, contentColor = NeutralCtaInk),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Simpan Sandi", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = CharcoalInk) }
        }
    )
}

@Composable
fun AccountDangerVerifyDialog(
    title: String,
    description: String,
    confirmLabel: String,
    isGoogleAccount: Boolean,
    onVerifyPassword: suspend (String) -> Boolean,
    onVerified: () -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        titleContentColor = CharcoalInk,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(description, fontSize = 13.5.sp, lineHeight = 19.sp, color = StoneMuted)
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it; err = null },
                    label = { Text(if (isGoogleAccount) "Ketik HAPUS untuk konfirmasi" else "Sandi akun Almi") },
                    singleLine = true,
                    visualTransformation = if (isGoogleAccount) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = if (isGoogleAccount) KeyboardType.Text else KeyboardType.Password),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DangerRed,
                        unfocusedBorderColor = BorderBeige,
                        focusedTextColor = CharcoalInk,
                        unfocusedTextColor = CharcoalInk
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (!err.isNullOrBlank()) {
                    Text(err!!, color = DangerRed, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !busy,
                onClick = {
                    if (isGoogleAccount) {
                        if (input.trim().uppercase() == "HAPUS") {
                            onDismiss()
                            onVerified()
                        } else {
                            err = "Ketik tepat kata HAPUS untuk melanjutkan."
                        }
                    } else {
                        if (input.isBlank()) {
                            err = "Masukkan sandi akunmu terlebih dahulu."
                        } else {
                            busy = true
                            scope.launch {
                                val ok = onVerifyPassword(input)
                                busy = false
                                if (ok) {
                                    onDismiss()
                                    onVerified()
                                } else {
                                    err = "Sandi akun tidak cocok."
                                }
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = Color.White),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(confirmLabel, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = CharcoalInk) }
        }
    )
}

@Composable
fun AdminStatsDialog(
    stats: AdminStats?,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        titleContentColor = CharcoalInk,
        title = { Text("Statistik Pengguna Almi", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (stats == null) {
                    Text("Memuat statistik agregat...", fontSize = 13.sp, color = StoneMuted)
                } else {
                    // 1px-divided KPI strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(RaisedSurface)
                            .border(1.dp, BorderBeige, RoundedCornerShape(12.dp))
                            .padding(vertical = 12.dp)
                    ) {
                        KpiCell("Total", stats.totalUsers.toString(), Modifier.weight(1f))
                        Box(modifier = Modifier.width(1.dp).height(36.dp).background(BorderBeige))
                        KpiCell("Verifikasi", stats.verifiedUsers.toString(), Modifier.weight(1f))
                        Box(modifier = Modifier.width(1.dp).height(36.dp).background(BorderBeige))
                        KpiCell("Aktif 7h", stats.active7d.toString(), Modifier.weight(1f))
                    }

                    // 14-day signups vertical bars
                    val maxCnt = maxOf(1, stats.dailySignups.maxOfOrNull { it.count } ?: 1)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(RaisedSurface)
                            .border(1.dp, BorderBeige, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text("Pendaftar baru (14 hari terakhir)", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = CharcoalInk)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().height(76.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            stats.dailySignups.forEach { pt ->
                                val frac = (pt.count.toFloat() / maxCnt).coerceIn(0.06f, 1f)
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(56.dp),
                                        contentAlignment = Alignment.BottomCenter
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.75f)
                                                .fillMaxHeight(frac)
                                                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                                .background(CharcoalInk)
                                        )
                                    }
                                    Text(pt.date.takeLast(2), fontSize = 9.sp, color = StoneMuted)
                                }
                            }
                        }
                    }

                    // Platform distribution
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(RaisedSurface)
                            .border(1.dp, BorderBeige, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Distribusi perangkat aktif", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = CharcoalInk)
                        listOf("android" to "Android", "ios" to "iOS (.ipa)", "web" to "Web PWA").forEach { (k, lbl) ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(lbl, fontSize = 13.sp, color = CharcoalInk)
                                Text("${stats.platformBreakdown[k] ?: 0} perangkat", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CharcoalInk)
                            }
                        }
                    }

                    Text(
                        "Privasi terkunci RLS: Panel ini hanya membaca metrik agregat akun dan tidak memiliki akses ke isi catatan keuangan pengguna.",
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = StoneMuted
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup", color = CharcoalInk, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onRefresh) { Text("Muat ulang", color = CharcoalInk) }
        }
    )
}

@Composable
private fun KpiCell(label: String, value: String, modifier: Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = StoneMuted)
        Text(value, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = CharcoalInk)
    }
}
