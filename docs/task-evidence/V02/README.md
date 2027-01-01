# V02 — Board and parts that look real

2026-12-31, on `master`. Second stage of the visual pass. "Before" is
[V01's picture](../V01/before.jpg).

## What changed

Painting only: resistors have swollen end caps and a rounded body; diodes, glass fuses and
links are shaded as cylinders; the LED is a domed lens whose halo appears only when current
flows; electrolytic capacitors show a sleeve, aluminium lid and vent score; ceramics,
transistors, screw terminals, relays, inductors and transformers have more depth and detail;
leads and parts cast shadows; pads and joints look like solder; the board has rounded corners,
a sheen and a cut edge. Sizes, positions, hit areas, probe points and markings are unchanged.

## Limits

- Shading leaves the middle of each part in its true colour, because bands are read there.
- The chips and regulators got the shared moulded-case shading, not their own artwork.
- The view is still from straight above. 3D was left out on purpose.

## Run

| Check | Result |
|---|---|
| Player build | PASS |
| `verify-renderer-boundary.ps1` | PASS |
| Browser, `timed-lamp` seed 2: power off; lift C2's lead; CAP reads 1.65 uF on the lifted lead; remove C2; tray shows it | PASS |
| Browser, same board: all five resistors' bands read as their exact colours along the middle | PASS |
| Browser, `relay` seed 3: relay, diode, MOSFET and terminals drawn | PASS (looked at) |
| `verify-browser.ps1`, no switches | NOT CERTIFIED: stopped after five developer routes timed out; the Player build has no developer hooks. Colour-reading flows not run |
| Full gate (`verify-current-contracts.ps1`) | PASS: 252 suites |

![Board](board.jpg)
![Removed part](removed-part.jpg)
