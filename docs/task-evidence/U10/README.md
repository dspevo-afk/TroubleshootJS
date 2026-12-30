# U10 · Logic probe

**Done for the probe itself.** A LOGIC button on the meter, on every board. Black probe on
ground, red on the point. Multi-channel edge capture is not built; the card asks for it only
once a diagnostic use needs it.

| Reading | Meaning |
|---|---|
| HIGH / LOW | At least 0.7, or at most 0.3, of the board's marked DC supply |
| FLOAT | Nothing drives the point: it sits where the probe's own 1 megohm bias to half the supply puts it |
| MID | Driven, but between the two levels |
| PULSE | Left HIGH, LOW or FLOAT and came back within two seconds, such as a button press |
| RANGE, NO PWR, NO DC | Outside the supply, board unpowered, or no DC supply to judge against |

The game runs the circuit far slower than real time (about 0.3 ms per second on the alarm
latch board), so level changes are detected on solved time steps but PULSE is held by the
player's clock, like a real probe's pulse lamp.

| Check | Result |
|---|---|
| `U10LogicProbeContractTest`: thresholds on 3.3 and 5 V, floating pin, reversed probes, loading, one change against a pulse, a single button press, removal, unpowered board, a running 555 | PASS, 197 assertions |
| Built-in Browser, alarm latch board: HIGH on the supply pin, FLOAT on an unused pin, LOW and HIGH on the latch output, PULSE then FLOAT on the sensor input for one press | PASS |
| Full gate (`verify-current-contracts.ps1`) | PASS, 235 Java suites |

Screenshot: [latch output high](latch-output-high.jpg).
