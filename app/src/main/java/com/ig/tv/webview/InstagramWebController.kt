package com.ig.tv.webview

import android.os.SystemClock
import android.view.MotionEvent
import android.webkit.CookieManager
import android.webkit.WebView
import com.ig.tv.ui.TvInteractionMode
import kotlin.math.roundToInt

/**
 * Imperative controller coordinating TV remote commands with the active WebView instance.
 */
class InstagramWebController {

    private var webView: WebView? = null

    fun attach(view: WebView) {
        webView = view
    }

    fun detach(view: WebView) {
        if (webView === view) {
            webView = null
        }
    }

    fun currentWebView(): WebView? = webView

    fun loadUrl(url: String) {
        if (InstagramNavigationPolicy.isAllowedHttpsUrl(url)) {
            webView?.loadUrl(url)
        }
    }

    fun reload() {
        webView?.reload()
    }

    fun goBackIfPossible(): Boolean {
        val view = webView ?: return false
        return if (view.canGoBack()) {
            view.goBack()
            true
        } else {
            false
        }
    }

    fun stepDown(mode: TvInteractionMode) {
        val js = when (mode) {
            TvInteractionMode.REELS -> "window.__igTv && window.__igTv.stepReel(1);"
            TvInteractionMode.STORIES -> "window.__igTv && window.__igTv.stepStory(1);"
            TvInteractionMode.FEED, TvInteractionMode.EXPLORE, TvInteractionMode.MESSAGES ->
                "window.__igTv && window.__igTv.stepFeed(1);"
            TvInteractionMode.CURSOR -> return
        }
        evaluateJs(js)
    }

    fun stepUp(mode: TvInteractionMode) {
        val js = when (mode) {
            TvInteractionMode.REELS -> "window.__igTv && window.__igTv.stepReel(-1);"
            TvInteractionMode.STORIES -> "window.__igTv && window.__igTv.stepStory(-1);"
            TvInteractionMode.FEED, TvInteractionMode.EXPLORE, TvInteractionMode.MESSAGES ->
                "window.__igTv && window.__igTv.stepFeed(-1);"
            TvInteractionMode.CURSOR -> return
        }
        evaluateJs(js)
    }

    fun stepHorizontal(mode: TvInteractionMode, delta: Int) {
        val js = when (mode) {
            TvInteractionMode.STORIES -> "window.__igTv && window.__igTv.stepStory($delta);"
            TvInteractionMode.FEED -> "window.__igTv && window.__igTv.stepCarousel($delta);"
            else -> return
        }
        evaluateJs(js)
    }

    fun activateFocusedOrTogglePlay() {
        evaluateJs("window.__igTv && window.__igTv.clickFocusedOrVideo();")
    }

    fun togglePlayPause() {
        evaluateJs("window.__igTv && window.__igTv.togglePlayPause();")
    }

    fun toggleMute() {
        evaluateJs("window.__igTv && window.__igTv.toggleMute();")
    }

    fun triggerLike() {
        evaluateJs("window.__igTv && window.__igTv.triggerLike();")
    }

    fun triggerSave() {
        evaluateJs("window.__igTv && window.__igTv.triggerSave();")
    }

    fun openComments() {
        evaluateJs("window.__igTv && window.__igTv.openComments();")
    }

    fun focusSearchInput() {
        evaluateJs("window.__igTv && window.__igTv.focusSearchInput();")
    }

    fun openOwnProfile() {
        evaluateJs("window.__igTv && window.__igTv.openOwnProfile();")
    }

    fun handleBackWithInputCheck(onNoInputFocused: () -> Unit) {
        val view = webView
        if (view == null) {
            onNoInputFocused()
            return
        }
        view.evaluateJavascript("Boolean(window.__igTv && window.__igTv.hasFocusedInput())") { result ->
            if (result == "true") {
                view.evaluateJavascript("window.__igTv && window.__igTv.blurActiveInput();", null)
            } else {
                onNoInputFocused()
            }
        }
    }

    fun dispatchTapAtFraction(xFraction: Float, yFraction: Float) {
        val view = webView ?: return
        if (view.width <= 0 || view.height <= 0) return
        val xPx = (xFraction.coerceIn(0f, 1f) * view.width)
        val yPx = (yFraction.coerceIn(0f, 1f) * view.height)
        val now = SystemClock.uptimeMillis()
        val down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, xPx, yPx, 0)
        val up = MotionEvent.obtain(now, now + 45L, MotionEvent.ACTION_UP, xPx, yPx, 0)
        view.dispatchTouchEvent(down)
        view.dispatchTouchEvent(up)
        down.recycle()
        up.recycle()
    }

    fun scrollBy(dxDp: Int, dyDp: Int) {
        val view = webView ?: return
        val density = view.resources.displayMetrics.density
        view.scrollBy((dxDp * density).roundToInt(), (dyDp * density).roundToInt())
    }

    fun clearMemoryCache() {
        webView?.clearCache(false)
    }

    fun flushCookies() {
        CookieManager.getInstance().flush()
    }

    private fun evaluateJs(script: String) {
        webView?.evaluateJavascript(script, null)
    }
}
