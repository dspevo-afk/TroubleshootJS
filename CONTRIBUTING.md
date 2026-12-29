# Contributing

- Read [`docs/ROADMAP.md`](docs/ROADMAP.md) for what comes next and
  [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) for where things live.
  [`AGENTS.md`](AGENTS.md) holds the working rules, including the product rules
  every change must keep: CircuitJS is the electrical truth, and the player
  never sees the answer.
- Build with `scripts/build.ps1` (JDK 8). Run the native contract tests with
  `scripts/verify-current-contracts.ps1`; the full run takes about an hour.
  `-Suite <Name>` runs one.
- Changes to what the player sees are checked in the running game with real
  input.
- Do not commit personal details, credentials or local paths.

This project is separate from CircuitJS1. Report TroubleshootJS problems as
described in [`SUPPORT.md`](SUPPORT.md), not to the CircuitJS1 maintainers.
