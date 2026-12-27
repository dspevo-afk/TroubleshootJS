# E08 · Player repair jumpers and copper cuts

Started 2026-11-15 with the owner's scope: the LED indicator with a hidden broken trace, a player
jumper tool, a cut tool, saves and replay. Closed 2026-12-27. Ownership is in
[ARCHITECTURE.md](../../ARCHITECTURE.md) (E08 stages 1 to 5).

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

## Fixed at closing

- **A jumper across a good trace stopped the simulator.** The jumper was an ideal wire, and beside the
  closed cut switch of an intact trace it made a loop with no resistance. It is now 1 mOhm.
- **A saved cut named its trace only by a running serial.** It now also carries the net and both end
  points, and a save that does not match the board is refused. Saves with a cut made before this no
  longer load.

## Checks

The first table row ran on the source as closed; the rows marked 2026-11-15 ran on the first delivery.

| Check | Result |
|---|---|
| Full native gate, browser idle | PASS: 217 Java suites plus independent oracles, 49 min |
| `E08TraceRepairContractTest`, eight seeds on the real solver: crack opens, jumper accepted as repair, wrong jumpers rejected, a jumper beside an intact trace runs; ground refused; cut, bypass and resolder; every branch of both cuttable nets cut at once and resoldered with all probe points unchanged; every trace visible from one side only; trace keys distinct; a branched net takes no cut link; journal and save round trip | PASS |
| `E08JumperContractTest`, `P02ConductorContractTest` (branched trunk, crossing layers, vias, cut and jumper encoding, injected rollback failure), `U06SessionSaveContractTest` (JUMPER and CUT rows) | PASS |
| Player build, real clicks: jumpers across both traces, one of them good; board powered, LED lit, retest passed | PASS |
| Player build: cut the supply trace with the tool; the ground trace is refused | PASS, real clicks |
| Player build: save, load an altered copy (one trace coordinate changed: refused, board unchanged), load the genuine one (cut restored) | PASS. The save text was captured and fed back to the file input by script, not through a download or file chooser |
| 2026-11-15, Player build, real clicks: continuity finds the crack (OL), jumper repair, retest passed; cut, resolder and saved-session restore | PASS |
## Screenshots

| File | State |
|---|---|
| `01-jumper-soldered.jpg` | After Solder jumper: "Jumper soldered.", wire drawn from J1 +12V toward R1 |
| `02-led-lit-with-jumper.jpg` | Powered: LED lit, blue jumper with solder blobs |
| `03-retest-passed.jpg` | "Customer retest passed" |
| `04-cuts-open-the-circuit.jpg` | Bottom copper, two cuts with rings, CONT across the cut J1 to R1 trace reads OL |
| `05-cut-session-restored.jpg` | After loading the saved file: the cut is restored on the bottom copper |

## Limits

- Only the LED family uses copper repair, and only its two crackable nets (VIN, LED_NODE) can be cut.
  Other nets need a declared solver link (`CopperCutLink`), and the live adapter accepts one only for a
  net with two pads. Branched-net cuts are proven on the copper graph, not on a live player board.
- Pads that share one solver post (J1 terminal 2 and LED1 terminal K) cannot take a jumper.
- No player board has a factory link, so "factory link confused with player wire" has no live case.
- Jumper placement is a pair of terminal lists, not a drag on the board.

The card asks for this capability only where content consumes it, so cut links for other families and
drag placement are left to the content that needs them.
