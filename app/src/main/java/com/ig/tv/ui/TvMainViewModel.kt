package com.ig.tv.ui

import androidx.lifecycle.ViewModel
import com.ig.tv.webview.InstagramNavigationPolicy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class QrPrompt(
    val title: String,
    val subtitle: String,
    val url: String
)

data class TvUiState(
    val selectedSection: TvSection = TvSection.HOME,
    val interactionMode: TvInteractionMode = TvInteractionMode.FEED,
    val lastContentMode: TvInteractionMode = TvInteractionMode.FEED,
    val currentUrl: String = InstagramNavigationPolicy.ENTRY_URL,
    val userAgentMode: UserAgentMode = UserAgentMode.DESKTOP,
    val canGoBack: Boolean = false,
    val isLoading: Boolean = true,
    val isHudVisible: Boolean = false,
    val isFullscreenVideo: Boolean = false,
    val isVideoPlaying: Boolean = false,
    val isMuted: Boolean = false,
    val cursorXFraction: Float = 0.5f,
    val cursorYFraction: Float = 0.5f,
    val webViewGeneration: Int = 0,
    val qrPrompt: QrPrompt? = null,
    val statusBanner: String? = null
)

class TvMainViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(TvUiState())
    val uiState: StateFlow<TvUiState> = _uiState.asStateFlow()

    fun selectSection(section: TvSection) {
        val inferred = InstagramNavigationPolicy.inferModeFromUrl(section.url)
        _uiState.update { state ->
            val targetMode = if (state.interactionMode == TvInteractionMode.CURSOR) {
                TvInteractionMode.CURSOR
            } else {
                inferred
            }
            state.copy(
                selectedSection = section,
                interactionMode = targetMode,
                lastContentMode = inferred,
                currentUrl = section.url,
                isHudVisible = false
            )
        }
    }

    fun onRouteChanged(url: String, reportedMode: String) {
        val inferred = when (reportedMode.uppercase()) {
            "REELS" -> TvInteractionMode.REELS
            "STORIES" -> TvInteractionMode.STORIES
            "MESSAGES" -> TvInteractionMode.MESSAGES
            "EXPLORE" -> TvInteractionMode.EXPLORE
            else -> InstagramNavigationPolicy.inferModeFromUrl(url)
        }
        val matchedSection = when (inferred) {
            TvInteractionMode.REELS -> TvSection.REELS
            TvInteractionMode.EXPLORE -> TvSection.EXPLORE
            TvInteractionMode.MESSAGES -> TvSection.MESSAGES
            else -> _uiState.value.selectedSection
        }
        _uiState.update { state ->
            state.copy(
                currentUrl = url,
                selectedSection = matchedSection,
                lastContentMode = inferred,
                interactionMode = if (state.interactionMode == TvInteractionMode.CURSOR) {
                    TvInteractionMode.CURSOR
                } else {
                    inferred
                }
            )
        }
    }

    fun onPageLoadStateChanged(isLoading: Boolean, canGoBack: Boolean, url: String?) {
        _uiState.update { state ->
            state.copy(
                isLoading = isLoading,
                canGoBack = canGoBack,
                currentUrl = url ?: state.currentUrl
            )
        }
    }

    fun onMediaStateChanged(isPlaying: Boolean, isMuted: Boolean) {
        _uiState.update { it.copy(isVideoPlaying = isPlaying, isMuted = isMuted) }
    }

    fun toggleCursorMode() {
        _uiState.update { state ->
            if (state.interactionMode == TvInteractionMode.CURSOR) {
                state.copy(
                    interactionMode = state.lastContentMode,
                    statusBanner = "D-Pad Spatial Mode"
                )
            } else {
                state.copy(
                    interactionMode = TvInteractionMode.CURSOR,
                    isHudVisible = false,
                    statusBanner = "Air-Mouse Cursor Enabled"
                )
            }
        }
    }

    fun exitCursorMode() {
        _uiState.update { state ->
            if (state.interactionMode == TvInteractionMode.CURSOR) {
                state.copy(
                    interactionMode = state.lastContentMode,
                    statusBanner = "D-Pad Spatial Mode"
                )
            } else {
                state
            }
        }
    }

    fun moveCursor(deltaXFraction: Float, deltaYFraction: Float) {
        _uiState.update { state ->
            state.copy(
                cursorXFraction = (state.cursorXFraction + deltaXFraction).coerceIn(0.02f, 0.98f),
                cursorYFraction = (state.cursorYFraction + deltaYFraction).coerceIn(0.02f, 0.98f)
            )
        }
    }

    fun toggleHud() {
        _uiState.update { it.copy(isHudVisible = !it.isHudVisible) }
    }

    fun dismissHud() {
        _uiState.update { it.copy(isHudVisible = false) }
    }

    fun toggleUserAgentMode() {
        _uiState.update { state ->
            val next = if (state.userAgentMode == UserAgentMode.DESKTOP) {
                UserAgentMode.MOBILE
            } else {
                UserAgentMode.DESKTOP
            }
            state.copy(
                userAgentMode = next,
                statusBanner = "Switched to ${next.label}"
            )
        }
    }

    fun setFullscreenVideo(fullscreen: Boolean) {
        _uiState.update { it.copy(isFullscreenVideo = fullscreen) }
    }

    fun showShareQrForCurrentPage() {
        val url = _uiState.value.currentUrl
        _uiState.update {
            it.copy(
                qrPrompt = QrPrompt(
                    title = "Open or Share on Phone",
                    subtitle = "Scan with your phone camera to view, share, or handle sign-in / calling on mobile.",
                    url = url
                ),
                isHudVisible = false
            )
        }
    }

    fun showExternalUrlQr(externalUrl: String) {
        _uiState.update {
            it.copy(
                qrPrompt = QrPrompt(
                    title = "External Link Handoff",
                    subtitle = "Android TV restricts external web browsing. Scan this QR code on your phone to open:",
                    url = externalUrl
                )
            )
        }
    }

    fun dismissQrPrompt() {
        _uiState.update { it.copy(qrPrompt = null) }
    }

    fun showStatus(message: String?) {
        _uiState.update { it.copy(statusBanner = message) }
    }

    fun onWebViewRendererCrashed(lastUrl: String) {
        val safeUrl = if (InstagramNavigationPolicy.isAllowedHttpsUrl(lastUrl)) {
            lastUrl
        } else {
            InstagramNavigationPolicy.ENTRY_URL
        }
        _uiState.update {
            it.copy(
                currentUrl = safeUrl,
                webViewGeneration = it.webViewGeneration + 1,
                isFullscreenVideo = false,
                statusBanner = "Recovered TV browser session"
            )
        }
    }
}
