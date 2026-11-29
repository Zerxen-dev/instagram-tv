package com.ig.tv.ui

import android.net.Uri
import android.view.View
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.tv.material3.DrawerValue
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.ModalNavigationDrawer
import androidx.tv.material3.NavigationDrawerItem
import androidx.tv.material3.Text
import androidx.tv.material3.rememberDrawerState
import com.ig.tv.ui.overlay.AirMouseOverlay
import com.ig.tv.ui.overlay.FloatingActionsHud
import com.ig.tv.ui.overlay.QrCodeDialog
import com.ig.tv.webview.InstagramWebController
import com.ig.tv.webview.InstagramWebViewHost
import kotlinx.coroutines.delay

@Composable
fun TvAppShell(
    uiState: TvUiState,
    viewModel: TvMainViewModel,
    webController: InstagramWebController,
    onWebRtcPermissionRequested: (PermissionRequest) -> Unit,
    onShowFileChooser: (
        filePathCallback: ValueCallback<Array<Uri>>,
        params: WebChromeClient.FileChooserParams?
    ) -> Boolean,
    onExitApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val drawerFocusRequester = remember { FocusRequester() }
    val contentFocusRequester = remember { FocusRequester() }
    var drawerHasFocus by remember { mutableStateOf(false) }

    val fullscreenContainer = remember(context) {
        FrameLayout(context).apply {
            setBackgroundColor(android.graphics.Color.BLACK)
            visibility = View.GONE
        }
    }

    LaunchedEffect(Unit) {
        drawerFocusRequester.requestFocus()
    }

    LaunchedEffect(uiState.statusBanner) {
        if (uiState.statusBanner != null) {
            delay(2800)
            viewModel.showStatus(null)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown &&
                    (event.key == Key.Menu || event.key == Key.Guide)
                ) {
                    viewModel.toggleHud()
                    true
                } else {
                    false
                }
            }
    ) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = { drawerValue ->
                val showLabels = drawerValue == DrawerValue.Open
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.surface)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 27.dp)
                        .onFocusChanged { drawerHasFocus = it.hasFocus }
                        .onPreviewKeyEvent { event ->
                            when {
                                event.type == KeyEventType.KeyUp &&
                                    (event.key == Key.Back || event.key == Key.Escape) -> {
                                    onExitApp()
                                    true
                                }
                                event.type == KeyEventType.KeyDown &&
                                    event.key == Key.DirectionRight -> {
                                    contentFocusRequester.requestFocus()
                                    true
                                }
                                else -> false
                            }
                        },
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TvSection.entries.forEachIndexed { index, section ->
                        NavigationDrawerItem(
                            selected = uiState.selectedSection == section &&
                                uiState.interactionMode != TvInteractionMode.CURSOR,
                            onClick = {
                                viewModel.selectSection(section)
                                if (section == TvSection.PROFILE) {
                                    webController.openOwnProfile()
                                } else {
                                    webController.loadUrl(section.url)
                                    if (section == TvSection.SEARCH) {
                                        webController.focusSearchInput()
                                    }
                                }
                                contentFocusRequester.requestFocus()
                            },
                            leadingContent = {
                                Icon(
                                    imageVector = sectionIcon(section),
                                    contentDescription = section.label
                                )
                            },
                            modifier = if (index == 0) {
                                Modifier.focusRequester(drawerFocusRequester)
                            } else {
                                Modifier
                            }
                        ) {
                            if (showLabels) {
                                Text(text = section.label)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    NavigationDrawerItem(
                        selected = uiState.interactionMode == TvInteractionMode.CURSOR,
                        onClick = {
                            viewModel.toggleCursorMode()
                            contentFocusRequester.requestFocus()
                        },
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Rounded.Mouse,
                                contentDescription = "Air-Mouse"
                            )
                        }
                    ) {
                        if (showLabels) {
                            Text(text = "Air-Mouse")
                        }
                    }

                    NavigationDrawerItem(
                        selected = uiState.isHudVisible,
                        onClick = {
                            viewModel.toggleHud()
                        },
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "TV Actions"
                            )
                        }
                    ) {
                        if (showLabels) {
                            Text(text = "TV Actions")
                        }
                    }

                    NavigationDrawerItem(
                        selected = false,
                        onClick = {
                            viewModel.showShareQrForCurrentPage()
                        },
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Rounded.QrCode2,
                                contentDescription = "Share QR"
                            )
                        }
                    ) {
                        if (showLabels) {
                            Text(text = "Share QR")
                        }
                    }
                }
            }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .focusRequester(contentFocusRequester)
                    .focusable()
                    .onPreviewKeyEvent { event ->
                        if (drawerHasFocus || uiState.qrPrompt != null || uiState.isHudVisible) {
                            return@onPreviewKeyEvent false
                        }
                        handleContentKeyEvent(
                            event = event,
                            uiState = uiState,
                            viewModel = viewModel,
                            webController = webController,
                            onFocusDrawer = { drawerFocusRequester.requestFocus() }
                        )
                    }
            ) {
                InstagramWebViewHost(
                    generation = uiState.webViewGeneration,
                    initialUrl = uiState.currentUrl,
                    userAgentMode = uiState.userAgentMode,
                    controller = webController,
                    fullscreenContainer = fullscreenContainer,
                    onRouteChanged = viewModel::onRouteChanged,
                    onMediaStateChanged = viewModel::onMediaStateChanged,
                    onPageLoadStateChanged = viewModel::onPageLoadStateChanged,
                    onExternalUrlRequested = viewModel::showExternalUrlQr,
                    onWebRtcPermissionRequested = onWebRtcPermissionRequested,
                    onOpenFileChooser = onShowFileChooser,
                    onFullscreenChanged = viewModel::setFullscreenVideo,
                    onRendererCrashed = viewModel::onWebViewRendererCrashed
                )

                if (uiState.interactionMode == TvInteractionMode.CURSOR) {
                    AirMouseOverlay(
                        cursorXFraction = uiState.cursorXFraction,
                        cursorYFraction = uiState.cursorYFraction
                    )
                }

                if (uiState.statusBanner != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 48.dp, vertical = 27.dp)
                            .background(Color(0xD916161E), RoundedCornerShape(10.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = uiState.statusBanner,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }
            }
        }

        if (uiState.isFullscreenVideo) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { fullscreenContainer }
            )
        }

        if (uiState.isHudVisible) {
            FloatingActionsHud(
                interactionMode = uiState.interactionMode,
                userAgentMode = uiState.userAgentMode,
                isPlaying = uiState.isVideoPlaying,
                isMuted = uiState.isMuted,
                onPlayPause = { webController.togglePlayPause() },
                onToggleMute = { webController.toggleMute() },
                onLike = { webController.triggerLike() },
                onComment = {
                    viewModel.dismissHud()
                    webController.openComments()
                },
                onSave = { webController.triggerSave() },
                onShareQr = { viewModel.showShareQrForCurrentPage() },
                onToggleCursor = {
                    viewModel.toggleCursorMode()
                    contentFocusRequester.requestFocus()
                },
                onToggleUserAgent = { viewModel.toggleUserAgentMode() },
                onReload = {
                    viewModel.dismissHud()
                    webController.reload()
                },
                onDismiss = {
                    viewModel.dismissHud()
                    contentFocusRequester.requestFocus()
                }
            )
        }

        if (uiState.qrPrompt != null) {
            QrCodeDialog(
                prompt = uiState.qrPrompt,
                onDismiss = {
                    viewModel.dismissQrPrompt()
                    contentFocusRequester.requestFocus()
                }
            )
        }
    }
}

private fun handleContentKeyEvent(
    event: androidx.compose.ui.input.key.KeyEvent,
    uiState: TvUiState,
    viewModel: TvMainViewModel,
    webController: InstagramWebController,
    onFocusDrawer: () -> Unit
): Boolean {
    if (event.type == KeyEventType.KeyUp &&
        (event.key == Key.Back || event.key == Key.Escape)
    ) {
        if (uiState.interactionMode == TvInteractionMode.CURSOR) {
            viewModel.exitCursorMode()
            return true
        }
        webController.handleBackWithInputCheck {
            if (!webController.goBackIfPossible()) {
                onFocusDrawer()
            }
        }
        return true
    }

    if (event.type != KeyEventType.KeyDown) return false

    // Media hardware remote keys apply across modes
    when (event.key) {
        Key.MediaPlayPause, Key.MediaPlay, Key.MediaPause -> {
            webController.togglePlayPause()
            return true
        }
        Key.MediaNext, Key.ChannelDown -> {
            webController.stepDown(uiState.lastContentMode)
            return true
        }
        Key.MediaPrevious, Key.ChannelUp -> {
            webController.stepUp(uiState.lastContentMode)
            return true
        }
        else -> Unit
    }

    if (uiState.interactionMode == TvInteractionMode.CURSOR) {
        val step = 0.032f
        return when (event.key) {
            Key.DirectionLeft -> {
                viewModel.moveCursor(-step, 0f)
                true
            }
            Key.DirectionRight -> {
                viewModel.moveCursor(step, 0f)
                true
            }
            Key.DirectionUp -> {
                if (uiState.cursorYFraction <= 0.14f) {
                    webController.scrollBy(0, -140)
                }
                viewModel.moveCursor(0f, -step)
                true
            }
            Key.DirectionDown -> {
                if (uiState.cursorYFraction >= 0.86f) {
                    webController.scrollBy(0, 140)
                }
                viewModel.moveCursor(0f, step)
                true
            }
            Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> {
                webController.dispatchTapAtFraction(
                    uiState.cursorXFraction,
                    uiState.cursorYFraction
                )
                true
            }
            else -> false
        }
    }

    return when (event.key) {
        Key.DirectionDown -> {
            webController.stepDown(uiState.interactionMode)
            true
        }
        Key.DirectionUp -> {
            webController.stepUp(uiState.interactionMode)
            true
        }
        Key.DirectionLeft -> {
            if (uiState.interactionMode == TvInteractionMode.STORIES) {
                webController.stepHorizontal(TvInteractionMode.STORIES, -1)
            } else {
                onFocusDrawer()
            }
            true
        }
        Key.DirectionRight -> {
            when (uiState.interactionMode) {
                TvInteractionMode.STORIES -> webController.stepHorizontal(TvInteractionMode.STORIES, 1)
                TvInteractionMode.FEED -> webController.stepHorizontal(TvInteractionMode.FEED, 1)
                TvInteractionMode.REELS -> viewModel.toggleHud()
                TvInteractionMode.MESSAGES, TvInteractionMode.EXPLORE -> viewModel.toggleHud()
                TvInteractionMode.CURSOR -> Unit
            }
            true
        }
        Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> {
            webController.activateFocusedOrTogglePlay()
            true
        }
        else -> false
    }
}

private fun sectionIcon(section: TvSection): ImageVector {
    return when (section) {
        TvSection.HOME -> Icons.Rounded.Home
        TvSection.REELS -> Icons.Rounded.PlayCircle
        TvSection.EXPLORE -> Icons.Rounded.Explore
        TvSection.SEARCH -> Icons.Rounded.Search
        TvSection.MESSAGES -> Icons.AutoMirrored.Rounded.Chat
        TvSection.NOTIFICATIONS -> Icons.Rounded.FavoriteBorder
        TvSection.PROFILE -> Icons.Rounded.Person
    }
}
