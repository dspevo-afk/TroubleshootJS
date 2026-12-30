# E13 · AC switching

**Done for the selected modes:** zero-cross control of a triac with a resistive lamp. One new
EASY board, the AC lamp switch board. Not built, because no board uses them: an SCR,
phase-angle control, inductive loads and snubbers.

A 5 or 12 V switch lights the LED of a MOC3063-class optotriac, which gates a BT136-class
triac, which switches an off-board 240 ohm lamp from the 120 V AC input. The two supplies
share no connection.

| Model | Behavior |
|---|---|
| Optotriac | With at least 5 mA of LED current, turns on only within 20 V of zero; holds until its current drops below 0.4 mA |
| Triac | Latches on with 10 mA of gate current either way; lets go below 8 mA, near each zero crossing |

No on-state voltage curve, quadrant difference, dv/dt triggering, turn-off time,
temperature or breakdown is modeled, and nothing overheats. These are training models, not
a guide to mains wiring.

Faults: R1 open, R2 open, coupler LED open, coupler output open, triac open (all "never
comes on") and triac shorted ("stays on"). The proof that they can be told apart uses a new
AC volts step.

| Check | Result |
|---|---|
| `E13AcLampContractTest`: both control voltages, every fault and its complaint, turn-on near zero after switching at the line peak, holding without gate drive, isolation, triac and coupler replacement | PASS, 105 assertions |
| Physical matrix for `AC_LAMP`, 20 seeds | PASS |
| Built-in Browser, shorted triac: 110 V RMS on the lamp with the switch off, 50 milliohm across the triac, part bought and fitted, customer retest passed | PASS |
| Built-in Browser, dead coupler output: 120 V RMS across the triac, no gate voltage, 1.8 V on the lit LED, R2 good, part replaced, customer retest passed | PASS |
| Full gate (`verify-current-contracts.ps1`) | PASS, 236 Java suites |

The AC input's second pin was labelled GND on the board; it now reads N, here and on the
56-part board.

Limit: DC volts on the AC side shows the momentary value, not the average a real meter
would; use AC volts there.

Screenshot: [120 V across an undriven triac](dead-output-120v-across-triac.jpg).
