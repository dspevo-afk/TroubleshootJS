# Support policy

TroubleshootJS is a desktop alpha. There is no guaranteed support.

## Supported

| | |
| --- | --- |
| System | Windows 10 and 11 |
| Browser | Current Microsoft Edge or Google Chrome |
| Input | Mouse and keyboard |

Firefox, Safari, macOS, Linux, phones and tablets are **untested**. Speed has
been measured on one reference PC only; large boards can take up to a minute to
prepare, and preparation stops at a time limit on a slow machine.

The game runs entirely on your computer. It has no accounts and sends nothing
over the network.

## Versions, saves and replay codes

Only the current version is read. **An update may stop older session files
(`.tsjsave`) and replay codes from working**, and the game then rejects them
without changing the current board. Keep the download you made a save with if
you want to open it later. Calling a release alpha, beta or 1.0 does not by
itself promise compatibility between versions.

## Accessibility

What is provided:

- Tab and Shift+Tab move between controls, and Enter activates them.
- The Board view button places probes, chooses parts, solders jumpers and picks
  the trace cut tool from the keyboard. Cutting a particular trace still needs
  a pointer.
- Settings offers higher contrast, larger text and reduced motion.
- Controls are labelled, and labels describe only what is visible on the bench.

Known limits:

- The board drawing and the oscilloscope trace are not described to screen
  readers.
- No screen reader has been tested.
- Some meter buttons are drawn but do nothing; they are labelled "not
  implemented".

## Reporting a problem

Open the main menu and choose **Report a problem**. It builds a text report with
the replay code and build identity, without giving away the fault. Nothing is
sent automatically: copy the text and send it to whoever gave you the download.
