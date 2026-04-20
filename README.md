# Wiom CSP — NetBox Setup (Happy Flow + Side Flows)

Design-handoff repo for the redesigned 31-screen NetBox setup wizard in the Wiom CSP Android app. Captures the self-contained visual spec, state-machine + banner copy, key design decisions, and APK build path.

## Who this is for

- **Product Manager** — review decisions, install the APK, simulate happy + side flows on device.
- **Engineering** — pair the spec with the upstream source at [`wiom-tech/wiom-csp-app-apr09`](https://github.com/wiom-tech/wiom-csp-app-apr09) (branch `release-01`).
- **Design team** — traceable rationale per screen, bilingual labels, state-machine truth table.

## What's inside

| Path | Purpose |
|------|---------|
| [`PM_GUIDE.md`](./PM_GUIDE.md) | PM walkthrough — what to look at, in what order |
| [`BUILD.md`](./BUILD.md) | Build the mock-debug APK + install on device |
| [`docs/specs/Install_Flow_Visual_Spec_v2.2.0.md`](./docs/specs/Install_Flow_Visual_Spec_v2.2.0.md) | Self-contained visual spec — 31 screens, happy flow + baseline side flows |
| [`docs/specs/Derailment_Addendum_v2.2.1.md`](./docs/specs/Derailment_Addendum_v2.2.1.md) | **Phase 8 derailment parity** — S26 countdown / S28 OoR copy / S29 sheet / S29b Recheck / Trust Line / debug seeding |
| [`docs/specs/install_labels_v1.4_hi_en.json`](./docs/specs/install_labels_v1.4_hi_en.json) | Bilingual label bundle |
| [`docs/state-machines/install-state-machine.md`](./docs/state-machines/install-state-machine.md) | Install state machine + banner copy truth table |
| [`docs/decisions/key-decisions.md`](./docs/decisions/key-decisions.md) | Design decisions with rationale |
| [`docs/reference-code/`](./docs/reference-code/) | Kotlin source snapshots for the derailment parity work (pending upstream PR) |
| [`apk/README.md`](./apk/README.md) | APK download pointer (GitHub Releases) |

## Scope boundary

- **In scope:** the 31-screen on-site NetBox setup wizard (S03 → S32) — happy flow and side/derailment flows (optical power out-of-range, speed fail, speed recheck, provisioning retry, etc.).
- **Out of scope (this repo):** slot selection / lead booking OS, customer-side app, wallet, home feed, restore flow.

## Upstream status at commit time

- **Upstream base:** `wiom-tech/wiom-csp-app-apr09 @ release-01` (PR #46 merge point for v2.2.0).
- **Derailment parity (v2.2.1 addendum + reference-code/)** is on local branch `release-01-uat` and will ship in a **separate PR** — snapshot committed here so the PM can review ahead of that landing.
- `release-01` has advanced past the PR #46 merge point with unrelated commits (home-feed, restore-feed, netbox SC v2). Those don't affect Phase 8 behaviour.

## Source of truth

- **Behaviour SoT:** Flutter `installation-supply-view` codebase (the shipping production wizard). Kotlin wizard has been ported to match per-screen.
- **Visual SoT:** this repo's `Install_Flow_Visual_Spec_v2.2.0.md`.
- **Upstream implementation:** `wiom-tech/wiom-csp-app-apr09` @ `release-01`.

## Simulating the flow

1. Grab the prebuilt APK from the repo's **[Releases](../../releases)** page (no Gradle build needed).
2. `adb install app-mock-debug.apk`
3. Launch → Home → **"NetBox Setup — Control Panel"** → tap any screen, or the pink "▶ Walk derailment flow" button for side flows.

Full recipe: [`PM_GUIDE.md`](./PM_GUIDE.md#2--install-the-apk).
