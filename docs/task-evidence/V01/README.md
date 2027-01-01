# V01 — Meter that looks like a meter

2026-12-31, on `master`. First stage of the visual pass.

## What changed

The meter is now an orange holster around a dark face: a larger screen, a row of small keys
under it, the rotary dial with OFF and all eleven functions printed around it, and the test
leads plugged into the jacks. Click a function or turn the dial. The case is the same size, so
dragging and zooming work as before. Only `war/tsj-bench-instruments.js` and `.css` changed;
no measurement code did.

## Choices

- The dial runs clockwise from OFF: DC V, AC V, ohms, continuity, diode, CAP, temperature,
  mA, Hz, GEN, LOGIC. The arrow keys step one position.
- HOLD, RANGE, MIN/MAX and % are greyed keys because they are not built. The printed
  "greyed functions" line is gone; each key's tooltip says so.
- The scope and generator still take over the face, and hide the jacks while they do.
- The design is original and copies no maker's meter.

## Run

| Check | Result |
|---|---|
| Browser, `led` seed 3: DC V selected and both probes placed with real clicks; 12 V read | PASS |
| Browser: scope and generator opened; their panels fit the face | PASS |
| Browser, scripted: each of the 11 functions sets the mode, dial position and highlight; arrow and Home keys; no console errors | PASS |
| `tests/contracts/bench_meter_contract.mjs`, updated for the new layout, on the visual pass's final source | PASS: 385 checks (jsdom 31.3.0) |
| Full gate on the visual pass's final source (this stage changed no Java) | PASS: 252 suites |

![Before](before.jpg)
![DC volts](dc-volts.jpg)
![Scope](scope.jpg)
