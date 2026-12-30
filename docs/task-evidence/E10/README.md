# E10 · Sequential logic

**Done.** Five boards. The first two:

- **Push-button light board:** a 74LVC1G74 D flip-flop wired to toggle, eight faults.
- **Button counter board:** a 74HC393 dual 4-bit counter whose two lowest bits drive lamps, eight
  faults.

Both have a power-on reset capacitor, a reset button, a replaceable chip and are offered as MEDIUM.

Added later, all EASY with a replaceable chip:

- **Alarm latch board:** a set-reset latch holds an alarm until reset, eight faults.
- **Shift light board:** a 74HC164 moves a switch's state along two lamps per button press, eight
  faults.
- **JK control board:** a JK flip-flop sets, clears, changes over and holds, nine faults.

Crystals and oscillator modules are not built; the card asks for them only where a board uses one.

## Run: push-button light board

| Check | Result |
|---|---|
| `E10ToggleLightContractTest`: two healthy boards, one toggle per press, none while held or when held at power-up, eight faults on each, chip replacement, routing over job steps | PASS |
| `E08EveryBoardCopperContractTest`: cuts and jumpers on every player board | PASS, 15220 assertions |
| Player build | PASS, identity `1a0f91567a339798` |
| Built-in Browser, New board at MEDIUM: diagnose an open LED1 (Q and anode at 3.3 V, lamp dark), power off, remove it, buy a red LED, fit it, toggle, retest | PASS |
| Built-in Browser, New board timing, two boards | PASS, ticket in 18.0 s and 17.7 s, longest main-thread task 0.9 s |
| Full gate | PASS, 223 Java suites and the independent seed, value and role oracles |

The first player runs rejected every candidate, which the contract tests could not show: the
player's own diagnostic proof runs only with a rendered board. Three causes, fixed in turn: resistance
checks ran while C1 was still charged; the proof did not fit the 640-step budget; and a proof with
capacitor waits grades as MEDIUM while the board was registered as EASY.

The first full gate run stopped at the script's own list of MEDIUM boards, which now names this one.
The second was cut off by a PC restart and reported no failure.

Screenshots: [LED1 removed, tray](light-led-removed.jpg) · [retest passed](light-retest-passed.jpg).

## Run: button counter board

| Check | Result |
|---|---|
| `E10ButtonCounterContractTest`: two healthy boards, one count per release, all four bits past wrap, power-on reset, eight faults on each, chip replacement, routing over job steps | PASS, 274 assertions |
| `E08EveryBoardCopperContractTest`: cuts and jumpers on every player board | PASS, 15818 assertions |
| Routing a stand-in with the same parts and nets on 16 seeds | PASS, at most 84 routing attempts (limit 800), slowest 1.8 s |
| Player build | PASS, identity `5cc00e668f3f68ed` (Browser runs on `2c517737633fbacc`; only a developer check changed after) |
| Built-in Browser, New board at MEDIUM: diagnose a dead bit-0 output (pin 3 at 48 mV while TWOS counts), power off, remove U1, buy a 74HC393, fit it, count, retest | PASS |
| Built-in Browser, New board timing, two boards | PASS, ticket in 25.5 s and 26.9 s, longest main-thread task 1.5 s |
| Full gate | PASS, 224 Java suites and the independent seed, value and role oracles |

The first design used two flip-flop chips. It did not route on one-sided copper: about half the
seeds failed and no placement grouping helped, so the board uses one counter chip.

The first full gate on this board stopped when `A02CandidateContractTest` ran 63 s against its 60 s
limit. Its developer route list rebuilt and re-routed a board for every fault; it now builds each
fixture seed once (47 s). No check or limit changed.

Screenshots: [bit 0 dead while TWOS counts](counter-dead-bit.jpg).

## Limits

- The chip models have no propagation or ripple delay, setup or hold time, metastability or contact
  bounce. A floating input reads low. An open C1 or R1 therefore has no symptom on either board and
  is not a fault.
- A restored session and a power cycle put the light back to STANDBY and the count back to zero.
- Browser repair covered one fault per board. The others are covered by the contract tests only.
- A new light board takes about 18 s to prepare and a counter board about 26 s, against 4 s for the
  guard interlock board. Eight faults each replay the whole diagnosis, and the capacitor adds two
  waits to each. The counter board also pauses the page for up to 1.5 s at a time while preparing
  (15 pauses over 0.5 s in one run); the cause was not profiled.

## Run: alarm latch, shift light and JK control boards

| Check | Result |
|---|---|
| `E10SequentialBoardsContractTest` and `E10JkControlContractTest`: healthy boards at both voltages, every fault with exactly one complaint, chip replacement, routing over job steps, the latch holding and clearing with power, bits moving one place per press | PASS, 275 assertions |
| Physical matrix, 20 seeds each | PASS, 20 of 20 each |
| Built-in Browser, alarm latch: alarm held after reset, R2 read OL, replaced, latches and resets, retest passed | PASS |
| Built-in Browser: shift light and JK boards prepared with their tickets showing the fault | PASS |
| Full gate | PASS, 234 Java suites and the independent seed, value and role oracles |

These boards judge a sequence worked from power-up, so a retest runs the whole sequence
and then puts the switches and the chip's memory back.

Screenshots: [alarm will not reset](alarm-will-not-reset.jpg) ·
[shift light dark](shift-light-dark.jpg).
