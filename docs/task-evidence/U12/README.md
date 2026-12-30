# U12 · Current insertion

**Done for DC milliamps.** The meter's mA button, which did nothing before, now measures
current in series through a 1 ohm shunt with a 200 mA fuse, on every board. ESR is not
built; the card makes it separately conditional on a capacitor model that has it.

| Check | Result |
|---|---|
| `U12CurrentMeterContractTest`: lamp current read through a lifted lead, sign with swapped probes, the meter completing the circuit, graph audit with the shunt in place, removal reopening the circuit, fuse across the supply, display format | PASS, 17 assertions |
| Built-in Browser, lamp driver: lifted R2's lead, read 8.05 mA with the lamp relit, meter across the supply showed FUSE, retest removed the meter first | PASS |
| Full gate | PASS, 232 Java suites and the independent seed, value and role oracles |

A retest removes the meter before judging, so it cannot be used as a jumper to pass a job.

Later fix: a blown fuse used to stay with the meter onto the next board, which then showed
FUSE with nothing probed. A new board now finds a sound fuse (test PASS, 18 assertions;
checked in the built-in Browser).

Screenshot: [reading through a lifted lead](reading-through-lifted-lead.jpg).
