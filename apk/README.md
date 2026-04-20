# APK

Prebuilt APKs are attached to the **Releases** page on this repo (when available).

## Latest

Check the [Releases tab](../../releases) for the most recent `app-mock-debug.apk` artifact.

## Flavor = `mock`

Always download the `mock` flavor for design review — it ships with the NetBox Setup Control Panel and `DebugDerailmentController`. `staging` and `prod` flavors do **not** expose those surfaces.

## Install

```bash
adb install app-mock-debug.apk
adb shell am start -n com.wiom.csp.staging/.MainActivity
```

See [`../BUILD.md`](../BUILD.md) for full prerequisites + troubleshooting.

## Building from source

If no artifact is attached yet, or you want to build the latest `release-01`:

```bash
git clone https://github.com/wiom-tech/wiom-csp-app-apr09.git
cd wiom-csp-app-apr09
git checkout release-01
./gradlew :app:assembleMockDebug
# APK lands at app/build/outputs/apk/mock/debug/app-mock-debug.apk
```
