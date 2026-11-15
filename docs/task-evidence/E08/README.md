# E08 · Player repair jumpers (LED slice)

Started 2026-11-15 with the owner's scope: the LED indicator with a hidden broken trace, a player
jumper tool, saves and replay. Ownership is in [ARCHITECTURE.md](../../ARCHITECTURE.md) (E08 stages 1 to 4).

## What a player can do

On the new EASY family "Cracked-trace indicator" the LED is dark, the board is powered and one of two
traces (J1 terminal 1 to R1 terminal 1, or R1 terminal 2 to LED1 terminal A) has a hairline crack.
Measuring finds it: the continuity test across the cracked copper reads OL while the other trace reads
0 Ohm. The decoy hypotheses (R1 open, LED open) read differently. The fix is the **Repair jumper**
section of the Board view panel: choose two terminals, **Solder jumper** (board off, storage
discharged), power on, run the customer retest. A jumper is drawn as a blue wire with a solder blob at
each end, follows flip, zoom and the loupe, and is saved, replayed and listed in session history
("Soldered a repair jumper."). **Remove jumper** reverses it. Wrong wiring has real consequences: a
jumper from J1.1 across R1 overdrives the LED and one to ground is a supply short, and neither is
accepted as a repair.

## Checks

| Check | Result |
|---|---|
| Contracts on the real solver: `E08JumperContractTest` (41), `E08TraceRepairContractTest` (313, eight seeds: crack opens, audit and runtime invariant agree, symptom validators, jumper accepted as CORRECTLY_RESTORED, wrong jumpers rejected, journal entry, capture and save round trip), `P02ConductorContractTest`, `U06SessionSaveContractTest` (JUMPER operation rows) | PASS |
| Production generation job (diagnostic proof included) prepares the board in the browser | PASS |
| Browser, Player build, real clicks: continuity finds the crack (OL), jumper soldered from the panel, LED lit, customer retest passed | PASS |
| Browser: Save session captured a file with the JUMPER entry (529 characters); loading that file through the page's own `.tsjsave` input restored the board with the jumper and a lit LED. The file was injected with a script, not a file chooser | PASS, with that limit |
| Full native gate, browser idle | PASS: 217 Java suites, 49 min |

## Screenshots

| File | State |
|---|---|
| `01-board-view-jumper-controls.jpg` | Board view panel with the Repair jumper section |
| `02-jumper-soldered.jpg` | After Solder jumper: "Jumper soldered.", wire drawn from J1 +12V toward R1 |
| `03-led-lit-with-jumper.jpg` | Powered: LED lit, blue jumper with solder blobs |
| `04-retest-passed.jpg` | "Customer retest passed" |
| `05-session-restored-with-jumper.jpg` | After loading the saved file: jumper and lit LED restored |

## Not done

- **Cut tool.** The copper model and save format still refuse cuts. A cut needs a declared solver link
  per trace, and those links share the crack switches on this board; both are future work.
- Only the LED family uses copper repair. Jumper pads must differ; pads that share one solver post
  (J1 terminal 2 and LED1 terminal K) cannot take a jumper.
- Jumper placement is a pair of terminal lists, not a drag on the board; a click or drag tool and a
  hit-test for traces are future work.
- Older saves are unaffected; a save with a jumper does not load in a build before this one.
