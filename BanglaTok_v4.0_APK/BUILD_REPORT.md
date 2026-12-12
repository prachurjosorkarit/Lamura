# BanglaTok v4.0 Build Report

- **App Name:** BanglaTok
- **Version:** `4.0` (`versionCode = 9`)
- **Application ID:** `com.lumora.social`
- **APK File:** `BanglaTok_v4.0_APK/BanglaTok-v4.0.apk`
- **APK Size:** 35 MB
- **SHA-256:** `8f9b598744d6cca1a5f95ca47e3edd774a58aea18bbe365c7addaee53d68e3d3`

## Verified Integrations & Checks
- **Gradle Compile & APK Assembly:** Passed (`compile_applet` + `:app:assembleDebug`)
- **Firebase Auth & Cloud Firestore:** Provisioned on `gen-lang-client-0693391926` with Google Sign-In (`CredentialManager`) and custom database `ai-studio-android-lumora-3afb6522-3a6a-44d3-a98f-983981a3c2e1`
- **Firestore Security Rules:** Verified against local Firestore emulator (`3/3` test suites passed) and deployed via `DeployRules`
- **Firebase AI Logic & App Check:** Provisioned and configured (`gemini-4-hydrogen` with `gemini-3.5-flash-lite` failover) for AI Caption Generator, AI Chat Reply Coach, and 1-Tap Bangla/English Comment & Message Translation

## Highlights in v4.0
- Minimal Spring Pop-In Splash Screen & Shimmer Logo
- Floating Frosted-Glass Bottom Navigation Dock & 5 Accent Themes (including AMOLED Pure Black)
- Full Bangla & English Language Toggle, Clean Mode, Double-Tap Neon Heart Burst, Playback Speed (`0.5x–2x`), Animated Audio Wave, Sound Discovery Sheet, and Save to Collections
- Interactive Story Viewer & Creator with Poll Stickers, Emoji Slider, Music Badge, and 24h Mood Notes
- Explore Studio with Weekly Hashtag Challenges, Trending Sounds, Creator Leaderboard, and Creator Level Badges
- Create Studio Pro with Gallery Picker, Live Color Filters (`Original`, `Cinema`, `Neon`, `Warm`, `B&W`), Bangla Text Sticker Overlay, Cloud Drafts, and AI Viral Caption & Hashtag Generator
- Chat Studio with Synced Gallery Wallpapers, Auto Photo Palette Bubble Matching, Blur & Dimness Sliders, 4 Bubble Styles, Pinned Messages, Starred Vault, Daily Chat Streaks, Quick Reply Chips, Interactive Polls, Vanish Mode, AI Reply Coach, and AI Translate
- Profile Studio with Cover Banners, Voice Bio, Highlights, Creator Analytics Bar Chart, Watch History, Collections, and Drafts
