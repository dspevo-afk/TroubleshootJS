# U09 · Two-channel oscilloscope

2026-12-27. Ownership is in [ARCHITECTURE.md](../../ARCHITECTURE.md) (two-channel scope).
**Status: closed 2026-12-27**, once the inputs loaded the circuit.

## What a player can do

Select **Hz** on the meter. The black probe is the ground of both channels. Left click places the red
CH1 probe; press **CLICK: CH1** to make left click place the blue CH2 probe. Each channel has its own
volts per division and DC or AC coupling. Time per division is shared. The trigger edge and trigger
channel are selectable. **MATH 1-2** draws CH1 minus CH2, **HOLD** freezes the screen, **CH2 OFF**
removes the second probe and **EXIT SCOPE** returns the meter. Each channel line shows frequency and
period, or why it cannot, and `CLIP` when the trace leaves the screen. Each connected input puts
10 MOhm between its tip and the ground clip, so the scope loads the circuit as the DC V meter does.

## Also fixed

A triggered trace anchored on the newest edge, which left most of the screen empty. It now uses the
newest edge that already has 80% of a screen after it.

## Checks

| Check | Result |
|---|---|
| Full native gate, final source | See [TASK_REPORT.md](../../TASK_REPORT.md) |
| `U09TwoChannelScopeContractTest`: math at shared instants only, trigger choice, clipping, and on the real solver with the seed 0 555 board: two channels with identical timestamps, output switching and capacitor ramp, both cleared by a board change; each connected input draws its 10 MOhm current, passes the board audit and unloads | PASS |
| `U03ObservationContractTest`, `BenchInstrumentPresentationContractTest` | PASS |
| Player build, real clicks, `tsj-alpha/7/EASY/TIMER_555/0`: two traces, 5 V/div, math, hold, AC coupling on a held capture, power off drops the hold, CH2 off, exit | PASS |
| Same board with loaded inputs: two live traces, power cycle, DC V reads 4.989 V after leaving the scope, R3 removed with both inputs connected | PASS |

The browser check found that the first build drew no traces: GWT had rewritten a comparison that
relied on `NaN`. The Java tests could not see it.

## Screenshots

| File | State |
|---|---|
| `01-two-channels.jpg` | 555 output (CH1, clipped at 1 V/div) and timing capacitor (CH2) |
| `02-math-held.jpg` | CH1 at 5 V/div, CH1 minus CH2, held |
| `03-ac-coupling.jpg` | CH2 AC coupled on the held capture |
| `04-power-off.jpg` | Power off: hold dropped, CH2 removed, no signal |

## Limits

- Inputs are 10 MOhm with no capacitance, so a probe does not slow a fast edge.
- A channel showing `REF?` is not connected, so it loads nothing; a real ground clip would still be.
- **History is 8,192 solver steps per channel.** On the 555 boards (0.1 ms steps) that is 0.8 s. On
  boards at the default 5 microsecond step it is 41 ms, so 20 ms and 100 ms per division read
  `WINDOW`. This limit is older than U09.
- The 555 flasher's 0.48 s period often fits only one rising edge in 0.8 s, so its frequency reads
  `FREQ?` part of the time.
- No screen-frame or input-latency measurement was taken.
- jsdom UI tests not run (jsdom is not installed).
