# X07 — Optional job review

2026-12-31, on `master`.

## What was built

After a passed job the results screen has **Job review (optional)**, closed until opened. It
starts at 100 and takes off:

| For each | Points |
|---|---|
| good original part taken off and left off | 10 |
| new part fitted and then taken out again | 5 |
| part damaged by overload | 15 |
| time the customer brought the board back | 25 |

Measuring, lifting leads, copper repairs, retests and time cost nothing. The lines give
counts and never name a part. `JobReview` only reads the parts and the session history.

## Run

| Check | Result |
|---|---|
| `JobReviewContractTest`: fresh board of every normal family scores 100; the faulty part is recognized on families at seeds 0 and 1; correct repairs keep 100; each deduction; same play gives the same score; reading it changes nothing; lines name no part | PASS, 103 assertions |
| Browser, twin lamp seed 4: replaced the failed resistor and a good capacitor, retest passes, review shows 90 with the one line | PASS |
| Browser: hand back, repair held, review still offered | PASS |
| Full gate (`verify-current-contracts.ps1`) | PASS, 250 Java suites and the independent checks |

Screenshot: [job review](job-review.jpg). Only the good-part deduction was played in the
browser; the other three are checked by the contract in the real solver.

## Limits

- The review is shown only with a passed result and describes the board at that moment.
- A simulation reset clears overload damage, and its deduction with it.
- Failed retests are not counted.
- A repair that works around the faulty part with copper work is scored like any other.
- The good-part line uses the game's knowledge of the fault, so after passing, a player
  learns how many of the parts they left off were sound.
