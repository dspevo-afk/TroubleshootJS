# REL-B Player save, replay and restore check · 2026-12-26

The check REL-B was accepted without. Player build, built-in browser, one board:
MEDIUM, Isolated AC control board (RB56), seed `-3798151323707447735`.

## Result

| Step | Result |
|---|---|
| Exact seed typed with a leading space; board prepares, ticket opens | PASS |
| Remove REN with the board powered | Refused, as intended |
| Power off, remove REN, save unrepaired (1,779 bytes) | PASS |
| Buy 10 kOhm, install as REN, power on, customer retest | PASS |
| Save repaired (1,973 bytes) | PASS |
| Reload the page, load the unrepaired save | Restored: REN empty, both parts in the tray, power off; retest fails |
| Load the repaired save over the active board | Restored: REN installed, power on; retest passes; history of 11 operations kept |
| Damaged files: bad signature, truncated, over 2 MiB, random text, altered history | All rejected with a message; current board kept |
| Save with a different seed written into it | Rejected after rebuilding the board; current board kept |
| Replay code `tsj-alpha/7/MEDIUM/RB56_CONTROL/-3798151323707447735` | Rebuilds the board and opens the same two-channel ticket |

Saved files were loaded by handing them to the page's file input from a script.
Everything else was clicked and typed. The replay-code step ran on the final
source; the save and restore steps ran before the later text and menu fixes.

Screenshots: `01-repaired-retest-passed.jpg`, `02-unrepaired-save-restored.jpg`,
`03-restored-session-history.jpg`.

## Fixed during the check

- **Preparation failed at random.** RB56 jobs died with "Solver deadline reached or
  wall clock regressed" after 21-38 ms of a 5,000 ms limit. The wall clock can step
  backwards; job and solver deadlines read it. They now read `performance.now()`
  (`MonotonicClock`). Headless RB56 route after the change: 3 of 3 pass, and the
  U06 RB56 state passes (4,045 assertions). Before it, the same route failed 3 of 3.
  The clock step itself was inferred from the error values, not observed.
- After a passed retest the multimeter mode buttons were locked, although the
  result screen says the board can still be used.
- A failed or cancelled preparation left its notice on the toolbar of the board
  that was kept.
- The main menu forgot difficulty, board family and seed after each board.
- Shop search for `330` also listed 3300 and 33000 Ohm parts.

## Limits

- One board and one seed.
- A cold RB56 preparation took about 70-90 s in the browser pane, close to the
  90 s job limit. The limit is unchanged.
- The jsdom UI tests (`bench_meter_contract`, `u04_ui_contract`,
  `tray_drawer_contract`) were not run: jsdom is not installed. One expectation in
  `bench_meter_contract.mjs` changed with the meter fix and is unverified.
- The v30 30-root RB56 population was not run.
