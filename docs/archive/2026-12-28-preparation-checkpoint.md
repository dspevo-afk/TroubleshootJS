# Task report — preparation-time checkpoint (archived)

**Date:** 2026-12-28 · **Branch:** `master` · **Task:** faster preparation of the large boards, and
personal details out of the public files.
The audit checkpoint is in
[archive/2026-12-28-audit-checkpoint.md](2026-12-28-audit-checkpoint.md).

## Outcome

- **Pushed:** email address and local folder paths removed from tracked files (`f2c03fe2`). The
  owner chose to leave Git history; the repository now signs commits with the private GitHub
  address.
- **Pushed (`4b2eed80`):** the 30-part board prepares in 8-24 s instead of 23-85 s. It runs at a
  20 us maximum step, and the fault proof no longer repeats the repair profile.
- **Not shipped:** the 56-part board is not materially faster. Matrix reordering made it about 28%
  faster but seed `-8360266000248569150` then ran past the time limit twice and passed without it.
  Faster router loops gave identical layouts and a 14% gain in the JVM, but no change in the browser.

## Checks

- Full gate on `4b2eed80`'s source: PASS, 224 Java suites and independent oracles.
- Built-in browser, reference PC: the 30 RB56 release seeds and four others all prepared (18-63 s,
  median 45 s) on a build whose only extra change was the router patch, which leaves layouts and
  the solver unchanged.
- Real input on `4b2eed80`-equivalent builds: all 18 families fail an unrepaired retest; a resistor
  replacement, save and load, trace cut and jumper, keyboard probing and the scope worked.
- **Not run:** `scripts/verify-browser.ps1`, other browsers, a slower PC, repair-to-pass on every
  family.

## Resources

- The preview server and browser tab are closed.
- Untouched: 8 stashes, `C:\tmp\tsj-audit-20261027` and 4 unmerged local branches.
- Gmail not connected, so no completion email.

## Next action

Awaiting the owner. Further 56-part gains need a decision: shorten the proof's power-up settling
(re-qualification), or prepare the next board in the background (architecture change).
