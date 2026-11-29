package com.ig.tv.ui.overlay

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.ig.tv.ui.QrPrompt
import com.ig.tv.ui.theme.InstagramTvTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class QrCodeDialogTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun qrCodeDialogDisplaysPromptAndDismisses() {
        var dismissed = false
        composeTestRule.setContent {
            InstagramTvTheme {
                QrCodeDialog(
                    prompt = QrPrompt(
                        title = "Open or Share on Phone",
                        subtitle = "Scan with phone",
                        url = "https://www.instagram.com/reels/123"
                    ),
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Open or Share on Phone").assertIsDisplayed()
        composeTestRule.onNodeWithText("https://www.instagram.com/reels/123").assertIsDisplayed()
        composeTestRule.onNodeWithText("Close").performClick()

        assertTrue(dismissed)
    }
}
