package com.ig.tv.ui

import com.ig.tv.webview.InstagramNavigationPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class TvMainViewModelTest {

    @Test
    fun selectSectionUpdatesUrlAndMode() {
        val vm = TvMainViewModel()
        vm.selectSection(TvSection.REELS)

        assertEquals(TvSection.REELS, vm.uiState.value.selectedSection)
        assertEquals(TvInteractionMode.REELS, vm.uiState.value.interactionMode)
        assertEquals("https://www.instagram.com/reels/", vm.uiState.value.currentUrl)
    }

    @Test
    fun cursorModeRestoresLastContentModeOnExit() {
        val vm = TvMainViewModel()
        vm.selectSection(TvSection.MESSAGES)
        vm.toggleCursorMode()
        assertEquals(TvInteractionMode.CURSOR, vm.uiState.value.interactionMode)

        vm.exitCursorMode()
        assertEquals(TvInteractionMode.MESSAGES, vm.uiState.value.interactionMode)
    }

    @Test
    fun moveCursorClampsToScreenSafeBounds() {
        val vm = TvMainViewModel()
        vm.moveCursor(-5f, 5f)
        assertEquals(0.02f, vm.uiState.value.cursorXFraction, 0.0001f)
        assertEquals(0.98f, vm.uiState.value.cursorYFraction, 0.0001f)
    }

    @Test
    fun externalUrlTriggersQrPrompt() {
        val vm = TvMainViewModel()
        vm.showExternalUrlQr("https://example.org/link")

        val prompt = vm.uiState.value.qrPrompt
        assertNotNull(prompt)
        assertEquals("https://example.org/link", prompt?.url)

        vm.dismissQrPrompt()
        assertNull(vm.uiState.value.qrPrompt)
    }

    @Test
    fun rendererCrashIncrementsGenerationAndSanitizesUrl() {
        val vm = TvMainViewModel()
        vm.onWebViewRendererCrashed("https://evil.example/hijack")

        assertEquals(1, vm.uiState.value.webViewGeneration)
        assertEquals(InstagramNavigationPolicy.ENTRY_URL, vm.uiState.value.currentUrl)
    }
}
