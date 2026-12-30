# IMPORT-2 · Diodes, transistors and capacitors in imported circuits

**Done:** a pasted circuit with these parts becomes a playable repair job.

**Added to IMPORT-1:** up to three silicon diodes (CircuitJS `default` model), two NPN
transistors (default model, gain 100) and two capacitors: 10 nF, 100 nF or 1 uF, or
electrolytic 1, 33 or 220 uF. Another model, gain or value, and PNP, are refused by name.
A part drawn the wrong way round stays that way, so the circuit has to match what its
author says. Capacitors start empty, whatever charge the pasted text saved.

**Timed behavior:** a circuit with a capacitor can declare an output off, on, on after a
moment, or on for a moment and then off. Each switch position is emptied, switched on and
read at 50 ms and 500 ms. A circuit still changing at 500 ms, or a capacitor that keeps its
charge with the power off, is refused with the reason.

**Faults:** IMPORT-1's, plus an open or shorted diode or capacitor and an open transistor,
each only where it changes what the customer sees and can still be worked on.

**Fixed from IMPORT-1:** two switches side by side, both closed, were refused as a circuit
the simulator could not solve. Closed switches now have 0.05 ohm.

| Check | Result |
|---|---|
| `ImportedCircuitContractTest`: the earlier cases, parallel switches, transistor legs against CircuitJS's own geometry, refusals, a reversed diode, timed declarations, and a steering diode, transistor switch and delayed-on timer laid out for 8 of 8 seeds with every fault repaired | PASS |
| Built-in Browser, delayed-on timer: a wrong declaration refused, board prepared, open R1 found with DC volts and ohms, replaced, retest passed | PASS |
| Built-in Browser, steering diode with two switches: shorted D1 found with the diode test, replaced from the shop, retest passed | PASS |
| Full gate (`verify-current-contracts.ps1`) | PASS, 240 Java suites |

The browser runs set the pasted text and the behavior choices through the page's form
elements; the bench work used real clicks and drags.

## Not included

- PNP transistors, MOSFETs, zener diodes, other models and values, and ICs (IMPORT-3).
- Behavior slower than half a second, or repeating.
- The test does not run the game's full measurement proof, which needs the drawn board;
  the two browser runs did.
- Saving a session or a replay code (IMPORT-5).

Screenshots: [declaration refused](declaration-refused.jpg) · [timer ticket](timer-ticket.jpg) ·
[timer board](timer-board.jpg) · [diode ticket](diode-ticket.jpg) ·
[shorted diode reading](shorted-diode-reading.jpg).
