# IMPORT-5 — supported subset, size limits and challenge files

**Result (2026-12-30):** done within the limits below.

## What changed

- [`docs/IMPORT-SUPPORT.md`](../../IMPORT-SUPPORT.md) lists every element CircuitJS can write.
  It is generated from the importer, and a test fails if the two differ.
- No quiet changes: a capacitor with a starting voltage and a redefined stock model are
  refused; the stock relay, chip packaging and LED color are stated on the check table.
  Ammeters are read as wire; probes, test points and scopes are listed as left off.
- A pasted link or a non-text export is named as such.
- **Save challenge file** shares an imported board; **Save session** now works on one. Both
  carry the circuit text and are checked and built again when opened. Neither names the fault.
- Fixed: a circuit with two transistors passed its checks and then failed to build.

## Size record

Three resistor, diode and LED strings behind one switch, each size built with three seeds:

| Board parts | Faults | Built | Check steps (limit 640) |
|---|---|---|---|
| 6 | 6 | 3/3 | 156 |
| 8 | 8 | 3/3 | 256 |
| 10 | 10 | 3/3 | 390 |
| 12 | 12 | 3/3 | 552 |
| 14 | 14 | 0/3 | did not route on one copper side |

The published size is 12 parts. One circuit shape was measured; other shapes within that size,
or with two switches, may still be refused when built. The routing and check limits were not
raised.

## Corpus

[`tests/fixtures/import-corpus`](../../../tests/fixtures/import-corpus/manifest.txt) holds 25
circuits: 14 that must become playable boards and 11 that must be turned away at a stated step
for a stated reason, the same way twice. The corpus suite plays every fault of the three boards
no other suite plays.

## Checks

| Check | Result |
|---|---|
| Imported support, corpus, scale, circuit, chip and relay suites | PASS |
| GWT build | PASS |
| Browser: two-transistor board built, shared, reopened after reload | PASS |
| Browser: saved partway, reopened with R2 still off, repaired, retest passed | PASS |
| Browser: edited file refused, current board kept | PASS |
| Full gate (`verify-current-contracts.ps1`) | PASS, 245 Java suites |

In the browser the download and the file picker were stood in for by page script: the save
buttons were clicked and their output captured, then handed back to the load control. No file
was written to or read from disk.

## Not done

Refused elements stay refused. Files made by a later version of the importer are not opened,
and there is no conversion of older ones.
