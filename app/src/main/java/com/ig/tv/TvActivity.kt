package com.ig.tv

import android.Manifest
import android.content.ComponentCallbacks2
import android.content.Intent
import android.content.pm.PackageManager
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ig.tv.ui.TvAppShell
import com.ig.tv.ui.TvMainViewModel
import com.ig.tv.ui.theme.InstagramTvTheme
import com.ig.tv.webview.InstagramNavigationPolicy
import com.ig.tv.webview.InstagramWebController

class TvActivity : ComponentActivity() {

    private val viewModel: TvMainViewModel by viewModels()
    private val webController = InstagramWebController()

    private var pendingWebRtcRequest: PermissionRequest? = null
    private var pendingFilePathCallback: ValueCallback<Array<Uri>>? = null
    private var mediaSession: MediaSession? = null

    private val runtimePermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { _ ->
            val request = pendingWebRtcRequest ?: return@registerForActivityResult
            pendingWebRtcRequest = null
            resolveAndGrantWebRtcRequest(request)
        }

    private val fileChooserLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val callback = pendingFilePathCallback ?: return@registerForActivityResult
            pendingFilePathCallback = null
            val uris = WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
            callback.onReceiveValue(uris)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mediaSession = MediaSession(this, "InstagramTvMediaSession").apply {
            setPlaybackState(
                PlaybackState.Builder()
                    .setActions(
                        PlaybackState.ACTION_PLAY or
                            PlaybackState.ACTION_PAUSE or
                            PlaybackState.ACTION_PLAY_PAUSE or
                            PlaybackState.ACTION_SKIP_TO_NEXT or
                            PlaybackState.ACTION_SKIP_TO_PREVIOUS
                    )
                    .setState(PlaybackState.STATE_PLAYING, PlaybackState.PLAYBACK_POSITION_UNKNOWN, 1.0f)
                    .build()
            )
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() = webController.togglePlayPause()
                override fun onPause() = webController.togglePlayPause()
                override fun onSkipToNext() {
                    webController.stepDown(viewModel.uiState.value.lastContentMode)
                }
                override fun onSkipToPrevious() {
                    webController.stepUp(viewModel.uiState.value.lastContentMode)
                }
            })
            isActive = true
        }

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            InstagramTvTheme {
                TvAppShell(
                    uiState = uiState,
                    viewModel = viewModel,
                    webController = webController,
                    onWebRtcPermissionRequested = ::handleWebRtcPermissionRequest,
                    onShowFileChooser = ::handleFileChooser,
                    onExitApp = { finish() }
                )
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
                KeyEvent.KEYCODE_MEDIA_PLAY,
                KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                    webController.togglePlayPause()
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_NEXT -> {
                    webController.stepDown(viewModel.uiState.value.lastContentMode)
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                    webController.stepUp(viewModel.uiState.value.lastContentMode)
                    return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onPause() {
        super.onPause()
        webController.flushCookies()
    }

    override fun onStop() {
        super.onStop()
        webController.flushCookies()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
            webController.clearMemoryCache()
        }
    }

    override fun onDestroy() {
        pendingWebRtcRequest?.deny()
        pendingWebRtcRequest = null
        pendingFilePathCallback?.onReceiveValue(null)
        pendingFilePathCallback = null
        mediaSession?.release()
        mediaSession = null
        super.onDestroy()
    }

    private fun handleWebRtcPermissionRequest(request: PermissionRequest) {
        val origin = request.origin?.toString()
        if (!InstagramNavigationPolicy.isAllowedHttpsUrl(origin)) {
            request.deny()
            return
        }

        val neededAndroidPermissions = mutableListOf<String>()
        val resources = request.resources ?: emptyArray()
        if (PermissionRequest.RESOURCE_AUDIO_CAPTURE in resources &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            neededAndroidPermissions += Manifest.permission.RECORD_AUDIO
        }
        if (PermissionRequest.RESOURCE_VIDEO_CAPTURE in resources &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            neededAndroidPermissions += Manifest.permission.CAMERA
        }

        if (neededAndroidPermissions.isEmpty()) {
            resolveAndGrantWebRtcRequest(request)
        } else {
            pendingWebRtcRequest?.deny()
            pendingWebRtcRequest = request
            runtimePermissionLauncher.launch(neededAndroidPermissions.toTypedArray())
        }
    }

    private fun resolveAndGrantWebRtcRequest(request: PermissionRequest) {
        val grantedResources = mutableListOf<String>()
        val requested = request.resources ?: emptyArray()

        if (PermissionRequest.RESOURCE_AUDIO_CAPTURE in requested &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            grantedResources += PermissionRequest.RESOURCE_AUDIO_CAPTURE
        }
        if (PermissionRequest.RESOURCE_VIDEO_CAPTURE in requested &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            grantedResources += PermissionRequest.RESOURCE_VIDEO_CAPTURE
        }

        if (grantedResources.isNotEmpty()) {
            request.grant(grantedResources.toTypedArray())
        } else {
            request.deny()
            viewModel.showStatus("Camera/Mic permission required for calls (or scan QR for phone)")
        }
    }

    private fun handleFileChooser(
        filePathCallback: ValueCallback<Array<Uri>>,
        params: WebChromeClient.FileChooserParams?
    ): Boolean {
        pendingFilePathCallback?.onReceiveValue(null)
        pendingFilePathCallback = filePathCallback

        val chooserIntent: Intent = try {
            params?.createIntent() ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/* video/*"
            }
        } catch (_: Exception) {
            pendingFilePathCallback = null
            filePathCallback.onReceiveValue(null)
            return false
        }

        return try {
            fileChooserLauncher.launch(chooserIntent)
            true
        } catch (_: Exception) {
            pendingFilePathCallback = null
            filePathCallback.onReceiveValue(null)
            viewModel.showStatus("No media picker available on this TV")
            false
        }
    }
}
