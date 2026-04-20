# Product Manager Guide

A ~20-minute walkthrough to get oriented.

## 1 · Read in this order

1. [`docs/decisions/key-decisions.md`](./docs/decisions/key-decisions.md) — *why* the redesign looks the way it does (10 min).
2. [`docs/state-machines/install-state-machine.md`](./docs/state-machines/install-state-machine.md) — the state→banner→CTA contract (5 min).
3. [`docs/specs/Install_Flow_Visual_Spec_v2.2.0.md`](./docs/specs/Install_Flow_Visual_Spec_v2.2.0.md) — screen-by-screen spec. Use §Table of Contents; don't read linearly.
4. [`docs/specs/Derailment_Addendum_v2.2.1.md`](./docs/specs/Derailment_Addendum_v2.2.1.md) — Phase 8 side-flow parity against Flutter. Read before tapping the "Walk derailment flow" button on device (5 min).

## 2 · Install the APK

No source clone needed. A prebuilt `app-mock-debug.apk` is attached to the repo's [Releases](../../releases) page.

```bash
# Download app-mock-debug.apk from the latest Release, then:
adb install app-mock-debug.apk
adb shell am start -n com.wiom.csp.staging/.MainActivity
```

If a prior `com.wiom.csp` (prod) install exists, uninstall it first:

```bash
adb uninstall com.wiom.csp
```

App package on device: `com.wiom.csp.staging` (v1.5.1-mock). If you want to rebuild the APK yourself, see [`BUILD.md`](./BUILD.md).

## 3 · Simulate on device

The mock build has a **NetBox Setup Control Panel** — bypass real backend state and jump to any screen.

### 3a. Open the control panel
1. Launch the app → sign in (any mock credentials work)
2. Navigate to Home → find the **"NetBox Setup — Control Panel"** entry (debug-only, visible in mock builds)
3. You land on a grid of all 31 screens grouped by phase

### 3b. Walk the happy flow
Tap screens in order:
```
S03 PayG Acceptance → S04 Transfer Info → S04b Arrival Confirm
→ S05 Selfie → S06 Review → S08 Aadhaar → S08C PayG System Info
→ S12 Payment → S13 Power-Up Timer → S14 Switch-On Confirm
→ S11 Customer Details → S15 ISP Recharge Brief → S16 ISP Form
→ S17-S19 Placement → S20-S22 3-Pin Plug → S23-S25 Wiring
→ S26 Loading → S27 Success → S28 Optical → S29 Speed Test
→ S30 Recharge → S31 Happy Code → S32 OTP
```

### 3c. Walk the derailment flow
Tap the pink button **"▶ Walk derailment flow (S26 → S28 → S29)"** at the top of the control panel. This:
- Clears saved resume state
- Activates `DebugDerailmentController` so the first provisioning attempt fails, optical is out-of-range, and speed test fails
- Lands you on S26 with the derailment seed active

Expected sequence:
- **S26** — MM:SS countdown runs; on timeout CTA morphs to "दोबारा चेक करें / Check Again"
- **S28** — optical power out-of-range copy appears; Trust Line link in top-right. On 2nd+ OOR the body copy switches from "Check optical fiber" to "Check logs on ISP portal" (`opticalPowerFailedCount`-driven).
- **S29** — speed test completes; "Are you getting 30-40 Mbps?" sheet fires regardless of pass/fail (Flutter `isDismissible: false` parity)
- **S29b** — tap "No" on the sheet → lands here with 2 checklist items + disabled "Re-check speed" CTA until both checked

For the full contract on each step see [`docs/specs/Derailment_Addendum_v2.2.1.md`](./docs/specs/Derailment_Addendum_v2.2.1.md).

### 3d. Reset state
Control panel has a **"🗑 Reset wizard state"** button that clears SharedPreferences-backed resume + derailment state. Use this between test runs.

## 4 · Review via Claude Code (optional)

If you have Claude Code installed:

```bash
gh repo clone abhisheksemwal-maker/Wiom_CSP_netbox-setup-happy-flow-and-side-flows
cd Wiom_CSP_netbox-setup-happy-flow-and-side-flows
claude
```

Prompts that work well:
- *"Summarise the install state machine and which CTAs appear per state"*
- *"What's the difference between S26 happy flow and S26 derailment?"*
- *"List every screen with a Trust Line CTA and why"*
- *"Compare v2.2.0 spec against the Flutter installation-supply-view ARB strings I've referenced"*

## 5 · Where to file feedback

- **Spec clarity / copy** — GitHub Issues on this repo
- **Behaviour bugs on APK** — file against `wiom-tech/wiom-csp-app-apr09`
- **Design-system drift** — flag in #design Slack channel
