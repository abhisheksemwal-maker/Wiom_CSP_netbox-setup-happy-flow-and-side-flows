# Derailment Addendum v2.2.1

**Pairs with:** [`Install_Flow_Visual_Spec_v2.2.0.md`](./Install_Flow_Visual_Spec_v2.2.0.md)
**Started:** 2026-04-20
**Scope:** Phase 8 (Provisioning + Validation) side-flow parity pass against Flutter `installation-supply-view`.

---

## 0 · Why this exists

The v2.2.0 spec captures the happy flow + a retry CTA on Optical Power OOR. Device UAT on the shipping Flutter wizard surfaced six additional side-flow behaviours that weren't spelt out in v2.2.0:

1. S26 provisioning — MM:SS countdown + 3-branch CTA keyed on `isInternet`, `DeviceType`, and countdown state
2. S28 Optical Power OOR — copy branches on `opticalPowerFailedCount`
3. S29 Speed Test — "Are you getting correct speed?" sheet fires on every test completion (Flutter `isDismissible: false`)
4. S29b Speed Recheck — **new screen** reached when the customer answers "No" on the S29 sheet
5. Trust Line — top-right escalation link replaces "Help" on S28/S29/S29b
6. Debug seeding — `DebugDerailmentController` lets reviewers force-fail the first attempt at provisioning + optical read + speed test without a real network

This addendum supersedes v2.2.0's Phase 8 coverage. Everything else in v2.2.0 stands unchanged.

---

## 1 · Source of truth

Per-screen Flutter reference paths inside `For Claude/Consume/Wiom/installation/installation-supply-view/installation-supply-view/lib/`:

| Screen | Flutter source |
|--------|----------------|
| S26 Provisioning | `modules/tasks/installation/view/start_router_config_view.dart` |
| S28 Optical Power | `modules/tasks/installation/view/check_optical_power_view.dart` |
| S29 Speed Test | `modules/tasks/installation/view/speed_test_gauge_ssh.dart` |
| S29b Speed Recheck | `modules/tasks/installation/view/check_configuration_for_speed_test.dart` |

**ARB strings** cited below are verbatim from the Flutter ARB bundle. Do not paraphrase.

---

## 2 · S26 — Provisioning (Loading)

### 2.1 Title + progress

- Heading: `deviceIsGettingReady` — "Net box is getting ready..." / "नेट बॉक्स तैयार हो रहा है..."
- On success: heading morphs to `deviceIsReady` — "Net box is ready" / "नेट बॉक्स चालू हो गया है"
- Subtitle (progress text): "राउटर से कनेक्ट किया जा रहा है…" during attempt.

### 2.2 Countdown

- Displayed as **MM:SS** (not raw seconds).
- Duration mirrors Flutter's `RouterConfigState.timer` — default 30s on first attempt, refreshed on retry.
- Rendered with `WiomTextStyle.display` equivalent (64sp bold per v2.2.0 §3.4 table).

### 2.3 3-branch CTA bar

The CTA that appears at the bottom of S26 is one of three, keyed on VM state:

| Branch | When | Label (hi / en) | Action |
|--------|------|-----------------|--------|
| **Failed** | `isFailed = true` | फिर से कोशिश करें / Retry | `cancelRouterConfig()` + `launchRouterConfig()` — resets timer, starts fresh attempt |
| **Internet ready** | `internetReady = true`, DeviceType = TP | Check Speed | `onNext()` → advance to **S29** |
| **Internet ready** | `internetReady = true`, DeviceType = SY or GX | Check optical power | `onNext()` → advance to **S28** |
| **Countdown exhausted** | `countdown == 0`, not ready, not failed | दोबारा चेक करें / Check Again | `cancelRouterConfig()` + `launchRouterConfig()` |
| **None of the above** | Countdown still running | *(CTA hidden — watch-state)* | — |

### 2.4 DeviceType mapping gotcha

Kotlin `DeviceType` enum: `TP = 0, SY = 1, GX = 2`.
Flutter `checkDeviceIdForRouter()` returns: `SY = 1, GX = 2, TP = 3` (inverse ordering).
**When porting Flutter logic** that checks `deviceId != 3`, map it to Kotlin `deviceType != DeviceType.TP`. This is easy to get wrong.

---

## 3 · S28 — Optical Power Check

### 3.1 Happy path (already in v2.2.0)

- Circle renders `success` fill with in-range reading. CTA advances to S29.

### 3.2 Out-of-range copy branching (new in v2.2.1)

When optical reading is out of range, the body copy and CTA below the reading pivot on `opticalPowerFailedCount` (int state on `InstallationViewModelNew`):

| `opticalPowerFailedCount` | Body copy (hi / en) | CTA |
|---------------------------|---------------------|-----|
| 1 (first OOR) | `checkOpticalPower` — "फाइबर की ऑप्टिकल पॉवर सही है" / "Check optical fiber" | "ऑप्टिकल पॉवर दोबारा चेक करें" / "Check optical power again" |
| 2+ | `checkLogsOnISPPortal` — "ISP पोर्टल पर लॉग्स चेक करें" / "Check logs on ISP portal" | same retry CTA |

`opticalPowerFailedCount` increments inside the VM on every OOR reading and resets on success. The state survives process death via the resume SharedPreferences.

### 3.3 Trust Line override

`WizardTopBar` on this screen sets `helpLabel = WiomLabels.pick("ट्रस्ट लाइन", "Trust Line")` instead of the default "मदद / Help". Tap handler `onHelpClick` is wired in v2.2.1 for contract parity but points at a stub until the escalation dialler lands.

---

## 4 · S29 — Speed Test

### 4.1 Heading

Flutter adds a **Speed Test** heading at the top of the screen that v2.0 didn't have. ARB: `speedTest` — "Speed Test" / "स्पीड टेस्ट".

### 4.2 Sheet on every completion

When the speed test animation reaches `COMPLETE`, the `SpeedCheckBottomSheet` fires — regardless of whether the speed is good or bad. In Flutter this is wired as `isDismissible: false` so the customer cannot swipe past it. In Kotlin we mirror this by routing `onDismissRequest → onNo`.

Trigger condition (Kotlin, mirrors Flutter):

```
showSheet = vm.showSpeedCheckSheet
         || (vm == null && animationDone)                       // no-VM preview
         || (vm != null && animationDone && phase == COMPLETE
             && !shown && !submitted)
```

**Sheet content** (ARB verbatim):

| Slot | hi | en |
|------|----|----|
| Heading | क्या स्पीड सही आ रही है? | Are you getting 30 to 40 Mbps of speed? |
| Subtext | कस्टमर से कन्फर्म करें और फिर आगे बढ़ें। | Confirm with the connection before proceeding. |
| Primary CTA | हाँ | Yes |
| Secondary CTA | नहीं | No |

**Actions:**
- **Yes** → advance to S30 Recharge.
- **No** → navigate to **S29b Speed Recheck** (new screen).

### 4.3 Removed from v2.0

The v2.0 Kotlin wizard had a "Continue" CTA + a "Speed looks good" caption + up/down arrow glyphs that Flutter doesn't have. v2.2.1 removes all three for parity.

### 4.4 Trust Line override

Same as S28 — top-right shows Trust Line instead of Help.

---

## 5 · S29b — Speed Recheck (NEW SCREEN)

**Port of** `check_configuration_for_speed_test.dart`.

### 5.1 Anatomy

```
┌──────────────────────────────────────────┐
│ ✕                         ट्रस्ट लाइन     │  ← WizardTopBar, no title
├──────────────────────────────────────────┤
│                                           │
│  नीचे बताई गई चीजें चेक करें              │  ← H2 heading
│  (Check following points)                 │
│                                           │
│  ┌────────────────────────────────────┐  │
│  │ ○  1. फाइबर की ऑप्टिकल पॉवर सही है │  │  ← ChecklistRow (checkbox left)
│  └────────────────────────────────────┘  │
│                                           │
│  ┌────────────────────────────────────┐  │
│  │ ○  2. ISP पोर्टल पर लॉग्स चेक करें   │  │
│  └────────────────────────────────────┘  │
│                                           │
├──────────────────────────────────────────┤
│     [ दोबारा स्पीड चेक करें ]             │  ← Primary CTA, disabled until both ✓
└──────────────────────────────────────────┘
```

### 5.2 Labels (ARB verbatim)

| Element | Key | hi | en |
|---------|-----|----|----|
| Heading | `checkFollowingPoints` | नीचे बताई गई चीजें चेक करें | Check following points |
| Item 1 | `opticalFiberIsOk` | 1. फाइबर की ऑप्टिकल पॉवर सही है | 1. Optical fiber is OK |
| Item 2 | `checkLogsOnISPPortal` | 2. ISP पोर्टल पर लॉग्स चेक करें | 2. Check logs on ISP portal |
| CTA | `recheckSpeed` | दोबारा स्पीड चेक करें | Re-check speed |
| Top-right | `trustLine` | ट्रस्ट लाइन | Trust Line |

Note the **lowercase "s" in "Re-check speed"** — this is the ARB casing and must be preserved.

### 5.3 CTA visibility

Flutter sets `bottomNavigationBar: null` until both boxes are ticked — the CTA literally doesn't exist. v2.2.1 Kotlin instead **disables** the CTA (`WiomButtonType.Secondary`, `enabled = false`) so the user can see the blocker. This is a deliberate Kotlin-side polish; content parity otherwise holds.

### 5.4 ChecklistRow visual

- Full-width row, `WiomRadius.card`, border colour morphs from `strokePrimary` → `brandPrimary` when ticked.
- 24dp circle checkbox on the left, fill morphs from `bgSurface` → `brandPrimary` when ticked with a ✓ glyph (`textInverse`).
- Background: `bgSurface` at rest, no shadow.

### 5.5 Navigation

On "Re-check speed" → pop back to S29 and retrigger the speed test from the top. Customer re-runs the test; sheet fires again on completion; Yes/No branches as before.

### 5.6 No back arrow; close only

S29b has **no back arrow** on the top bar — only the close (✕). Pressing system back is equivalent to close and unwinds to S29.

---

## 6 · Trust Line (cross-cutting)

Used as the top-right link on S28, S29, and S29b. Replaces the default "मदद / Help" affordance.

**Component plumbing (v2.2.1):**

```kotlin
WizardTopBar(
    onClose = onClose,
    helpLabel = WiomLabels.pick("ट्रस्ट लाइन", "Trust Line"),
    onHelpClick = onTrustLineTap,  // wire to tap-to-dial when backend lands
)
```

`WizardTopBar` gains two new optional params in v2.2.1: `helpLabel: String?` and `onHelpClick: (() -> Unit)?`. Happy-flow screens leave them null and render "Help" as before.

**Source file:** [`../reference-code/WizardTopBar.kt`](../reference-code/WizardTopBar.kt).

---

## 7 · Debug derailment scaffolding (mock builds only)

### 7.1 `DebugDerailmentController`

Singleton object backed by the same `wiom_netbox_flow` SharedPreferences as the wizard resume state. Exposes:

```kotlin
DebugDerailmentController.isActive(context): Boolean
DebugDerailmentController.attemptsFor(context, screen): Int
DebugDerailmentController.incrementAttempts(context, screen)
DebugDerailmentController.activate(context)        // panel "Walk" button
DebugDerailmentController.reset(context)           // panel "Reset" button
```

**Semantics:**
- `attempt 0` on S26, S28, S29 → force the derail outcome (timer runs out / optical OOR / low speed)
- `attempt 1+` → allow the real (mocked) happy path

### 7.2 Control panel wiring

The **"▶ Walk derailment flow (S26 → S28 → S29)"** pink button on `NetboxWizardControlPanelScreen`:

1. Wipes SharedPreferences (`wiom_netbox_flow.edit().clear()`)
2. Calls `DebugDerailmentController.activate(context)`
3. Navigates to `"s26"`

The **"🗑 Reset wizard state"** button clears both the resume state and the derailment flags — safe to tap between test runs.

**Source files:**
- [`../reference-code/DebugDerailmentController.kt`](../reference-code/DebugDerailmentController.kt)
- [`../reference-code/NetboxWizardControlPanelScreen.kt`](../reference-code/NetboxWizardControlPanelScreen.kt)

### 7.3 Flavor guard

`DebugDerailmentController` + `NetboxWizardControlPanelScreen` must only be reachable in the `mock` flavor. Release builds strip both. Guard via `BuildConfig.FLAVOR == "mock"` at the navigation entry point (already wired in `InstallationNavGraph`).

---

## 8 · ARB string catalogue (verbatim — do not paraphrase)

| Key | en | hi |
|-----|----|----|
| `deviceIsGettingReady` | Net box is getting ready... | नेट बॉक्स तैयार हो रहा है... |
| `deviceIsReady` | Net box is ready | नेट बॉक्स चालू हो गया है |
| `checkOpticalPower` | Check optical fiber | फाइबर की ऑप्टिकल पॉवर सही है |
| `checkSpeed` | Check Speed | स्पीड चेक करें |
| `checkAgain` | Check Again | दोबारा चेक करें |
| `speedTest` | Speed Test | स्पीड टेस्ट |
| `areYouGettingCorrectSpeed` | Are you getting 30 to 40 Mbps of speed? | क्या स्पीड सही आ रही है? |
| `checkFollowingPoints` | Check following points | नीचे बताई गई चीजें चेक करें |
| `opticalFiberIsOk` | 1. Optical fiber is OK | 1. फाइबर की ऑप्टिकल पॉवर सही है |
| `checkLogsOnISPPortal` | 2. Check logs on ISP portal | 2. ISP पोर्टल पर लॉग्स चेक करें |
| `recheckSpeed` | Re-check speed | दोबारा स्पीड चेक करें |
| `trustLine` | Trust Line | ट्रस्ट लाइन |

---

## 9 · Reference code manifest

Committed snapshots in [`../reference-code/`](../reference-code/):

| File | Status | What it contains |
|------|--------|------------------|
| `DebugDerailmentController.kt` | NEW | Debug seed singleton (§7.1) |
| `SpeedCheckBottomSheet.kt` | NEW | S29 "Are you getting correct speed?" sheet (§4.2) |
| `SpeedRecheckScreen.kt` | NEW | S29b Speed Recheck screen (§5) |
| `WizardTopBar.kt` | MODIFIED | Adds `helpLabel` + `onHelpClick` params (§6) |
| `NetboxWizardControlPanelScreen.kt` | MODIFIED | Adds "Walk derailment flow" + "Reset" buttons (§7.2) |

**Not snapshotted** (modified files that are mostly unchanged from v2.2.0):
- `FinalStepScreens.kt` — S26 and S29 composables rewritten inline. Read from the upstream working branch: `wiom-tech/wiom-csp-app-apr09 @ release-01-uat` once the Flutter-parity PR lands.
- `InstallationViewModelNew.kt` — adds `opticalPowerFailedCount: Int` state + derailment-aware mocks on `launchRouterConfig()`, `readOpticalPower()`, `runSpeedTest()`.
- `InstallationNavGraph.kt` + `InstallationScreen.kt` — add S29b route.

---

## 10 · Open items

1. **Trust Line handler** — currently a stub. Backend contract for tap-to-dial escalation TBD.
2. **Real-world derailment triggers** — debug seeding only. When backend wires real failure signals, the `DebugDerailmentController` path becomes a pure test harness.
3. **Flavor-guarded removal** — `DebugDerailmentController` + control panel must be stripped from `prod` builds via ProGuard / source-set filtering. Wiring pending.

---

## 11 · Change log

| Version | Date | Change |
|---------|------|--------|
| v2.2.0 | 2026-04-16 | Initial self-contained spec (31 screens + §0.5 system-bar inset invariants) |
| v2.2.1 | 2026-04-20 | **This addendum** — Phase 8 derailment parity: S26 countdown + 3-branch CTA, S28 `opticalPowerFailedCount`, S29 always-on sheet, S29b new screen, Trust Line, `DebugDerailmentController` |
