# X02 · Stress damage to parts

Before this task only resistors and fuses could be damaged in play. Now an abused part
of another kind fails too, and the failure is real in the circuit.

## What can fail

| Part | Limit, continuous | Fails | How a player can reach it |
|---|---|---|---|
| LED | 50 mA forward | open | Jumper across its series resistor, or a low resistor from the shop |
| Transistor | 0.6 A collector, 0.1 A base, 0.625 W | shorted C-E | Jumper across the base resistor, or supply to the base |
| MOSFET | 0.8 A, 1 W | shorted D-S | Not reached on current boards with the 0.5 A bench limit |
| Diode / zener | 1 A / 0.5 W | shorted | Not normally reached with the bench limit |
| Capacitor | its voltage rating; 1.5 V reversed if polarized | shorted | Needs trace cuts and jumpers to reverse or over-volt it |
| Relay coil | 1.5 × its nominal voltage | burned open | A 5 V relay fitted on a 12 V board |

Damage builds up in simulated time from how far over the limit the part is, so a short
touch only wears it. It belongs to the physical part: it follows the part into the tray,
survives power cycles and save/load, and only a different part is sound. Nothing on screen
says a part is damaged.

While a part is over its limit the game now runs board time faster. On a steady board the
drawn simulation passes well under a millisecond of board time per second, so without this
the LED above was still lit after ten seconds.

Imported circuits' capacitors were always rated 16 V (electrolytic) although imports allow
24 V. Their rating now follows the supply.

## Run

| Check | Result |
|---|---|
| Measurement of every board family, six seeds, faulted and repaired, plus four 30-part boards | No part above 84% of its limit (a relay coil); two seeds did not route, as before |
| `PartStressContractTest` | PASS, 147 assertions |
| Browser: jumper across R1 burns the LED (5 V across it, unlit) | PASS |
| Browser: replacing only the LED fails the retest; replacing R1 too passes it | PASS |
| Browser: save, reload, load; the old LED refitted reads OL in diode test, the new one 1.6 V | PASS (download captured in the page, file fed back to the picker; the load confirmation was accepted by script) |
| Full gate (`verify-current-contracts.ps1`) | PASS, 247 Java suites |

The browser checks were run on the LED board only. The transistor, relay coil, MOSFET,
diode and capacitor failures are covered by the solver test.

The first full gate run failed at `ImportedSupportContractTest`: the capacitor rating note
had been typed into `IMPORT-SUPPORT.md` instead of the importer's list that generates it. It
is now in `ImportSupport`. That suite and 21 save, repair, power and large-board suites
passed afterwards. The browser checks ran before that one-line change.

## Limits

- Fixed limits and a simple build-up rule, not thermal or energy models of real parts.
- Relay contact welding was not built: the bench supplies cannot pass enough current.
- Reverse breakdown of diodes and LEDs is not modelled.
- Resistors keep their own earlier damage rule, which still runs at the slow board clock.
- Chips take no stress damage.

Screenshots: [burned out](led-burned-out.jpg) ·
[burned part after reload](burned-led-after-reload.jpg) ·
[retest after both repairs](retest-passed-after-both-repairs.jpg).
