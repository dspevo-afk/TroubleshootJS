# U08 · LED brightness follows the solved current

**Closed 2026-12-27.** An installed LED now glows in 12 steps on CircuitJS's own logarithmic curve,
from the current the solver puts through it. Before this it was either lit (1 mA or more) or dark.

The card also asked for restrained copper, pad, body and board surface work. That was already in the
renderer from earlier milestones (highlighted copper, plated lands and contact collars, shaded part
bodies, board bevel and shadow), so nothing was added.

## Run

| Check | Result |
|---|---|
| `A03OperationalStateRuntimeContractTest`: brightness curve (reverse, below the floor, rising, saturation), loose parts, replacement rebinding | PASS |
| Full native gate | PASS, 219 Java suites with independent oracles |
| Player build | PASS, identity `8902166484e71f11` |
| Built-in Browser, replay `tsj-alpha/7/EASY/LED_INDICATOR/1`, parts bought in the shop and fitted as R1 | PASS |

Screenshots: [33 kΩ, about 0.1 mA, dark](led-33k-dark.jpg) ·
[4.7 kΩ, about 0.7 mA, dim](led-4k7-dim.jpg) · [330 Ω, full](led-330-full.jpg). The 4.7 kΩ and
330 Ω captures are from the build before the 0.2 mA floor was added; the floor does not reach them.

## Limits

- Below 0.2 mA the board shows no light, although a real red LED can be faintly visible there. The
  complaint "does not light" depends on it.
- The browser check used the single-LED board. The 555 and two-LED boards share the same drawing path
  and were not looked at separately.
- No frame-cost measurement. The board is re-projected when an LED changes step, at most 12 steps.
