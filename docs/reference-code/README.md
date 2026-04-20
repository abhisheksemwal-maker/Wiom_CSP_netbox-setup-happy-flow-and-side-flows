# Reference Code

Kotlin source snapshots for the Phase 8 derailment parity work. These files are committed here so the PM and engineering reviewers can read the actual implementation alongside [`../specs/Derailment_Addendum_v2.2.1.md`](../specs/Derailment_Addendum_v2.2.1.md).

**Status:** these files are **not yet merged upstream**. They live on local branch `release-01-uat` in `wiom-tech/wiom-csp-app-apr09` and will ship via a separate PR. Treat this folder as a read-only snapshot for review — the living copies are in the app repo.

## Files

| File | Status | Upstream path |
|------|--------|---------------|
| `DebugDerailmentController.kt` | NEW | `feature/installation/src/main/java/com/wiom/csp/feature/installation/ui/debug/` |
| `SpeedCheckBottomSheet.kt` | NEW | `feature/installation/src/main/java/com/wiom/csp/feature/installation/ui/screens/` |
| `SpeedRecheckScreen.kt` | NEW | `feature/installation/src/main/java/com/wiom/csp/feature/installation/ui/screens/` |
| `WizardTopBar.kt` | MODIFIED (adds `helpLabel` + `onHelpClick`) | `feature/installation/src/main/java/com/wiom/csp/feature/installation/ui/components/` |
| `NetboxWizardControlPanelScreen.kt` | MODIFIED (adds derailment walk button) | `feature/installation/src/main/java/com/wiom/csp/feature/installation/ui/debug/` |

## Not snapshotted

Modified files that are mostly unchanged from v2.2.0 — read from upstream when the PR lands:
- `FinalStepScreens.kt` — S26 and S29 composable rewrites
- `InstallationViewModelNew.kt` — adds `opticalPowerFailedCount` + derailment-aware mocks
- `InstallationNavGraph.kt` + `InstallationScreen.kt` — add S29b route
