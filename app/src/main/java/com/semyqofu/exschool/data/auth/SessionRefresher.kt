package com.semyqofu.exschool.data.auth

import com.semyqofu.exschool.domain.CookieUtils
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.Locale

/**
 * Lightweight OkHttp session refresher via `/auth-provider/check-session` and
 * `/auth-provider/login?rUrl=...` without initializing WebView.
 */
object SessionRefresher {

    private const val MAX_HOPS = 12

    data class Result(
        val wwwCookie: String,
        val hostCookies: Map<String, String>,
    )

    fun refresh(
        baseClient: OkHttpClient,
        wwwCookie: String?,
        hostCookies: Map<String, String>,
    ): Result? {
        val rootMap = CookieUtils.parse(hostCookies["gosuslugi.ru"])
        val wwwMap = CookieUtils.parse(wwwCookie)
        CookieUtils.parse(hostCookies["www.gosuslugi.ru"]).forEach { (k, v) -> wwwMap.putIfAbsent(k, v) }
        val esiaMap = CookieUtils.parse(hostCookies["esia.gosuslugi.ru"])
        val lkMap = CookieUtils.parse(hostCookies["lk.gosuslugi.ru"])
        if (rootMap.isEmpty() && wwwMap.isEmpty() && esiaMap.isEmpty() && lkMap.isEmpty()) return null

        val store = linkedMapOf(
            "gosuslugi.ru" to rootMap,
            "www.gosuslugi.ru" to wwwMap,
            "esia.gosuslugi.ru" to esiaMap,
            "lk.gosuslugi.ru" to lkMap,
        )
        val beforeWww = CookieUtils.format(wwwMap)
        val beforeAcc = wwwMap["acc_t"]

        val client = baseClient.newBuilder()
            .followRedirects(false)
            .followSslRedirects(false)
            .build()

        // 1. Try fast /auth-provider/check-session endpoint first.
        CookieUtils.CHECK_SESSION_URL.toHttpUrlOrNull()?.let { checkUrl ->
            val req = Request.Builder()
                .url(checkUrl)
                .get()
                .header("Accept", "application/json, text/plain, */*")
                .header("Accept-Language", "ru-RU,ru;q=0.9")
                .header("Referer", CookieUtils.LOGIN_URL)
                .header("User-Agent", CookieUtils.USER_AGENT)
                .apply {
                    val c = buildCookieHeader(store, checkUrl.host.lowercase(Locale.US))
                    if (c.isNotBlank()) header("Cookie", c)
                }
                .build()
            runCatching {
                client.newCall(req).execute().use { res ->
                    applySetCookies(res.headers("Set-Cookie"), checkUrl.host.lowercase(Locale.US), store)
                }
            }
            val newAcc = store["www.gosuslugi.ru"]?.get("acc_t")
            if (!newAcc.isNullOrBlank() && newAcc != beforeAcc) {
                return buildResult(store)
            }
        }

        // 2. Follow /auth-provider/login redirect hops within *.gosuslugi.ru.
        var current: HttpUrl = CookieUtils.AUTH_PROVIDER_ENTRY.toHttpUrlOrNull() ?: return null
        var reachedSchool = false
        for (hop in 0 until MAX_HOPS) {
            if (!CookieUtils.isAllowedLoginUrl(current.toString())) break
            val host = current.host.lowercase(Locale.US)
            val req = Request.Builder()
                .url(current)
                .get()
                .header("Accept", "text/html,application/xhtml+xml,*/*;q=0.8")
                .header("Accept-Language", "ru-RU,ru;q=0.9")
                .header("User-Agent", CookieUtils.USER_AGENT)
                .apply {
                    val c = buildCookieHeader(store, host)
                    if (c.isNotBlank()) header("Cookie", c)
                }
                .build()
            val response = try {
                client.newCall(req).execute()
            } catch (_: IOException) {
                return null
            }
            var nextUrl: HttpUrl? = null
            response.use { res ->
                applySetCookies(res.headers("Set-Cookie"), host, store)
                if (host == "www.gosuslugi.ru" && current.encodedPath.startsWith("/school") && res.code in 200..299) {
                    reachedSchool = true
                    return@use
                }
                if (res.code !in 300..399) return@use
                val loc = res.header("Location")?.trim()?.takeIf { it.isNotEmpty() } ?: return@use
                val resolved = current.resolve(loc) ?: return@use
                if (CookieUtils.isAllowedLoginUrl(resolved.toString())) {
                    nextUrl = resolved
                    if (resolved.host.equals("www.gosuslugi.ru", true) && resolved.encodedPath.startsWith("/school")) {
                        reachedSchool = true
                    }
                }
            }
            if (nextUrl == null) break
            current = nextUrl!!
        }

        val afterWww = CookieUtils.format(store["www.gosuslugi.ru"].orEmpty())
        val afterAcc = store["www.gosuslugi.ru"]?.get("acc_t")
        if (afterWww.isBlank()) return null
        val accChanged = !afterAcc.isNullOrBlank() && afterAcc != beforeAcc
        if (!accChanged && !(reachedSchool && afterWww != beforeWww)) return null
        return buildResult(store)
    }

    private fun buildResult(store: Map<String, LinkedHashMap<String, String>>): Result {
        val www = CookieUtils.format(store["www.gosuslugi.ru"].orEmpty())
        val hosts = LinkedHashMap<String, String>()
        store.forEach { (host, map) ->
            val formatted = CookieUtils.format(map)
            if (formatted.isNotBlank()) hosts[host] = formatted
        }
        return Result(wwwCookie = www, hostCookies = hosts)
    }

    private fun buildCookieHeader(
        store: Map<String, LinkedHashMap<String, String>>,
        host: String,
    ): String {
        val merged = LinkedHashMap<String, String>()
        store["gosuslugi.ru"]?.forEach { (k, v) ->
            if (!k.equals("JSESSIONID", true) || host == "gosuslugi.ru") merged[k] = v
        }
        if (host != "www.gosuslugi.ru") {
            store["www.gosuslugi.ru"]?.forEach { (k, v) ->
                if (!k.equals("JSESSIONID", true)) merged[k] = v
            }
        }
        store[host]?.forEach { (k, v) -> merged[k] = v }
        return CookieUtils.format(merged)
    }

    private fun applySetCookies(
        headers: List<String>,
        requestHost: String,
        store: MutableMap<String, LinkedHashMap<String, String>>,
    ) {
        headers.forEach { raw ->
            val parts = raw.split(';')
            val pair = parts.firstOrNull()?.trim() ?: return@forEach
            val eq = pair.indexOf('=')
            if (eq <= 0) return@forEach
            val name = pair.substring(0, eq).trim()
            val value = pair.substring(eq + 1).trim()
            if (name.isEmpty()) return@forEach

            val domain = parts.drop(1)
                .firstOrNull { it.trim().startsWith("Domain=", true) }
                ?.substringAfter('=')
                ?.trim()
                ?.trimStart('.')
                ?.lowercase(Locale.US)

            val expired = value.isEmpty() || parts.drop(1).any { attr ->
                val t = attr.trim()
                t.equals("Max-Age=0", true) ||
                    t.startsWith("Max-Age=-", true) ||
                    t.contains("1970", true)
            }

            val targets = if (domain == "gosuslugi.ru") {
                listOfNotNull(
                    store.getOrPut("gosuslugi.ru") { LinkedHashMap() },
                    store.getOrPut("www.gosuslugi.ru") { LinkedHashMap() },
                    store[requestHost]?.takeIf { requestHost != "www.gosuslugi.ru" && requestHost != "gosuslugi.ru" },
                )
            } else {
                listOf(store.getOrPut(requestHost) { LinkedHashMap() })
            }
            targets.forEach { map -> if (expired) map.remove(name) else map[name] = value }
        }
    }
}
