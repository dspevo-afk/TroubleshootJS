# What circuit import accepts

Generated from the importer by `ImportedSupportContractTest`; do not edit by hand.
Paste CircuitJS's text export (File, then Export As Text).

## Limits of one board

| Part | Most |
|---|---|
| Resistors on the board | 8 |
| LEDs | 3 |
| Diodes | 3 |
| Transistors | 2 |
| Capacitors | 2 |
| NAND gates or comparators, one kind | 2 |
| Relays | 1 |
| Switches or push buttons | 2 |
| Resistors marked as outside loads | 2 |
| Switches and outside loads together | 3 |
| DC sources | 2 |
| Separate connections | 16 |
| Parts meeting at one point | 9 |

Boards of up to 12 parts have been built and checked. A larger circuit within these limits
may be refused when its board is laid out.

Not accepted together: a relay with a capacitor, a chip with a second source,
or push buttons with switches, capacitors or chips.

Fitting within these limits does not promise a board. The circuit must also do what you say it does,
be laid out on one copper side and be small enough to check. See the size record in
[IMPORT-5](task-evidence/IMPORT-5/README.md).

## Every CircuitJS element

| Code | Element | What happens | Conditions |
|---|---|---|---|
| `r` | Resistor | Fitted on the board | Standard E12 value, 10 ohm to 1 Mohm; may be marked as an outside load |
| `c` | Capacitor | Fitted on the board | 10 nF, 100 nF or 1 uF, with no starting voltage |
| `209` | Electrolytic capacitor | Fitted on the board | 1, 33 or 220 uF, with no starting voltage; rated 16 V, more for a higher supply |
| `d` | Diode | Fitted on the board | The default silicon diode model |
| `162` | LED | Fitted on the board | The default LED model; fitted as a red LED |
| `t` | Transistor | Fitted on the board | NPN, default model, gain 100 |
| `178` | Relay | Fitted on the board | One pole, 125 or 720 ohm coil, diode across it; fitted as the stock relay |
| `151` | NAND gate | Fitted on the board | Two inputs, no Schmitt trigger; two gates share one chip on your supply |
| `401` | Comparator | Fitted on the board | Two share one open-collector chip on your supply |
| `s` | Switch or push button | Wired to the board from outside | Up to two |
| `v` | Voltage source | Wired to the board from outside | Steady DC, 1 V to 24 V; up to two |
| `R` | Supply rail | Wired to the board from outside | Positive steady DC, with a ground symbol |
| `w` | Wire | Becomes copper |  |
| `g` | Ground | Becomes copper | On a supply's negative side |
| `370` | Ammeter | Becomes copper | Read as a plain connection |
| `x` | Text | Left off; it carries no current |  |
| `b` | Box | Left off; it carries no current |  |
| `p` | Voltage probe | Left off; it carries no current |  |
| `O` | Output probe | Left off; it carries no current |  |
| `368` | Test point | Left off; it carries no current |  |
| `403` | Scope on the schematic | Left off; it carries no current |  |

Refused by name: Antenna (`A`), Inverter (`I`), Logic input (`L`), Logic output (`M`),
Changeover switch (`S`), Transformer (`T`), Op-amp (`a`), MOSFET (`f`), Current source (`i`),
JFET (`j`), Inductor (`l`), Memristor (`m`), Noise source (`n`), Zener diode (`z`),
AND gate (`150`), OR gate (`152`), NOR gate (`153`), XOR gate (`154`), D flip-flop (`155`),
JK flip-flop (`156`), Seven-segment display (`157`), VCO (`158`), Analog switch (`159`),
Analog changeover switch (`160`), Phase comparator (`161`), Ring counter (`163`), Counter (`164`),
555 timer (`165`), Digital-to-analog converter (`166`), Analog-to-digital converter (`167`),
Latch (`168`), Tapped transformer (`169`), Sweep generator (`170`), Transmission line (`171`),
Variable supply rail (`172`), Triode (`173`), Potentiometer (`174`), Tunnel diode (`175`),
Varactor (`176`), Thyristor (`177`), Current conveyor (`179`), Tri-state buffer (`180`),
Lamp (`181`), Schmitt buffer (`182`), Schmitt inverter (`183`), Multiplexer (`184`),
Demultiplexer (`185`), Parallel-in shift register (`186`), Spark gap (`187`),
Sequence generator (`188`), Serial-in shift register (`189`), T flip-flop (`193`),
Monostable (`194`), Half adder (`195`), Full adder (`196`), Seven-segment decoder (`197`),
AM source (`200`), FM source (`201`), Diac (`203`), Triac (`206`), Labelled node (`207`),
Custom logic (`208`), Data recorder (`210`), Audio output (`211`),
Voltage-controlled voltage source (`212`), Voltage-controlled current source (`213`),
Current-controlled voltage source (`214`), Current-controlled current source (`215`),
Ohm meter (`216`), Thermistor (`350`), Light-dependent resistor (`374`), Darlington pair (`400`),
Transconductance amplifier (`402`), Fuse (`404`), LED array (`405`), Custom transformer (`406`),
Optocoupler (`407`), Stop trigger (`408`), Real op-amp (`409`), Subcircuit (`410`),
Audio input (`411`), Crystal (`412`), Static RAM (`413`), Time-delay relay (`414`),
DC motor (`415`), Make-before-break switch (`416`), Game supply model (`450`),
Game fuse model (`451`), Game relay model (`452`), Game load model (`453`),
Game linear regulator (`454`), Game switching regulator (`455`), Game source model (`456`),
Game sensor model (`457`), Game converter model (`458`), Game controller model (`459`),
Game cracked resistor model (`460`).
