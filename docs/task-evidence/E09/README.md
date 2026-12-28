# E09 · Powered dual-unit chips

**Done.** Two boards use a replaceable chip whose two units share one pair of supply pins:

- **Level warning board:** an LM393 dual comparator in DIP-8, seven faults and a three-level sensor.
- **Guard interlock board:** a 74HC2G00 dual NAND on a DIP-8 adapter, six faults and two switches.

## Run: level warning board

| Check | Result |
|---|---|
| `E09PoweredChipContractTest`: pin sharing, unpowered behaviour, open-collector and push-pull outputs, dead unit | PASS, 15 assertions |
| `E09LevelMonitorContractTest`: two healthy boards, seven faults on each, chip replacement, proof recipe, routing over job steps | PASS, 92 assertions |
| Focused suites on the level commit's own contents | PASS, 24 suites |
| Player build | PASS, identity `3c7a5eded2a70bb5` |
| Built-in Browser, replay `tsj-alpha/7/EASY/LEVEL_MONITOR/3`: diagnose open R2, remove it, buy a 10 kOhm part, fit it, retest | PASS |
| Built-in Browser, New board and replay `/9` (a 12-attempt board) | PASS, ticket in 8.8 s, longest main-thread task 0.3 s |

Before routing was spread over job steps and proofs stopped re-routing, replay `/9` took about 30 s
with repeated freezes of 2.8 s.

Screenshots: [R2 removed, tray with the new and removed parts](level-r2-removed.jpg) ·
[repaired, sensor LOW](level-repaired-sensor-low.jpg) · [retest passed](level-retest-passed.jpg).

## Run: guard interlock board

| Check | Result |
|---|---|
| `E09InterlockContractTest`: two healthy boards over all four switch positions, six faults on each, chip replacement, proof recipe | PASS, 102 assertions |
| `E08EveryBoardCopperContractTest`: cuts and jumpers on every player board | PASS, 14560 assertions |
| Player build | PASS, identity `a279c8f111235936` |
| Built-in Browser, New board: diagnose a dead NOT READY lamp as an open LED2, remove it, buy an LED, fit it, retest | PASS |
| Built-in Browser, same board: remove U1, buy a 74HC2G00, fit it, check both lamps | PASS |
| Built-in Browser, New board timing | PASS, ticket in 4.3 s, longest main-thread task 0.35 s |

## Full gate, both boards

PASS: 222 Java suites plus the independent seed, value and role oracles.

The first full run stopped in `A02CandidateContractTest`, whose list of one route per fault did not
include the two new boards and could not tell a chip's two dead-output faults apart. The list now
names both boards and adds the fault ID for that fault type. No check was removed.

The copper test first failed on this board with a wire loop: the switch connectors were bound to the
far end of their lead wires. The switches are now the off-board parts and the wires are board copper.

Screenshots: [open LED2 probed with power off](interlock-open-led-probed.jpg) ·
[repaired, door open](interlock-repaired-door-open.jpg).

## Limits

- The comparator model has no propagation delay, input bias current, offset or slew. It does not act
  outside its supply range.
- Browser repair covered one fault per board (open R2, open LED2). The others are covered by the
  contract tests only.
- The gate model reads a floating input as low, so an open pull-down has no symptom and is not a fault.
- Routing seeds that need far more attempts than the ones sampled (64 seeds, at most 40 of 80) would
  take longer to prepare.
