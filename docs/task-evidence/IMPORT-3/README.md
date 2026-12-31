# IMPORT-3 · Chips in imported circuits

**Done:** a pasted circuit with NAND gates or comparators becomes a playable repair job.

**Added to IMPORT-2:** up to two CircuitJS two-input NAND gates, or two comparators, mapped
onto one real chip: a 74HC2G00 or an LM393 in DIP-8. CircuitJS draws no supply pins, so the
chip is fed from the circuit's one source; a gate's High Voltage must equal that source (2 to
6 V for the NAND chip). An unused half has its inputs tied to ground. Faults add a dead output
in either half. The chip is bought and replaced from the shop as one package.

**Refused, with the reason:** an input nothing holds high or low, or between logic levels;
comparator inputs nearly equal or too close to the supply; more than 20 mA from an output; a
circuit that keeps switching; and behavior that depends on the previous switch position.

**Also changed:**

- The game's fault proof now reads each net once and no longer repeats resistance readings
  with the beeper. A two-gate board needed more than the 640-step budget before.
- A circuit too large to prove now says so, instead of saying it could not be laid out.
- Parts that feed the chip are placed together; without that, some seeds did not route.

| Check | Result |
|---|---|
| `ImportedChipContractTest` (new): gate posts against CircuitJS's own geometry, refusals, a two-gate interlock, a two-comparator board and a delayed comparator laid out for 8 of 8 seeds with every fault repaired, proof size inside the budget | PASS |
| `ImportedCircuitContractTest`: the earlier cases, now also checking proof size | PASS |
| Input positions against CircuitJS's bundled examples: 70 of 70 NAND inputs, 222 of 222 op-amp inputs (the comparator lays out its inputs the same way; no example has a comparator) | PASS |
| Built-in Browser, two-gate interlock: built, open R3 found with DC volts, replaced, retest passed | PASS |
| Built-in Browser, two comparators: open LED1 found with DC volts, LED and LM393 both replaced from the shop, retest passed | PASS |
| Built-in Browser: a missing pull-down refused; the delayed comparator, and IMPORT-2's timer and steering-diode circuits, prepared to their tickets | PASS |
| Full gate (`verify-current-contracts.ps1`) | PASS, 241 Java suites |

The browser runs set the pasted text and the behavior choices through the page's form
elements; the bench work used real clicks and drags.

## Not included

- Flip-flops, counters, 555 timers, op-amps, inverters and other gates. Clocks, reset and
  startup behavior cannot yet be declared, so parts that store state are refused.
- Schmitt-trigger gates, three-input gates, both kinds of chip on one board, or a chip with
  its own supply.
- Saving a session or a replay code (IMPORT-5).

Screenshots: [gate ticket](gate-ticket.jpg) · [repaired comparator board](comparator-board-repaired.jpg) ·
[delayed comparator ticket](timed-comparator-ticket.jpg) · [floating input refused](floating-input-refused.jpg).
