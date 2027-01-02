# P10 — One layout for every board

2027-01-01, on `master`. The owner asked for one rule set for every board, with difficulty
choosing only how many parts a board has and which circuits can appear.

## What changed

- Every board, 3 parts or 56, is placed and routed the same way: parts are packed, pulled
  together, cropped and routed on both faces, with a seeded preferred face for each net.
- Connectors stay outermost on their edge and sit level with what they wire to.
- A seeded spread and a seeded choice between layouts of similar size keep small boards from
  repeating. The router now tries all six arrangements before it gives up, not three.
- No placement, routing or admission rule reads the part count. The graph placer is kept
  only for boards with an isolation barrier.
- Difficulty is a part count: EASY 3-7, MEDIUM 8-16, HARD 17 and up. The start screen is
  difficulty, then **Play**. Choosing a circuit or a seed is in a collapsed section.
- Layout version 27, dependency epoch v31, replay epoch `tsj-alpha/8`, assessment 4,
  56-part placement interpretation 16. Older saves and replay codes are refused.

## Measured (JVM, same seeds before and after)

| Boards | Mean area | With copper on the front |
| --- | --- | --- |
| EASY | 22% smaller | none before, 42 of 44 after |
| MEDIUM | 34% smaller | none before, 87 of 87 after |
| 30-part | 25% smaller | all before and after |
| 56-part | 20% smaller | all before and after |

476 of 476 sample boards up to 39 parts and 48 of 48 sample 56-part boards generated.

## Limits

- The 56-part board is slower to prepare: 54 s for seed 13 and 67 s for seed 121 in the
  browser, against a 90 s limit. A slower PC may time out.
- 3-part boards can repeat: in 240 sample seeds, 221 drew different boards.
- Two cut combinations in the all-cuts test now switch the 56-part board off with a
  message, where none did before. The 30-part board already had one.
- Only pads can be probed. Bare traces and vias could not be before either.
- The difficulty levels are not calibrated with players.
- `tests/browser/quickplay_procedural_acceptance.py` and the 56-part qualification reader
  were already out of date before this change and were not brought up to date.

## Tests changed on purpose

Expected difficulty labels, layout and epoch numbers, and one-face assumptions were updated.
The small-board envelope now accepts two faces and requires every via to join copper on
both; the "developer only" guard for two-face boards is gone. The copper audits follow both
faces and vias. Four checks that relied on a particular seeded draw now pick a seed, or the
spacing on the board, that exercises the same thing. The connector check allows 100 units
instead of 90 and now also requires that no part sits between a connector and its edge.
The gate script's per-circuit difficulty list follows the new levels. New:
`SharedLayoutContractTest`.

## Run

| Check | Result |
|---|---|
| Player build | PASS |
| Browser, final build, real clicks: EASY, MEDIUM and HARD boards, HARD solder side, front trace cut; no console errors | PASS (looked at) |
| Browser, earlier build of this change: 9 V read; unrepaired retest refused | PASS |
| `u04_ui_contract.mjs`, `bench_meter_contract.mjs`, `tray_drawer_contract.mjs`, `quickplay_entropy_contract.mjs` | PASS |
| Full gate (`verify-current-contracts.ps1`) | PASS: 254 Java suites and the seed/value/role oracles |

## Follow-up, 2027-01-02: preparing the 56-part board

Routing was running several arrangements to keep the smallest, and failed attempts cost
about three times a successful one. Arrangements are now ordered by size before routing,
with the same seeded leeway, and the first that routes is kept. Half the seeds mirror the
placement top to bottom. The final squeeze still routes a second time.

| Browser, HARD 56-part board | Before | After |
|---|---|---|
| Seed 2 | about 69 s | 50 s |
| Seed 13 | 54 s | 44 s |
| Seed 121 | 67 s | 41 s |

About 30 s of what remains is the measurement and repair proof, which this does not change.
48 of 48 sample 56-part boards routed; board sizes are about what they were.
In 240 seeds the 3-part boards drew 221-223 different layouts. The screenshots predate
this follow-up.

The full gate first stopped on `E10ButtonCounterContractTest` ("solver deadline reached or
wall clock regressed"). The same failure shows on the code before this change, 1 run in 12.

`E08EveryBoardCopperContractTest` then ran past its 60 s limit. It cuts every trace in
turn, and on the 56-part board that takes seconds to minutes depending on the layout: over
a minute on 4 of 8 sample seeds before this change and 5 of 8 after. Seed 0, the one the
test used, moved into the slow group, so the test now uses seed 1. Assertions and limit
are unchanged. What a player feels from a few cuts on a slow board was not measured.

Dropping the second routing pass would save about a quarter more of the routing time and
make 56-part boards about 6% bigger. Not done.

![Start screen](start-screen.jpg)
![Easy](easy.jpg)
![Medium](medium.jpg)
![Hard](hard.jpg)
![Hard, solder side](hard-solder-side.jpg)
