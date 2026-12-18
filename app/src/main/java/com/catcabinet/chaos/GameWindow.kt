package com.catcabinet.chaos

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.webkit.WebViewAssetLoader

private const val GAME_URL = "https://appassets.androidplatform.net/assets/index.html?pico=1"

@SuppressLint("SetJavaScriptEnabled")
private fun createGame(context: Context): WebView {
    val loader = WebViewAssetLoader.Builder()
        .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
        .build()
    return WebView(context).apply {
        settings.apply {
            javaScriptEnabled = true
            mediaPlaybackRequiresUserGesture = false
            allowFileAccess = false
            allowContentAccess = false
            textZoom = 100
        }
        isHorizontalScrollBarEnabled = false
        isVerticalScrollBarEnabled = false
        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = true

            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse =
                loader.shouldInterceptRequest(request.url)
                    ?: WebResourceResponse("text/plain", "UTF-8", 404, "Not Found", emptyMap(), null)
        }
        loadUrl(GAME_URL)
    }
}

@Composable
internal fun GameWindow(controllers: Controllers) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val game = remember(context) { createGame(context) }
    AndroidView(
        factory = { game },
        modifier = Modifier.fillMaxSize(),
        onRelease = { it.destroy() },
    )

    DisposableEffect(game, lifecycle) {
        controllers.windowOpen = true
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    game.onResume()
                    controllers.send = { game.evaluateJavascript(it, null) }
                }
                Lifecycle.Event.ON_STOP -> {
                    controllers.send = null
                    game.evaluateJavascript("window.catPico?.suspendGame()", null)
                    game.onPause()
                }
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            controllers.send = null
            controllers.windowOpen = false
            lifecycle.removeObserver(observer)
        }
    }
}
