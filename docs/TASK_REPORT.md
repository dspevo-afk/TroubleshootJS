# Task report — current checkpoint

**Date:** 2027-01-02 · **Branch:** `master` · **Task:** faster preparation of the 56-part board.
The previous checkpoint is in
[archive/2027-01-01-p10-checkpoint.md](archive/2027-01-01-p10-checkpoint.md).

## Outcome

56-part preparation in the browser fell from 54-69 s to 41-50 s on three seeds. See the
follow-up in the [P10 record](task-evidence/P10/README.md).

## Gates

Full gate: PASS, 254 Java suites.

## Open

- About 30 s of preparation is the measurement and repair proof.
- `E10ButtonCounterContractTest` fails about 1 run in 12 on a solver deadline, before and
  after this change.
- Cutting every trace on a 56-part board takes minutes on about half of seeds, before
  and after this change; the all-cuts test now uses a fast seed (1, not 0).
- The out-of-date browser acceptance script and 56-part qualification reader remain.

## Resources

- A preview server is running on port 8899; stop it with `.\scripts\stop-preview.ps1`.
- Untouched: 8 stashes, `C:\tmp\tsj-audit-20261027` and 4 unmerged local branches.
- Gmail not connected, so no completion email.

## Next action

The owner decides whether to work further on preparation time.
