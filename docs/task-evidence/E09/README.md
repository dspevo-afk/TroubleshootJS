# E09 · Powered dual-unit chips

**In progress.** The level warning board is done: an LM393 dual comparator in DIP-8 with a replaceable
chip, seven faults and a three-level sensor. The second board (dual logic gates) is not built yet.

## Run: level warning board

| Check | Result |
|---|---|
| `E09PoweredChipContractTest`: pin sharing, unpowered behaviour, open-collector and push-pull outputs, dead unit | PASS, 15 assertions |
| `E09LevelMonitorContractTest`: two healthy boards, seven faults on each, chip replacement, proof recipe, routing over job steps | PASS, 92 assertions |
| Full native gate | Not run on the level board alone; run once on both boards together |
| Player build | PASS, identity `3c7a5eded2a70bb5` |
| Built-in Browser, replay `tsj-alpha/7/EASY/LEVEL_MONITOR/3`: diagnose open R2, remove it, buy a 10 kOhm part, fit it, retest | PASS |
| Built-in Browser, New board and replay `/9` (a 12-attempt board) | PASS, ticket in 8.8 s, longest main-thread task 0.3 s |

Before routing was spread over job steps and proofs stopped re-routing, replay `/9` took about 30 s
with repeated freezes of 2.8 s.

Screenshots: [R2 removed, tray with the new and removed parts](level-r2-removed.jpg) ·
[repaired, sensor LOW](level-repaired-sensor-low.jpg) · [retest passed](level-retest-passed.jpg).

## Limits

- The comparator model has no propagation delay, input bias current, offset or slew. It does not act
  outside its supply range.
- Browser repair covered one fault (open R2). The other six faults are covered by the contract test only.
- Routing seeds that need far more attempts than the ones sampled (64 seeds, at most 40 of 80) would
  take longer to prepare.
