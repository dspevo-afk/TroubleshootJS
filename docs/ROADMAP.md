# TroubleshootJS Roadmap

**Updated:** 2027-01-01 · **Mainline:** `master` · **Catalog:** Edition 3.0 (73 milestones)

This page is the status summary and the only current status source; the status
lines inside the archived cards are not maintained. It stays short. The full milestone cards,
product direction, reference-board taxonomy and definition of done live in the
[Edition 3.0 catalog](archive/2026-10-27-roadmap.md#7-milestone-catalog-and-execution-order).
Implemented ownership is described in [ARCHITECTURE.md](ARCHITECTURE.md). The
current working checkpoint is in [TASK_REPORT.md](TASK_REPORT.md).

## Where we are

TroubleshootJS is a playable desktop alpha. A player picks a difficulty and presses
Play (or picks a board family), receives a customer complaint, probes a procedurally placed and routed PCB
with a solver-backed multimeter or scope, replaces parts from the shop, and runs a
customer retest. Sessions can be saved and restored.

- **Playable today:** thirty-five board families. Difficulty is a part count:
  EASY 3-7 parts, MEDIUM 8-16, HARD 17 and up (the 30-part multi-rail and 56-part
  isolated AC control boards). Every board uses one layout rule set, with copper
  on both faces ([record](task-evidence/P10/README.md)).
- **Circuit import:** a bounded subset of CircuitJS circuits, up to 12 tested parts
  ([support list](IMPORT-SUPPORT.md)).
- **Not available:** PSYCHOTIC difficulty, 100-part boards.
- **Release state:** REL-A (limited alpha) accepted. REL-B (advanced beta)
  accepted by the owner on 2026-11-15; the Player save/replay/restore gate it
  skipped passed on 2026-12-26 ([record](task-evidence/REL-B/save-check-2026-12-26/README.md)).

## Milestone status

73 complete · 1 in progress · 1 parked · 3 unstarted.

| Lane | Complete | In progress / parked | Unstarted |
|---|---|---|---|
| Baseline | T49, N00, R00 | | |
| Architecture (A) | A01–A11 | | |
| Physical board (P) | P01–P10 | | |
| Workbench and instruments (U) | U01–U12 | | |
| Electrical content (E) | E01–E14 | | |
| Diagnostics (D) | D01 | | |
| Board-scale qualification (Q) | Q15, Q30, Q60 | Q100 (parked) | |
| Releases | REL-A, REL-B | | REL-1 |
| Microcontroller | MCU-1, MCU-2 | | |
| Circuit import | IMPORT-1 – IMPORT-5 | | |
| Advanced (X) | X01, X02, X03, X04, X07, X08 | X09 (in progress) | X05, X06 |
| Visual (V) | V01 – V04 | | |

"Complete" means accepted within the scope written on the milestone card. Those
scopes are bounded: fixed seed corpora and the reference PC.
None of them is an all-seeds or all-hosts guarantee.

### Parked

**Q100 · 100-part procedural board.** **Parked on 2026-11-12 by the project lead.** Reopen it only
as a scoped task to build a large-board routing policy and envelope, not as more diagnostics.

- Done: a private electrical pilot. Two authored 100-package circuits solve in
  CircuitJS and pass a 2 × 31 fault and repair reference matrix. A reduced-matrix
  ordering fix made the solver fast enough for them.
- Blocked: no 100-part layout has ever routed. The authored placement fails with
  `NO_PATH` or the branch search limit in the existing two-layer router
  (`FULLER_TWO_LAYER`, the policy medium boards use) under its current via,
  hole and search budgets. There is also no supported physical envelope for a
  board this size; the experiment ran on a private un-enveloped path.
- What happened next: the experiment's own plan froze the router, placement and
  budgets, so nothing was allowed to be fixed. From 2026-11-02 to 2026-11-12
  roughly 270 commits went into routing diagnostics and then into verification
  tooling for those diagnostics. None of it produced a routed board or changed
  what a player sees. That work is preserved in the
  [Q100 narrative](archive/2026-11-12-roadmap-q100-narrative.md) and is not
  being continued in that form.
- Decision: parked. Fifty-six parts is already a full MEDIUM board, and players get more
  from new troubleshooting content than from bigger boards. Restarting Q100 means
  building a large-board routing policy and envelope: bigger via and search
  budgets, placement that leaves routing channels, and parts on both board
  sides. Bottom-side parts need surface-mount packages, because through-hole
  pads block both copper layers; the owner deferred that on 2026-11-13.

## Known problems

Found or confirmed by the 2026-12-28 audit, most important first.

1. **The 56-part board is still slow to prepare.** Three browser runs took 41-50 s against
   the 90 s limit after the routing follow-up to P10; about 30 s of that is the measurement
   and repair proof. Before P10: 16-58 s, median 40, against
   a 90 s limit (30 release seeds plus four others, all passed). Shortening the
   healthy and repair power-up wait took about 10% off. The 30-part board takes
   8-24 s (from 23-85 s) and the timing board about 1 s. Measured in a browser
   pane on the reference PC; a slower PC was never measured. Matrix reordering
   would take about 28% off but stalls some seeds.
2. **Some 56-part boards simulate slowly once many traces are cut.** The all-cuts test
   takes minutes on about half of seeds ([P10](task-evidence/P10/README.md)); the effect of
   a few cuts in play is not measured.
3. **Keyboard probing works** through the Board view panel's lists; the
   2026-12-28 audit first reported it missing. Closing that panel also switches
   the trace cut tool off, by design.
4. **Recorded earlier and not rerun:** slow signals overrun the scope history
   ([U09](task-evidence/U09/README.md)); empty footprints are not clickable and
   one-sided boards show no copper in the default view
   ([playability pass](task-evidence/playability-pass/README.md)); capacitors cannot be
   fitted reversed and reverse breakdown of diodes is not modelled.
   Resistor overheating runs at the slow board clock, so on a steady board it takes far
   longer than damage to other parts ([X02](task-evidence/X02/README.md)).
5. **Unused meter buttons** (HOLD, RANGE, MIN/MAX and duty) are drawn
   greyed and not implemented. Milliamps and part temperature work.
6. **Testing gaps:** `U04SessionContractTest` fails when run alone; the GitHub
   check has never passed because its self-hosted runner is not set up; the
   jsdom UI tests have not run on the reference PC.

## Next up

Suggested order. Each needs its own authorization.

1. **56-part preparation time, only if wanted.** The simple changes are used
   up. What remains is preparing the next board in the background (architecture
   change), or finding why reordering stalls some seeds.
2. **Finish X09:** try the download on a PC that has never built the project,
   and try a screen reader. Built so far: a packaged download, current README,
   support policy, licence notices and a keyboard fix
   ([record](task-evidence/X09/README.md)).
3. **New content:** E11's scanning, driver and array parts wait for a board that uses them.
   E14's discrete H-bridge was compared but not built, because it did not route on one
   copper face; boards now have two, so it can be retried ([record](task-evidence/E14/README.md)).
4. **Later lanes** enter through content that consumes them: the other X milestones.
   X01 is one board with three faults that show only while it runs
   ([record](task-evidence/X01/README.md)). X02 lets LEDs, transistors, MOSFETs, diodes,
   capacitors and relay coils be damaged by abuse ([record](task-evidence/X02/README.md)).
   X03 reads part temperature and has one board that needs it
   ([record](task-evidence/X03/README.md)). X04 lets a passed job be handed back; one
   board can come back after a repair that passed ([record](task-evidence/X04/README.md)).
   X07 adds an optional score to a passed job ([record](task-evidence/X07/README.md)).
   X08 adds capacitance mode and one board that needs it
   ([record](task-evidence/X08/README.md)).
   Import takes passive DC circuits
   ([IMPORT-1](task-evidence/IMPORT-1/README.md)), diodes, NPN transistors and
   capacitors ([IMPORT-2](task-evidence/IMPORT-2/README.md)) and NAND gates or comparators
   ([IMPORT-3](task-evidence/IMPORT-3/README.md)), and one relay, a second source and push
   buttons ([IMPORT-4](task-evidence/IMPORT-4/README.md); clocked parts were not built). Its
   support list, size limits and challenge files are [IMPORT-5](task-evidence/IMPORT-5/README.md).

Done since the last refresh: E07, E08 (jumpers and trace cuts on every player
board), E09, U08, U09, E10's D flip-flop and counter boards and E11's single-digit
display board. Records are in
[task-evidence/](task-evidence/). Board realism is done in its agreed scope:
small boards stay one-sided and bottom-side parts wait for SMD packages
([record](task-evidence/board-realism/README.md)).

## Visual pass and 3D

The owner asked for the visual pass on 2026-12-31, without 3D. Neither this nor 3D is
part of REL-1.

- **V01 · Meter** (complete): a handheld with its functions around the dial
  ([record](task-evidence/V01/README.md)).
- **V02 · Board and parts** (complete): shaded, more lifelike parts, leads, joints and
  board ([record](task-evidence/V02/README.md)).
- **V03 · The rest of the screen** (complete): one theme across the top bar, dialogs,
  ticket, shop and tray ([record](task-evidence/V03/README.md)).
- **V04 · Board variety** (complete): six mask colours, five outline shapes, mounting holes
  and printed part numbers ([record](task-evidence/V04/README.md)).

Later, not scheduled:

- **3D option:** the board floating in space, rotatable by the player, as a second
  view of the same electrical board.

## What REL-1 still needs

The [REL-1 card](archive/2026-10-27-roadmap.md#m-rel-1) requires all of this.
Changing it is an owner decision, not yet taken.

| Requirement | State |
|---|---|
| Q100, 100-part board | Parked; no layout has routed |
| Four calibrated difficulty profiles | EASY, MEDIUM and HARD by part count, not calibrated with players; PSYCHOTIC is X05 |
| X05, blind test with technicians | Skipped so far |
| X09, packaging, accessibility, support policy | In progress: clean-PC and screen-reader trials left |
| Modest-machine evidence and independent review | Not done |
| REL-B | Accepted |

## History

- [Edition 3.0 full roadmap and milestone cards](archive/2026-10-27-roadmap.md)
- [Q100 investigation narrative, 2026-10-27 to 2026-11-12](archive/2026-11-12-roadmap-q100-narrative.md)
- [Task reports through 2026-11-12](archive/2026-11-12-task-report.md) and
  [through 2026-10-27](archive/2026-10-27-task-report.md)
- Per-milestone evidence summaries and screenshots: [task-evidence/](task-evidence/).
  Raw logs, JSON dumps and source snapshots were removed from the tree on
  2026-11-12 and remain available at git tag `pre-cleanup-2026-11-12`.
