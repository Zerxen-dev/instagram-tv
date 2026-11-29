package com.ig.tv.webview

import com.ig.tv.ui.TvInteractionMode
import java.net.URI
import java.util.Locale

/**
 * Enforces strict HTTPS origin allowlisting and derives TV interaction modes from Instagram URLs.
 */
object InstagramNavigationPolicy {

    const val ENTRY_URL = "https://www.instagram.com/"

    private val ALLOWED_HOST_SUFFIXES = listOf(
        "instagram.com",
        "facebook.com",
        "fb.com",
        "cdninstagram.com",
        "fbcdn.net",
        "meta.com"
    )

    /**
     * Returns true only for HTTPS URLs whose host exactly matches or is a subdomain of an
     * allowlisted Meta/Instagram host. External links are diverted to the QR handoff dialog.
     */
    fun isAllowedHttpsUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val uri = try {
            URI(url.trim())
        } catch (_: Exception) {
            return false
        }
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return false
        if (scheme != "https") return false
        val host = uri.host?.lowercase(Locale.ROOT)?.trimEnd('.') ?: return false
        if (host.isBlank()) return false

        return ALLOWED_HOST_SUFFIXES.any { suffix ->
            host == suffix || host.endsWith(".$suffix")
        }
    }

    /**
     * Maps an Instagram URL path to the matching TV D-pad interaction mode.
     */
    fun inferModeFromUrl(url: String?): TvInteractionMode {
        if (url.isNullOrBlank()) return TvInteractionMode.FEED
        val path = try {
            URI(url.trim()).path?.lowercase(Locale.ROOT) ?: "/"
        } catch (_: Exception) {
            "/"
        }
        return when {
            path.startsWith("/reel") -> TvInteractionMode.REELS
            path.startsWith("/stories") -> TvInteractionMode.STORIES
            path.startsWith("/direct") -> TvInteractionMode.MESSAGES
            path.startsWith("/explore") -> TvInteractionMode.EXPLORE
            else -> TvInteractionMode.FEED
        }
    }
}
