# E14 · Reversing and motor drive

**Complete with one variant compared and not built.** Both boards are EASY, drive an
off-board 100 ohm motor winding and offer stop, forward and reverse.

| Board | How it reverses | Faults |
|---|---|---|
| Motor driver (5 or 12 V) | L9110 packaged H-bridge | 6: either input resistor, any of its four output switches |
| Relay reversing (5 or 12 V) | two SPDT relays with flyback diodes | 4: either coil, either contact |

## The discrete transistor H-bridge

Not built: it does not route on one copper face. The design was four NPN transistors with
base resistors around the 100 ohm winding, and the board router gave up on every full
arrangement tried (2026-12-30), before the circuit could be solved on a board:

| Arrangement | Routed |
|---|---|
| Separate forward and reverse connectors, with or without pull-down resistors | no |
| One shared control connector; motor or connector pins swapped | no |
| Each transistor driven on its own connector pin, so no control wire crosses | no |
| One, two or three wire links across either of the first two arrangements | no |
| Parts grouped by motor leg, all in one group, or each separate | no |
| One leg, the upper pair or the lower pair on its own | yes, 6 of 6 seeds |

Each try ran the player's router: one seed for each wire-link arrangement, two to six for
the others. The reason was not isolated: the
failures move between nets, so this is a limit of the current placement and router, not a
proof that no one-sided layout exists. Building it needs either better routing or a
two-sided board whose top copper the player can see; neither is scheduled.

Both playable boards declare what happens with both commands at once: the L9110 holds both
outputs at ground, and the two relays put both motor terminals on the supply.

## Run

| Check | Result |
|---|---|
| `E14MotorDriveContractTest`: both boards healthy at both voltages, winding voltage in each command, chip pin currents balancing, coil current dying after power-off, every fault with one complaint visible where the ticket opens, chip and relay replacement, routing over job steps | PASS, 162 assertions |
| Physical matrix, 20 seeds each | PASS, 20 of 20 each |
| Built-in Browser, relay reversing: coil drive 11.98 V with the common at 0 V, coil 720 ohm, relay replaced, retest passed | PASS |
| Built-in Browser: boards prepared in about 4 s (driver) and 7 s (relay) | PASS |
| Full gate | PASS, 231 Java suites and the independent seed, value and role oracles |

## Decisions

- **No direction lamps.** Two lamps across the motor made the driver board route in
  2.2 s a board instead of 0.13 s, and the relay board not route reliably at all.
- **Two relays on a board.** The supported envelope's relay limit went from one to two.
- The first relay board preparations failed because the recipe read a coil before its
  current had died. It now waits for each coil.

## Limits

No motor mechanics, back EMF or current limit: the motor is its winding resistance.

Screenshots: [coil reading](relay-coil-720-ohm.jpg) · [repaired](relay-board-repaired.jpg).
