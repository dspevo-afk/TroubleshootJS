# E08 · Player repair jumpers and copper cuts

Started 2026-11-15 with the owner's scope: the LED indicator with a hidden broken trace, a player
jumper tool, a cut tool, saves and replay. Closed for that scope 2026-12-27. Extended the same day to
every player board, on the owner's direction that cuts and jumpers are part of every board. Ownership
is in [ARCHITECTURE.md](../../ARCHITECTURE.md) (E08 stages 1 to 6).

## What a player can do

Both tools are on every board a player can start: the eleven EASY families, the two-channel
controller, the 30-part board and the 56-part board. Only "Indicator board B" has a broken trace as
its fault; on the others the tools are for isolating and bypassing.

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
hit from this view. Every trace can be cut, ground returns included.

Jumpers and cuts are drawn from the current copper state, follow flip, zoom and the loupe, are saved,
replayed and listed in session history, and restore with the board.

Jumpers and cuts are drawn from the current copper state, follow flip, zoom and the loupe, are saved,
replayed and listed in session history, and restore with the board.

**When a wiring cannot be simulated.** A cut or jumpered board can be something the models cannot
solve. The board then switches itself off, the solver returns to rest as **Reset** does, and a notice
says to remove the last jumper or resolder the last cut. The job continues. Resoldering a cut does not
wait for stored energy to discharge, because a cut can strand a charged capacitor.

## Fixed at closing

- **A jumper across a good trace stopped the simulator.** The jumper was an ideal wire, and beside the
  closed cut switch of an intact trace it made a loop with no resistance. It is now 1 mOhm.
- **A saved cut named its trace only by a running serial.** It now also carries the net and both end
  points, and a save that does not match the board is refused. Saves with a cut made before this no
  longer load.

## Checks, every board (2026-12-27)

| Check | Result |
|---|---|
| Full native gate, final source | PASS: 219 Java suites with independent oracles |
| `E08EveryBoardCopperContractTest`: the eleven quick-play families, 30-part seeds 13, 1, 2, 3, the 56-part board and the two-channel controller. Every trace cut and resoldered alone (every fourth splitting cut also powered), every trace cut at once, a part removed and refitted, a wrong jumper powered; copper, solver graph and retest verdict checked | PASS: 13,290 assertions; one state switched off and recovered |
| `E08JumperContractTest`, `E08TraceRepairContractTest` | PASS |
| Random jumpers and powered cuts, about 2,500 states at the game's timestep (scratch harness, not in Git) | 12 states unsolvable, all on the 30-part board |
| Player build, real clicks, 555 board: cut a trace, output stays at 0 V; jumper across it, output swings 0 to 4.98 V again | PASS |
| Player build, 30-part board: three jumpers soldered and powered | PASS; none of them needed the switch-off |

The earlier LED-only delivery ran its own gate (217 suites) and browser checks of the retest, save and
restore; see the Git history of this file.

## Screenshots

| File | State |
|---|---|
| `01-jumper-soldered.jpg` | Indicator board B: "Jumper soldered.", wire from J1 +12V toward R1 |
| `02-555-trace-cut.jpg` | 555 board, bottom copper: "Trace cut.", ring on the gap |
| `03-555-cut-output-dead.jpg` | Powered with the cut: timer output 0 V, LED dark |
| `04-555-jumper-restores.jpg` | Jumper across the cut: output 4.98 V, LED lit |
| `05-30-part-jumper.jpg` | 30-part board with a jumper from Q1 to U2 |

## Limits

- The switch-off was not provoked by hand: the three jumpers tried in the browser all solved. It is
  covered by the native test, and its notice text has not been seen on screen.
- A saved session whose replay reaches an unsolvable wiring may fail to load. Not tested.
- A regulator or decision chip whose return is cut off from every ground is modelled as off. A real
  one's output would instead float upward.
- After the first cut or jumper each terminal has a 1 GOhm leak to ground, so an open circuit reads
  about 2 GOhm internally (shown as OL).
- The averaged converter on the 56-part board accepts a small floating reverse voltage while idle.
- Only "Indicator board B" generates a broken-trace fault.
- No player board has a factory link, so "factory link confused with player wire" has no live case.
- Jumper placement is a pair of terminal lists, not a drag on the board.
- The 56-part bench for developers is covered through the player board only.
