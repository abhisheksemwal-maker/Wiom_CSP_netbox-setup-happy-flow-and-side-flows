# Key Design Decisions

Why the redesign looks the way it does. Each entry: **decision → why → trade-off**.

---

## 1 · Flutter `installation-supply-view` is the behaviour source of truth

**Decision:** For every Kotlin wizard screen, the authoritative reference for copy, flow branching, CTA morphs, and edge cases is the Flutter `installation-supply-view` codebase (the shipping production wizard).

**Why:** The v2.1 DRAFT + v2.1.1 specs were authored from a Kotlin reference repo that itself hadn't kept pace with production changes. Device UAT on the Kotlin wizard surfaced ≥10 PRD-drift bugs that the Flutter code doesn't have. Flutter ships today, so Flutter is truth.

**Trade-off:** Visual spec (v2.2.0) covers happy flow cleanly but delegates edge-case copy to ARB strings cited inline from Flutter. Readers need to treat the spec as "happy + skeleton" and the ARB references as "authoritative for the rest."

**Spec callout:** Every screen in v2.2.0 lists the Flutter source file path (e.g. `start_router_config_view.dart`, `speed_test_gauge_ssh.dart`) so the reader can diff against production if a question arises.

---

## 2 · Bilingual via `WiomLabels.pick(hi, en)` — no hardcoded strings

**Decision:** Every user-facing string is routed through `WiomLabels.pick(hi, en)` or `WiomLabels.get(key)`. No hardcoded Hindi, no hardcoded English, no inline `stringResource`.

**Why:** Legacy modules hardcoded Hindi assuming "primary users are Hindi-speaking." That assumption held for the CSP (tier-2/3 delivery agents) but broke for QA, ops, and engineering users who run the app in English. Unified routing lets the language toggle work globally.

**Trade-off:** 124 strings migrated during the port. Future contributors must remember to route through `WiomLabels`; a lint rule to enforce this is pending.

---

## 3 · Single-PR with scaffold + feature commits, not stacked PRs

**Decision:** The redesign PR (and this follow-up v2.2.0 alignment PR) ships as ONE pull request with the scaffold commit and feature commits preserved separately in history. No stacking, no squashing.

**Why:** Reviewers use GitHub's "Changes from commit N" dropdown to separate routine infra work (adding `WizardTopBar`, `WiomButton`, navigation scaffolding) from the design work (screen content, state-machine wiring). Stacking added coordination overhead; squashing lost the routine-vs-design separation.

**Trade-off:** The PR looks "big" at first glance (150 files in the original). Mitigated by a "How to review" callout at the top of the PR body pointing reviewers at the commit-by-commit diff.

---

## 4 · UI-first mocks for backend-bounded behaviour

**Decision:** Six surfaces in the Kotlin wizard are deliberately UI-first stubs: WiFi dialog cosmetic, payment animation, Happy Code nav unwind, S16 device/username verify, S28 optical power (scripted failure counts), S29 speed test (hardcoded value).

**Why:** The Flutter SoT has real backend wiring for all six. We're pre-building the UI with a `MockInstallationConfigRepository` so design review can happen in parallel with backend surface-contract work. When real APIs land, we swap the repo implementation; the UI stays.

**Trade-off:** A PM or QA reviewer who doesn't know these are mocks may flag them as behaviour bugs. The debug panel's derailment seed makes this legible — it tells the reviewer "these failures are scripted."

---

## 5 · Design-system token binding (WiomColors, WiomSpacing, WiomTextStyle, WiomRadius)

**Decision:** All colour, spacing, radius, and typography in the wizard binds to the `core:common` design-system tokens. No hex literals, no magic numbers, no ad-hoc `sp`/`dp` outside token constants.

**Why:** Token drift (hardcoded `#D9008D` that should be `brandPrimary`, or `16dp` that should be `WiomSpacing.lg`) was rampant in pre-redesign surfaces and accumulates silently. Binding to tokens makes theming changes one-file edits and audits tractable.

**Trade-off:** Contributors must grok the token vocabulary before shipping. A cheat-sheet lives at the top of `WiomColors.kt`.

---

## 6 · `WizardTopBar.helpLabel` override for Trust Line screens

**Decision:** `WizardTopBar` exposes `helpLabel: String?` + `onHelpClick: (() -> Unit)?` params. Happy-flow screens render "मदद / Help"; S28, S29, S29b override to "ट्रस्ट लाइन / Trust Line."

**Why:** Trust Line is a tap-to-dial escalation path that only makes sense on derailment screens (optical failure, speed failure, recheck). Rendering it globally would confuse CSPs in the happy flow.

**Trade-off:** Two different labels for the same UI affordance. Explicit `helpLabel` param makes intent obvious at the call site.

---

## 7 · Debug panel + `DebugDerailmentController` for on-device review

**Decision:** `NetboxWizardControlPanelScreen` exists in all mock builds — a grid of all 31 screens + a pink "Walk derailment flow" button + a "Reset wizard state" button. `DebugDerailmentController` seeds SharedPreferences so the first attempt at router config, optical read, and speed test all fail.

**Why:** Design review was previously gated on having a real customer, real ONT, real partner account, and real network faults. Debug seeding collapses that to three taps.

**Trade-off:** The panel must be stripped from `prod` flavor. Guard via `BuildConfig.FLAVOR == "mock"`.

---

## 8 · Parity > polish for the redesign pass

**Decision:** When Flutter behaviour and visual polish conflict, Flutter wins. Example: S29 doesn't have a Continue CTA + "Speed looks good" caption in Flutter, so we don't add one even though it would read cleaner.

**Why:** This pass is functional + UX-copy alignment. High-fidelity UI polish is a later phase. Adding polish now creates divergence from Flutter that we'll have to re-reconcile.

**Trade-off:** Some screens feel "under-dressed" in review. Documented explicitly so reviewers don't flag the same thing repeatedly.

---

## 9 · Spec v2.2.0 is self-contained

**Decision:** `Install_Flow_Visual_Spec_v2.2.0.md` (~1937 lines) covers all 31 screens in full. No delta-style "refer to v2.1 for unchanged screens."

**Why:** Past delta spec (v2.1.1 first draft, 340 lines) was rejected because reviewers had to chase 3 documents to answer any question. Self-contained costs more lines but scales to new readers.

**Trade-off:** Maintenance burden when a single screen changes. Mitigated by versioning the whole spec (v2.2.0 → v2.3.0) rather than hand-editing in place.

---

## 10 · Navigation: `rememberWizardVm` via parent backstack entry

**Decision:** The wizard ViewModel is scoped to the nav graph's parent backstack entry (not per-screen, not activity-scoped). Resume state persists via SharedPreferences keyed per `taskId`.

**Why:** Per-screen VM loses state on navigation. Activity-scoped VM pollutes other features. Parent-backstack-entry gives each install task its own VM lifecycle with clean cleanup on task complete.

**Trade-off:** Debug panel "jump to screen N" lands on screens that expect prior state, and if the VM was just created it'll have empty state. Mitigated by debug seeds for the derailment walk; other jumps produce stub states intentionally.

---

## Out-of-scope for this repo

- **Slot selection + lead booking OS** — owned by Partner Plus App / separate booking system. Kotlin's `SlotProposalSheet` is a local-only mock until the Partner backend contract lands.
- **Customer-side app** — different codebase, different design team.
- **Wallet, home feed, restore flow** — separate design tracks.
