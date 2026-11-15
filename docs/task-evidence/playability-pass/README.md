# Playability pass · stabilize what is playable

ROADMAP Next up item 1, started 2026-11-13. First round: I played a fresh relay
output board (EASY) in the built-in browser from the ticket to a repair, and fixed
what got in the way. Second round: the 555 timer, two-channel controller, RB30 and
RB56 boards. Ownership is described in [ARCHITECTURE.md](../../ARCHITECTURE.md) under
the E07 section.

## Defects found and fixed

| Defect | Fix |
|---|---|
| "Set control HIGH" and "Set control LOW" looked the same whichever was applied, so you could not tell the input state | The applied input button is filled amber with a dot, and has `aria-pressed`. Families with latched inputs report this through `GeneratedActiveInputOperations`. Momentary START stays a plain button |
| Red and black probe markers stayed on the board after the meter was turned off | Markers are drawn only while a probing mode is selected. Probe positions are kept, so turning the meter back on resumes the same reading |
| Clicking a part in the tray drawer only selected it. Install needed a right-click or a drag, and the hint did not say where the Install button was | A plain click on a loose tray part opens its menu with "Install as …". The shop and help text say so |
| A removed part and an identical shop replacement looked the same in the tray | Each tray part is captioned "Removed part" or "New part" |
| The install button read "Install as Circuit / K1" | Boards with one layout region show just "Install as K1" |

## Second round (555 timer, two-channel, RB30, RB56)

| Defect | Fix |
|---|---|
| Tray parts were numbered by inventory position, so two loose parts could read "Part 13" and "Part 14" | Tray parts are numbered 1..n among loose parts, in inventory order. Verified on RB30: two removed resistors read Part 1 and Part 2, and after reinstalling one the other reads Part 1 |
| On RB30 and RB56 the four long sensor buttons pushed "Parts tray" off the right edge at 1280 px | Board input buttons wrap onto two lines (max 132 px). RB56 at 1280×800 now fits the whole toolbar (`05-rb56-toolbar-fits.jpg`) |
| The meter's OFF key was always orange, so it looked selected next to an active DC V or OHM mode | OFF is dark like the other keys and turns orange only while the meter is off |
| The preparation dialog said "Timing boards take longer" on every board, and RB30 took about 80 s | Text now says larger and timing boards can take a minute or more |

Played without finding a defect: 555 flasher (ticket, scope probing), two-channel
controller (channel A/B HIGH/LOW highlight follows clicks; channel B switches LED2),
RB30 (sensor toggles, power off, remove two parts, click-install from the tray),
RB56 (sensor toggles, View menu zoom/loupe, DC V selection).

## Third round (AI playtest of RB56 MEDIUM)

A Haiku subagent played exact seed `-3798151323707447735` with player-only access and
did not reach a diagnosis. Its friction report led to one fix:

| Defect | Fix |
|---|---|
| The Board view panel (probe-terminal list and "Place red/black probe") closed on any outside click, such as choosing a meter mode, so placing two probes meant reopening it | Board view is a manual popover: it stays open until its toolbar button or Escape closes it. Escape inside the terminal list closes only the list. Other tool panels still light-dismiss |

Checked and left as is: the "Probe terminal" list is not a spoiler. It lists every
probeable pad by silkscreen name ("J1 terminal 1") with no nets or connectivity. The
default fit depends on window size, and the canvas meter is not meant to be dragged.

Browser, real input, EASY LED board: View stays open after clicking DC V and the empty
board; Escape in the list leaves it open; red on J1 terminal 1 and black on J1
terminal 2 read 12 V. `u04_ui_contract.mjs` updated for the manual popover, NOT RUN
(jsdom missing). Static JS only; no Java changed.

## Fourth round (Opus playtest of RB56 MEDIUM)

An Opus subagent played the same seed with player-only access and solved it: the
pull-up REN on regulator U1's enable was open, and after replacing it with a 10k part the
customer retest passed. The board died twice on the way, and its report led to these fixes:

| Defect | Fix |
|---|---|
| "Runtime recovery failed: reload board" after an OHM probe on U1 ENABLE or removing REN with probes there. Cause: the E02 regulator threw "Negative E02 enable source is unsupported" when the ohmmeter drove the floating enable node below RETURN | A negative enable holds the regulator off; the existing 1 Mohm enable leak absorbs it, within the same absolute envelope as the output. Interpretation epoch v30 |
| The same exception made those OHM readings fall back to "--- Ohm" instead of a value or OL | Same fix |
| The "reload board" button was disabled, so it did nothing | It stays enabled after a runtime failure and reloads the page |
| DC V showed solver residue such as "0.018 pV" | Readings below 10 uV show "0 V" |
| "Select a meter mode first." stayed in the Board view panel after a probe was placed | Cleared when a probe is placed |
| Owner report: holding Space for the loupe magnified the board but left the meter fixed on the left | The meter is projected with the current camera, so it zooms and moves with the bench during the loupe |

Reported and not changed: meter display lag after a probe moves, clicking the active
mode key turns the meter off (documented toggle rule), the shop's lead-spacing choice
gives no hint, the Component button can sit off the end of the toolbar at 800 px,
and the install label names the part's function ("5 V control rail / REN").

## Checks

| Check | Result |
|---|---|
| Rounds 3 and 4: `scripts/build.ps1` Player and Developer, final source | PASS |
| Rounds 3 and 4: 14 focused suites (E02 regulator, knee, bounded tangent, in-circuit resistance, D01, P07 x3, RB56 and REL-B identity, E04, sensor control, RB100 pilot, Q30 step sensitivity) | PASS. The E02 regulator suite gained a reversed-ENABLE case (independent KCL value, held-off output, restore, over-envelope rejection) |
| Rounds 3 and 4: full native gate, browser idle | PASS: 215 Java suites plus independent oracles, 47 min |
| Round 4: browser, real clicks, Player build, same RB56 MEDIUM seed | PASS. OHM on U1 RETURN to REN.2 reads 998.903 kOhm (was a crash); across the open REN reads 1.003 MOhm; removing REN with probes in place leaves the board live; DC V on KA reads "0 V". The Space loupe was driven with synthetic key events on the canvas, because the browser tool cannot hold a key: the meter scaled 138 to 414 px with the bench, and returned to its place on release. Not a physical key hold |
| `scripts/build.ps1` (JDK 8, GWT 2.7) | PASS |
| 23 focused Java suites touching the changed classes (Task43, physical serviceability, U06 session save, REL-B identity, E07, Q15, Q30 service flow, RB56 temporal, sensor control, A09, D01, U03, U05 and others) | PASS. The first run stopped on Q15's 60 s child budget while a relay board was simulating in the browser; the six suites it had not reached passed with the browser idle |
| Full native gate (no `-Suite`), browser idle | PASS: 215 Java suites plus independent oracles, 52 min; RB56 matrix 138 s |
| `tests/contracts/u04_ui_contract.mjs` (hint wording updated) | NOT RUN: jsdom is not installed on this machine |
| Browser, real clicks, production build | PASS: relay board HIGH/LOW toggle, meter off clears probes, remove R2, buy a resistor, captions, click-to-install R2. Sensor board LOW/MID/HIGH toggle |
| Round 2: build, 12 focused suites, full native gate (215 suites, 51 min, browser idle) | PASS |
| Round 2: `bench_meter_contract.mjs` (meter CSS changed) | NOT RUN: jsdom missing |
| Round 2: browser, real clicks | PASS: see the round 2 table above |

## Screenshots

| File | State |
|---|---|
| `01-active-input-high.jpg` | Relay board after accepting the ticket: "Set control HIGH" shown as applied |
| `02-meter-off-no-probes.jpg` | Probes were on K1 A1/A2; meter turned off, board clear |
| `03-tray-captions.jpg` | Tray drawer with a new 100 Ω resistor and the removed R2 |
| `04-click-to-install.jpg` | Plain click on the removed resistor opens "Install as R2" |
| `05-rb56-toolbar-fits.jpg` | RB56 at 1280×800: sensor buttons wrap, "Parts tray" visible, "A HIGH, B LOW" applied |

## Not fixed

- Single-sided boards show no copper on the top view; the bottom copper is under
  View → "View bottom copper" or by holding Tab. Not changed.
- The empty footprint is still not a click target; install goes through the tray.
- The scope keeps at most 8192 solver samples, about 0.8 s at the 555 board's
  0.1 ms step. A flasher at 0.7 to 2 Hz shows FREQ? at every timebase. This is the
  documented E07 limit (boards are solved with ohms); slow timebases need
  decimated capture, which belongs with U09.
- RB30 and RB56 preparation takes about 80 s and 60 s in the browser.
