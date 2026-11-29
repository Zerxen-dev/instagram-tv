package com.ig.tv.ui.overlay

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import kotlin.math.roundToInt

@Composable
fun AirMouseOverlay(
    cursorXFraction: Float,
    cursorYFraction: Float,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val cursorRadiusPx = with(density) { 14.dp.toPx() }

        val targetX = (cursorXFraction * widthPx - cursorRadiusPx).roundToInt()
        val targetY = (cursorYFraction * heightPx - cursorRadiusPx).roundToInt()

        Canvas(
            modifier = Modifier
                .offset { IntOffset(targetX, targetY) }
                .size(28.dp)
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = Color(0x55E1306C),
                radius = size.minDimension / 2f
            )
            drawCircle(
                color = Color.White,
                radius = size.minDimension / 2f - 2f,
                style = Stroke(width = 3.5f)
            )
            drawCircle(
                color = Color(0xFFE1306C),
                radius = 4.5f,
                center = center
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(horizontal = 48.dp, vertical = 27.dp)
                .background(Color(0xCC16161E), RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Air-Mouse: D-Pad Move • OK Tap • Back Exit",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
        }
    }
}
