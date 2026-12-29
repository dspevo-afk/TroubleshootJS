# E11 · Seven-segment display

**Done for a single static digit.** One board, "Digit display board" (EASY): a
seven-segment display that reads 1, or 7 with a switch, in common-cathode and
common-anode versions at 3.3 V or 5 V, with seven faults and a replaceable display.
Multiplexed scanning, segment drivers, arrays and status codes are not built; they
wait for a board that uses them.

## Run

| Check | Result |
|---|---|
| `E11SegmentDisplayContractTest`: both polarities at both voltages, segment currents about 10 mA through their resistors, no glow without power, seven faults each with one complaint and a distinct reading at the pins, wrong-polarity and correct replacement, routing over job steps | PASS, 258 assertions |
| Physical matrix for this family: 20 seeds routed and replayed | PASS, 20 of 20 |
| Built-in Browser: a dark common-anode board diagnosed with DC volts (COM at 3.3 V, segment pins at 0 V), display removed, common-cathode fitted (dark, retest fails), common-anode fitted (reads 7 and 1, retest passes) | PASS |
| Built-in Browser: save that repaired session, reload, load it | PASS, switch, fitted display and both loose parts restored |
| Built-in Browser: six further new boards | PASS, each ticket in 3 s; all four complaints appeared |
| Full gate | PASS, 225 Java suites and the independent seed, value and role oracles |

The first player runs rejected every board although the contract test passed: the
generation record had no audited dump policy for the new element. It was added. Two
cosmetic fixes came out of the same session: pinout labels on the top row of a chip
now stand upright so long names do not overlap, and display parts have a shop picture.

## Limits

No overcurrent damage on segments, so a jumper across a segment resistor overdrives
it harmlessly. The decimal point and segments d to g are present but not wired.

Screenshots: [dark display, meter on the common pin](dark-display-com-voltage.jpg) ·
[both polarities in the parts tray](both-polarities-in-tray.jpg) ·
[repaired, showing 7](repaired-showing-7.jpg).
