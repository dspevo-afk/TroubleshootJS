# X03 · Part temperature

The card makes X03 conditional on a diagnostic need. The need admitted here is one board,
"Shared rail board" (`WARM_RAIL`, MEDIUM): a filter capacitor and two clamp diodes sit
across the same rail and one of them leaks. Volts and ohms read the same at all three, so
the automatic solvability check rejects the board without temperature. The other way to
find the part is to lift them one at a time, which stays valid.

## What was built

- A **°C** meter mode on every board. It reads the surface of the part you have selected,
  installed or in the tray. It needs no probes and works with power on or off.
- One thermal mass per part: it settles at `25 °C + K/W × solved power` and approaches that
  with its own time constant, warming or cooling.

| Part | K/W | Time constant |
|---|---|---|
| Resistor under 1 W / 1 W and up | 200 / 50 | 12 s / 20 s |
| LED | 300 | 8 s |
| Diode, zener | 100 | 10 s |
| BJT / MOSFET | 200 / 60 | 10 s / 15 s |
| Electrolytic / ceramic capacitor | 60 / 150 | 20 s / 6 s |
| Relay coil | 60 | 60 s |

## Run

| Check | Result |
|---|---|
| `ThermalContractTest`: same volts for all three leaks, only the leaking part warm, one time constant warming and cooling, right and wrong repairs, readings on six other boards | PASS, 248 assertions |
| Browser, player build: seeds 0, 1, 2 and 5 pass preparation | PASS |
| Browser, seed 0: capacitor 44 °C, sound diode 25 °C, series resistor 51 °C | PASS |
| Browser, seed 0: unrepaired retest fails; removed capacitor cools in the tray; new one fitted, retest passes | PASS |
| Full gate (`verify-current-contracts.ps1`) | PASS, 248 Java suites |

The first full gate run failed at `QuickPlayContractTest`, which still expected the old
number of boards and refuses a "shorted diode" fault on a normal board. The leaks now have
their own fault types (`DIODE_LEAK`, `CAPACITOR_LEAK`). The density suite also found the new
board too sparsely laid out; the clamp diodes are now placed with the passive parts. The
browser checks above were repeated on that layout.

The second run failed at `E10ButtonCounterContractTest`: a step with a 500 ms solver limit
stopped at 39,477 of 40,000 steps. It takes about 310 ms here when the PC is idle, so the
margin is small. Reading every part's temperature on each step had added about 3%; the
reading is now taken every 31st step and the step costs what it did before. The limit and
the test are unchanged.

Only seed 0 was played through. On the indicator board the thermometer was tried only on a
part carrying no current.

## Limits

- Typical free-air figures, not package models: parts do not heat each other and the copper
  and airflow are ignored.
- Temperature never damages a part and does not change the circuit; X02 owns damage.
- Time is bench time, so a part warms at the same rate on a slow computer. It is not saved:
  a loaded session starts cold.
- Chips, connectors and transformers show no temperature.
- One board needs it. No complaint elsewhere depends on heat, and there is no thermal
  intermittent.

Screenshots: [leaking capacitor warm](leaking-capacitor-warm.jpg) ·
[retest passed](retest-passed.jpg).
