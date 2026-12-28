# E10 · Sequential logic

**In progress.** The first board is done: a push-button light control on a replaceable 74LVC1G74
D flip-flop, wired to toggle, with a power-on reset capacitor and a reset button. It is offered as
MEDIUM with eight faults. A clocked counter board is next; SR, JK and shift-register parts wait for
a board that uses them.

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

Screenshots: [ticket](01-ticket.jpg) · [Q high, ON lamp dark](02-q-high-lamp-dark.jpg) ·
[LED1 removed, tray](03-led-removed.jpg) · [repaired, ON lit](04-on-lamp-lit.jpg) ·
[retest passed](05-retest-passed.jpg).

## Limits

- The flip-flop model has no propagation delay, setup or hold time, metastability or contact
  bounce, and reads a floating input as low. An open C1 or R1 therefore has no symptom and is not a
  fault.
- A restored session and a power cycle both put the light back to STANDBY.
- Browser repair covered one fault (open LED1). The others, and the chip swap, are covered by the
  contract test only.
- A new light board takes about 18 s to prepare, against 4 s for the guard interlock board. Eight
  faults each replay the whole diagnosis, and the capacitor adds two waits to each.
