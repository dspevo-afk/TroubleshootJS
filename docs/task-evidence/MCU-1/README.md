# MCU-1 · Microcontroller approach

**Decision: a fixed program built into the chip model, with real electrical pins.** It is
not a processor emulator and takes no firmware or scripts. MCU-2 implements it.

## Comparison

Four approaches, judged against one fixture: a supply, a reset pin, an analog sensor
input, a door switch input, and a driven output. Only the chosen one was built; the others
were compared on paper, so no speed figures are claimed for them.

| Approach | For | Against |
|---|---|---|
| Behavioral: outputs are a function of the inputs | Simplest; nothing to restore | No start-up, run-on or memory, so it is just logic gates, which the game already has |
| **Fixed program: a small state machine with timers, inside one chip element** | Start-up delay, reset, brownout and run-on behave causally; same solver step and part-service path as the existing logic chips | One program per part number; no PWM yet |
| Scripts read by a generic chip | More programs without new code | A second language to design, check and secure, with no board that needs it |
| Emulating a small processor | Real firmware behaviour | Largest work and per-step cost; players would not diagnose anything they cannot measure at the pins |

A hybrid was not needed: nothing in the fixture is left unexplained by the fixed program.

## Contract

| Topic | Rule |
|---|---|
| Supply | Starts above 3.3 V, drops out below 3.0 V (brownout) or above 6 V; draws through 2 k ohm |
| Reset | Active low on a pin with no internal pull-up, so the board must hold it high |
| Inputs | Read against the supply with two thresholds; the guard input has a 50 k internal pull-down |
| Outputs | Push-pull through 40 ohm to its own supply pins; released when unpowered or in reset |
| Clock | Simulation time only; host time never moves the program |
| Start-up | Outputs released, then a 10 ms delay after reset lets go |
| State | Held in the chip element, changed only on accepted solver steps, lost with power |
| Resume | A restored session replays the player's actions and restarts the circuit, so the program boots again; no private state is saved |
| What the player can observe | Pin voltages, the status lamp and the load. There is no hidden register to read |
| Faults and repair | A dead output stage is a chip fault, repaired by fitting a programmed part; a blank part is sold and does nothing |
| Not supported | PWM, serial buses, analog output, sleep, watchdog, several programs on one part, user code |
