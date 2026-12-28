# TroubleshootJS Roadmap

**Updated:** 2026-12-27 · **Mainline:** `master` · **Catalog:** Edition 3.0 (73 milestones)

This page is the status summary. It stays short. The full milestone cards,
product direction, reference-board taxonomy and definition of done live in the
[Edition 3.0 catalog](archive/2026-10-27-roadmap.md#7-milestone-catalog-and-execution-order).
Implemented ownership is described in [ARCHITECTURE.md](ARCHITECTURE.md). The
current working checkpoint is in [TASK_REPORT.md](TASK_REPORT.md).

## Where we are

TroubleshootJS is a playable desktop alpha. A player picks a difficulty and board
family, receives a customer complaint, probes a procedurally placed and routed PCB
with a solver-backed multimeter or scope, replaces parts from the shop, and runs a
customer retest. Sessions can be saved and restored.

- **Playable today:** eighteen board families. EASY has thirteen (indicator, indicator B, protected
  indicator, dual indicator, RC timing, 555 timer, level warning, guard interlock, BJT driver,
  MOSFET driver, relay output, sensor control, 15-part procedural control). MEDIUM has five (push-button
  light, button counter, two-channel controller, 30-part multi-rail control, 56-part isolated AC control).
- **Not available:** HARD and PSYCHOTIC difficulty, 100-part boards, MCU
  content, circuit import.
- **Release state:** REL-A (limited alpha) accepted. REL-B (advanced beta)
  accepted by the owner on 2026-11-15; the Player save/replay/restore gate it
  skipped passed on 2026-12-26 ([record](task-evidence/REL-B/save-check-2026-12-26/README.md)).

## Milestone status

47 complete · 1 in progress · 1 parked · 24 unstarted.

| Lane | Complete | In progress / parked | Unstarted |
|---|---|---|---|
| Baseline | T49, N00, R00 | | |
| Architecture (A) | A01–A11 | | |
| Physical board (P) | P01–P09 | | |
| Workbench and instruments (U) | U01–U09 | | U10–U12 |
| Electrical content (E) | E01–E09 | E10 (in progress) | E11–E14 |
| Diagnostics (D) | D01 | | |
| Board-scale qualification (Q) | Q15, Q30, Q60 | Q100 (parked) | |
| Releases | REL-A, REL-B | | REL-1 |
| Microcontroller | | | MCU-1, MCU-2 |
| Circuit import | | | IMPORT-1 – IMPORT-5 |
| Advanced (X) | | | X01–X09 |

"Complete" means accepted within the scope written on the milestone card. Those
scopes are bounded: fixed seed corpora, the reference PC, and EASY/MEDIUM only.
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

## Next up

In preferred order. Each needs its own authorization.

1. **Stabilize what is playable (in progress, 2026-11-13).** Fix defects found
   by playing the current build before adding scope. Two rounds done across all
   board sizes: input state, probe markers, tray install, labels and numbering,
   toolbar fit, meter OFF key; see
   [playability pass](task-evidence/playability-pass/README.md). Open items are
   listed in [TASK_REPORT.md](TASK_REPORT.md).
2. **Board realism** is done in its agreed scope: RB30 compaction; RB56 compaction
   was removed because it broke generation budgets; small boards stay one-sided
   (owner, 2026-11-13); bottom-side parts wait for SMD packages; see
   [board-realism](task-evidence/board-realism/README.md).
3. **Content the alpha is missing.** E07 (555 timer board) and E08 (jumpers
   and trace cuts, on every player board) are done
   ([record](task-evidence/E08/README.md)). U09 (two-channel scope, 10 MOhm
   inputs) is done ([record](task-evidence/U09/README.md)). U08 (LED brightness
   follows current) is done ([record](task-evidence/U08/README.md)). E09 (powered
   dual-unit chips: level warning and guard interlock boards) is done
   ([record](task-evidence/E09/README.md)). E10 (sequential logic) has its
   D flip-flop and counter boards ([record](task-evidence/E10/README.md)); SR,
   JK and shift-register parts wait for a board that uses them.
4. **Later lanes** enter through content that consumes them: E11–E14, U10–U12,
   MCU-1/2, IMPORT-1 – IMPORT-5, the X series, then REL-1.

## History

- [Edition 3.0 full roadmap and milestone cards](archive/2026-10-27-roadmap.md)
- [Q100 investigation narrative, 2026-10-27 to 2026-11-12](archive/2026-11-12-roadmap-q100-narrative.md)
- [Task reports through 2026-11-12](archive/2026-11-12-task-report.md) and
  [through 2026-10-27](archive/2026-10-27-task-report.md)
- Per-milestone evidence summaries and screenshots: [task-evidence/](task-evidence/).
  Raw logs, JSON dumps and source snapshots were removed from the tree on
  2026-11-12 and remain available at git tag `pre-cleanup-2026-11-12`.
