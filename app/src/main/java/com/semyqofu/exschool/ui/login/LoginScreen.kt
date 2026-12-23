@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.semyqofu.exschool.ui.login

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.semyqofu.exschool.R
import com.semyqofu.exschool.domain.CookieUtils
import com.semyqofu.exschool.ui.components.LocalAppHaptics
import com.semyqofu.exschool.ui.theme.Spacing

/** Reads Gosuslugi host cookies from WebView CookieManager (used only during interactive login). */
fun captureGosuslugiCookies(): Pair<String, Map<String, String>>? = runCatching {
    val manager = CookieManager.getInstance()
    manager.flush()
    val hostMap = LinkedHashMap<String, String>()
    CookieUtils.TRACKED_HOSTS.forEach { (url, key) ->
        val value = manager.getCookie(url)?.trim()
        if (!value.isNullOrBlank()) hostMap[key] = value
    }
    val www = hostMap["www.gosuslugi.ru"]?.trim().orEmpty()
    if (!CookieUtils.looksLikeSession(www)) return null
    www to hostMap
}.getOrNull()

fun clearWebViewCookies() {
    runCatching {
        val manager = CookieManager.getInstance()
        manager.removeAllCookies(null)
        manager.flush()
    }
}

@Composable
fun LoginScreen(
    isSigningIn: Boolean,
    errorMessage: String?,
    onTryLogin: (
        wwwCookie: String,
        hostCookies: Map<String, String>,
        silent: Boolean,
        onSuccess: () -> Unit,
        onNotReady: (String?) -> Unit,
    ) -> Unit,
) {
    var showBrowser by remember { mutableStateOf(false) }
    val haptics = LocalAppHaptics.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = Spacing.lg),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.lg, vertical = Spacing.xl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_launcher_foreground),
                        contentDescription = "Exschool",
                        modifier = Modifier
                            .size(112.dp)
                            .clip(RoundedCornerShape(28.dp)),
                    )
                    Text(
                        text = "Exschool",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Лёгкий клиент электронного дневника «Моя школа»",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(Spacing.sm))
                    Button(
                        onClick = {
                            haptics.click()
                            showBrowser = true
                        },
                        enabled = !isSigningIn,
                        shape = ButtonDefaults.shape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp),
                    ) {
                        if (isSigningIn) {
                            LoadingIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Icon(
                                painter = painterResource(R.drawable.ic_login),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(Modifier.width(Spacing.sm))
                        Text(
                            text = if (isSigningIn) "Проверяем вход..." else "Войти через Госуслуги",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(Spacing.xs))
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }

    if (showBrowser) {
        GosuslugiLoginDialog(
            verifying = isSigningIn,
            onDismiss = { showBrowser = false },
            onTryLogin = { www, hosts, silent, onNotReady ->
                onTryLogin(
                    www,
                    hosts,
                    silent,
                    { showBrowser = false },
                    onNotReady,
                )
            },
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun GosuslugiLoginDialog(
    verifying: Boolean,
    onDismiss: () -> Unit,
    onTryLogin: (
        wwwCookie: String,
        hostCookies: Map<String, String>,
        silent: Boolean,
        onNotReady: (String?) -> Unit,
    ) -> Unit,
) {
    var pageLoading by remember { mutableStateOf(true) }
    var probing by remember { mutableStateOf(false) }
    var lastFailedCookie by remember { mutableStateOf<String?>(null) }
    var dialogHint by remember { mutableStateOf<String?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    val currentTryLogin by rememberUpdatedState(onTryLogin)
    val haptics = LocalAppHaptics.current

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.stopLoading()
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    fun probe(silent: Boolean) {
        if (verifying || probing) return
        val captured = captureGosuslugiCookies()
        if (captured == null) {
            if (!silent) {
                dialogHint = "Вход ещё не завершён. Авторизуйтесь на Госуслугах и нажмите «Готово»."
            }
            return
        }
        val (www, hosts) = captured
        if (silent && www == lastFailedCookie) return
        probing = true
        if (!silent) dialogHint = null
        currentTryLogin(www, hosts, silent) { message ->
            probing = false
            lastFailedCookie = www
            if (!silent && !message.isNullOrBlank()) {
                dialogHint = message
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                haptics.click()
                                onDismiss()
                            },
                        ) {
                            Icon(painterResource(R.drawable.ic_back), contentDescription = "Назад")
                        }
                    },
                    title = { Text("Вход через Госуслуги") },
                    actions = {
                        IconButton(
                            onClick = {
                                haptics.click()
                                webViewRef?.reload()
                            },
                        ) {
                            Icon(painterResource(R.drawable.ic_refresh), contentDescription = "Обновить")
                        }
                        TextButton(
                            onClick = {
                                haptics.click()
                                probe(silent = false)
                            },
                            enabled = !verifying && !probing,
                        ) {
                            Text("Готово")
                        }
                    },
                )
            },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                if (pageLoading || verifying) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                if (!dialogHint.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = dialogHint.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
                        )
                    }
                }
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        WebView(context).apply {
                            webViewRef = this
                            CookieManager.getInstance().setAcceptCookie(true)
                            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.userAgentString = CookieUtils.USER_AGENT
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView,
                                    request: WebResourceRequest,
                                ): Boolean {
                                    val url = request.url.toString()
                                    return url.startsWith("http") && !CookieUtils.isAllowedLoginUrl(url)
                                }

                                override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                                    pageLoading = true
                                }

                                override fun onPageFinished(view: WebView, url: String?) {
                                    pageLoading = false
                                    if (url != null && url.startsWith("${CookieUtils.HOST}/school")) {
                                        probe(silent = true)
                                    }
                                }

                                override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
                                    if (url != null && url.startsWith("${CookieUtils.HOST}/school")) {
                                        probe(silent = true)
                                    }
                                }
                            }
                            loadUrl(CookieUtils.LOGIN_URL)
                        }
                    },
                )
            }
        }
    }
}
