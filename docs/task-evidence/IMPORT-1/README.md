# IMPORT-1 · Importing a passive DC circuit

**Done:** a CircuitJS circuit pasted as text becomes a playable repair job.

**Takes:** one DC source (two-terminal, or a rail with a ground symbol) of 1–24 V, up to
eight E12 resistors on the board, up to three default LEDs, up to two switches, up to two
resistors marked as outside loads (three switches and loads together), wires and ground.
Text, view settings and scopes are listed and ignored. Anything else is refused by name.

**The author declares** which resistors are outside loads, and which outputs are on in each
switch position. The circuit is solved and must match that before a board is made; a load
counts as on above half the supply and off below a twentieth of it.

**Faults:** an open resistor or LED, only where it changes an output. The customer's retest
needs every output as declared, and an output that is on within 25 % of its level in the
drawn circuit.

| Check | Result |
|---|---|
| `ImportedCircuitContractTest`: line accounting, fifteen refusals, roles, declarations checked in a private simulator, preparation through the normal launch request, both sample circuits laid out for 8 of 8 seeds, every fault, a much larger resistor failing the retest and the right part passing | PASS |
| Built-in Browser, switched LED and load: R2 marked as a load, an incomplete declaration refused with the reason, board prepared, open LED found with DC volts across R1, replaced from the shop, retest passed | PASS |
| Built-in Browser, two switches and two LEDs: board prepared, four positions in the retest text, a second board made from the same circuit | PASS |
| Full gate (`verify-current-contracts.ps1`) | PASS, 240 Java suites |

## Not included

- Diodes, transistors, capacitors and ICs (IMPORT-2 and IMPORT-3).
- Saving a session or a replay code: neither can carry the circuit text yet, so keep the
  text to make the board again.
- Loading a file; the text is pasted.
- Resistor tolerance, power parts and LED colours other than the stocked red one.

Screenshots: [roles and declarations](roles-and-intent.jpg) ·
[declaration refused](declaration-refused.jpg) · [ticket](ticket.jpg) ·
[imported board](imported-board.jpg) · [retest passed](retest-passed.jpg).
