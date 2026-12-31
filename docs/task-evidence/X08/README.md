# X08 — Capacitance measurement

2026-12-31, on `master`.

## What was built

The meter's **CAP** mode, with power off. It applies 40 mV through 1 kohm and works the value
out from the voltage the solver produces; it never reads a part's set value. Range 1 nF to
10 mF. If something else conducts between the probes (below 1 Mohm) it shows `PATH` or
`SHORT` instead of a number, so a fitted capacitor usually needs a lead lifted.

The new board is **Delayed lamp** (MEDIUM): a lamp that should wait about two seconds after
power on. One of two parallel 33 uF timing capacitors has lost most of its value, or the
timing resistor has drifted low. All three bring the lamp on early.

## Limits and choices

- The meter adds capacitors that are in parallel, as a real one does.
- It does not discharge a capacitor first; it waits, like the ohm ranges, until the board
  says it is discharged.
- A drifted resistor is found with ohms; only the two capacitor faults need the new mode.
- A 100 ohm resistor sits in series with the second capacitor, because CircuitJS cannot
  solve two ideal capacitors wired straight across each other.
- The board needed the one-electrolytic-per-board limit raised to two.
- The density check refused the first layout (11.3% part fill on one seed, floor 12.5%).
  The transistor and lamp are now grouped with the other parts; the floor is unchanged.
  Both seeds the test checks pass, but one of twelve measured seeds is below the floor, at
  12.3%.

## Run

| Check | Result |
|---|---|
| `CapacitanceContractTest`: the calculation on hand-built samples, and every capacitor on every player board with one lead lifted (within 2%) | PASS, 92 checks |
| `TimedLampContractTest`: seeds 0-5; each fault lights early; only the faulty part's replacement passes | PASS, 74 checks |
| Player build | PASS |
| Browser, `timed-lamp` seed 2: C1 in circuit reads `PATH`; lifted, C2 reads 1.65 uF and C1 reads 33 uF; new C2 fitted; lamp waits, then retest passes | PASS |
| Browser, untouched board fails retest (checked before the parts were regrouped) | PASS |
| Full gate (`verify-current-contracts.ps1`) | PASS, 252 Java suites and the independent checks |

The browser run found three faults the contract tests could not: the solvability check did not
count the new step's sample, so the board was refused; a second CAP button showed on the
meter; and the meter's hint ran over the reading. All three are fixed. Faults R1 and C1 were
checked in the contract test, not played by hand.

![Worn capacitor](worn-capacitor.jpg)
![Sound capacitor](sound-capacitor.jpg)
![In circuit](in-circuit.jpg)
![Retest passed](retest-passed.jpg)
