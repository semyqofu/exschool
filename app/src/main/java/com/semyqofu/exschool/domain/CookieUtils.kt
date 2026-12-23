package com.semyqofu.exschool.domain

import com.google.gson.JsonParser
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.util.Base64
import java.util.Locale

/** Pure JVM cookie, host validation, and JWT expiry helpers for Gosuslugi/Моя школа auth. */
object CookieUtils {

    const val HOST = "https://www.gosuslugi.ru"
    const val LOGIN_URL = "$HOST/school/marks"
    const val CHECK_SESSION_URL = "$HOST/auth-provider/check-session"
    const val AUTH_PROVIDER_ENTRY =
        "$HOST/auth-provider/login?rUrl=https%3A%2F%2Fwww.gosuslugi.ru%2Fschool%2Fmarks"
    const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) " +
            "Chrome/147.0.0.0 Mobile Safari/537.36"

    val TRACKED_HOSTS = listOf(
        "https://www.gosuslugi.ru" to "www.gosuslugi.ru",
        "https://gosuslugi.ru" to "gosuslugi.ru",
        "https://esia.gosuslugi.ru" to "esia.gosuslugi.ru",
        "https://lk.gosuslugi.ru" to "lk.gosuslugi.ru",
    )

    fun isAllowedLoginUrl(url: String?): Boolean {
        val parsed = url?.trim()?.toHttpUrlOrNull() ?: return false
        if (!parsed.isHttps) return false
        val host = parsed.host.lowercase(Locale.US)
        return host == "gosuslugi.ru" || host.endsWith(".gosuslugi.ru")
    }

    fun baseHeaders(cookieHeader: String?): Map<String, String> = buildMap {
        put("Accept", "application/json, text/plain, */*")
        put("Accept-Language", "ru-RU,ru;q=0.9")
        put("Content-Type", "application/json")
        put("Origin", HOST)
        put("Referer", LOGIN_URL)
        put("User-Agent", USER_AGENT)
        if (!cookieHeader.isNullOrBlank()) put("Cookie", cookieHeader)
    }

    fun parse(raw: String?): LinkedHashMap<String, String> {
        val out = LinkedHashMap<String, String>()
        if (raw.isNullOrBlank()) return out
        raw.split(';').forEach { part ->
            val idx = part.indexOf('=')
            if (idx <= 0) return@forEach
            val name = part.substring(0, idx).trim()
            val value = part.substring(idx + 1).trim()
            if (name.isNotEmpty()) out[name] = value
        }
        return out
    }

    fun format(cookies: Map<String, String>): String =
        cookies.entries
            .filter { it.key.isNotBlank() && it.value.isNotEmpty() }
            .joinToString("; ") { "${it.key}=${it.value}" }

    fun looksLikeSession(raw: String?): Boolean {
        val text = raw?.trim() ?: return false
        if (text.isEmpty() || text.contains('\n') || text.contains('\r')) return false
        return parse(text).isNotEmpty()
    }

    fun mergeSetCookies(existing: String?, setCookieHeaders: List<String>): String? {
        if (setCookieHeaders.isEmpty()) return null
        val updated = LinkedHashMap(parse(existing))
        var touched = false
        setCookieHeaders.forEach { raw ->
            val segments = raw.split(';')
            val pair = segments.firstOrNull()?.trim() ?: return@forEach
            val eq = pair.indexOf('=')
            if (eq <= 0) return@forEach
            val name = pair.substring(0, eq).trim()
            val value = pair.substring(eq + 1).trim()
            if (name.isEmpty()) return@forEach
            val expired = value.isEmpty() || segments.drop(1).any { attr ->
                val t = attr.trim()
                t.equals("Max-Age=0", ignoreCase = true) ||
                    t.startsWith("Max-Age=-", ignoreCase = true) ||
                    t.contains("1970", ignoreCase = true)
            }
            if (expired) {
                if (updated.remove(name) != null) touched = true
            } else if (updated[name] != value) {
                updated[name] = value
                touched = true
            }
        }
        if (!touched) return null
        return format(updated).takeIf { it.isNotBlank() && it != existing?.trim() }
    }

    fun accTokenExpiresAtMs(cookieHeader: String?): Long? {
        val acc = parse(cookieHeader)["acc_t"]?.takeIf { it.isNotBlank() } ?: return null
        val parts = acc.split('.')
        if (parts.size < 2) return null
        return runCatching {
            val payloadBytes = Base64.getUrlDecoder().decode(parts[1])
            val json = JsonParser.parseString(String(payloadBytes, Charsets.UTF_8)).asJsonObject
            val expSec = json.get("exp")?.asLong ?: 0L
            if (expSec > 0L) expSec * 1000L else null
        }.getOrNull()
    }

    fun isAccTokenExpiringSoon(
        cookieHeader: String?,
        nowMs: Long = System.currentTimeMillis(),
        marginMs: Long = 20L * 60L * 1000L,
    ): Boolean {
        val exp = accTokenExpiresAtMs(cookieHeader) ?: return false
        return exp - nowMs <= marginMs
    }

    fun formatPeriodLabel(name: String?, ordinal: String?): String {
        val cleanName = name?.trim().orEmpty()
        val cleanOrd = ordinal?.trim().orEmpty()
        val num = Regex("\\d+").find(cleanName)?.value ?: cleanOrd
        val lower = cleanName.lowercase(Locale.ROOT)
        return when {
            "полугод" in lower -> if (num.isNotBlank()) "$num пол." else cleanName.take(4)
            "четверт" in lower -> when {
                num.isNotBlank() -> "$num четв."
                cleanName.startsWith("Первая", true) -> "1 четв."
                cleanName.startsWith("Вторая", true) -> "2 четв."
                cleanName.startsWith("Третья", true) -> "3 четв."
                cleanName.startsWith("Четв", true) -> "4 четв."
                else -> "четв."
            }
            "триместр" in lower -> if (num.isNotBlank()) "$num трим." else cleanName.take(5)
            "модул" in lower -> if (num.isNotBlank()) "$num мод." else cleanName.take(4)
            cleanOrd.isNotBlank() && cleanName.isBlank() -> cleanOrd
            cleanName.isNotBlank() -> cleanName.take(6)
            else -> cleanOrd.ifBlank { "—" }
        }
    }

    fun normalizeWeight(raw: String?): Double {
        val parsed = raw?.trim()?.replace(',', '.')?.toDoubleOrNull() ?: return 1.0
        return normalizeWeightValue(parsed)
    }

    fun normalizeWeightValue(value: Double): Double {
        if (!value.isFinite() || value <= 0.0) return 1.0
        val scaled = if (value >= 5.0) value / 10.0 else value
        return kotlin.math.round(scaled * 100.0) / 100.0
    }

    fun weightedAverage(marks: List<Mark>): Double? {
        var sum = 0.0
        var weights = 0.0
        marks.forEach { m ->
            val v = m.numericValue ?: return@forEach
            val w = if (m.weight > 0.0) m.weight else 1.0
            sum += v * w
            weights += w
        }
        return if (weights > 0.0) sum / weights else null
    }
}
