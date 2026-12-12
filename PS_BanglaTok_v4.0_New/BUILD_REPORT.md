# BanglaTok v4.0 — Fresh Build Report (`PS_BanglaTok_v4.0_New`)

- **Folder:** `PS_BanglaTok_v4.0_New/`
- **App Name:** BanglaTok
- **Version:** `4.0` (`versionCode = 12`)
- **Application ID:** `com.lumora.social`
- **APK File:** `PS_BanglaTok_v4.0_New/BanglaTok-v4.0.apk` (35 MB)
- **SHA-256:** `b99b901ef4cd47f87b27afafd129fefe4345a4a5fc49bb326bb34719012d4683`
- **Signature Verification:** `apksigner verify` PASSED
- **Launcher Activity:** `com.example.MainActivity` (`ACTION_MAIN` / `CATEGORY_LAUNCHER`, `exported=true`)

## Fixes Included in This Fresh Build
- Raised `versionCode` to `12` so Android cleanly installs/upgrades over any previous BanglaTok APK.
- Switched base window theme to `android:Theme.Material.NoActionBar` for reliable startup rendering across all Android OEM devices.
- Made all Firestore document deserialization streams crash-proof against legacy v2/v3 documents.
- Guarded Firebase Auth cold-start initialization in `MainActivity` so the UI always displays cleanly on launch.
