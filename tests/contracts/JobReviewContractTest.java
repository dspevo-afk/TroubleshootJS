package com.lushprojects.circuitjs1.client;

/**
 * X07 job review against real boards: a fresh or correctly repaired board loses nothing, and
 * each kind of waste is counted from what happened to the parts. Reading it changes nothing.
 * The board harness is the return-visit one.
 */
public final class JobReviewContractTest {
    private static int assertions;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim, singleton = CirSim.theSim;
        ServiceReturnContractTest.BoardSim sim = new ServiceReturnContractTest.BoardSim();
        CircuitElm.sim = sim;
        try {
            freshBoardsLoseNothing(sim);
            theFaultyPartIsNeverAGoodOne(sim);
            aCorrectRepairKeepsFullMarks(sim);
            wasteIsCounted(sim);
            theShortcutCostsAReturn(sim);
        } finally { CircuitElm.sim = prior; CirSim.theSim = singleton; }
        linesNameNoPart();
        System.out.println("PASS: job review contracts assertions=" + assertions);
    }

    private static ServiceReturnContractTest.Board twin(
            ServiceReturnContractTest.BoardSim sim, long seed) {
        return ServiceReturnContractTest.open(sim, new TwinLampGenerator().generate(seed));
    }

    private static void swap(ServiceReturnContractTest.Board board, String slot) {
        board.swap(slot, ServiceReturnContractTest.catalog(board.owner, slot));
    }

    private static int score(ServiceReturnContractTest.Board board) {
        return JobReview.of(board.owner).score();
    }

    private static void freshBoardsLoseNothing(ServiceReturnContractTest.BoardSim sim) {
        for (String family : QuickPlayFamilyRegistry.getNormalPlayerFamilyIds()) {
            ServiceReturnContractTest.Board board = ServiceReturnContractTest.open(sim,
                QuickPlayFamilyRegistry.generate(family, 0));
            try {
                check(score(board) == 100 && "No deductions.".equals(
                    JobReview.of(board.owner).lines().get(0)), family + " starts with full marks");
            } finally { board.close(); }
        }
    }

    /** Scoring must not punish the right repair, whatever the fault on the board is. */
    private static void theFaultyPartIsNeverAGoodOne(ServiceReturnContractTest.BoardSim sim) {
        int parts = 0;
        for (String family : QuickPlayFamilyRegistry.getNormalPlayerFamilyIds()) {
            for (long seed = 0; seed < 2; seed++) {
                GeneratedBoardInstance owner;
                try { owner = QuickPlayFamilyRegistry.generate(family, seed); }
                catch (RuntimeException unrouted) { continue; }
                ServiceReturnContractTest.Board board = ServiceReturnContractTest.open(sim, owner);
                try {
                    String target = board.faultedPart();
                    PhysicalPart<?> original = board.installed(target);
                    if (original == null) continue; // copper faults have no part to blame
                    boolean owns = original instanceof GeneratedFaultOwningPart &&
                        ((GeneratedFaultOwningPart) original)
                            .ownsGeneratedFault(owner.getFaultBinding());
                    check(owns || original.isFaulted(),
                        family + " seed " + seed + " knows " + target + " is the bad part");
                    parts++;
                } finally { board.close(); }
            }
        }
        check(parts >= 50, "most families have a faulty part to check: " + parts);
    }

    private static void aCorrectRepairKeepsFullMarks(ServiceReturnContractTest.BoardSim sim) {
        // Seed 4: R1 simply failed. Seed 0: C1 leaks and burned R1, so both are bad.
        ServiceReturnContractTest.Board plain = twin(sim, 4);
        try {
            swap(plain, "R1");
            check(score(plain) == 100, "one bad part replaced");
        } finally { plain.close(); }
        ServiceReturnContractTest.Board leak = twin(sim, 0);
        try {
            leak.swap("C1", "C_CERAMIC_1UF_25V");
            swap(leak, "R1");
            ServiceInterval.run(sim, leak.owner);
            check(score(leak) == 100, "both bad parts replaced, and it holds");
        } finally { leak.close(); }
    }

    private static void wasteIsCounted(ServiceReturnContractTest.BoardSim sim) {
        ServiceReturnContractTest.Board board = twin(sim, 4);
        try {
            double wear = board.wear();
            int history = board.owner.getPhysicalBoardRuntime().getSessionHistory().size();
            swap(board, "R1");
            board.swap("C1", "C_CERAMIC_1UF_25V");
            JobReview review = JobReview.of(board.owner);
            check(review.goodPartsLeftOff == 1 && review.score() == 90,
                "a good capacitor was thrown away: " + review.score());
            swap(board, "R3");
            check(score(board) == 80, "and a good resistor");
            swap(board, "R3");
            review = JobReview.of(board.owner);
            check(review.partsTried == 1 && review.goodPartsLeftOff == 2 && review.score() == 75,
                "a part fitted and pulled again: " + review.score());
            int recorded = board.owner.getPhysicalBoardRuntime().getSessionHistory().size();
            double after = board.wear();
            check(score(board) == 75 && score(board) == 75, "the same play, the same score");
            check(board.owner.getPhysicalBoardRuntime().getSessionHistory().size() == recorded &&
                board.wear() == after && recorded > history && after >= wear,
                "reading the review changes nothing");
        } finally { board.close(); }
    }

    private static void theShortcutCostsAReturn(ServiceReturnContractTest.BoardSim sim) {
        ServiceReturnContractTest.Board board = twin(sim, 0);
        try {
            swap(board, "R1");
            check(score(board) == 100, "nothing has gone wrong yet");
            ServiceInterval.run(sim, board.owner);
            JobReview review = JobReview.of(board.owner);
            check(review.partsDamaged == 1 && review.score() == 85,
                "the new resistor burned: " + review.score());
            board.owner.getPhysicalBoardRuntime().getSessionHistory().record(sim,
                "HANDBACK", "CUSTOMER", "LED1", "RETURNED");
            check(score(board) == 60, "and the customer came back");
            board.swap("C1", "C_CERAMIC_1UF_25V");
            swap(board, "R1");
            review = JobReview.of(board.owner);
            check(review.goodPartsLeftOff == 0 && review.partsTried == 0 && review.score() == 60,
                "finishing the job costs nothing more: " + review.score());
        } finally { board.close(); }
    }

    private static void linesNameNoPart() {
        ServiceReturnContractTest.BoardSim sim = new ServiceReturnContractTest.BoardSim();
        CirSim prior = CircuitElm.sim, singleton = CirSim.theSim;
        CircuitElm.sim = sim;
        try {
            ServiceReturnContractTest.Board board = twin(sim, 4);
            try {
                board.swap("C1", "C_CERAMIC_1UF_25V");
                for (String line : JobReview.of(board.owner).lines())
                    check(line.startsWith("-10: 1 good part") && !line.contains("C1") &&
                        !line.contains("R1"), "counts only: " + line);
            } finally { board.close(); }
        } finally { CircuitElm.sim = prior; CirSim.theSim = singleton; }
    }

    private static void check(boolean condition, String description) {
        assertions++;
        if (!condition) throw new AssertionError(description);
    }
}
