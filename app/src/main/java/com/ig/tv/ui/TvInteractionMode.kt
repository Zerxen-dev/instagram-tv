package com.ig.tv.ui

/**
 * Primary Instagram destinations accessible from the TV navigation drawer.
 */
enum class TvSection(
    val label: String,
    val url: String
) {
    HOME("Home", "https://www.instagram.com/"),
    REELS("Reels", "https://www.instagram.com/reels/"),
    EXPLORE("Explore", "https://www.instagram.com/explore/"),
    SEARCH("Search", "https://www.instagram.com/explore/search/"),
    MESSAGES("Messages", "https://www.instagram.com/direct/inbox/"),
    NOTIFICATIONS("Activity", "https://www.instagram.com/accounts/activity/"),
    PROFILE("Profile", "https://www.instagram.com/accounts/edit/")
}

/**
 * Current remote-control interaction mode driving D-pad behavior.
 */
enum class TvInteractionMode(val displayName: String) {
    FEED("Feed"),
    REELS("Reels Theater"),
    STORIES("Stories"),
    EXPLORE("Explore"),
    MESSAGES("Direct & Calls"),
    CURSOR("Air-Mouse")
}

/**
 * User-Agent profile toggle. Desktop mode exposes full DM inbox and WebRTC support where rolled out.
 */
enum class UserAgentMode(val label: String) {
    DESKTOP("Desktop TV"),
    MOBILE("Mobile Layout")
}
