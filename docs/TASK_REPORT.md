# Task report — current checkpoint

**Date:** 2026-12-27 · **Branch:** `master` · **Base:** `469848e9` · **Task:** E08 on every board:
trace cuts and jumpers. The previous checkpoint (U09) is in
[archive/2026-12-27-u09-checkpoint.md](archive/2026-12-27-u09-checkpoint.md).

## Outcome

Owner direction, 2026-12-27: cuts and jumpers must work on every board. Done for every board a player
can start ([record](task-evidence/E08/README.md)). A wiring the models cannot solve now switches the
board off instead of retiring the job.

## Gates

| Gate | Result |
|---|---|
| Player build, `scripts/build.ps1`, final source | PASS, identity `98bfd1b639762cb8` |
| Full native gate, final source | PASS, 219 Java suites with independent oracles |
| Browser, Player build: 555 cut and jumper; 30-part jumpers | PASS, real input |

An earlier full run stopped at `Q30CatalogTransferContractTest`: a second modification controller for
one board threw "Copper projection already bound". The board now keeps one copper adapter.

## Limits

- The record lists the feature's limits. The switch-off was not provoked by hand in the browser.
- U09 is still open: the scope inputs do not load the circuit.
- A `NEW BOARD` 555 job failed to prepare at launch seed `3810139542133085824` (EASY). Not diagnosed.
- Gmail not connected, so no completion email.

## Resources

- Preview server stopped. `scripts/start-preview.ps1` starts it on port 8899.
- Gate logs and scratch probes in OS temp, not in Git.
- Untouched, still awaiting the owner: 28 worktrees and 8 stashes from the audit.

## Next action

U09 input loading, then the 555 preparation failure, U08, E09, E10, U10 and E11. Defaults in use
unless the owner says otherwise: HARD difficulty stays deferred, Q100 stays parked, and the X05 blind
test with technicians is skipped.
