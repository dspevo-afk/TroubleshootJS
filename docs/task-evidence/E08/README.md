# E08 · Player repair jumpers and copper cuts (LED slice)

Started 2026-11-15 with the owner's scope: the LED indicator with a hidden broken trace, a player
jumper tool, a cut tool, saves and replay. Ownership is in [ARCHITECTURE.md](../../ARCHITECTURE.md)
(E08 stages 1 to 5).

## What a player can do

On the EASY family "Indicator board B" (shown as "Cracked-trace indicator" when these screenshots were taken) the LED is dark, the board is powered and one of two
traces (J1 terminal 1 to R1 terminal 1, or R1 terminal 2 to LED1 terminal A) has a hairline crack.
Measuring finds it: the continuity test across the cracked copper reads OL while the other trace reads
0 Ohm. The decoy hypotheses (R1 open, LED open) read differently.

**Repair jumper** (Board view panel): choose two terminals, **Solder jumper** (board off, storage
discharged), power on, run the customer retest. A jumper is a blue wire with a solder blob at each end.
**Remove jumper** reverses it. A jumper from J1.1 across R1 overdrives the LED and one to ground is a
supply short; neither is accepted as a repair.

**Cut tool** (Board view panel, **Cut trace tool**): switch the board off, show the copper side (**View
bottom copper** or hold Tab), turn the tool on and click a trace. The trace keeps a stub at each end and
an orange ring marks the gap; clicking the ring resolders it. Right-click on the board leaves the tool.
A cut really opens the circuit: with CONT across J1 terminal 1 and R1 terminal 1 the meter read 0 Ohm
before the cut and OL after it, and 0 Ohm again after resoldering. Copper on the other side cannot be
hit from this view, and the shared ground trace cannot be cut ("This trace cannot be cut on this board").

Jumpers and cuts are drawn from the current copper state, follow flip, zoom and the loupe, are saved,
replayed and listed in session history, and restore with the board.

## Checks

| Check | Result |
|---|---|
| Contracts on the real solver: `E08JumperContractTest` (41), `E08TraceRepairContractTest` (eight seeds: crack opens, audit and invariant agree, validators, jumper accepted as repair, wrong jumpers rejected, journal, save round trip; cuts: ground refused, cut opens the net, audit and board verification follow, journaled and saved, jumper bypasses a cut, resolder restores, a cut of one of several branches keeps the net joined), `P02ConductorContractTest`, `U06SessionSaveContractTest` (JUMPER and CUT rows) | PASS |
| Production generation job (diagnostic proof included) prepares the board in the browser | PASS |
| Browser, Player build, real clicks: continuity finds the crack (OL), jumper soldered from the panel, LED lit, retest passed | PASS |
| Browser, real clicks: cut a trace (gap and ring drawn), resolder it, cut the J1 to R1 trace (meter 0 Ohm to OL, probes on the pads), resolder (0 Ohm), Save session with the CUT entries, load that file, the cut is back | PASS. The saved file was injected into the page's `.tsjsave` input with a script, not a file chooser |
| Full native gate, browser idle | PASS: 217 Java suites, 49 min |

## Screenshots

| File | State |
|---|---|
| `01-jumper-soldered.jpg` | After Solder jumper: "Jumper soldered.", wire drawn from J1 +12V toward R1 |
| `02-led-lit-with-jumper.jpg` | Powered: LED lit, blue jumper with solder blobs |
| `03-retest-passed.jpg` | "Customer retest passed" |
| `04-cuts-open-the-circuit.jpg` | Bottom copper, two cuts with rings, CONT across the cut J1 to R1 trace reads OL |
| `05-cut-session-restored.jpg` | After loading the saved file: the cut is restored on the bottom copper |

## Not done

- Only the LED family uses copper repair, and only its two crackable nets (VIN, LED_NODE) can be cut;
  other nets need a declared solver link (`CopperCutLink`). Pads that share one solver post
  (J1 terminal 2 and LED1 terminal K) cannot take a jumper.
- Jumper placement is a pair of terminal lists, not a drag on the board.
- The Board view panel now scrolls on short windows.
- A save with a jumper or cut does not load in a build before this one.
