# APK

Prebuilt APK is attached to the **[Releases](../../releases)** page.

## Latest

**[v2.2.1 — Derailment Preview APK](https://github.com/abhisheksemwal-maker/Wiom_CSP_netbox-setup-happy-flow-and-side-flows/releases/tag/v2.2.1-derailment-preview)** (~99 MB)

Includes happy flow + Phase 8 derailment parity (S26 countdown, S28 OOR copy, S29 sheet, S29b Recheck, Trust Line, debug seeding).

## Install

```bash
adb install app-mock-debug.apk
adb shell am start -n com.wiom.csp.staging/.MainActivity
```

If a prior `com.wiom.csp` (prod) install exists, uninstall it first:

```bash
adb uninstall com.wiom.csp
```

## Flavor

This is the `mock` flavor — package `com.wiom.csp.staging` — ships with the NetBox Setup Control Panel and `DebugDerailmentController`. Release / production flavors do not expose those surfaces.

## Building from source

Only needed if you want to patch the code. See [`../BUILD.md`](../BUILD.md).
