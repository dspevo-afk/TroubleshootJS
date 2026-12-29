# E12 · Driver, reference and interface parts

**Done for the four groups its boards use.** All boards are EASY, with a replaceable chip.

| Board | Part | Faults |
|---|---|---|
| Lamp driver (5 or 12 V) | ULN2003 driver array | 8 |
| Supply warning (3.3 or 5 V) | MCP120 reset supervisor, 2.90 and 4.50 V | 5 |
| Battery check (9 or 12 V) | TL431 shunt reference | 6 |
| Signal selector (3.3 or 5 V) | 74LVC1G3157 analog switch | 6 |

Optocouplers were already in the 56-part board and displays in E11. Current-sense
amplifiers, multiplexers wider than two-way and other drivers are not built; they wait
for a board that uses them.

## Run

| Check | Result |
|---|---|
| `E12LampDriverContractTest` | PASS, 102 assertions |
| `E12InterfaceBoardsContractTest`: two healthy boards of each, every fault with one complaint visible where the ticket opens, supervisor thresholds, reference trip point, chip replacement, wrong supervisor threshold, routing over job steps | PASS, 266 assertions |
| Physical matrix for the four families: 20 seeds each, routed and replayed | PASS, 20 of 20 each |
| Built-in Browser, lamp driver: dead lamp traced with DC volts, replaced, retest passed; chip replaced, saved, reloaded | PASS |
| Built-in Browser, supply warning: supervisor failure traced, 2.90 V part fitted (retest fails), 4.50 V part (retest passes) | PASS |
| Built-in Browser: three more boards of each new family prepared in about 2 s each | PASS, 9 of 9 |
| Full gate | PASS, 229 Java suites and the independent seed, value and role oracles |

## Found on the way

- The lamp driver routed on no seed until its five unused inputs were tied to ground:
  unconnected, they took the board past the supported envelope's 16 nets.
- Tickets on the new boards, and on the older guard interlock board, could open in a
  position where the complained-of lamp is correctly off. Each now opens where the
  customer would see it.
- A first full gate stopped on the candidate suite's 60 s limit (66 s with twenty
  families). Its route corpus is now split by family between two suites, with the same
  checks and the same limit.

## Limits

No current limit, thermal, delay or switching-time behavior in these chip models. With
the driver's return pin lifted its lamp stays faintly lit, through the grounded inputs'
own resistors.

Screenshots: [lamp B dead](lamp-b-dead.jpg) · [lamp B repaired](lamp-b-repaired.jpg) ·
[brownout warning repaired](brownout-warning-repaired.jpg).
