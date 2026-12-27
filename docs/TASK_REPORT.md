# Task report — current checkpoint

**Date:** 2026-12-26 · **Branch:** `master` · **Base:** `26353cd9` · **Task:** the REL-B Player
save/replay/restore check, and the bugs it and a read-only agent sweep turned up. The previous
checkpoint (E08 player slice) is in
[archive/2026-11-15-e08-player-slice-checkpoint.md](archive/2026-11-15-e08-player-slice-checkpoint.md).

## Outcome

The save, replay and restore check passes on RB56 MEDIUM
([record](task-evidence/REL-B/save-check-2026-12-26/README.md)). Fixed on the way:

- RB56 preparation failed at random: deadlines read the wall clock, which can step backwards.
- The scope showed 60 Hz mains as `ALIASED` at 5 ms/div.
- After a passed retest the meter mode buttons were locked.
- The cut tool: hit test, popover and Tab handling, help text.
- `LED_TRACE_REPAIR` is now `LED_INDICATOR_B` ("Indicator board B"), so the family name no longer
  says what is broken. Layouts are unchanged.
- Player wording, shop category names and search, the menu forgetting its choices, a preparation
  notice left on the kept board, a seed field that cut off pasted digits, and a save error that
  told the player to retry when the job history was too long to ever save.

## Gates

| Gate | Result |
|---|---|
| Player and Developer builds, `scripts/build.ps1` | PASS |
| Headless RB56 normal route and U06 RB56 session state (Developer) | PASS: route 3 of 3 after the clock fix; route and state once each on final source |
| Full native gate, browser idle, final source | PASS: 217 Java suites plus independent oracles |
| Browser, real input: save, replay, restore, retest and the fixes above | PASS |

## Limits

- jsdom UI tests not run (jsdom is not installed). The meter expectation for a completed board
  in `tests/contracts/bench_meter_contract.mjs` was changed to match the fix and is unverified.
- A cold RB56 preparation takes about 70-90 s in the browser pane against a 90 s job limit.
- An earlier gate attempt on this source timed out: `Q15ControlBoardContractTest` passed its 60 s
  process limit while an Android emulator was using about four cores. It passed once the emulator
  had exited, with the limit unchanged.
- `U04SessionContractTest` fails when run alone as a focused suite (also on earlier code).
- Gmail not connected, so no completion email.

## Open for the owner

- RC and 555 jobs never tell the player what timing is correct for the board.
- Reversed capacitor polarity is not modelled, and a reversed diode takes no damage.
- Loading a session replaces the current board without asking.

## Resources

- Preview server stopped. `scripts/start-preview.ps1` starts it on port 8899.
- Runner outputs in OS temp, not in Git.
- Untouched, still awaiting the owner: 28 worktrees and 8 stashes from the audit.

## Next action

Paused at the owner's request after this checkpoint. To resume: decide whether cut links for
other families and a drag-to-place jumper belong to E08 or to a follow-up, then E08's remainder
or the next unstarted milestone.
