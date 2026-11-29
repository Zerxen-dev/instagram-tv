package com.ig.tv.ui.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Text
import com.ig.tv.ui.TvInteractionMode
import com.ig.tv.ui.UserAgentMode

@Composable
fun FloatingActionsHud(
    interactionMode: TvInteractionMode,
    userAgentMode: UserAgentMode,
    isPlaying: Boolean,
    isMuted: Boolean,
    onPlayPause: () -> Unit,
    onToggleMute: () -> Unit,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onSave: () -> Unit,
    onShareQr: () -> Unit,
    onToggleCursor: () -> Unit,
    onToggleUserAgent: () -> Unit,
    onReload: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val firstActionFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        firstActionFocus.requestFocus()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x66000000))
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp &&
                    (event.key == Key.Back || event.key == Key.Escape)
                ) {
                    onDismiss()
                    true
                } else {
                    false
                }
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 48.dp, vertical = 27.dp),
            shape = RoundedCornerShape(18.dp),
            colors = SurfaceDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "TV Quick Actions (${interactionMode.displayName})",
                    style = MaterialTheme.typography.titleMedium
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    item {
                        HudActionButton(
                            label = if (isPlaying) "Pause" else "Play",
                            icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            onClick = onPlayPause,
                            modifier = Modifier.focusRequester(firstActionFocus)
                        )
                    }
                    item {
                        HudActionButton(
                            label = if (isMuted) "Unmute" else "Mute",
                            icon = if (isMuted) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            onClick = onToggleMute
                        )
                    }
                    item {
                        HudActionButton(
                            label = "Like",
                            icon = Icons.Rounded.Favorite,
                            onClick = onLike
                        )
                    }
                    item {
                        HudActionButton(
                            label = "Comments",
                            icon = Icons.AutoMirrored.Rounded.Comment,
                            onClick = onComment
                        )
                    }
                    item {
                        HudActionButton(
                            label = "Save",
                            icon = Icons.Rounded.Bookmark,
                            onClick = onSave
                        )
                    }
                    item {
                        HudActionButton(
                            label = "Share QR",
                            icon = Icons.Rounded.QrCode2,
                            onClick = onShareQr
                        )
                    }
                    item {
                        HudActionButton(
                            label = "Cursor",
                            icon = Icons.Rounded.Mouse,
                            onClick = onToggleCursor
                        )
                    }
                    item {
                        HudActionButton(
                            label = userAgentMode.label,
                            icon = if (userAgentMode == UserAgentMode.DESKTOP) {
                                Icons.Rounded.DesktopWindows
                            } else {
                                Icons.Rounded.PhoneAndroid
                            },
                            onClick = onToggleUserAgent
                        )
                    }
                    item {
                        HudActionButton(
                            label = "Reload",
                            icon = Icons.Rounded.Refresh,
                            onClick = onReload
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HudActionButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
    ) {
        Icon(imageVector = icon, contentDescription = label)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label)
    }
}
