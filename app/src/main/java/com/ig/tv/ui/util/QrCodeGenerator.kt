package com.ig.tv.ui.util

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

data class QrMatrix(
    val size: Int,
    val bits: BooleanArray
)

/**
 * Encodes [content] into a raw square boolean matrix suitable for unit testing and rendering.
 */
fun encodeQrMatrix(content: String, sizePx: Int = 512): QrMatrix? {
    if (content.isBlank() || sizePx <= 0) return null
    val hints = mapOf(EncodeHintType.MARGIN to 1)
    val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
    val width = bitMatrix.width
    val height = bitMatrix.height
    val bits = BooleanArray(width * height)
    for (y in 0 until height) {
        val rowOffset = y * width
        for (x in 0 until width) {
            bits[rowOffset + x] = bitMatrix[x, y]
        }
    }
    return QrMatrix(size = width, bits = bits)
}

/**
 * Generates an on-device QR [ImageBitmap] without sending URLs or tokens to external web services.
 */
fun generateQrImageBitmap(content: String, sizePx: Int = 512): ImageBitmap? {
    val matrix = encodeQrMatrix(content, sizePx) ?: return null
    val size = matrix.size
    val pixels = IntArray(size * size) { index ->
        if (matrix.bits[index]) Color.BLACK else Color.WHITE
    }
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    bitmap.setPixels(pixels, 0, size, 0, 0, size, size)
    return bitmap.asImageBitmap()
}
