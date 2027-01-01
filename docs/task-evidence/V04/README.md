# V04 — Board variety

2027-01-01, on `master`. A follow-up to the [visual pass](../V03/README.md).

## What changed

Each board now has one of six mask colours (green is the most common; also blue, black, red,
purple, brown) and one of five outlines (rounded, cut corners, notched, waisted, one keyed
corner), four mounting holes, a mock part number and revision, a date code and a square code.
The underside says SOLDER SIDE. Repair jumpers are yellow on blue and purple boards.

## Choices

- Everything new is painted in a narrow rim outside the layout outline, so no part, trace,
  label or probe target moved. The fit-bench view now includes the rim.
- A board's look is worked out from its visible layout alone, so it cannot hint at the fault
  and it draws on no random stream. The same board always looks the same.
- Holes are drawn as bare unplated holes and there is no decorative copper, so nothing new
  looks like something a probe should read.

## Limits

- The shapes are gentle: the rim is narrow so that it never reaches the meter.
- Every board is still a rectangle at heart.
- Purple and brown boards were not looked at in the browser.

## Run

| Check | Result |
|---|---|
| Player build | PASS |
| `PcbBoardFinishContractTest` (new): the layout area stays board, holes and markings stay in the rim, over 2000 shapes | PASS |
| `verify-renderer-boundary.ps1` | PASS |
| Browser: black, blue, red and green boards on `led`, `timed-lamp` and `relay`; no console errors | PASS (looked at) |
| Browser, `led` seed 13: DC V with real clicks read 9 V; jumper soldered; bottom copper view | PASS |
| `verify-browser.ps1` | NOT RUN: not certified on this build, see [V02](../V02/README.md) |
| Full gate (`verify-current-contracts.ps1`) | PASS: 253 Java suites and the seed/value/role oracles |

The top-side pictures were taken before a last change that only touched the underside label.

![Black](black-chamfered.jpg)
![Red](red-notched.jpg)
![Green](green-keyed.jpg)
![Underside](blue-solder-side.jpg)
