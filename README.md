# Instagram TV (Android TV / Google TV)

Standalone Jetpack Compose for TV + hardened Chromium `WebView` client delivering the `instagram.com` experience (Feed, Stories, Reels, Explore, Search, Direct Messages, Notifications, Profile) optimized for a 10-foot display and TV remote.

## Remote Control Map

- **D-Pad Left (from content):** Open TV Sidebar rail (or step previous Story in Stories mode)
- **D-Pad Right:** Close Sidebar to content · Advance Story/Carousel · Open TV Quick Actions HUD in Reels/Messages/Explore
- **D-Pad Up / Down:** Step through Feed posts, Reels, or DM conversations
- **OK / Center / Enter:** Open focused item, play/pause active video, or tap at pointer in Air-Mouse mode
- **Menu / Guide:** Toggle TV Quick Actions HUD (`Play/Pause`, `Mute`, `Like`, `Comments`, `Save`, `Share QR`, `Cursor`, `Desktop/Mobile UA`, `Reload`)
- **Media Keys (`Play/Pause`, `Next`, `Prev`, `Channel +/-`):** Play/pause and step posts/Reels directly
- **Back:** Blur active DM/Search text input -> WebView `goBack()` -> focus Sidebar -> exit app

## Voice & Video Calls (VC) Note

- Runtime `CAMERA` and `RECORD_AUDIO` permissions plus origin-verified `WebChromeClient.onPermissionRequest` are wired for `https://*.instagram.com` along with a Desktop Chrome User-Agent.
- Calling availability depends on Instagram's live web rollout and whether your Android TV box/TV has a connected USB webcam/microphone. Use **Share QR** anytime to hand off a thread or post to your phone.

## Build & Verify

Open the repository root in Android Studio (JDK 17+, Android SDK 37.2, Gradle 9.6+ / AGP 9.5.3) or build via Gradle:

```bash
gradle testDebugUnitTest
gradle assembleDebug
gradle assembleRelease
```

Or use the included [GitHub Actions CI workflow](.github/workflows/android-ci.yml), which automatically runs `testDebugUnitTest` and builds, signs, verifies, and uploads both `app-debug.apk` and `app-release.apk` as workflow artifacts on every push and pull request. By default CI signs release APKs with a fresh ephemeral keystore (so updating on TV requires uninstalling an earlier ephemeral build unless you configure `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD` repository secrets).
