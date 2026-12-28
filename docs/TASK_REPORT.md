# Task report — current checkpoint

**Date:** 2026-12-27 · **Branch:** `master` · **Base:** `da1759dc` · **Task:** the 555 job that failed
to prepare. The previous checkpoint (U09 input loading) is in
[archive/2026-12-27-u09-loading-checkpoint.md](archive/2026-12-27-u09-loading-checkpoint.md).

## Outcome

Fixed. The solvability proof read C1 in ohms 0.75 s after power-off. On a 12 V or 9 V flasher C1 can
still be above the meter's 0.25 V residual limit then, which raised a programming failure and ended
the whole launch, including its other candidate seeds. The proof now waits, as long as needed up to
1 s more, for C1 to be readable (`timer-555-diagnostic@2`). Launch seed `3810139542133085824` and its
two other even/12 V candidates reach the customer ticket.

## Gates

| Gate | Result |
|---|---|
| Player build, `scripts/build.ps1`, final source | PASS, identity `adc6909c205132f0` |
| Full native gate, final source | PASS, 219 Java suites with independent oracles |
| `E07TimerContractTest`: C1 readable within the proof's waits for 5, 9 and 12 V | PASS |
| Browser, Player build: exact replay of the failing seeds | PASS |

## Limits

- A proof program that cannot execute still ends the launch instead of moving to the next candidate.
  Left as is so that such a defect stays visible; other families were not surveyed for it.
- Gmail not connected, so no completion email.

## Resources

- Preview server stopped. `scripts/start-preview.ps1` starts it on port 8899.
- Gate logs and scratch probes in OS temp, not in Git.
- Untouched, still awaiting the owner: 28 worktrees and 8 stashes from the audit.

## Next action

U08, E09, E10, U10 and E11. Defaults in use unless the owner says otherwise: HARD difficulty stays
deferred, Q100 stays parked, and the X05 blind test with technicians is skipped.
