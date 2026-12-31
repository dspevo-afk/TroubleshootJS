package com.lushprojects.circuitjs1.client;

/**
 * IMPORT-5: how large an imported circuit has actually been built and checked. Parsing a
 * circuit says nothing about this, so each size is laid out on a board here.
 */
public final class ImportedScaleContractTest {
    private static int assertions;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            ImportedCircuitContractTest.configure(new Q30ServiceFlowContractTest.NativeServiceCirSim());
            // Board parts, then resistors and diodes spread over three lamp strings.
            int[][] sizes = { { 6, 3, 0 }, { 8, 5, 0 }, { 10, 6, 1 }, { 12, 7, 2 }, { 14, 8, 3 } };
            for (int[] size : sizes) measure(size[0], strings(size[1], size[2]));
            check(ImportedDesign.TESTED_PARTS == 12, "the published size is the size measured here");
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: imported scale contracts assertions=" + assertions);
    }

    private static void measure(int parts, String text) {
        long started = System.currentTimeMillis();
        ImportedDesign design = ImportedDesign.of(ImportedCircuit.read(text), "");
        design.expect("000/111");
        ImportedAnalysis analysis = ImportedAnalysis.run(design);
        PlayerFamilyCatalog.importFamily(new ImportedFamilyCapability(analysis));
        String outcome = "built";
        int steps = 0, built = 0;
        for (long seed = 1; seed <= 3; seed++) {
            try {
                GeneratedBoardInstance owner = ImportedCircuitContractTest.prepare(seed);
                owner.getPcbLayout().validateGeometry(owner.getBoard());
                steps = GeneratedDiagnosticProofService.minimumWorkUnits(owner, false);
                built++;
                for (CircuitElm element : owner.getSimulationElements()) element.delete();
            } catch (RuntimeException failure) { outcome = String.valueOf(failure.getMessage()); }
        }
        if (parts <= ImportedDesign.TESTED_PARTS) {
            check(built == 3, "a circuit of " + parts + " parts builds: " + outcome);
            check(steps <= GenerationCoordinator.MAX_JOB_STEPS - 40,
                "and can be checked: " + steps);
        } else check(built == 3 || outcome.indexOf("routed PCB") >= 0,
            "a larger one builds or says why not: " + outcome);
        System.out.println("SCALE parts=" + parts + " faults=" + analysis.faults.size() +
            " built=" + built + "/3 units=" + steps + " of " + GenerationCoordinator.MAX_JOB_STEPS +
            " millis=" + (System.currentTimeMillis() - started) + " " + outcome);
    }

    private static void check(boolean condition, String what) {
        assertions++;
        if (!condition) throw new AssertionError(what);
    }

    /** S1 feeds three strings of resistors, diodes and one LED each, from 12 V. */
    private static String strings(int resistors, int diodes) {
        StringBuilder text = new StringBuilder("v 64 576 64 96 0 0 40 12 0 0 0.5\n" +
            "g 64 576 64 608 0\ns 64 96 128 96 0 1 false\nw 128 96 192 96 0\n" +
            "w 192 96 256 96 0\nw 64 576 128 576 0\nw 128 576 192 576 0\nw 192 576 256 576 0\n");
        for (int string = 0; string < 3; string++) {
            int x = 128 + 64 * string, y = 96;
            for (int i = string; i < resistors; i += 3, y += 64)
                text.append("r " + x + " " + y + " " + x + " " + (y + 64) + " 0 1000\n");
            if (string < diodes) {
                text.append("d " + x + " " + y + " " + x + " " + (y + 64) + " 2 default\n");
                y += 64;
            }
            text.append("162 " + x + " " + y + " " + x + " " + (y + 64) +
                " 2 default-led 1 0 0 0.01\n");
            y += 64;
            if (y < 576) text.append("w " + x + " " + y + " " + x + " 576 0\n");
        }
        return text.toString();
    }
}
