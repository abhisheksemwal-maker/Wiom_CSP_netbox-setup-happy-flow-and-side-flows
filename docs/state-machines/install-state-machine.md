# Install State Machine

Reference for how an install card progresses across Home, Drilldown, and Wizard surfaces. Pair this with `docs/specs/Install_Flow_Visual_Spec_v2.2.0.md` — this doc is the truth table; the spec is the visual realisation.

## State lifecycle

```
AWAITING_SLOT_PROPOSAL
  ↓ (CSP proposes 2 slots)
AWAITING_CUSTOMER_SELECTION
  ↓ (customer picks one slot)
SLOT_CONFIRMED
  ↓ (CSP confirms + schedules)
SCHEDULED
  ↓ (install day arrives — CSP taps "Start setup")
IN_PROGRESS ────────────────────→ NEEDS_RESCHEDULING (side exit at any time)
  ↓ (CSP completes S32)
INSTALL_SUBMITTED
  ↓ (customer confirms Happy Code)
VERIFICATION_PENDING
  ↓ (customer approves)
RESOLVED
```

Side branches:
- **SCHEDULING_FAILED** — slot proposal couldn't be delivered → back to AWAITING_SLOT_PROPOSAL
- **NEEDS_RESCHEDULING** — CSP or customer reports blocker during SCHEDULED/IN_PROGRESS → new slot proposal needed
- **DELEGATED_NOT_STARTED / DELEGATED_IN_PROGRESS / DELEGATED_OVERDUE** — CSP assigns to field technician (Partner Plus sub-flow, not part of this repo's scope)

## Banner + CTA truth table (Home + Drilldown)

Source: `feature/home/.../InstallStateBanner.kt`. All strings routed through `WiomLabels.pick(hi, en)`.

| State | Banner title (hi / en) | Banner subtitle (hi / en) | Primary CTA |
|-------|------------------------|---------------------------|-------------|
| AWAITING_SLOT_PROPOSAL | समय चुनना बाकी है / Time to be proposed | कनेक्शन से दो स्लॉट पूछने हैं / Ask connection for two time slots | "स्लॉट प्रस्तावित करें" |
| AWAITING_CUSTOMER_SELECTION | कनेक्शन चुन रहा है / Connection is choosing | दो स्लॉट भेजे हैं · जवाब का इंतज़ार / Two slots sent · awaiting reply | — (watch-state) |
| SLOT_CONFIRMED | स्लॉट पक्का हुआ / Slot confirmed | अब टेक्निशियन चुनना है / Now assign technician | "टेक्निशियन चुनें" |
| SCHEDULED | सेटअप का समय आ गया / Setup time is here | आज सेटअप पूरा करना है / Complete setup today | "सेटअप शुरू करें" |
| NEEDS_RESCHEDULING | कनेक्शन के लिए नया समय चुनें / Reschedule with connection | दोबारा स्लॉट प्रस्ताव भेजो / Send new slot proposals | "नया स्लॉट भेजें" |
| IN_PROGRESS | सेटअप चल रहा है / Setup in progress | (contextual to current wizard step) | "जारी रखें" |
| INSTALL_SUBMITTED | Happy Code बाकी है / Awaiting Happy Code | कस्टमर से पुष्टि का इंतज़ार / Waiting for customer confirmation | — |
| VERIFICATION_PENDING | वेरिफिकेशन जारी है / Under verification | 1–2 दिन में अपडेट / Update in 1–2 days | — |
| RESOLVED | सेटअप पूरा हुआ / Setup complete | — | — |

## Wizard phase → state mapping

| Wizard phase | Screens | State | Can exit to |
|--------------|---------|-------|-------------|
| 1 · PayG Entry | S03 | IN_PROGRESS | NEEDS_RESCHEDULING |
| 2 · Identity | S04, S04b, S05, S06, S08, S08C | IN_PROGRESS | NEEDS_RESCHEDULING |
| 3 · Payment | S12, S13, S14 | IN_PROGRESS | NEEDS_RESCHEDULING |
| 4 · Connection + ISP | S11, S15, S16 | IN_PROGRESS | NEEDS_RESCHEDULING |
| 5 · Placement | S17, S18, S19 | IN_PROGRESS | NEEDS_RESCHEDULING |
| 6 · 3-Pin Plug | S20, S21, S22 | IN_PROGRESS | NEEDS_RESCHEDULING |
| 7 · Wiring | S23, S24, S25 | IN_PROGRESS | NEEDS_RESCHEDULING |
| 8 · Provisioning + Validation | S26, S27, S28, S29 | IN_PROGRESS | NEEDS_RESCHEDULING, side flows |
| 9 · Close | S30, S31, S32 | IN_PROGRESS → INSTALL_SUBMITTED | — |

## Derailment branches (Phase 8)

These are the *side flows* — non-happy paths within provisioning + validation.

### S26 — Provisioning timer (Loading)

| Trigger | CTA morph | Action |
|---------|-----------|--------|
| First attempt, countdown running | (hidden — watch-state) | wait |
| Countdown hits 0, device not ready | "दोबारा चेक करें / Check Again" | `cancelRouterConfig()` + `launchRouterConfig()` |
| Device ready, isInternet = true, DeviceType = TP | "Check Speed" | advance to S29 |
| Device ready, DeviceType = SY/GX | "Check optical power" | advance to S28 |
| Provisioning `isFailed` | "फिर से कोशिश करें / Retry" | `cancelRouterConfig()` + `launchRouterConfig()` |

**DeviceType mapping gotcha:** Kotlin `DeviceType.TP=0, SY=1, GX=2`. Flutter `checkDeviceIdForRouter` returns `SY=1, GX=2, TP=3`. Map Flutter `!= 3` ↔ Kotlin `!= TP`.

### S28 — Optical power out-of-range

- Top-right link replaces "Help" with **Trust Line** (tap-to-dial escalation — wiring TBD).
- Copy pivots on `opticalPowerFailedCount`:
  - Count 1: "फाइबर की जाँच करें" / "Check the fiber"
  - Count 2+: "ISP पोर्टल पर लॉग्स चेक करें" / "Check logs on ISP portal"

### S29 — Speed test

- Sheet **"Are you getting 30 to 40 Mbps of speed?"** fires on every test completion (Flutter `isDismissible: false`).
- **Yes** → advance to S30 Recharge.
- **No** → navigate to S29b (Recheck screen).

### S29b — Speed recheck

- Two checkboxes: "Optical fiber is OK" + "Check logs on ISP portal".
- CTA "Re-check speed" is **disabled** until both checked.
- Top-right: Trust Line (same escalation link as S28).

## Label key catalogue

Labels live in `docs/specs/install_labels_v1.4_hi_en.json`. Key conventions:

- `banner.<state>.title` / `banner.<state>.subtitle`
- `cta.<action>` — e.g. `cta.propose_slots`, `cta.submit_slots`
- `slots.title`, `slots.slot1`, `slots.slot2`
- ARB parity strings (from Flutter) are referenced inline in the spec — they are the authoritative wording.

## Cross-module label collision

All `*_hi_en.json` bundles in `app/src/main/assets/` are merged flat at init time. Same key in two bundles = silent last-writer-wins. Before renaming or adding a key, grep every bundle. See `feedback_cross_module_label_collision.md` in project memory for prior incidents.
