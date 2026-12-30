# U11 · Bench signal generator

**Done:** a signal generator on every board, and one board that cannot be solved without it.
Not built: waveforms other than sine and square, a choice of output impedance, and saving the
generator's state in a session file.

The meter's GEN button opens the panel. A left click clips the red output lead to a pad and a
right click the black one. Sine or square, 100 Hz or 1 kHz, 100 mV to 5 V peak, 0 to 5 V DC
offset, 600 ohm output. It stays on while the meter and scope are used.

| Situation | What happens |
|---|---|
| Output off | The generator is not in the circuit at all |
| Low-voltage overload, such as a supply rail | The output sags through its 600 ohms |
| More than 30 V across the clips, such as the mains | The output cuts out and says so |
| Ohms, continuity or diode test while it runs | Refused with "GEN ON" |
| Board swap, board reset, customer retest | Output off and clips removed |

**The board that needs it** is the signal preamp (MEDIUM): one NPN stage whose sensor is not
on the bench. An open coupling capacitor moves no DC voltage, so the player has to inject a
signal and see where it stops. Six faults: R1, R3 or R4 open, C1 or C2 open, and the
transistor's collector open. The board is MEDIUM because the existing difficulty rule counts
its timing waits.

Two changes reach beyond the new feature:

- The AC volts range reads up to 200 Hz, so the board's signal is 100 Hz.
- A non-repeating drift under 2 mV now reads 0 V on AC volts instead of "WINDOW". Without
  this, the output capacitor taking up the meter's own load made some points unreadable.

The greyed µA button was replaced by GEN.

| Check | Result |
|---|---|
| `U11SignalGeneratorContractTest`: loading, settings, readings at every traced point for every fault, supply conflict, over-voltage cut-out, meter refusal, cleanup | PASS, 61 assertions |
| `U11PreampContractTest`: both supplies, every fault and complaint, repairs including a too-small capacitor, routing | PASS, 52 assertions |
| Built-in Browser, open C1: all DC voltages normal, 70 mV RMS into C1 and 0 V out, scope shows the injected sine, capacitor bought and fitted, customer retest passed | PASS |
| Built-in Browser, AC lamp board: output clipped across line and neutral cuts out | PASS |
| Full gate (`verify-current-contracts.ps1`) | PASS, 238 Java suites |

Limits: preparing the preamp took about 10 s in the one timed run. Injecting into a counter or
latch can change its state, and a restored session does not replay that.

Screenshots: [generator clipped to the input](generator-clipped-to-input.jpg),
[no signal at the base](no-signal-at-base.jpg),
[the injected signal on the scope](scope-on-injected-signal.jpg),
[cut-out across mains](protection-across-mains.jpg).
