package com.ig.tv.webview

import com.ig.tv.ui.TvInteractionMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InstagramNavigationPolicyTest {

    @Test
    fun allowedInstagramAndMetaHostsReturnTrue() {
        assertTrue(InstagramNavigationPolicy.isAllowedHttpsUrl("https://www.instagram.com/"))
        assertTrue(InstagramNavigationPolicy.isAllowedHttpsUrl("https://instagram.com/reels/abc/"))
        assertTrue(InstagramNavigationPolicy.isAllowedHttpsUrl("https://l.instagram.com/?u=test"))
        assertTrue(InstagramNavigationPolicy.isAllowedHttpsUrl("https://www.facebook.com/login"))
        assertTrue(InstagramNavigationPolicy.isAllowedHttpsUrl("https://scontent.cdninstagram.com/v/media.mp4"))
        assertTrue(InstagramNavigationPolicy.isAllowedHttpsUrl("https://video.fbcdn.net/v/stream"))
    }

    @Test
    fun insecureSchemesAndExternalHostsAreRejected() {
        assertFalse(InstagramNavigationPolicy.isAllowedHttpsUrl("http://www.instagram.com/"))
        assertFalse(InstagramNavigationPolicy.isAllowedHttpsUrl("https://instagram.com.evil.com/"))
        assertFalse(InstagramNavigationPolicy.isAllowedHttpsUrl("https://evil-instagram.com/"))
        assertFalse(InstagramNavigationPolicy.isAllowedHttpsUrl("https://example.com/"))
        assertFalse(InstagramNavigationPolicy.isAllowedHttpsUrl("javascript:alert(1)"))
        assertFalse(InstagramNavigationPolicy.isAllowedHttpsUrl("file:///etc/passwd"))
        assertFalse(InstagramNavigationPolicy.isAllowedHttpsUrl("intent://scan/#Intent;end"))
        assertFalse(InstagramNavigationPolicy.isAllowedHttpsUrl(""))
        assertFalse(InstagramNavigationPolicy.isAllowedHttpsUrl(null))
    }

    @Test
    fun inferModeFromUrlMapsInstagramRoutes() {
        assertEquals(TvInteractionMode.FEED, InstagramNavigationPolicy.inferModeFromUrl("https://www.instagram.com/"))
        assertEquals(TvInteractionMode.REELS, InstagramNavigationPolicy.inferModeFromUrl("https://www.instagram.com/reels/123"))
        assertEquals(TvInteractionMode.REELS, InstagramNavigationPolicy.inferModeFromUrl("https://www.instagram.com/reel/xyz/"))
        assertEquals(TvInteractionMode.STORIES, InstagramNavigationPolicy.inferModeFromUrl("https://www.instagram.com/stories/user/1"))
        assertEquals(TvInteractionMode.MESSAGES, InstagramNavigationPolicy.inferModeFromUrl("https://www.instagram.com/direct/inbox/"))
        assertEquals(TvInteractionMode.EXPLORE, InstagramNavigationPolicy.inferModeFromUrl("https://www.instagram.com/explore/"))
    }
}
