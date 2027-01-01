# V03 — The rest of the screen

2026-12-31, on `master`. Third stage of the visual pass.

## What changed

Graphite top bar and tool keys with the meter's amber as the accent, in place of the purple
theme; dialogs with a dimmed backdrop; the job ticket as a sheet of paper; a new title,
loading bar and shop cards; shop pictures coloured like board parts; a silver tray handle.
Styles only, plus one attribute that tells the shop's stylesheet which part it is drawing.

## Limits

- The bench stays the same maple wood.
- Every shop resistor still shows the same picture; it does not draw that value's bands.
- The high-contrast preference was checked on the settings dialog only.

## Run

| Check | Result |
|---|---|
| Browser: main menu, new board, ticket, workbench, shop, supply popover, settings, high contrast on and off; no console errors | PASS (looked at) |
| `tests/contracts/u04_ui_contract.mjs` | PASS: 168 assertions (jsdom 31.3.0) |
| `tests/contracts/tray_drawer_contract.mjs` | PASS: 22 checks |
| Full gate (`verify-current-contracts.ps1`) | PASS: 252 suites |

![Menu](menu.jpg)
![Ticket](ticket.jpg)
![Workbench](workbench.jpg)
![Shop](shop.jpg)
