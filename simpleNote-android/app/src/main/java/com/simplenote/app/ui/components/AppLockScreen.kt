package com.simplenote.app.ui.components

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.simplenote.app.ui.theme.BorderBeige
import com.simplenote.app.ui.theme.CardSurface
import com.simplenote.app.ui.theme.CharcoalInk
import com.simplenote.app.ui.theme.DangerRed
import com.simplenote.app.ui.theme.PaperBackground
import com.simplenote.app.ui.theme.StoneMuted
import com.simplenote.app.ui.theme.TerracottaPrimary
import com.simplenote.app.viewmodel.AppLockFlowMode

@Composable
fun AppLockScreen(
    mode: AppLockFlowMode,
    biometricEnabled: Boolean,
    onVerifyPin: (String) -> Boolean,
    onSaveNewPin: (String) -> Unit,
    onDisablePin: () -> Unit,
    onUnlocked: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val canBiometric = remember(activity, biometricEnabled, mode) {
        if (mode != AppLockFlowMode.UNLOCK || !biometricEnabled || activity == null) false
        else {
            val mgr = BiometricManager.from(activity)
            mgr.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS
        }
    }

    var step by remember(mode) { mutableStateOf(0) }
    var firstPin by remember(mode) { mutableStateOf("") }
    var buffer by remember(mode) { mutableStateOf("") }
    var errorMsg by remember(mode) { mutableStateOf<String?>(null) }

    fun launchBiometric() {
        val host = activity ?: return
        val executor = ContextCompat.getMainExecutor(host)
        val prompt = BiometricPrompt(
            host,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onUnlocked()
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Buka Kunci Almi")
            .setSubtitle("Gunakan sidik jari atau biometrik perangkat")
            .setNegativeButtonText("Gunakan PIN")
            .build()
        prompt.authenticate(info)
    }

    LaunchedEffect(canBiometric) {
        if (canBiometric) launchBiometric()
    }

    val (title, subtitle) = when (mode) {
        AppLockFlowMode.UNLOCK -> "Buka Kunci Almi" to "Masukkan PIN 4 digit untuk melanjutkan."
        AppLockFlowMode.SETUP -> if (step == 0) "Buat PIN 4 Digit" to "Pilih 4 angka yang mudah kamu ingat."
        else "Konfirmasi PIN" to "Masukkan ulang 4 digit PIN yang sama."
        AppLockFlowMode.CHANGE -> when (step) {
            0 -> "Verifikasi PIN Lama" to "Masukkan PIN saat ini sebelum mengganti."
            1 -> "PIN Baru" to "Masukkan 4 digit PIN baru."
            else -> "Konfirmasi PIN Baru" to "Masukkan ulang 4 digit PIN baru."
        }
        AppLockFlowMode.DISABLE -> "Nonaktifkan Kunci PIN" to "Masukkan PIN saat ini untuk menonaktifkan."
        AppLockFlowMode.NONE -> "" to ""
    }

    fun handleComplete(pin: String) {
        when (mode) {
            AppLockFlowMode.UNLOCK -> {
                if (onVerifyPin(pin)) onUnlocked()
                else {
                    buffer = ""
                    errorMsg = "PIN tidak cocok. Coba lagi."
                }
            }
            AppLockFlowMode.SETUP -> {
                if (step == 0) {
                    firstPin = pin
                    step = 1
                    buffer = ""
                    errorMsg = null
                } else {
                    if (pin == firstPin) onSaveNewPin(pin)
                    else {
                        buffer = ""
                        errorMsg = "Konfirmasi PIN tidak cocok."
                    }
                }
            }
            AppLockFlowMode.CHANGE -> {
                when (step) {
                    0 -> {
                        if (onVerifyPin(pin)) {
                            step = 1
                            buffer = ""
                            errorMsg = null
                        } else {
                            buffer = ""
                            errorMsg = "PIN lama tidak sesuai."
                        }
                    }
                    1 -> {
                        firstPin = pin
                        step = 2
                        buffer = ""
                        errorMsg = null
                    }
                    else -> {
                        if (pin == firstPin) onSaveNewPin(pin)
                        else {
                            buffer = ""
                            errorMsg = "Konfirmasi PIN tidak cocok."
                        }
                    }
                }
            }
            AppLockFlowMode.DISABLE -> {
                if (onVerifyPin(pin)) onDisablePin()
                else {
                    buffer = ""
                    errorMsg = "PIN tidak cocok."
                }
            }
            AppLockFlowMode.NONE -> Unit
        }
    }

    fun onDigit(d: String) {
        errorMsg = null
        if (d == "back") {
            if (buffer.isNotEmpty()) buffer = buffer.dropLast(1)
            return
        }
        if (buffer.length < 4) {
            buffer += d
            if (buffer.length == 4) {
                handleComplete(buffer)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PaperBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(TerracottaPrimary),
                contentAlignment = Alignment.Center
            ) {
                Text("A", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = CharcoalInk)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, fontSize = 13.5.sp, color = StoneMuted, textAlign = TextAlign.Center)

            Spacer(modifier = Modifier.height(26.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                repeat(4) { idx ->
                    val filled = idx < buffer.length
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(if (filled) CharcoalInk else Color.Transparent)
                            .border(1.5.dp, if (filled) CharcoalInk else StoneMuted, CircleShape)
                    )
                }
            }

            if (!errorMsg.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(errorMsg!!, color = DangerRed, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            } else {
                Spacer(modifier = Modifier.height(30.dp))
            }

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("bio", "0", "back")
            )
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        row.forEach { key ->
                            when (key) {
                                "bio" -> {
                                    if (canBiometric) {
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(CircleShape)
                                                .clickable { launchBiometric() },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Outlined.Fingerprint, contentDescription = "Biometrik", tint = CharcoalInk, modifier = Modifier.size(28.dp))
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.size(64.dp))
                                    }
                                }
                                "back" -> {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .clickable { onDigit("back") },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.AutoMirrored.Outlined.Backspace, contentDescription = "Hapus", tint = StoneMuted, modifier = Modifier.size(24.dp))
                                    }
                                }
                                else -> {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(CardSurface)
                                            .border(1.dp, BorderBeige, CircleShape)
                                            .clickable { onDigit(key) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(key, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = CharcoalInk)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (mode != AppLockFlowMode.UNLOCK) {
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(onClick = onCancel) {
                    Text("Batal", color = CharcoalInk, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
