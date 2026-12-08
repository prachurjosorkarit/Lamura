# BanglaTok v2.3 — Release Build Report

## Package Details
- **App Name:** BanglaTok
- **Version:** `2.3` (`versionCode = 5`)
- **APK File Path:** `BanglaTok_Release_v2.3/BanglaTok-v2.3.apk`
- **APK Size:** `39 MB`
- **SHA-256 Checksum:** `2a8114668bf5e369e4c1d6eed135e5275ae4670ddda67993ab102b69f7280b74`
- **Build Type:** Signed Debug APK (`:app:assembleDebug`)
- **Developer:** Prachurjo Sorkar Porosh (`prachurjosorkarporosh@gmail.com`)

## Verification Summary
- **Kotlin & Compose Build:** Passed (`compile_applet` + `./gradlew :app:assembleDebug`)
- **Firestore Security Rules:** Verified against local emulator (12/12 tests passed) and deployed
- **Auth & Security Audit:** Verified Credential Manager Google Sign-In, zero anonymous/hardcoded credentials, and Play-compliant in-app update handoff (`Intent.ACTION_VIEW`)

## What's New in v2.3
- **Frameless Animated BanglaTok Crest:** Transparent vector crest with smooth pulse/shimmer motion across headers, splash, and auth; all legacy branding removed.
- **Splash & Ultra-Premium Auth Screen:** Splash footer branded `BanglaTok` / `By Prachurjo`, plus a glassmorphic `#080811` authentication experience with neon purple (`#A855F7`) & electric blue (`#3987FF`) accents, Noto Sans Bengali tagline `"তোমার ভিডিও, তোমার গল্প।"`, and fluid Welcome / Login / Signup views.
- **Full-Bleed Profile Cover Studio:** Edge-to-edge top cover banner with overlapping avatar, gradient/photo cover editor, lightbox viewer, and pull-to-refresh.
- **Messenger-Grade Chats & Rooms:** Redesigned Chats hub with Active Now, Stories & Notes rail, 4 filter pills, layered frosted-glass chat room with collapsible smart composer, and 8 selectable chat themes.
- **Cinematic Discover Video Spotlights & Pull-to-Refresh:** Full-width video spotlight carousel on Discover plus pull-to-refresh on Home, Discover, Profile, Chats, and Notifications.
- **Background Notifications & Custom Status Icon:** Monochrome `ic_stat_banglatok` status-bar icon with 15-minute WorkManager background notification sync.
- **Rebuilt iOS-Style Grouped Settings & Developer Card:** Instant toggles for theme, playback, notifications, privacy, real cache clearing, in-app update checks, and the Prachurjo Sorkar Porosh Developer Info card.

## Download & Distribution
- Locate `BanglaTok_Release_v2.3/BanglaTok-v2.3.apk` in the project file explorer, or export the APK/AAB directly from the AI Studio Settings menu (or GitHub Actions workflow `.github/workflows/build-apk.yml`).
