package com.ig.tv.ui.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QrCodeGeneratorTest {

    @Test
    fun validUrlProducesSquareQrMatrix() {
        val matrix = encodeQrMatrix("https://www.instagram.com/reels/", sizePx = 128)
        assertNotNull(matrix)
        assertEquals(128, matrix!!.size)
        assertEquals(128 * 128, matrix.bits.size)
        assertTrue(matrix.bits.any { it })
    }

    @Test
    fun blankOrNonPositiveSizeReturnsNull() {
        assertNull(encodeQrMatrix("   ", sizePx = 128))
        assertNull(encodeQrMatrix("https://www.instagram.com/", sizePx = 0))
    }
}
