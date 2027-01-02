# TroubleshootJS

TroubleshootJS is an electronics troubleshooting game that runs in a browser. A
customer describes a fault, you examine an unfamiliar printed circuit board,
decide what to measure, repair it, and run the customer's retest. The aim is to
practise the reasoning of a repair bench, not to click the part the game has
already told you is bad.

It is a desktop alpha.

## The loop

1. Read a complaint, such as "the indicator does not light".
2. Look at the board: parts, pads, labels and copper.
3. Measure useful points.
4. Isolate a part or lead when an in-circuit reading is ambiguous.
5. Repair: replace a part, bridge a broken trace, or whatever the board needs.
6. Power up and retest.

Finding the failed part is not a win by itself. A wrong replacement value stays
electrically wrong, and the job is done only when the board behaves.

## What makes it honest

[CircuitJS](https://github.com/sharpie7/circuitjs1) is the electrical engine
under the board. Meter and scope readings come from the simulated circuit, not
from scripted answers, and your actions change that circuit. A board is offered
only after the game has checked that it works when healthy, shows a symptom with
the fault in it, and can be diagnosed and repaired with the tools you have.

This is a learning simulation. It is not a PCB design tool, a laboratory
instrument, or a guide to working on real mains equipment.

## What is playable

Pick a difficulty and press **Play** for a random circuit on a newly laid-out
board. Difficulty is how many parts the board has.

| Difficulty | Boards |
| --- | --- |
| EASY, 3-7 parts (11) | Indicator, indicator B, protected indicator, dual indicator, timing, supply warning, battery check, digit display, motor driver, BJT output driver, MOSFET output driver |
| MEDIUM, 8-16 parts (22) | Twin lamp panel, 555 timer, level warning, guard interlock, lamp driver, signal selector, relay reversing, alarm latch, shift light, JK control, AC lamp switch, fan controller, relay output, intermittent faults, sensor control, procedural control, delayed lamp, push-button light, button counter, signal preamp, shared rail, two-channel controller |
| HARD, 17 parts and up (2) | Multi-rail control (about 30 parts), isolated AC control (about 56 parts) |

PSYCHOTIC is listed but not available. You can also choose a specific circuit or
enter an exact seed.

**Your own circuit:** the main menu's **Import a circuit** takes CircuitJS
"Export As Text" made of one or two DC sources, resistors, default LEDs, silicon
diodes, NPN transistors, capacitors, one relay, up to two NAND gates or two
comparators, up to two switches or push buttons and wires. You say what should be
on in each switch position, or at each step of holding and releasing the buttons,
and the game turns it into a board with one failed part. A relay needs a 125 ohm
(5 V) or 720 ohm (12 V) coil with a diode across it, and cannot share a board with
a capacitor. A chip is powered from your source. Boards of up to 12 parts have been
tested. **Save challenge file** shares an imported board; the file holds your circuit
text and can also be saved partway through a repair. See the
[full support list](docs/IMPORT-SUPPORT.md).

On the bench:

- multimeter: DC and AC volts, DC milliamps in series, resistance, continuity, diode test, a logic probe, capacitance and part surface temperature;
- two-channel oscilloscope;
- signal generator: sine or square at 100 Hz or 1 kHz, clipped to any two points;
- bench supplies with current limits;
- lift a lead, remove a part, buy a replacement and install it;
- jumper wires and trace cuts, viewed from either side of the board;
- after a passed job, hand the board back: if the repair leaves something failing, it returns;
- open an optional job review that scores wasted and damaged parts, not measurements or time;
- save and load sessions, replay codes, and a problem report that does not give
  the fault away.

## Play

**From a download:** extract the zip and double-click `Start TroubleshootJS.cmd`.
It needs Windows and Edge or Chrome, and nothing else. See the `README.txt`
inside.

**From source:** you need Windows PowerShell and a 64-bit JDK 8. Double-click
[`Start TroubleshootJS.cmd`](Start%20TroubleshootJS.cmd), or:

```powershell
.\scripts\build.ps1 -JavaHome 'C:\path\to\jdk8'
```

```powershell
.\scripts\start-preview.ps1 -QuickPlay -OpenBrowser
```

```powershell
.\scripts\stop-preview.ps1
```

The first build downloads the pinned GWT 2.7.0 jars from Maven Central and
checks their hashes. If PowerShell blocks scripts, run them with
`powershell.exe -NoProfile -ExecutionPolicy Bypass -File <script>`.

**Make a download:** from a clean checkout,

```powershell
.\scripts\package.ps1 -JavaHome 'C:\path\to\jdk8'
```

writes a zip to `dist/` with the built game, a small local server, licences and
the matching source.

## More

- [Support policy](SUPPORT.md): what is supported and how to report a problem.
- [Contributing](CONTRIBUTING.md): how the code is checked.
- [Roadmap](docs/ROADMAP.md) and [architecture](docs/ARCHITECTURE.md).

## How it is built

TroubleshootJS is developed extensively with AI coding agents. The maintainer
decides what the simulator should do and whether its electronics and
troubleshooting behaviour make sense; changes are built, tested and checked
against CircuitJS behaviour before they are accepted.

## CircuitJS heritage and credits

TroubleshootJS is a modified version of CircuitJS1, written by Paul Falstad as a
Java applet and adapted to the browser with GWT by Iain Sharp.

- [Paul Falstad's page](http://www.falstad.com/circuit/) and
  [source](https://github.com/pfalstad/circuitjs1)
- [Iain Sharp's page](http://lushprojects.com/circuitjs/) and
  [source](https://github.com/sharpie7/circuitjs1)

Thanks to: Edward Calver for 15 new components and other improvements; Rodrigo Hausen for file import/export and many other UI improvements; J. Mike Rollins for the Zener diode code; Julius Schmidt for the spark gap code and some examples; Dustin Soodak for help with the user interface improvements; Jacob Calvert for the T Flip Flop; Ben Hayden for scope spectrum; Thomas Reitinger, Krystian Sławiński, Usevalad Khatkevich, Lucio Sciamanna, Mauro Hemerly Gazzani, J. Miguel Silva, and Franck Viard for translations; Andre Adrian for improved emitter coupled oscillator; Felthry for many examples; Colin Howell for code improvements. LZString (c) 2013 pieroxy.

Thanks also to @Immortalin for the initial work applying Electron to
CircuitJS1.

## License

This program is free software; you can redistribute it and/or
modify it under the terms of the GNU General Public License
as published by the Free Software Foundation; either version 2
of the License, or (at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

The complete licence text is in [`COPYING.txt`](COPYING.txt). Other bundled
software is listed in [`packaging/THIRD-PARTY-NOTICES.txt`](packaging/THIRD-PARTY-NOTICES.txt).
