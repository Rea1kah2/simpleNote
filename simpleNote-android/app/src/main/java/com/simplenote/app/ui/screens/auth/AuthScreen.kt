package com.simplenote.app.ui.screens.auth

import android.content.Context
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simplenote.app.data.remote.SupabaseConfig
import com.simplenote.app.ui.theme.BorderBeige
import com.simplenote.app.ui.theme.CardSurface
import com.simplenote.app.ui.theme.CharcoalInk
import com.simplenote.app.ui.theme.DangerRed
import com.simplenote.app.ui.theme.NeutralCtaBg
import com.simplenote.app.ui.theme.NeutralCtaInk
import com.simplenote.app.ui.theme.PaperBackground
import com.simplenote.app.ui.theme.RaisedSurface
import com.simplenote.app.ui.theme.StoneMuted
import com.simplenote.app.ui.theme.TerracottaPrimary

private enum class AuthStage { WELCOME, EMAIL }
private enum class EmailSubMode { LOGIN, REGISTER, FORGOT }

@Composable
fun AuthScreen(
    isLiveSupabase: Boolean,
    isLoading: Boolean,
    isRecoveryMode: Boolean,
    pendingVerifyEmail: String?,
    errorMessage: String?,
    infoMessage: String?,
    onClearMessages: () -> Unit,
    onGoogleClick: () -> Unit,
    onSignInEmail: (String, String) -> Unit,
    onSignUpEmail: (String, String, String) -> Unit,
    onForgotPassword: (String) -> Unit,
    onCompleteRecovery: (String) -> Unit,
    onResendVerify: () -> Unit,
    onDoneVerify: () -> Unit
) {
    val context = LocalContext.current
    var stage by remember(isRecoveryMode, pendingVerifyEmail) {
        mutableStateOf(if (isRecoveryMode || pendingVerifyEmail != null) AuthStage.EMAIL else AuthStage.WELCOME)
    }
    var subMode by remember { mutableStateOf(EmailSubMode.LOGIN) }
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val activeError = localError ?: errorMessage

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PaperBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
        if (stage == AuthStage.WELCOME) {
            // Stage 1: Calm Editorial Welcome
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(TerracottaPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Text("A", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text("Almi", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = CharcoalInk)
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Catatan tenang untuk uang harianmu.",
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CharcoalInk
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Catat dalam hitungan detik, tetap jalan tanpa sinyal, dan tersinkron privat khusus milikmu.",
                fontSize = 14.5.sp,
                lineHeight = 21.sp,
                color = StoneMuted
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Authentic product journal preview (not generic illustration)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderBeige, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Hari ini", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = StoneMuted)
                    Text("Rp 43.000", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TerracottaPrimary)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = BorderBeige)
                PreviewRow(Icons.Outlined.Coffee, "Kopi Pagi", "Kopi & Jajan · 08:15", "Rp 18.000")
                Spacer(modifier = Modifier.height(8.dp))
                PreviewRow(Icons.Outlined.Restaurant, "Makan Siang", "Makan & Minum · 12:30", "Rp 25.000")
            }

            if (!isLiveSupabase) {
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(RaisedSurface)
                        .border(1.dp, BorderBeige, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Mode Uji Lokal aktif (Supabase belum diisi di SupabaseConfig.kt). Akun dan sinkronisasi tetap bisa dicoba secara lokal.",
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = StoneMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onGoogleClick,
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = NeutralCtaBg, contentColor = NeutralCtaInk),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = NeutralCtaInk, strokeWidth = 2.dp)
                } else {
                    Text("Lanjutkan dengan Google", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    localError = null
                    onClearMessages()
                    stage = AuthStage.EMAIL
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderBeige),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = CardSurface, contentColor = CharcoalInk),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Masuk atau Daftar dengan Email", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(22.dp))
            LegalLinksFooter(context)
        } else {
            // Stage 2: Focused Email / Register / Forgot / Verify / Recovery
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        localError = null
                        onClearMessages()
                        if (pendingVerifyEmail != null) {
                            onDoneVerify()
                        } else if (subMode == EmailSubMode.FORGOT) {
                            subMode = EmailSubMode.LOGIN
                        } else {
                            stage = AuthStage.WELCOME
                        }
                    }
                    .padding(vertical = 8.dp, horizontal = 4.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = CharcoalInk, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Kembali", fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = CharcoalInk)
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (pendingVerifyEmail != null) {
                Text("Cek kotak masukmu", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = CharcoalInk)
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardSurface)
                        .border(1.dp, BorderBeige, RoundedCornerShape(16.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Kami telah mengirim tautan konfirmasi ke $pendingVerifyEmail. Buka email tersebut untuk mengaktifkan akunmu.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = CharcoalInk
                    )
                    OutlinedButton(
                        onClick = onResendVerify,
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderBeige),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Kirim Ulang Email Verifikasi", color = CharcoalInk, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = {
                            onDoneVerify()
                            subMode = EmailSubMode.LOGIN
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeutralCtaBg, contentColor = NeutralCtaInk),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Sudah Verifikasi, Masuk", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                if (!isRecoveryMode && subMode != EmailSubMode.FORGOT) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(RaisedSurface)
                            .border(1.dp, BorderBeige, RoundedCornerShape(12.dp))
                            .padding(3.dp)
                    ) {
                        SegmentTab("Masuk", subMode == EmailSubMode.LOGIN, Modifier.weight(1f)) {
                            localError = null; onClearMessages(); subMode = EmailSubMode.LOGIN
                        }
                        SegmentTab("Buat Akun", subMode == EmailSubMode.REGISTER, Modifier.weight(1f)) {
                            localError = null; onClearMessages(); subMode = EmailSubMode.REGISTER
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                }

                val heading = when {
                    isRecoveryMode -> "Tentukan sandi baru"
                    subMode == EmailSubMode.LOGIN -> "Masuk ke akun Almi"
                    subMode == EmailSubMode.REGISTER -> "Buat akun Almi baru"
                    else -> "Atur ulang sandi"
                }
                val sub = when {
                    isRecoveryMode -> "Buat sandi baru minimal 8 karakter untuk akun Almi milikmu."
                    subMode == EmailSubMode.LOGIN -> "Gunakan email dan sandi akunmu."
                    subMode == EmailSubMode.REGISTER -> "Catatan keuanganmu tersimpan privat dan tersinkron otomatis."
                    else -> "Kami akan mengirim tautan reset sandi ke email akunmu."
                }
                Text(heading, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = CharcoalInk)
                Spacer(modifier = Modifier.height(4.dp))
                Text(sub, fontSize = 14.sp, color = StoneMuted)
                Spacer(modifier = Modifier.height(18.dp))

                val tfColors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardSurface,
                    unfocusedContainerColor = CardSurface,
                    focusedBorderColor = CharcoalInk,
                    unfocusedBorderColor = BorderBeige,
                    focusedTextColor = CharcoalInk,
                    unfocusedTextColor = CharcoalInk
                )

                if (!isRecoveryMode && subMode == EmailSubMode.REGISTER) {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it; localError = null },
                        label = { Text("Nama panggilan") },
                        singleLine = true,
                        colors = tfColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (!isRecoveryMode) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; localError = null },
                        label = { Text("Email") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = tfColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (isRecoveryMode || subMode != EmailSubMode.FORGOT) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; localError = null },
                        label = { Text(if (isRecoveryMode) "Sandi baru" else "Sandi") },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = "Tampilkan sandi",
                                    tint = StoneMuted
                                )
                            }
                        },
                        colors = tfColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (isRecoveryMode || subMode == EmailSubMode.REGISTER) {
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; localError = null },
                        label = { Text("Ulangi sandi") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = tfColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (!activeError.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(DangerRed.copy(alpha = 0.12f))
                            .padding(12.dp)
                    ) {
                        Text(activeError, color = DangerRed, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (!infoMessage.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(RaisedSurface)
                            .border(1.dp, BorderBeige, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Text(infoMessage, color = CharcoalInk, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                val btnLabel = when {
                    isRecoveryMode -> "Simpan Sandi Baru"
                    subMode == EmailSubMode.LOGIN -> "Masuk"
                    subMode == EmailSubMode.REGISTER -> "Daftar Sekarang"
                    else -> "Kirim Tautan Reset"
                }

                Button(
                    onClick = {
                        localError = null
                        onClearMessages()
                        when {
                            isRecoveryMode -> {
                                if (password.length < 8) localError = "Sandi baru minimal 8 karakter."
                                else if (password != confirmPassword) localError = "Konfirmasi sandi tidak cocok."
                                else onCompleteRecovery(password)
                            }
                            subMode == EmailSubMode.LOGIN -> {
                                if (!email.contains("@")) localError = "Masukkan alamat email yang valid."
                                else if (password.isBlank()) localError = "Masukkan sandi akunmu."
                                else onSignInEmail(email, password)
                            }
                            subMode == EmailSubMode.REGISTER -> {
                                if (!email.contains("@")) localError = "Masukkan alamat email yang valid."
                                else if (password.length < 8) localError = "Sandi minimal 8 karakter."
                                else if (password != confirmPassword) localError = "Konfirmasi sandi tidak cocok."
                                else onSignUpEmail(email, password, displayName)
                            }
                            else -> {
                                if (!email.contains("@")) localError = "Masukkan alamat email akunmu."
                                else onForgotPassword(email)
                            }
                        }
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = NeutralCtaBg, contentColor = NeutralCtaInk),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = NeutralCtaInk, strokeWidth = 2.dp)
                    } else {
                        Text(btnLabel, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (!isRecoveryMode && subMode == EmailSubMode.LOGIN) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { localError = null; onClearMessages(); subMode = EmailSubMode.FORGOT }) {
                            Text("Lupa sandi?", color = CharcoalInk, fontWeight = FontWeight.SemiBold)
                        }
                        TextButton(onClick = { localError = null; onClearMessages(); subMode = EmailSubMode.REGISTER }) {
                            Text("Belum punya akun? Buat Akun", color = CharcoalInk, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            LegalLinksFooter(context)
        }
    }
}

@Composable
private fun PreviewRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    amount: String
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(RaisedSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = CharcoalInk, modifier = Modifier.size(16.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = CharcoalInk)
            Text(subtitle, fontSize = 12.sp, color = StoneMuted)
        }
        Text(amount, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = CharcoalInk)
    }
}

@Composable
private fun SegmentTab(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) CardSurface else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) CharcoalInk else StoneMuted
        )
    }
}

@Composable
private fun LegalLinksFooter(context: Context) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Dengan melanjutkan, kamu menyetujui",
            fontSize = 12.sp,
            color = StoneMuted,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Syarat Layanan",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = CharcoalInk,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { openCustomTab(context, "${SupabaseConfig.WEB_LEGAL_ORIGIN}/terms") }
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            )
            Text("·", color = StoneMuted)
            Text(
                text = "Kebijakan Privasi",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = CharcoalInk,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { openCustomTab(context, "${SupabaseConfig.WEB_LEGAL_ORIGIN}/privacy") }
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            )
        }
    }
}

fun openCustomTab(context: Context, url: String) {
    runCatching {
        CustomTabsIntent.Builder().setShowTitle(true).build().launchUrl(context, Uri.parse(url))
    }
}
