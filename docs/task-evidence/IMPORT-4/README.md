# IMPORT-4 · Relays, a second source and push buttons in imported circuits

**Done:** a pasted circuit with a relay, two supplies or push buttons becomes a playable
repair job.

**Added to IMPORT-3:**

- One single-pole CircuitJS relay with a 125 ohm (5 V) or 720 ohm (12 V) coil and a diode
  across the coil. It is fitted as the game's stock relay, is bought and replaced from the
  shop, and can fail with an open coil or a contact that no longer closes.
- A second DC source on its own connector. It may share the first source's ground or be
  completely separate; the meter then reads `REF?` between the two circuits.
- Push buttons. What the board should do is declared for a fixed sequence from switch-on:
  hold and release each button in turn, then the first one again. A start/stop holding
  circuit can be imported this way.

**Refused, with the reason:** a coil without a diode or with it backwards; a coil over its
rating or too weakly fed to switch reliably; more than 0.5 A through a contact; a relay that
chatters; one source pushing current into the other; sources joined directly or half joined;
push buttons mixed with switches, capacitors or chips; a relay with a capacitor; and, with
switches, behavior that depends on the previous position.

| Check | Result |
|---|---|
| `ImportedRelayContractTest` (new): relay posts against CircuitJS's own geometry, refusals, the meter across separate supplies, and a 12 V relay board, a two-supply board and a start/stop holding board, each laid out for 8 of 8 seeds with every fault repaired and the proof inside the budget | PASS |
| `ImportedCircuitContractTest` and `ImportedChipContractTest` | PASS |
| Built-in Browser, 12 V relay board: open R2 found with DC volts, replaced, retest passed | PASS |
| Built-in Browser, 5 V coil switching a separate 12 V circuit: `REF?` across the two, failed relay found and replaced from the shop, retest passed | PASS |
| Built-in Browser, start/stop holding board: shorted D1 found with the diode test, replaced, hold, release and stop behaved, retest passed | PASS |
| Full gate (`verify-current-contracts.ps1`) | PASS, 242 Java suites |

The browser runs set the pasted text and the behavior choices through the page's form
elements; the bench work used real clicks.

## Not included

- A relay together with a capacitor, so no time-delay relays. The one such board tried needed
  810 proof steps against the limit of 640; the limit was not raised.
- Switching one source on without the other: both follow the board's power control. Draw a
  switch to get that case.
- AC or clocked sources, inductors, coils with more than one pole, more than one relay, and
  parts that store state (flip-flops, counters, 555).
- A button order chosen by the author.
- Saving a session or a replay code (IMPORT-5).

Screenshots: [repaired relay board](relay-board-repaired.jpg) ·
[no reading across supplies](two-supplies-no-reference.jpg) ·
[button sequence form](button-sequence-form.jpg) ·
[holding after release](start-stop-holding.jpg).
