# X04 — Customer returns

2026-12-31, on `master`.

## What was built

- The results screen of a passed job has **Hand it back to the customer**.
- `ServiceInterval` runs the board as it was handed back and stretches the wear measured in
  that run over 40 hours of use. It uses the resistor and part stress models that already
  exist; nothing is scripted.
- If the board then fails its own retest, the job reopens as a **return visit** on the same
  board, with its parts, tray, copper work and history. The complaint names the lamps that
  went out. If nothing fails, the player is told the repair held.
- The visit is one `HANDBACK` entry in the session history, so it is saved with the session.
- **Twin lamp panel** (EASY): two lamps, each with a 33 ohm feed resistor and a filter
  capacitor. One feed resistor is open. On half the seeds the capacitor behind it leaks and
  burned it: a new resistor alone lights the lamp dimly, passes the retest, and burns again.
  On the other half the resistor simply failed and replacing it holds. Ohms across the
  capacitor tell the two apart (about 64 ohm against about 1 kilohm).

## Run

| Check | Result |
|---|---|
| `ServiceReturnContractTest`: resistor-only repair passes then fails; capacitor and resistor hold; plain open holds; sound boards of every normal family gain no wear; history rules | PASS, 337 assertions |
| Browser, seed 0: resistor only, retest passes, hand back, return ticket | PASS |
| Browser, seed 0: 63.67 ohm across the capacitor, both replaced, retest passes, hand back, repair held | PASS |
| Browser: session saved mid-return and after a held repair reloads with its history (bridge call, no file download) | PASS |
| Browser: seeds 0, 1, 2, 5 and 6 pass preparation | PASS |
| Full gate (`verify-current-contracts.ps1`), third run | PASS, 249 Java suites and the independent checks |

Screenshots: [return ticket](return-visit.jpg), [leaking capacitor](leaking-capacitor-ohms.jpg),
[repair held](repair-held.jpg). Only seed 0 was played through.

## Found while building

- Two electrolytic capacitors would not route on this board on one copper face; the board uses
  ceramic capacitors.
- The ohms test charges the filters through the other feed, so the board proof waits for
  them to drain between readings.
- The service run has to leave the board marked as solved, or the retest refused to start.
- Full gate run 1 stopped on the button counter's step timing: 38,097 of 40,000 solver steps
  inside the 500 ms limit. It also tripped once during X03. X04 adds nothing to each step and
  the same call takes 266 to 330 ms on an idle PC. The limit and the test are unchanged.
- Full gate run 2 stopped because the fault corpus check named the twin lamp's two "R1 open"
  faults the same. It now names each fault and expects all four.

## Limits

- The interval judges the board with its inputs as they were left. It does not press buttons
  or change settings, so a part that is only overloaded in another state is not found.
- Fuse heating is not stretched over the interval.
- Temperature and intermittent behavior play no part in a return.
- Handing back is the player's choice; there is no score or cost.
- Only this board is built to bring a customer back. Others do if a repair leaves a part
  over its rating, which their retest limits mostly prevent.
- The burned resistor as received shows no scorch mark; it is found with the meter.
- The overloaded new resistor runs on the slow board clock, so it does not burn while the
  player watches.
