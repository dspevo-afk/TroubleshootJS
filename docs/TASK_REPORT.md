# Task report — current checkpoint

**Date:** 2026-12-30 · **Branch:** `master` · **Task:** the rest of the roadmap in order.
Now: E13, AC switching.
The previous checkpoint is in
[archive/2026-12-30-logic-probe-checkpoint.md](archive/2026-12-30-logic-probe-checkpoint.md).

## Outcome

U10's logic probe (`672134f1`) and the blown-fuse fix (`b86a6f23`) are pushed. E13 adds the
AC lamp switch board with a zero-cross optotriac and a triac; see the
[E13 record](task-evidence/E13/README.md). Full gate: PASS, 236 Java suites.

Checked after U10: the slow live simulation does not affect timing boards, which advance on
their own each frame (555 pulse seen on screen), or relay boards, whose buttons run the
circuit forward (relay reversing switched in 62 ms).

## Resources

- The preview server is stopped.
- Untouched: 8 stashes, `C:\tmp\tsj-audit-20261027` and 4 unmerged local branches.
- Gmail not connected, so no completion email.

## Next action

U11, E14's discrete H-bridge and the later lanes. The owner saved X09's clean-PC and
screen-reader trials for last.
