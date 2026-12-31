# X01 · Intermittent and state-dependent faults

2026-12-31 · one new board, "Intermittent fault board" (`INTERMITTENT_RELAY`), EASY.

It is the isolated relay output board with three defects that only show while it runs. Each
is inside one part, is solved by CircuitJS from its own clock, and leaves with that part.

| Fault | What happens | What a live reading shows | Repair |
|---|---|---|---|
| Cracked drive resistor | Open for 0.15 s of every 0.6 s it is driven | Load, coil and drive all cut out together | Replace R1 |
| Warm coil dropout | The winding goes to 100 kΩ after 0.9 s driven; recovers after 0.2 s off | Coil and drive stay powered, load goes off and stays off | Replace K1 |
| Contact misses | Every second switch-on does not close the working contact | Coil powered, no load on alternate switch-ons | Replace K1 |

Times are simulator seconds; on the reference PC the load on the warm-coil board dropped a few
seconds after switch-on. With the power off all three measure sound.

## Retest, save and reset

- The customer retest rests the board, switches on and holds for 1.2 s, rests it and switches
  on again, so it catches all three whatever state the board was in.
- The diagnostic check reads load, coil and drive on the first switch-on, at 0.5 s, at 1.0 s
  and on a second switch-on.
- The cycle position, coil warmth and operation count are not saved. Loading a session or
  resetting the simulation starts them again; the defect itself is kept.

## Checks

| Check | Result |
|---|---|
| `IntermittentRelayContractTest` (both drivers, all three faults, right and wrong repairs) | PASS, 86 assertions |
| Browser: all six seed/driver combinations pass preparation (developer build) | PASS |
| Browser: warm-coil board measured, relay replaced from the shop, retest | PASS |
| Browser: cracked-resistor board flickers on the live meter; unrepaired retest | PASS (fails retest) |
| Browser: save, reload, load | PASS (download captured in the page, file fed back to the picker) |
| Full gate (`verify-current-contracts.ps1`) | PASS, 246 Java suites |

The contact-miss board was checked by the solver test and prepared in the browser, but not
played through by hand.

The first full gate run failed at `A02CandidateCorpusContractTestPart2`: the developer
route list had no fixture seeds for the new board. `Task41DeveloperVerifier` now has them
and lists the board as multi-owner. Both corpus suites and 15 other catalog-wide suites
passed afterwards. The browser checks ran before that developer-only change.

## Limits

- One board and three faults. No other board has an intermittent fault.
- Timing is a fixed cycle or threshold, not a thermal or mechanical model.
- A player cannot record a waveform of a dropout; the meter shows the present value.

Screenshots: [coil powered, load off](coil-powered-load-off.jpg) ·
[repaired](repaired-retest-passed.jpg) · [unrepaired retest](unrepaired-retest-failed.jpg).
