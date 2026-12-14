package com.simplenote.app.data.local

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.simplenote.app.data.model.AuthSession
import com.simplenote.app.data.model.BookmarkPreset
import com.simplenote.app.data.model.UserProfile
import java.security.MessageDigest
import java.util.UUID

class AuthPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("almi_auth_v2_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_SESSION_JSON = "key_session_json"
        private const val KEY_PROFILE_JSON = "key_profile_json"
        private const val KEY_DEVICE_ID = "key_device_id"
        private const val KEY_OWNER_USER_ID = "key_owner_user_id"
        private const val KEY_LAST_SYNC_CURSOR = "key_last_sync_cursor"
        private const val KEY_PKCE_VERIFIER = "key_pkce_verifier"
        private const val KEY_THEME_MODE = "key_theme_mode"
        private const val KEY_APPLOCK_PIN_HASH = "key_applock_pin_hash"
        private const val KEY_APPLOCK_BIO = "key_applock_bio"
        private const val KEY_BOOKMARK_TOMBSTONES = "key_bookmark_tombstones"
        private const val KEY_MOCK_CLOUD_JSON = "key_mock_cloud_json"

        fun sha256Hex(input: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }

    fun getOrCreateDeviceId(): String {
        val existing = prefs.getString(KEY_DEVICE_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val created = "and_" + UUID.randomUUID().toString().replace("-", "").take(16)
        prefs.edit().putString(KEY_DEVICE_ID, created).apply()
        return created
    }

    fun getDeviceName(): String {
        val brand = Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() }
        val model = Build.MODEL.orEmpty()
        val label = if (model.startsWith(brand, ignoreCase = true)) model else "$brand $model".trim()
        return if (label.isBlank()) "Android · Almi" else "$label · Android"
    }

    fun getSession(): AuthSession? {
        val raw = prefs.getString(KEY_SESSION_JSON, null) ?: return null
        return try {
            gson.fromJson(raw, AuthSession::class.java)
        } catch (_: Exception) {
            null
        }
    }

    fun saveSession(session: AuthSession?) {
        if (session == null) {
            prefs.edit().remove(KEY_SESSION_JSON).apply()
        } else {
            prefs.edit().putString(KEY_SESSION_JSON, gson.toJson(session)).apply()
        }
    }

    fun getProfile(): UserProfile? {
        val raw = prefs.getString(KEY_PROFILE_JSON, null) ?: return null
        return try {
            gson.fromJson(raw, UserProfile::class.java)
        } catch (_: Exception) {
            null
        }
    }

    fun saveProfile(profile: UserProfile?) {
        if (profile == null) {
            prefs.edit().remove(KEY_PROFILE_JSON).apply()
        } else {
            prefs.edit().putString(KEY_PROFILE_JSON, gson.toJson(profile)).apply()
        }
    }

    var ownerUserId: String?
        get() = prefs.getString(KEY_OWNER_USER_ID, null)
        set(value) {
            if (value == null) prefs.edit().remove(KEY_OWNER_USER_ID).apply()
            else prefs.edit().putString(KEY_OWNER_USER_ID, value).apply()
        }

    var lastSyncCursor: String?
        get() = prefs.getString(KEY_LAST_SYNC_CURSOR, null)
        set(value) {
            if (value == null) prefs.edit().remove(KEY_LAST_SYNC_CURSOR).apply()
            else prefs.edit().putString(KEY_LAST_SYNC_CURSOR, value).apply()
        }

    var pkceCodeVerifier: String?
        get() = prefs.getString(KEY_PKCE_VERIFIER, null)
        set(value) {
            if (value == null) prefs.edit().remove(KEY_PKCE_VERIFIER).apply()
            else prefs.edit().putString(KEY_PKCE_VERIFIER, value).apply()
        }

    var themeMode: String
        get() = prefs.getString(KEY_THEME_MODE, "light") ?: "light"
        set(value) = prefs.edit().putString(KEY_THEME_MODE, value).apply()

    fun hasPinLock(): Boolean = !prefs.getString(KEY_APPLOCK_PIN_HASH, null).isNullOrBlank()

    fun setPinCode(pin4: String) {
        prefs.edit().putString(KEY_APPLOCK_PIN_HASH, sha256Hex("almi_pin_v2:$pin4")).apply()
    }

    fun verifyPinCode(pin4: String): Boolean {
        val stored = prefs.getString(KEY_APPLOCK_PIN_HASH, null) ?: return false
        return stored == sha256Hex("almi_pin_v2:$pin4")
    }

    fun clearPinLock() {
        prefs.edit().remove(KEY_APPLOCK_PIN_HASH).putBoolean(KEY_APPLOCK_BIO, false).apply()
    }

    var isBiometricEnabled: Boolean
        get() = hasPinLock() && prefs.getBoolean(KEY_APPLOCK_BIO, false)
        set(value) = prefs.edit().putBoolean(KEY_APPLOCK_BIO, value).apply()

    fun getBookmarkTombstones(): List<BookmarkPreset> {
        val raw = prefs.getString(KEY_BOOKMARK_TOMBSTONES, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<BookmarkPreset>>() {}.type
            gson.fromJson(raw, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveBookmarkTombstones(items: List<BookmarkPreset>) {
        prefs.edit().putString(KEY_BOOKMARK_TOMBSTONES, gson.toJson(items)).apply()
    }

    var mockCloudJson: String?
        get() = prefs.getString(KEY_MOCK_CLOUD_JSON, null)
        set(value) {
            if (value == null) prefs.edit().remove(KEY_MOCK_CLOUD_JSON).apply()
            else prefs.edit().putString(KEY_MOCK_CLOUD_JSON, value).apply()
        }

    fun clearUserScopedData(clearAppLock: Boolean = true) {
        val editor = prefs.edit()
            .remove(KEY_SESSION_JSON)
            .remove(KEY_PROFILE_JSON)
            .remove(KEY_OWNER_USER_ID)
            .remove(KEY_LAST_SYNC_CURSOR)
            .remove(KEY_PKCE_VERIFIER)
            .remove(KEY_BOOKMARK_TOMBSTONES)
        if (clearAppLock) {
            editor.remove(KEY_APPLOCK_PIN_HASH).remove(KEY_APPLOCK_BIO)
        }
        editor.apply()
    }
}
