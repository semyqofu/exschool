package com.semyqofu.exschool.data.auth

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/**
 * Encrypts Gosuslugi session cookies with Android Keystore AES-256-GCM
 * and stores lightweight UI preferences in private SharedPreferences.
 */
class SessionStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()
    private val hostMapType = object : TypeToken<Map<String, String>>() {}.type

    var wwwCookie: String?
        get() = readSecret(KEY_WWW_COOKIE)
        set(value) = writeSecret(KEY_WWW_COOKIE, value)

    var hostCookies: Map<String, String>
        get() {
            val json = readSecret(KEY_HOST_COOKIES) ?: return emptyMap()
            return runCatching { gson.fromJson<Map<String, String>>(json, hostMapType) }.getOrNull().orEmpty()
        }
        set(value) {
            if (value.isEmpty()) {
                writeSecret(KEY_HOST_COOKIES, null)
            } else {
                writeSecret(KEY_HOST_COOKIES, gson.toJson(value))
            }
        }

    var studentId: String?
        get() = prefs.getString(KEY_STUDENT_ID, null)
        set(value) { prefs.edit().apply { if (value == null) remove(KEY_STUDENT_ID) else putString(KEY_STUDENT_ID, value) }.apply() }

    var themeMode: ThemeMode
        get() = runCatching { ThemeMode.valueOf(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM)
        set(value) = prefs.edit().putString(KEY_THEME_MODE, value.name).apply()

    var dynamicColor: Boolean
        get() = prefs.getBoolean(KEY_DYNAMIC_COLOR, true)
        set(value) = prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, value).apply()

    var showNavLabels: Boolean
        get() = prefs.getBoolean(KEY_SHOW_NAV_LABELS, true)
        set(value) = prefs.edit().putBoolean(KEY_SHOW_NAV_LABELS, value).apply()

    var hapticsEnabled: Boolean
        get() = prefs.getBoolean(KEY_HAPTICS_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_HAPTICS_ENABLED, value).apply()

    var hideDoneHomeworks: Boolean
        get() = prefs.getBoolean(KEY_HIDE_DONE, false)
        set(value) = prefs.edit().putBoolean(KEY_HIDE_DONE, value).apply()

    fun getDoneHomeworkIds(): Set<String> =
        prefs.getStringSet(KEY_DONE_HW, emptySet())?.toSet().orEmpty()

    fun setHomeworkDone(id: String, done: Boolean) {
        if (id.isBlank()) return
        val next = getDoneHomeworkIds().toMutableSet()
        if (done) next.add(id) else next.remove(id)
        prefs.edit().putStringSet(KEY_DONE_HW, next).apply()
    }

    fun saveCookies(www: String, hosts: Map<String, String> = emptyMap()) {
        if (www.isNotBlank()) wwwCookie = www
        if (hosts.isNotEmpty()) {
            val merged = LinkedHashMap(hostCookies)
            hosts.forEach { (h, v) -> if (v.isNotBlank()) merged[h] = v }
            hostCookies = merged
        }
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_WWW_COOKIE)
            .remove(KEY_HOST_COOKIES)
            .remove(KEY_STUDENT_ID)
            .remove(KEY_DONE_HW)
            .apply()
    }

    private fun readSecret(key: String): String? {
        val raw = prefs.getString(key, null) ?: return null
        return runCatching {
            val dot = raw.indexOf('.')
            if (dot <= 0) return null
            val iv = Base64.decode(raw.substring(0, dot), Base64.NO_WRAP)
            val ciphertext = Base64.decode(raw.substring(dot + 1), Base64.NO_WRAP)
            val cipher = Cipher.getInstance(AES_GCM)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        }.getOrNull()
    }

    private fun writeSecret(key: String, value: String?) {
        if (value.isNullOrBlank()) {
            prefs.edit().remove(key).apply()
            return
        }
        val encoded = runCatching {
            val cipher = Cipher.getInstance(AES_GCM)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
            val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
            val ct = Base64.encodeToString(cipher.doFinal(value.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP)
            "$iv.$ct"
        }.getOrNull() ?: return
        prefs.edit().putString(key, encoded).apply()
    }

    private fun getOrCreateKey(): SecretKey {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (ks.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        gen.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return gen.generateKey()
    }

    private companion object {
        const val PREFS_NAME = "exschool_prefs"
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "exschool_session_key"
        const val AES_GCM = "AES/GCM/NoPadding"

        const val KEY_WWW_COOKIE = "enc_www_cookie"
        const val KEY_HOST_COOKIES = "enc_host_cookies"
        const val KEY_STUDENT_ID = "student_id"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_DYNAMIC_COLOR = "dynamic_color"
        const val KEY_SHOW_NAV_LABELS = "show_nav_labels"
        const val KEY_HAPTICS_ENABLED = "haptics_enabled"
        const val KEY_HIDE_DONE = "hide_done_homeworks"
        const val KEY_DONE_HW = "done_homework_ids"
    }
}
