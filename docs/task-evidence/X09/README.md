# X09 · Packaging, accessibility and support

**Status:** in progress (2026-12-29).

## Delivered

- `scripts/package.ps1`: a download with the compiled game, a loopback-only
  server, player notes, licences and the matching source.
- README, `SUPPORT.md` and `CONTRIBUTING.md` rewritten; About text corrected.
- Keyboard: Tab on the board canvas or with nothing focused flipped the board and
  swallowed the key, so focus could not move forward past the canvas. Tab now
  flips only while the pointer is over the board. The canvas has a label.
- Licences: GPL text, Apache 2.0 for the GWT runtime, and notices for CircuitJS1,
  the Sun and GNU Classpath derived files and LZ-String. The icon fonts are left
  out of the download; no icon-font element exists on the player screens.

## Checks (reference PC, built-in browser)

| Check | Result |
| --- | --- |
| Tab from the workbench, pointer off the board | PASS: every control in turn, past the canvas and round again |
| Tab with the pointer over the board | PASS: focus stays, view flips |
| Repair from buttons and lists (remove, shop, tray, install) | PASS: all are focusable buttons or selects; activated by script, not all by key |
| Package extracted outside the repository: all requests | PASS: no missing files |
| Packaged game: new board, replay code on a fresh page, save and restore, problem report | PASS, no page errors |
| Server: path traversal, foreign Host, POST | 404, 403, 405 |
| Two full builds and packages of the same source | PASS: byte-identical zips |
| Build from the source inside the package (GWT jars supplied) | PASS |
| Personal email or user paths anywhere in the package | none found |
| Full native gate on the final code | PASS: 224 Java suites and independent oracles |

## Not done

- A PC that has never built the project, another browser, a screen reader.
- Publishing the download anywhere (owner decision).
- A destination for problem reports: GitHub Issues is disabled; reports are
  copied by hand.
