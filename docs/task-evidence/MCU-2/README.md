# MCU-2 · Programmed controller and fan board

**Done:** one controller part and one EASY board that uses it, on the chip and part-service
path the other boards use. **Not built from the card:** PWM, adjustable clock sources and a
second program.

The fan controller board (5 V) reads an off-board temperature sensor and a guard switch,
lights a run lamp and switches a fan through a transistor. The fan runs when the sensor is
hot and the guard is closed, for 20 ms after it cools, and never with the guard open.
Behaviour rules are in the [MCU-1 contract](../MCU-1/README.md).

Seven faults: R1 (reset pull-up), R3 (sensor divider), R4 (transistor base) or R5 (lamp)
open, the transistor's collector open, or the controller's drive or lamp output dead. An
open R1 looks like a dead controller, which is the point: its reset pin reads 0 V.

| Check | Result |
|---|---|
| `McuFanControllerContractTest`: levels and loading at the pins, guard and run-on, brownout with its hysteresis and start-up delay, all seven faults and their complaints, blank and programmed replacement parts, routing over job steps | PASS |
| Built-in Browser, dead controller output: lamp lit, sensor input 3.75 V and guard input 4.99 V, output only 49 mV; programmed part bought and fitted, customer retest passed | PASS |
| Built-in Browser: session saved and loaded with the replacement fitted, hot sensor, open guard and power off | PASS (the save was captured in the page, not written to disk) |
| Built-in Browser: a board prepared in 10 s | PASS |
| Full gate (`verify-current-contracts.ps1`) | PASS, 239 Java suites |

## Decisions

- **The guard input's pull-down is inside the chip.** With it as a board resistor the
  router could not finish the board; without it, 8 of 8 seeds routed.
- **The controller's pinout was chosen for routing.** The first order made one seed route
  for 6 s; the chosen one routes six seeds in 5.4 s in total.
- **Short timers and a 0.2 ms solver step.** Start-up is 10 ms and run-on 20 ms. With 20 and
  50 ms and a 0.1 ms step one board took 25 s to prepare and its test cohort overran 60 s.

## Limits

The fan is its winding resistance. The status lamp is steady, not a heartbeat blink. The
pin names of the controller are listed in the Board view panel, not printed on the board.

Screenshots: [output pin low](output-pin-low.jpg) · [sensor input hot](sensor-input-hot.jpg) ·
[controller parts in the shop](blank-and-programmed.jpg) · [new controller in the tray](new-controller.jpg) ·
[retest passed](retest-passed.jpg).
