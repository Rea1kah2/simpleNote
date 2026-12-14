package com.simplenote.app.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.simplenote.app.data.local.AuthPreferences
import com.simplenote.app.data.model.AdminStats
import com.simplenote.app.data.model.AuthSession
import com.simplenote.app.data.model.AuthUser
import com.simplenote.app.data.model.DailySignupPoint
import com.simplenote.app.data.model.DeviceSessionInfo
import com.simplenote.app.data.model.ExpenseEntity
import com.simplenote.app.data.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class SignUpOutcome(
    val session: AuthSession?,
    val needsEmailVerification: Boolean,
    val email: String
)

data class CallbackOutcome(
    val handled: Boolean,
    val isRecovery: Boolean = false,
    val session: AuthSession? = null
)

class SupabaseClient(
    private val context: Context,
    private val authPrefs: AuthPreferences
) {
    private val gson = Gson()

    fun isLiveMode(): Boolean = SupabaseConfig.isLiveConfigured()

    fun isReady(): Boolean = isLiveMode() || SupabaseConfig.ALLOW_LOCAL_DEMO_FALLBACK

    private fun baseUrl(): String = SupabaseConfig.SUPABASE_URL.trim().trimEnd('/')
    private fun anonKey(): String = SupabaseConfig.SUPABASE_ANON_KEY.trim()

    // =========================================================================
    // AUTHENTICATION
    // =========================================================================
    suspend fun signUp(email: String, password: String, displayName: String): Result<SignUpOutcome> = withContext(Dispatchers.IO) {
        val normEmail = email.trim().lowercase(Locale.US)
        if (!normEmail.contains("@")) return@withContext Result.failure(Exception("Format email tidak valid."))
        if (password.length < 8) return@withContext Result.failure(Exception("Sandi minimal 8 karakter."))

        if (!isLiveMode()) {
            return@withContext mockSignUp(normEmail, password, displayName)
        }

        try {
            val payload = mapOf(
                "email" to normEmail,
                "password" to password,
                "data" to mapOf("full_name" to displayName.trim().ifBlank { normEmail.substringBefore("@") })
            )
            val resp = httpRequest("POST", "${baseUrl()}/auth/v1/signup", gson.toJson(payload))
            if (resp.code !in 200..299) {
                return@withContext Result.failure(Exception(parseError(resp.body, "Gagal mendaftarkan akun.")))
            }
            val json = gson.fromJson(resp.body, JsonObject::class.java)
            if (json.has("access_token") && !json.get("access_token").isJsonNull) {
                val session = parseSession(json)
                authPrefs.saveSession(session)
                heartbeatDeviceSession()
                Result.success(SignUpOutcome(session, needsEmailVerification = false, email = normEmail))
            } else {
                Result.success(SignUpOutcome(null, needsEmailVerification = true, email = normEmail))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal mendaftarkan akun."))
        }
    }

    suspend fun resendConfirmation(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isLiveMode()) return@withContext Result.success(Unit)
        try {
            val body = gson.toJson(mapOf("type" to "signup", "email" to email.trim().lowercase(Locale.US)))
            val resp = httpRequest("POST", "${baseUrl()}/auth/v1/resend", body)
            if (resp.code !in 200..299) {
                return@withContext Result.failure(Exception(parseError(resp.body, "Gagal mengirim ulang email verifikasi.")))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signInWithPassword(email: String, password: String): Result<AuthSession> = withContext(Dispatchers.IO) {
        val normEmail = email.trim().lowercase(Locale.US)
        if (!isLiveMode()) return@withContext mockSignIn(normEmail, password)

        try {
            val body = gson.toJson(mapOf("email" to normEmail, "password" to password))
            val resp = httpRequest("POST", "${baseUrl()}/auth/v1/token?grant_type=password", body)
            if (resp.code !in 200..299) {
                return@withContext Result.failure(Exception(parseError(resp.body, "Email atau sandi tidak cocok.")))
            }
            val json = gson.fromJson(resp.body, JsonObject::class.java)
            val session = parseSession(json)
            authPrefs.saveSession(session)
            heartbeatDeviceSession()
            Result.success(session)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal masuk ke akun."))
        }
    }

    suspend fun signInWithGoogleDemo(): Result<AuthSession> = withContext(Dispatchers.IO) {
        val normEmail = "google.demo@almi.local"
        val uid = "mock_google_demo"
        val nowIso = ExpenseEntity.nowUtcIso()
        val db = readMockDb()
        val users = db.getAsJsonObject("users")
        val profiles = db.getAsJsonObject("profiles")
        if (!users.has(normEmail)) {
            users.add(normEmail, JsonObject().apply {
                addProperty("id", uid)
                addProperty("email", normEmail)
                addProperty("provider", "google")
                addProperty("verified", true)
                addProperty("created_at", nowIso)
            })
            profiles.add(uid, JsonObject().apply {
                addProperty("id", uid)
                addProperty("email", normEmail)
                addProperty("display_name", "Pengguna Google")
                addProperty("auth_provider", "google")
                addProperty("is_admin", false)
            })
            writeMockDb(db)
        }
        val pObj = profiles.getAsJsonObject(uid)
        val session = AuthSession(
            accessToken = "mock_jwt_${uid}_${System.currentTimeMillis()}",
            refreshToken = "mock_ref_$uid",
            expiresAtEpochSec = System.currentTimeMillis() / 1000L + 86400L,
            user = AuthUser(
                id = uid,
                email = normEmail,
                provider = "google",
                displayName = pObj?.get("display_name")?.asString ?: "Pengguna Google",
                avatarUrl = pObj?.get("avatar_url")?.takeIf { !it.isJsonNull }?.asString
            )
        )
        authPrefs.saveSession(session)
        heartbeatDeviceSession()
        Result.success(session)
    }

    fun buildGoogleAuthorizeUrl(): String {
        val verifier = randomBase64Url(48)
        val challenge = sha256Base64Url(verifier)
        authPrefs.pkceCodeVerifier = verifier
        val redirect = URLEncoder.encode(SupabaseConfig.REDIRECT_URI, "UTF-8")
        val encChallenge = URLEncoder.encode(challenge, "UTF-8")
        return "${baseUrl()}/auth/v1/authorize?provider=google&redirect_to=$redirect&code_challenge=$encChallenge&code_challenge_method=S256"
    }

    suspend fun exchangeAuthCallbackUri(uri: Uri): Result<CallbackOutcome> = withContext(Dispatchers.IO) {
        if (!isLiveMode()) return@withContext Result.success(CallbackOutcome(handled = false))

        val fragmentParams = parseQueryString(uri.fragment.orEmpty())
        val err = uri.getQueryParameter("error_description")
            ?: fragmentParams["error_description"]
            ?: uri.getQueryParameter("error")
            ?: fragmentParams["error"]
        if (!err.isNullOrBlank()) {
            return@withContext Result.failure(Exception(err))
        }

        val type = uri.getQueryParameter("type") ?: fragmentParams["type"].orEmpty()
        val code = uri.getQueryParameter("code")
        val accessToken = fragmentParams["access_token"]
        val refreshToken = fragmentParams["refresh_token"].orEmpty()

        try {
            if (!code.isNullOrBlank()) {
                val verifier = authPrefs.pkceCodeVerifier.orEmpty()
                val body = gson.toJson(mapOf("auth_code" to code, "code_verifier" to verifier))
                authPrefs.pkceCodeVerifier = null
                val resp = httpRequest("POST", "${baseUrl()}/auth/v1/token?grant_type=pkce", body)
                if (resp.code !in 200..299) {
                    return@withContext Result.failure(Exception(parseError(resp.body, "Gagal menyelesaikan login Google.")))
                }
                val session = parseSession(gson.fromJson(resp.body, JsonObject::class.java))
                authPrefs.saveSession(session)
                heartbeatDeviceSession()
                return@withContext Result.success(CallbackOutcome(true, isRecovery = type == "recovery", session = session))
            }

            if (!accessToken.isNullOrBlank()) {
                val userResp = httpRequest("GET", "${baseUrl()}/auth/v1/user", null, accessToken)
                if (userResp.code !in 200..299) {
                    return@withContext Result.failure(Exception("Token autentikasi tidak valid."))
                }
                val userObj = gson.fromJson(userResp.body, JsonObject::class.java)
                val synth = JsonObject().apply {
                    addProperty("access_token", accessToken)
                    addProperty("refresh_token", refreshToken)
                    addProperty("expires_in", fragmentParams["expires_in"]?.toLongOrNull() ?: 3600L)
                    add("user", userObj)
                }
                val session = parseSession(synth)
                authPrefs.saveSession(session)
                heartbeatDeviceSession()
                return@withContext Result.success(CallbackOutcome(true, isRecovery = type == "recovery", session = session))
            }
            Result.success(CallbackOutcome(handled = false))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        val normEmail = email.trim().lowercase(Locale.US)
        if (!normEmail.contains("@")) return@withContext Result.failure(Exception("Masukkan alamat email yang valid."))
        if (!isLiveMode()) return@withContext Result.success(Unit)
        try {
            val redirect = URLEncoder.encode(SupabaseConfig.REDIRECT_URI, "UTF-8")
            val resp = httpRequest("POST", "${baseUrl()}/auth/v1/recover?redirect_to=$redirect", gson.toJson(mapOf("email" to normEmail)))
            if (resp.code !in 200..299) {
                return@withContext Result.failure(Exception(parseError(resp.body, "Gagal mengirim tautan reset sandi.")))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyPassword(password: String): Boolean = withContext(Dispatchers.IO) {
        val session = authPrefs.getSession() ?: return@withContext false
        if (!isLiveMode()) {
            val db = readMockDb()
            val rec = db.getAsJsonObject("users")?.getAsJsonObject(session.user.email)
            return@withContext rec?.get("password")?.asString == password
        }
        try {
            val body = gson.toJson(mapOf("email" to session.user.email, "password" to password))
            val resp = httpRequest("POST", "${baseUrl()}/auth/v1/token?grant_type=password", body)
            resp.code in 200..299
        } catch (_: Exception) {
            false
        }
    }

    suspend fun updatePassword(newPassword: String): Result<Unit> = withContext(Dispatchers.IO) {
        if (newPassword.length < 8) return@withContext Result.failure(Exception("Sandi baru minimal 8 karakter."))
        val session = authPrefs.getSession() ?: return@withContext Result.failure(Exception("Sesi tidak aktif."))
        if (!isLiveMode()) {
            val db = readMockDb()
            db.getAsJsonObject("users")?.getAsJsonObject(session.user.email)?.addProperty("password", newPassword)
            writeMockDb(db)
            return@withContext Result.success(Unit)
        }
        try {
            val resp = authedRequest("PUT", "/auth/v1/user", gson.toJson(mapOf("password" to newPassword)))
            if (resp.code !in 200..299) {
                return@withContext Result.failure(Exception(parseError(resp.body, "Gagal memperbarui sandi.")))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signOut(scope: String = "local") = withContext(Dispatchers.IO) {
        val session = authPrefs.getSession()
        val devId = authPrefs.getOrCreateDeviceId()
        val nowIso = ExpenseEntity.nowUtcIso()
        if (session != null) {
            if (!isLiveMode()) {
                val db = readMockDb()
                val sessions = ensureBucket(db, "device_sessions", session.user.id)
                sessions.keySet().forEach { k ->
                    val sObj = sessions.getAsJsonObject(k)
                    val shouldRevoke = when (scope) {
                        "others" -> k != devId
                        "global" -> true
                        else -> k == devId
                    }
                    if (shouldRevoke) sObj.addProperty("revoked_at", nowIso)
                }
                writeMockDb(db)
            } else {
                try {
                    val uid = URLEncoder.encode(session.user.id, "UTF-8")
                    val encDev = URLEncoder.encode(devId, "UTF-8")
                    val path = if (scope == "others") {
                        "/rest/v1/device_sessions?user_id=eq.$uid&device_id=neq.$encDev&revoked_at=is.null"
                    } else {
                        "/rest/v1/device_sessions?user_id=eq.$uid&device_id=eq.$encDev"
                    }
                    authedRequest("PATCH", path, gson.toJson(mapOf("revoked_at" to nowIso)), mapOf("Prefer" to "return=minimal"))
                    authedRequest("POST", "/auth/v1/logout?scope=$scope", null)
                } catch (_: Exception) {
                }
            }
        }
        if (scope != "others") {
            authPrefs.saveSession(null)
        }
    }

    // =========================================================================
    // PROFILE & AVATAR
    // =========================================================================
    suspend fun getProfile(): UserProfile? = withContext(Dispatchers.IO) {
        val session = authPrefs.getSession() ?: return@withContext null
        if (!isLiveMode()) {
            val db = readMockDb()
            val pObj = db.getAsJsonObject("profiles")?.getAsJsonObject(session.user.id)
            val prof = UserProfile(
                id = session.user.id,
                email = session.user.email,
                displayName = pObj?.get("display_name")?.asString ?: session.user.displayName,
                avatarUrl = pObj?.get("avatar_url")?.takeIf { !it.isJsonNull }?.asString ?: session.user.avatarUrl,
                authProvider = pObj?.get("auth_provider")?.asString ?: session.user.provider,
                isAdmin = pObj?.get("is_admin")?.asBoolean ?: false
            )
            authPrefs.saveProfile(prof)
            return@withContext prof
        }
        try {
            val uid = URLEncoder.encode(session.user.id, "UTF-8")
            val resp = authedRequest("GET", "/rest/v1/profiles?id=eq.$uid&select=*", null)
            if (resp.code !in 200..299) return@withContext authPrefs.getProfile()
            val arr = gson.fromJson(resp.body, JsonArray::class.java)
            val obj = arr?.firstOrNull()?.asJsonObject ?: return@withContext authPrefs.getProfile()
            val prof = UserProfile(
                id = obj.get("id")?.asString ?: session.user.id,
                email = obj.get("email")?.asString ?: session.user.email,
                displayName = obj.get("display_name")?.takeIf { !it.isJsonNull }?.asString ?: session.user.displayName,
                avatarUrl = obj.get("avatar_url")?.takeIf { !it.isJsonNull }?.asString,
                authProvider = obj.get("auth_provider")?.takeIf { !it.isJsonNull }?.asString ?: session.user.provider,
                isAdmin = obj.get("is_admin")?.takeIf { !it.isJsonNull }?.asBoolean ?: false
            )
            authPrefs.saveProfile(prof)
            prof
        } catch (_: Exception) {
            authPrefs.getProfile()
        }
    }

    suspend fun updateProfile(displayName: String? = null, avatarUrl: String? = null): Result<UserProfile> = withContext(Dispatchers.IO) {
        val session = authPrefs.getSession() ?: return@withContext Result.failure(Exception("Belum masuk."))
        val current = authPrefs.getProfile() ?: UserProfile(
            id = session.user.id,
            email = session.user.email,
            displayName = session.user.displayName,
            avatarUrl = session.user.avatarUrl,
            authProvider = session.user.provider
        )
        val nextName = displayName?.trim()?.ifBlank { current.displayName } ?: current.displayName
        val nextAvatar = avatarUrl ?: current.avatarUrl

        if (!isLiveMode()) {
            val db = readMockDb()
            val profiles = db.getAsJsonObject("profiles")
            val pObj = profiles.getAsJsonObject(session.user.id) ?: JsonObject().also { profiles.add(session.user.id, it) }
            pObj.addProperty("id", session.user.id)
            pObj.addProperty("email", session.user.email)
            pObj.addProperty("display_name", nextName)
            if (nextAvatar != null) pObj.addProperty("avatar_url", nextAvatar)
            pObj.addProperty("auth_provider", current.authProvider)
            pObj.addProperty("is_admin", current.isAdmin)
            writeMockDb(db)
            val updated = current.copy(displayName = nextName, avatarUrl = nextAvatar)
            authPrefs.saveProfile(updated)
            authPrefs.saveSession(session.copy(user = session.user.copy(displayName = nextName, avatarUrl = nextAvatar)))
            return@withContext Result.success(updated)
        }

        try {
            val patch = mutableMapOf<String, Any?>()
            if (displayName != null) patch["display_name"] = nextName
            if (avatarUrl != null) patch["avatar_url"] = nextAvatar
            val uid = URLEncoder.encode(session.user.id, "UTF-8")
            val resp = authedRequest(
                "PATCH",
                "/rest/v1/profiles?id=eq.$uid",
                gson.toJson(patch),
                mapOf("Prefer" to "return=representation")
            )
            if (resp.code !in 200..299) {
                return@withContext Result.failure(Exception(parseError(resp.body, "Gagal memperbarui profil.")))
            }
            val updated = current.copy(displayName = nextName, avatarUrl = nextAvatar)
            authPrefs.saveProfile(updated)
            authPrefs.saveSession(session.copy(user = session.user.copy(displayName = nextName, avatarUrl = nextAvatar)))
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadAvatar(imageUri: Uri): Result<UserProfile> = withContext(Dispatchers.IO) {
        val session = authPrefs.getSession() ?: return@withContext Result.failure(Exception("Belum masuk."))
        try {
            val jpegBytes = compressAvatarSquareJpeg(imageUri)
                ?: return@withContext Result.failure(Exception("Gambar tidak dapat dibaca."))

            if (!isLiveMode()) {
                val avatarFile = File(context.filesDir, "avatar_${session.user.id}.jpg")
                FileOutputStream(avatarFile).use { it.write(jpegBytes) }
                return@withContext updateProfile(avatarUrl = "file://${avatarFile.absolutePath}?t=${System.currentTimeMillis()}")
            }

            val objectPath = "${session.user.id}/avatar.jpg"
            val token = ensureValidToken() ?: return@withContext Result.failure(Exception("Sesi tidak aktif."))
            val url = URL("${baseUrl()}/storage/v1/object/avatars/$objectPath")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 10000
                readTimeout = 10000
                setRequestProperty("apikey", anonKey())
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Content-Type", "image/jpeg")
                setRequestProperty("x-upsert", "true")
            }
            conn.outputStream.use { it.write(jpegBytes) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val errBody = runCatching { conn.errorStream?.bufferedReader()?.readText().orEmpty() }.getOrDefault("")
                return@withContext Result.failure(Exception(parseError(errBody, "Gagal mengunggah foto profil.")))
            }
            val publicUrl = "${baseUrl()}/storage/v1/object/public/avatars/$objectPath?t=${System.currentTimeMillis()}"
            updateProfile(avatarUrl = publicUrl)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal mengunggah foto profil."))
        }
    }

    private fun compressAvatarSquareJpeg(uri: Uri): ByteArray? {
        val raw = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return null
        val side = minOf(raw.width, raw.height)
        val x = (raw.width - side) / 2
        val y = (raw.height - side) / 2
        val cropped = Bitmap.createBitmap(raw, x, y, side, side)
        val scaled = Bitmap.createScaledBitmap(cropped, 256, 256, true)
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
        if (scaled !== cropped) scaled.recycle()
        if (cropped !== raw) cropped.recycle()
        raw.recycle()
        return out.toByteArray()
    }

    // =========================================================================
    // DEVICE SESSIONS
    // =========================================================================
    suspend fun heartbeatDeviceSession(): Boolean = withContext(Dispatchers.IO) {
        val session = authPrefs.getSession() ?: return@withContext false
        val devId = authPrefs.getOrCreateDeviceId()
        val devName = authPrefs.getDeviceName()
        val nowIso = ExpenseEntity.nowUtcIso()

        if (!isLiveMode()) {
            val db = readMockDb()
            val bucket = ensureBucket(db, "device_sessions", session.user.id)
            val existing = bucket.getAsJsonObject(devId)
            if (existing != null && existing.has("revoked_at") && !existing.get("revoked_at").isJsonNull) {
                return@withContext true // revoked!
            }
            bucket.add(devId, JsonObject().apply {
                addProperty("id", existing?.get("id")?.asString ?: "sess_$devId")
                addProperty("user_id", session.user.id)
                addProperty("device_id", devId)
                addProperty("device_name", devName)
                addProperty("platform", "android")
                addProperty("last_active_at", nowIso)
            })
            writeMockDb(db)
            return@withContext false
        }

        try {
            val uid = URLEncoder.encode(session.user.id, "UTF-8")
            val encDev = URLEncoder.encode(devId, "UTF-8")
            val check = authedRequest("GET", "/rest/v1/device_sessions?user_id=eq.$uid&device_id=eq.$encDev&select=id,revoked_at", null)
            if (check.code in 200..299) {
                val arr = gson.fromJson(check.body, JsonArray::class.java)
                val first = arr?.firstOrNull()?.asJsonObject
                if (first != null && first.has("revoked_at") && !first.get("revoked_at").isJsonNull) {
                    return@withContext true
                }
            }
            val row = listOf(
                mapOf(
                    "user_id" to session.user.id,
                    "device_id" to devId,
                    "device_name" to devName,
                    "platform" to "android",
                    "last_active_at" to nowIso,
                    "revoked_at" to null
                )
            )
            authedRequest(
                "POST",
                "/rest/v1/device_sessions?on_conflict=user_id,device_id",
                gson.toJson(row),
                mapOf("Prefer" to "resolution=merge-duplicates,return=minimal")
            )
            false
        } catch (_: Exception) {
            false
        }
    }

    suspend fun listDeviceSessions(): List<DeviceSessionInfo> = withContext(Dispatchers.IO) {
        val session = authPrefs.getSession() ?: return@withContext emptyList()
        if (!isLiveMode()) {
            val db = readMockDb()
            val bucket = ensureBucket(db, "device_sessions", session.user.id)
            return@withContext bucket.keySet().mapNotNull { k ->
                val obj = bucket.getAsJsonObject(k)
                if (obj.has("revoked_at") && !obj.get("revoked_at").isJsonNull) return@mapNotNull null
                DeviceSessionInfo(
                    id = obj.get("id")?.asString ?: k,
                    deviceId = obj.get("device_id")?.asString ?: k,
                    deviceName = obj.get("device_name")?.asString ?: "Perangkat",
                    platform = obj.get("platform")?.asString ?: "android",
                    lastActiveAt = obj.get("last_active_at")?.asString.orEmpty()
                )
            }.sortedByDescending { it.lastActiveAt }
        }
        try {
            val uid = URLEncoder.encode(session.user.id, "UTF-8")
            val resp = authedRequest("GET", "/rest/v1/device_sessions?user_id=eq.$uid&revoked_at=is.null&order=last_active_at.desc", null)
            if (resp.code !in 200..299) return@withContext emptyList()
            val arr = gson.fromJson(resp.body, JsonArray::class.java) ?: return@withContext emptyList()
            arr.mapNotNull { el ->
                val obj = el.asJsonObject
                DeviceSessionInfo(
                    id = obj.get("id")?.asString.orEmpty(),
                    deviceId = obj.get("device_id")?.asString.orEmpty(),
                    deviceName = obj.get("device_name")?.asString ?: "Perangkat",
                    platform = obj.get("platform")?.asString ?: "web",
                    lastActiveAt = obj.get("last_active_at")?.asString.orEmpty()
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun revokeDeviceSession(rowIdOrDeviceId: String): Result<Unit> = withContext(Dispatchers.IO) {
        val session = authPrefs.getSession() ?: return@withContext Result.failure(Exception("Belum masuk."))
        val nowIso = ExpenseEntity.nowUtcIso()
        if (!isLiveMode()) {
            val db = readMockDb()
            val bucket = ensureBucket(db, "device_sessions", session.user.id)
            bucket.keySet().forEach { k ->
                val obj = bucket.getAsJsonObject(k)
                if (k == rowIdOrDeviceId || obj.get("id")?.asString == rowIdOrDeviceId) {
                    obj.addProperty("revoked_at", nowIso)
                }
            }
            writeMockDb(db)
            return@withContext Result.success(Unit)
        }
        try {
            val idEnc = URLEncoder.encode(rowIdOrDeviceId, "UTF-8")
            val resp = authedRequest("PATCH", "/rest/v1/device_sessions?id=eq.$idEnc", gson.toJson(mapOf("revoked_at" to nowIso)), mapOf("Prefer" to "return=minimal"))
            if (resp.code !in 200..299) return@withContext Result.failure(Exception("Gagal mencabut sesi."))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // =========================================================================
    // POSTGREST DELTA SYNC & RPCs
    // =========================================================================
    suspend fun upsertTable(table: String, rows: List<Map<String, Any?>>): Result<Unit> = withContext(Dispatchers.IO) {
        if (rows.isEmpty()) return@withContext Result.success(Unit)
        val session = authPrefs.getSession() ?: return@withContext Result.failure(Exception("Belum masuk."))

        if (!isLiveMode()) {
            val db = readMockDb()
            if (table == "user_budgets") {
                db.getAsJsonObject("user_budgets").add(session.user.id, gson.toJsonTree(rows.last()))
            } else {
                val bucket = ensureBucket(db, table, session.user.id)
                rows.forEach { r ->
                    val id = r["id"]?.toString() ?: return@forEach
                    bucket.add(id, gson.toJsonTree(r))
                }
            }
            writeMockDb(db)
            return@withContext Result.success(Unit)
        }

        try {
            val conflict = if (table == "user_budgets") "user_id" else "user_id,id"
            rows.chunked(120).forEach { chunk ->
                val resp = authedRequest(
                    "POST",
                    "/rest/v1/$table?on_conflict=$conflict",
                    gson.toJson(chunk),
                    mapOf("Prefer" to "resolution=merge-duplicates,return=minimal")
                )
                if (resp.code !in 200..299) {
                    return@withContext Result.failure(Exception(parseError(resp.body, "Gagal sinkronisasi $table.")))
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun pullDelta(table: String, sinceIso: String?): Result<List<JsonObject>> = withContext(Dispatchers.IO) {
        val session = authPrefs.getSession() ?: return@withContext Result.success(emptyList())
        if (!isLiveMode()) {
            val db = readMockDb()
            if (table == "user_budgets") {
                val b = db.getAsJsonObject("user_budgets")?.getAsJsonObject(session.user.id) ?: return@withContext Result.success(emptyList())
                val u = b.get("updated_at")?.asString.orEmpty()
                return@withContext Result.success(if (sinceIso.isNullOrBlank() || u > sinceIso) listOf(b) else emptyList())
            }
            val bucket = ensureBucket(db, table, session.user.id)
            val rows = bucket.keySet().map { bucket.getAsJsonObject(it) }
                .filter { obj ->
                    val u = obj.get("updated_at")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
                    sinceIso.isNullOrBlank() || u > sinceIso
                }
                .sortedBy { it.get("updated_at")?.takeIf { el -> !el.isJsonNull }?.asString.orEmpty() }
            return@withContext Result.success(rows)
        }

        try {
            val filter = if (!sinceIso.isNullOrBlank()) "&updated_at=gt.${URLEncoder.encode(sinceIso, "UTF-8")}" else ""
            val resp = authedRequest("GET", "/rest/v1/$table?select=*$filter&order=updated_at.asc", null)
            if (resp.code !in 200..299) {
                return@withContext Result.failure(Exception(parseError(resp.body, "Gagal mengambil $table.")))
            }
            val arr = gson.fromJson(resp.body, JsonArray::class.java) ?: JsonArray()
            Result.success(arr.map { it.asJsonObject })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun softDeleteAllExpenses(): Result<Unit> = withContext(Dispatchers.IO) {
        val session = authPrefs.getSession() ?: return@withContext Result.failure(Exception("Belum masuk."))
        if (!isLiveMode()) {
            val db = readMockDb()
            val bucket = ensureBucket(db, "expenses", session.user.id)
            val nowIso = ExpenseEntity.nowUtcIso()
            bucket.keySet().forEach { k ->
                val obj = bucket.getAsJsonObject(k)
                obj.addProperty("deleted_at", nowIso)
                obj.addProperty("updated_at", nowIso)
            }
            writeMockDb(db)
            return@withContext Result.success(Unit)
        }
        try {
            val resp = authedRequest("POST", "/rest/v1/rpc/soft_delete_all_my_expenses", "{}")
            if (resp.code !in 200..299) return@withContext Result.failure(Exception("Gagal menghapus di cloud."))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMyAccount(): Result<Unit> = withContext(Dispatchers.IO) {
        val session = authPrefs.getSession() ?: return@withContext Result.failure(Exception("Belum masuk."))
        if (!isLiveMode()) {
            val db = readMockDb()
            db.getAsJsonObject("users")?.remove(session.user.email)
            listOf("profiles", "expenses", "categories", "bookmarks", "user_budgets", "device_sessions").forEach { tbl ->
                db.getAsJsonObject(tbl)?.remove(session.user.id)
            }
            writeMockDb(db)
            authPrefs.saveSession(null)
            return@withContext Result.success(Unit)
        }
        try {
            runCatching { authedRequest("DELETE", "/storage/v1/object/avatars/${session.user.id}/avatar.jpg", null) }
            val resp = authedRequest("POST", "/rest/v1/rpc/delete_my_account", "{}")
            if (resp.code !in 200..299) {
                return@withContext Result.failure(Exception(parseError(resp.body, "Gagal menghapus akun permanen.")))
            }
            authPrefs.saveSession(null)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAdminStats(): Result<AdminStats> = withContext(Dispatchers.IO) {
        if (!isLiveMode()) {
            val prof = getProfile()
            if (prof?.isAdmin != true) return@withContext Result.failure(Exception("Akses khusus admin."))
            val db = readMockDb()
            val users = db.getAsJsonObject("users")
            val total = users?.size() ?: 0
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val days = (13 downTo 0).map { offset ->
                val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
                val key = sdf.format(cal.time)
                val cnt = users?.keySet()?.count { k ->
                    users.getAsJsonObject(k).get("created_at")?.asString?.startsWith(key) == true
                } ?: 0
                DailySignupPoint(key, cnt)
            }
            return@withContext Result.success(
                AdminStats(
                    totalUsers = total,
                    verifiedUsers = total,
                    active7d = maxOf(1, db.getAsJsonObject("device_sessions")?.size() ?: 1),
                    platformBreakdown = mapOf("android" to 1, "ios" to 0, "web" to 0),
                    dailySignups = days,
                    generatedAt = ExpenseEntity.nowUtcIso()
                )
            )
        }
        try {
            val resp = authedRequest("POST", "/rest/v1/rpc/get_admin_stats", "{}")
            if (resp.code !in 200..299) {
                return@withContext Result.failure(Exception(parseError(resp.body, "Gagal memuat statistik admin.")))
            }
            val obj = gson.fromJson(resp.body, JsonObject::class.java)
            val pb = mutableMapOf<String, Int>()
            obj.getAsJsonObject("platform_breakdown")?.entrySet()?.forEach { (k, v) ->
                pb[k] = v.asInt
            }
            val daily = obj.getAsJsonArray("daily_signups")?.map { el ->
                val d = el.asJsonObject
                DailySignupPoint(d.get("date")?.asString.orEmpty(), d.get("count")?.asInt ?: 0)
            } ?: emptyList()
            Result.success(
                AdminStats(
                    totalUsers = obj.get("total_users")?.asInt ?: 0,
                    verifiedUsers = obj.get("verified_users")?.asInt ?: 0,
                    active7d = obj.get("active_7d")?.asInt ?: 0,
                    platformBreakdown = pb,
                    dailySignups = daily,
                    generatedAt = obj.get("generated_at")?.asString.orEmpty()
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // =========================================================================
    // INTERNAL HTTP, REFRESH & MOCK STORAGE HELPERS
    // =========================================================================
    private data class HttpResp(val code: Int, val body: String)

    private fun httpRequest(
        method: String,
        fullUrl: String,
        body: String?,
        bearerToken: String? = null,
        extraHeaders: Map<String, String> = emptyMap()
    ): HttpResp {
        val conn = (URL(fullUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 10000
            readTimeout = 10000
            setRequestProperty("apikey", anonKey())
            if (body != null) setRequestProperty("Content-Type", "application/json")
            if (!bearerToken.isNullOrBlank()) setRequestProperty("Authorization", "Bearer $bearerToken")
            extraHeaders.forEach { (k, v) -> setRequestProperty(k, v) }
            if (body != null) {
                doOutput = true
                OutputStreamWriter(outputStream, Charsets.UTF_8).use { it.write(body) }
            }
        }
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val text = stream?.let { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { r -> r.readText() } }.orEmpty()
        return HttpResp(code, text)
    }

    private fun ensureValidToken(): String? {
        val session = authPrefs.getSession() ?: return null
        val nowSec = System.currentTimeMillis() / 1000L
        if (session.expiresAtEpochSec > nowSec + 60L) return session.accessToken
        if (session.refreshToken.isBlank() || !isLiveMode()) return session.accessToken
        val resp = httpRequest(
            "POST",
            "${baseUrl()}/auth/v1/token?grant_type=refresh_token",
            gson.toJson(mapOf("refresh_token" to session.refreshToken))
        )
        if (resp.code in 200..299) {
            val refreshed = parseSession(gson.fromJson(resp.body, JsonObject::class.java))
            authPrefs.saveSession(refreshed)
            return refreshed.accessToken
        }
        if (resp.code == 400 || resp.code == 401) authPrefs.saveSession(null)
        return session.accessToken
    }

    private fun authedRequest(
        method: String,
        path: String,
        body: String?,
        extraHeaders: Map<String, String> = emptyMap()
    ): HttpResp {
        val token = ensureValidToken() ?: throw Exception("Sesi login tidak aktif.")
        val first = httpRequest(method, "${baseUrl()}$path", body, token, extraHeaders)
        if (first.code == 401) {
            val session = authPrefs.getSession()
            if (session != null && session.refreshToken.isNotBlank()) {
                val ref = httpRequest(
                    "POST",
                    "${baseUrl()}/auth/v1/token?grant_type=refresh_token",
                    gson.toJson(mapOf("refresh_token" to session.refreshToken))
                )
                if (ref.code in 200..299) {
                    val refreshed = parseSession(gson.fromJson(ref.body, JsonObject::class.java))
                    authPrefs.saveSession(refreshed)
                    return httpRequest(method, "${baseUrl()}$path", body, refreshed.accessToken, extraHeaders)
                }
            }
        }
        return first
    }

    private fun parseSession(json: JsonObject): AuthSession {
        val userObj = json.getAsJsonObject("user") ?: JsonObject()
        val email = userObj.get("email")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
        val meta = userObj.getAsJsonObject("user_metadata")
        val appMeta = userObj.getAsJsonObject("app_metadata")
        val provider = appMeta?.get("provider")?.takeIf { !it.isJsonNull }?.asString ?: "email"
        val displayName = meta?.get("full_name")?.takeIf { !it.isJsonNull }?.asString
            ?: meta?.get("name")?.takeIf { !it.isJsonNull }?.asString
            ?: email.substringBefore("@").ifBlank { "Pengguna" }
        val avatar = meta?.get("avatar_url")?.takeIf { !it.isJsonNull }?.asString
            ?: meta?.get("picture")?.takeIf { !it.isJsonNull }?.asString
        val nowSec = System.currentTimeMillis() / 1000L
        val exp = json.get("expires_at")?.takeIf { !it.isJsonNull }?.asLong
            ?: (nowSec + (json.get("expires_in")?.takeIf { !it.isJsonNull }?.asLong ?: 3600L))
        return AuthSession(
            accessToken = json.get("access_token")?.asString.orEmpty(),
            refreshToken = json.get("refresh_token")?.takeIf { !it.isJsonNull }?.asString.orEmpty(),
            expiresAtEpochSec = exp,
            user = AuthUser(
                id = userObj.get("id")?.asString.orEmpty(),
                email = email,
                provider = provider,
                displayName = displayName,
                avatarUrl = avatar
            )
        )
    }

    private fun parseError(body: String, fallback: String): String {
        return try {
            val obj = gson.fromJson(body, JsonObject::class.java)
            val msg = listOf("error_description", "msg", "message", "error")
                .firstNotNullOfOrNull { k -> obj?.get(k)?.takeIf { !it.isJsonNull }?.asString }
                ?: fallback
            when {
                msg.contains("invalid login credentials", true) -> "Email atau sandi tidak cocok."
                msg.contains("email not confirmed", true) -> "Email belum diverifikasi. Cek kotak masukmu."
                msg.contains("already registered", true) -> "Email ini sudah terdaftar. Silakan masuk."
                else -> msg
            }
        } catch (_: Exception) {
            fallback
        }
    }

    private fun parseQueryString(raw: String): Map<String, String> {
        if (raw.isBlank()) return emptyMap()
        return raw.split("&").mapNotNull { pair ->
            val idx = pair.indexOf('=')
            if (idx <= 0) null
            else pair.substring(0, idx) to Uri.decode(pair.substring(idx + 1))
        }.toMap()
    }

    private fun randomBase64Url(size: Int): String {
        val bytes = ByteArray(size)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    private fun sha256Base64Url(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    private fun readMockDb(): JsonObject {
        val raw = authPrefs.mockCloudJson
        val root = runCatching { if (!raw.isNullOrBlank()) gson.fromJson(raw, JsonObject::class.java) else null }.getOrNull()
            ?: JsonObject()
        listOf("users", "profiles", "expenses", "categories", "bookmarks", "user_budgets", "device_sessions").forEach { key ->
            if (!root.has(key) || !root.get(key).isJsonObject) root.add(key, JsonObject())
        }
        return root
    }

    private fun writeMockDb(db: JsonObject) {
        authPrefs.mockCloudJson = gson.toJson(db)
    }

    private fun ensureBucket(db: JsonObject, table: String, uid: String): JsonObject {
        val tObj = db.getAsJsonObject(table)
        if (!tObj.has(uid) || !tObj.get(uid).isJsonObject) tObj.add(uid, JsonObject())
        return tObj.getAsJsonObject(uid)
    }

    private suspend fun mockSignUp(email: String, password: String, displayName: String): Result<SignUpOutcome> {
        val db = readMockDb()
        val users = db.getAsJsonObject("users")
        if (users.has(email)) return Result.failure(Exception("Email ini sudah terdaftar. Silakan masuk."))
        val uid = "mock_" + AuthPreferences.sha256Hex(email).take(16)
        val nowIso = ExpenseEntity.nowUtcIso()
        val name = displayName.trim().ifBlank { email.substringBefore("@") }
        users.add(email, JsonObject().apply {
            addProperty("id", uid)
            addProperty("email", email)
            addProperty("password", password)
            addProperty("provider", "email")
            addProperty("verified", true)
            addProperty("created_at", nowIso)
        })
        db.getAsJsonObject("profiles").add(uid, JsonObject().apply {
            addProperty("id", uid)
            addProperty("email", email)
            addProperty("display_name", name)
            addProperty("auth_provider", "email")
            addProperty("is_admin", email.contains("admin"))
        })
        writeMockDb(db)
        val session = AuthSession(
            accessToken = "mock_jwt_${uid}_${System.currentTimeMillis()}",
            refreshToken = "mock_ref_$uid",
            expiresAtEpochSec = System.currentTimeMillis() / 1000L + 86400L,
            user = AuthUser(uid, email, "email", name, null)
        )
        authPrefs.saveSession(session)
        heartbeatDeviceSession()
        return Result.success(SignUpOutcome(session, needsEmailVerification = false, email = email))
    }

    private suspend fun mockSignIn(email: String, password: String): Result<AuthSession> {
        val db = readMockDb()
        val rec = db.getAsJsonObject("users").getAsJsonObject(email)
            ?: return Result.failure(Exception("Email atau sandi tidak cocok."))
        if (rec.get("password")?.asString != password) {
            return Result.failure(Exception("Email atau sandi tidak cocok."))
        }
        val uid = rec.get("id").asString
        val prof = db.getAsJsonObject("profiles").getAsJsonObject(uid)
        val session = AuthSession(
            accessToken = "mock_jwt_${uid}_${System.currentTimeMillis()}",
            refreshToken = "mock_ref_$uid",
            expiresAtEpochSec = System.currentTimeMillis() / 1000L + 86400L,
            user = AuthUser(
                id = uid,
                email = email,
                provider = rec.get("provider")?.asString ?: "email",
                displayName = prof?.get("display_name")?.asString ?: email.substringBefore("@"),
                avatarUrl = prof?.get("avatar_url")?.takeIf { !it.isJsonNull }?.asString
            )
        )
        authPrefs.saveSession(session)
        heartbeatDeviceSession()
        return Result.success(session)
    }
}
