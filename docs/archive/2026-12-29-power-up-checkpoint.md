# Task report — power-up checkpoint (archived)

**Date:** 2026-12-28 · **Branch:** `master` · **Task:** shorter power-up checks for the 56-part
board, chosen by the owner.
The previous checkpoint is in
[archive/2026-12-28-preparation-checkpoint.md](2026-12-28-preparation-checkpoint.md).

## Outcome

The healthy and repair profiles (including the customer retest) now wait 0.2 s of simulated time
after power-up instead of 0.4 s. The faulted profile keeps 0.4 s. The RB56 temporal dependency is
version 2. Preparation is about 10% faster: median 44.5 to 39.9 s, slowest 63 to 58 s.

## Evidence

- Settling, native solver, four seeds and all five faults: cold and repaired boards were within
  1% (or 50 mV) of final at every program measurement point by 100 ms. A faulted board with an
  open AC input still read 5 V on its 5 V rail at 200 ms, so its wait is unchanged.
- Wrong repairs: 72 cases (four resistors, nine values, two seeds) gave the same retest verdict at
  0.2 s and 0.4 s.
- Built-in browser, reference PC: the 30 release seeds and four others all prepared.
- Contract updates: `Rb56TemporalWorkContractTest` step and proof-unit counts.
- Full gate on this source: PASS, 224 Java suites and independent oracles.

## Limits

- Not run: `scripts/verify-browser.ps1`, other browsers, a slower PC.

## Resources

- The preview server and browser tab are closed.
- Untouched: 8 stashes, `C:\tmp\tsj-audit-20261027` and 4 unmerged local branches.
- Gmail not connected, so no completion email.

## Next action

None pending. Further 56-part gains would need background preparation or a fix for the reordering
stall; neither is started.
