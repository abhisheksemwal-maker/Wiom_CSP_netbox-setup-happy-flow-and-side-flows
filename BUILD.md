# Build Instructions

**Most reviewers don't need to build from source.** A prebuilt mock-debug APK is attached to this repo's [Releases](../../releases) page — download it and jump to §3 Install.

This doc is for engineers who want to patch the code and build a fresh APK.

## Prerequisites

| Tool | Version | Notes |
|------|---------|-------|
| JDK | 17 | OpenJDK or Temurin |
| Android Studio | Hedgehog (2023.1.1) or newer | Optional — CLI works too |
| Android SDK | API 34 compileSdk, API 24 minSdk | Accept licences via `sdkmanager --licenses` |
| Git | any recent | |
| `adb` | SDK platform-tools | Needed for install |

## 1 · Clone upstream

```bash
git clone https://github.com/wiom-tech/wiom-csp-app-apr09.git
cd wiom-csp-app-apr09
git checkout release-01
```

**Access note:** `wiom-tech` is a private org. Ask DevOps for read access if your `git clone` 404s.

## 2 · Build the mock-debug APK

```bash
./gradlew :app:assembleMockDebug
```

Output: `app/build/outputs/apk/mock/debug/app-mock-debug.apk` (~100 MB).

### Flavor reference

| Flavor | Package | Backend | Use for |
|--------|---------|---------|---------|
| `mock` | `com.wiom.csp.staging` | in-app mocks + `DebugDerailmentController` | **Design review + PM walkthrough** |
| `staging` | `com.wiom.csp.staging` | staging backend | Engineering UAT |
| `prod` | `com.wiom.csp` | production backend | Do not install on design devices |

Always pick **`mock`** for the control-panel walkthrough — `staging` and `prod` don't expose the debug panel or derailment seeds.

## 3 · Install on device

```bash
adb devices                                      # confirm device is listed
adb uninstall com.wiom.csp.staging 2>/dev/null   # optional, clean slate
adb install app/build/outputs/apk/mock/debug/app-mock-debug.apk
adb shell am start -n com.wiom.csp.staging/.MainActivity
```

## 4 · Open the debug control panel

Inside the app, from Home look for the **"NetBox Setup — Control Panel"** entry. This is a debug-build-only surface; release builds don't render it.

## 5 · Simulating without rebuilding

- **Reset between runs:** Control Panel → "🗑 Reset wizard state"
- **Skip to screen N:** Control Panel → tap the labelled button
- **Derailment walk:** Control Panel → "▶ Walk derailment flow" (pink button)

## 6 · Troubleshooting

| Symptom | Fix |
|---------|-----|
| `Failed to resolve: ...` during Gradle sync | Check `~/.gradle/gradle.properties` for `GITHUB_USERNAME` + `GITHUB_TOKEN` (needed for wiom-tech Maven packages) |
| APK installs but app crashes on launch | Uninstall `com.wiom.csp` (prod) first — same signing key collision with `com.wiom.csp.staging` |
| Control panel not visible | You built `stagingDebug` or `prodDebug` instead of `mockDebug`. Rebuild with `:app:assembleMockDebug`. |
| Debug derailment button doesn't change behaviour | Reset wizard state first, then re-tap the derailment button |

## 7 · Prebuilt APK

If you don't want to build from source, an artifact is attached to the latest tag on this repo's **Releases** page (when available). See [`apk/README.md`](./apk/README.md).
