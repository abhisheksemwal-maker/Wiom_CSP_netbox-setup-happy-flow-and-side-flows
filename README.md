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
| [`docs/specs/Install_Flow_Visual_Spec_v2.2.0.md`](./docs/specs/Install_Flow_Visual_Spec_v2.2.0.md) | Self-contained visual spec (31 screens, ~1937 lines) |
| [`docs/specs/install_labels_v1.4_hi_en.json`](./docs/specs/install_labels_v1.4_hi_en.json) | Bilingual label bundle |
| [`docs/state-machines/install-state-machine.md`](./docs/state-machines/install-state-machine.md) | Install state machine + banner copy truth table |
| [`docs/decisions/key-decisions.md`](./docs/decisions/key-decisions.md) | Design decisions with rationale |
| [`apk/README.md`](./apk/README.md) | APK download pointer (GitHub Releases) |

## Scope boundary

- **In scope:** the 31-screen on-site NetBox setup wizard (S03 → S32) — happy flow and side/derailment flows (optical power out-of-range, speed fail, speed recheck, provisioning retry, etc.).
- **Out of scope (this repo):** slot selection / lead booking OS, customer-side app, wallet, home feed, restore flow.

## Source of truth

- **Behaviour SoT:** Flutter `installation-supply-view` codebase (the shipping production wizard). Kotlin wizard has been ported to match per-screen.
- **Visual SoT:** this repo's `Install_Flow_Visual_Spec_v2.2.0.md`.
- **Upstream implementation:** `wiom-tech/wiom-csp-app-apr09` @ `release-01`.

## Simulating the flow

The mock APK ships with a **debug control panel** that lets you jump to any screen and walk the derailment flow without needing real backend state. See [`PM_GUIDE.md`](./PM_GUIDE.md#simulate-on-device) for the 3-step recipe.
