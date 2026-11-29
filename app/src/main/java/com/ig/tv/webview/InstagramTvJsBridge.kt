package com.ig.tv.webview

import android.os.Handler
import android.webkit.JavascriptInterface
import android.webkit.WebView
import androidx.annotation.Keep

/**
 * Minimal origin-verified bridge between the injected SPA script and the Compose TV shell.
 */
class InstagramTvJsBridge(
    private val webViewProvider: () -> WebView?,
    private val mainHandler: Handler,
    private val onRouteChangedCallback: (url: String, mode: String) -> Unit,
    private val onMediaStateCallback: (isPlaying: Boolean, isMuted: Boolean) -> Unit
) {

    @Keep
    @JavascriptInterface
    fun onRouteChanged(url: String, mode: String) {
        mainHandler.post {
            val activeUrl = webViewProvider()?.url
            if (InstagramNavigationPolicy.isAllowedHttpsUrl(activeUrl)) {
                onRouteChangedCallback(url, mode)
            }
        }
    }

    @Keep
    @JavascriptInterface
    fun onMediaState(isPlaying: Boolean, isMuted: Boolean) {
        mainHandler.post {
            val activeUrl = webViewProvider()?.url
            if (InstagramNavigationPolicy.isAllowedHttpsUrl(activeUrl)) {
                onMediaStateCallback(isPlaying, isMuted)
            }
        }
    }
}
