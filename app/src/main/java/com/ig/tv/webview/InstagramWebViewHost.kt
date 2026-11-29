package com.ig.tv.webview

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.RenderProcessGoneDetail
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.ig.tv.ui.UserAgentMode

const val DESKTOP_TV_USER_AGENT =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/134.0.0.0 Safari/537.36"

const val MOBILE_USER_AGENT =
    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/134.0.0.0 Mobile Safari/537.36"

@Composable
fun InstagramWebViewHost(
    generation: Int,
    initialUrl: String,
    userAgentMode: UserAgentMode,
    controller: InstagramWebController,
    fullscreenContainer: FrameLayout?,
    onRouteChanged: (url: String, mode: String) -> Unit,
    onMediaStateChanged: (isPlaying: Boolean, isMuted: Boolean) -> Unit,
    onPageLoadStateChanged: (isLoading: Boolean, canGoBack: Boolean, url: String?) -> Unit,
    onExternalUrlRequested: (String) -> Unit,
    onWebRtcPermissionRequested: (PermissionRequest) -> Unit,
    onOpenFileChooser: (
        filePathCallback: ValueCallback<Array<Uri>>,
        params: WebChromeClient.FileChooserParams?
    ) -> Boolean,
    onFullscreenChanged: (Boolean) -> Unit,
    onRendererCrashed: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bridgeScript = remember(context) {
        context.assets.open("ig_tv_bridge.js").bufferedReader().use { it.readText() }
    }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    key(generation) {
        val uaStateHolder = remember { UserAgentHolder(userAgentMode) }
        val customViewHolder = remember { CustomViewHolder() }

        DisposableEffect(Unit) {
            onDispose {
                customViewHolder.clear(fullscreenContainer, onFullscreenChanged)
                controller.currentWebView()?.let { view ->
                    controller.detach(view)
                    view.stopLoading()
                    view.destroy()
                }
            }
        }

        AndroidView(
            modifier = modifier.fillMaxSize(),
            factory = { ctx ->
                createConfiguredWebView(
                    context = ctx,
                    initialUrl = initialUrl,
                    userAgentMode = userAgentMode,
                    bridgeScript = bridgeScript,
                    mainHandler = mainHandler,
                    controller = controller,
                    fullscreenContainer = fullscreenContainer,
                    customViewHolder = customViewHolder,
                    onRouteChanged = onRouteChanged,
                    onMediaStateChanged = onMediaStateChanged,
                    onPageLoadStateChanged = onPageLoadStateChanged,
                    onExternalUrlRequested = onExternalUrlRequested,
                    onWebRtcPermissionRequested = onWebRtcPermissionRequested,
                    onOpenFileChooser = onOpenFileChooser,
                    onFullscreenChanged = onFullscreenChanged,
                    onRendererCrashed = onRendererCrashed
                )
            },
            update = { webView ->
                if (uaStateHolder.lastMode != userAgentMode) {
                    uaStateHolder.lastMode = userAgentMode
                    webView.settings.userAgentString = resolveUserAgent(userAgentMode)
                    webView.reload()
                }
            }
        )
    }
}

private class UserAgentHolder(var lastMode: UserAgentMode)

private class CustomViewHolder {
    var customView: View? = null
    var callback: WebChromeClient.CustomViewCallback? = null

    fun show(
        container: FrameLayout?,
        view: View,
        viewCallback: WebChromeClient.CustomViewCallback,
        onFullscreenChanged: (Boolean) -> Unit
    ) {
        if (customView != null) {
            viewCallback.onCustomViewHidden()
            return
        }
        customView = view
        callback = viewCallback
        container?.apply {
            removeAllViews()
            addView(
                view,
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
            visibility = View.VISIBLE
        }
        onFullscreenChanged(true)
    }

    fun clear(
        container: FrameLayout?,
        onFullscreenChanged: (Boolean) -> Unit
    ) {
        val current = customView
        if (current != null) {
            container?.removeView(current)
            container?.visibility = View.GONE
            customView = null
        }
        callback?.onCustomViewHidden()
        callback = null
        onFullscreenChanged(false)
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun createConfiguredWebView(
    context: Context,
    initialUrl: String,
    userAgentMode: UserAgentMode,
    bridgeScript: String,
    mainHandler: Handler,
    controller: InstagramWebController,
    fullscreenContainer: FrameLayout?,
    customViewHolder: CustomViewHolder,
    onRouteChanged: (url: String, mode: String) -> Unit,
    onMediaStateChanged: (isPlaying: Boolean, isMuted: Boolean) -> Unit,
    onPageLoadStateChanged: (isLoading: Boolean, canGoBack: Boolean, url: String?) -> Unit,
    onExternalUrlRequested: (String) -> Unit,
    onWebRtcPermissionRequested: (PermissionRequest) -> Unit,
    onOpenFileChooser: (
        filePathCallback: ValueCallback<Array<Uri>>,
        params: WebChromeClient.FileChooserParams?
    ) -> Boolean,
    onFullscreenChanged: (Boolean) -> Unit,
    onRendererCrashed: (String) -> Unit
): WebView {
    return WebView(context).apply {
        setLayerType(View.LAYER_TYPE_HARDWARE, null)
        setBackgroundColor(Color.BLACK)
        isFocusable = true
        isFocusableInTouchMode = true

        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(this, true)

        settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            useWideViewPort = true
            loadWithOverviewMode = true
            builtInZoomControls = false
            displayZoomControls = false
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW

            // Hardened filesystem/content defaults
            allowFileAccess = false
            allowContentAccess = false
            @Suppress("DEPRECATION")
            allowFileAccessFromFileURLs = false
            @Suppress("DEPRECATION")
            allowUniversalAccessFromFileURLs = false

            userAgentString = resolveUserAgent(userAgentMode)
        }

        val bridge = InstagramTvJsBridge(
            webViewProvider = { this },
            mainHandler = mainHandler,
            onRouteChangedCallback = onRouteChanged,
            onMediaStateCallback = onMediaStateChanged
        )
        addJavascriptInterface(bridge, "IgTvBridge")

        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                val targetUrl = request.url?.toString() ?: return true
                return if (InstagramNavigationPolicy.isAllowedHttpsUrl(targetUrl)) {
                    false
                } else {
                    if (request.isForMainFrame) {
                        onExternalUrlRequested(targetUrl)
                    }
                    true
                }
            }

            override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
                onPageLoadStateChanged(true, view.canGoBack(), url)
            }

            override fun onPageFinished(view: WebView, url: String?) {
                if (InstagramNavigationPolicy.isAllowedHttpsUrl(url)) {
                    view.evaluateJavascript(bridgeScript, null)
                }
                onPageLoadStateChanged(false, view.canGoBack(), url)
            }

            override fun onRenderProcessGone(
                view: WebView,
                detail: RenderProcessGoneDetail
            ): Boolean {
                val lastUrl = view.url ?: InstagramNavigationPolicy.ENTRY_URL
                onRendererCrashed(lastUrl)
                return true
            }
        }

        webChromeClient = object : WebChromeClient() {
            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                if (view != null && callback != null) {
                    customViewHolder.show(fullscreenContainer, view, callback, onFullscreenChanged)
                }
            }

            override fun onHideCustomView() {
                customViewHolder.clear(fullscreenContainer, onFullscreenChanged)
            }

            override fun onPermissionRequest(request: PermissionRequest?) {
                if (request == null) return
                val originStr = request.origin?.toString()
                if (!InstagramNavigationPolicy.isAllowedHttpsUrl(originStr)) {
                    request.deny()
                    return
                }
                mainHandler.post {
                    onWebRtcPermissionRequested(request)
                }
            }

            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                if (filePathCallback == null) return false
                return onOpenFileChooser(filePathCallback, fileChooserParams)
            }
        }

        controller.attach(this)
        val safeStart = if (InstagramNavigationPolicy.isAllowedHttpsUrl(initialUrl)) {
            initialUrl
        } else {
            InstagramNavigationPolicy.ENTRY_URL
        }
        loadUrl(safeStart)
    }
}

private fun resolveUserAgent(mode: UserAgentMode): String {
    return when (mode) {
        UserAgentMode.DESKTOP -> DESKTOP_TV_USER_AGENT
        UserAgentMode.MOBILE -> MOBILE_USER_AGENT
    }
}
