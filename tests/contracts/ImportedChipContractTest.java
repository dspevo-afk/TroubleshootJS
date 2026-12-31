package com.lushprojects.circuitjs1.client;

/**
 * IMPORT-3: CircuitJS's NAND gates and comparators become one real chip powered from the board's
 * supply, and a drawing the real chip could not be trusted in is refused.
 */
public final class ImportedChipContractTest {
    /** Two switches into a NAND gate, and a second gate as its inverter: the guard interlock. */
    private static final String GATES = "R 96 96 96 64 0 0 40 5 0 0 0.5\n" +
        "s 96 96 192 96 0 1 false\n" +
        "w 96 96 96 144 0\n" +
        "s 96 144 192 144 0 1 false\n" +
        "r 192 96 192 320 0 10000\n" +
        "r 208 144 208 320 0 10000\n" +
        "w 192 144 208 144 0\n" +
        "w 192 96 256 104 0\n" +
        "w 208 144 256 136 0\n" +
        "151 256 120 336 120 0 2 0 5\n" +
        "r 336 120 400 120 0 330\n" +
        "162 400 120 400 320 2 default-led 1 0 0 0.01\n" +
        "w 336 120 448 184 0\n" +
        "w 336 120 448 216 0\n" +
        "151 448 200 528 200 0 2 5 5\n" +
        "r 528 200 592 200 0 330\n" +
        "162 592 200 592 320 2 default-led 1 0 0 0.01\n" +
        "w 192 320 208 320 0\n" +
        "w 208 320 400 320 0\n" +
        "w 400 320 592 320 0\n" +
        "g 192 320 192 352 0\n";

    /** S1 lifts one comparator input above the other; the two halves light opposite LEDs. */
    private static final String COMPARE = "v 96 400 96 96 0 0 40 9 0 0 0.5\n" +
        "w 96 96 160 96 0\n" +
        "w 160 96 208 96 0\n" +
        "w 208 96 400 96 0\n" +
        "w 400 96 464 96 0\n" +
        "r 160 96 160 184 0 10000\n" +
        "r 160 184 160 400 0 10000\n" +
        "s 208 96 208 216 0 1 false\n" +
        "r 208 216 208 400 0 4700\n" +
        "w 160 184 256 184 0\n" +
        "w 208 216 256 216 0\n" +
        "401 256 200 336 200 0\n" +
        "w 208 216 256 304 0\n" +
        "w 160 184 256 336 0\n" +
        "401 256 320 336 320 0\n" +
        "r 400 96 400 144 0 1000\n" +
        "162 400 144 400 200 2 default-led 1 0 0 0.01\n" +
        "w 400 200 336 200 0\n" +
        "r 464 96 464 144 0 1000\n" +
        "162 464 144 464 320 2 default-led 1 0 0 0.01\n" +
        "w 464 320 336 320 0\n" +
        "w 96 400 160 400 0\n" +
        "w 160 400 208 400 0\n" +
        "g 96 400 96 432 0\n";

    /** C1 charges when S1 closes, so the comparator turns LED1 on a moment later. */
    private static final String TIMED_COMPARE = "v 96 400 96 96 0 0 40 9 0 0 0.5\n" +
        "w 96 96 160 96 0\n" +
        "w 160 96 320 96 0\n" +
        "s 96 96 96 200 0 1 false\n" +
        "r 96 200 192 200 0 1000\n" +
        "209 192 200 192 400 4 0.00022 0.001 0.001 1\n" +
        "r 208 200 208 400 0 1200\n" +
        "w 192 200 208 200 0\n" +
        "r 160 96 160 248 0 10000\n" +
        "r 160 248 160 400 0 10000\n" +
        "w 208 200 256 224 0\n" +
        "w 160 248 256 256 0\n" +
        "401 256 240 336 240 0\n" +
        "r 320 96 320 144 0 1000\n" +
        "162 320 144 336 240 2 default-led 1 0 0 0.01\n" +
        "w 96 400 160 400 0\n" +
        "w 160 400 192 400 0\n" +
        "w 192 400 208 400 0\n" +
        "g 96 400 96 432 0\n";

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            ImportedCircuitContractTest.configure(new Q30ServiceFlowContractTest.NativeServiceCirSim());
            chipPosts();
            chipRules();
            ImportedCircuitContractTest.preparingAndPlaying(GATES, "", "10/10/10/01",
                new String[] { "R3", "R4", "LED1", "LED2", "U1:1", "U1:2" });
            ImportedCircuitContractTest.preparingAndPlaying(COMPARE, "", "10/01",
                new String[] { "R4", "R5", "LED1", "LED2", "U1:1", "U1:2" });
            ImportedCircuitContractTest.preparingAndPlaying(TIMED_COMPARE, "", "0/d",
                new String[] { "R1", "R4", "R5", "LED1", "C1", "C1!", "U1:1" });
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: imported chip contracts assertions=" +
            ImportedCircuitContractTest.assertions);
    }

    /**
     * The reader places gate posts exactly where CircuitJS does. A comparator cannot be built
     * without a window; its posts are checked against CircuitJS in the browser.
     */
    private static void chipPosts() {
        int[][] ends = { { 80, 0 }, { -80, 0 }, { 0, 80 }, { 0, -80 } };
        for (int[] end : ends)
            for (int small = 0; small < 2; small++) {
                int x = 256 + end[0], y = 256 + end[1];
                postsMatch("151 256 256 " + x + " " + y + " " + small + " 2 0 5\n",
                    // The plain gate body: a NAND draws itself from a window's settings.
                    new GateElm(256, 256, x, y, small, new StringTokenizer("2 0 5")) {
                        boolean calcFunction() { return false; }
                        String getGateName() { return "gate"; }
                        int getDumpType() { return 151; }
                    });
            }
    }

    private static void postsMatch(String line, CircuitElm element) {
        element.setPoints();
        StringBuilder text = new StringBuilder(line);
        for (int i = 0; i < 2; i++) {
            Point post = element.getPost(i);
            // A wire of a kind the reader can only join if it put the input in the same place.
            text.append("w ").append(post.x).append(' ').append(post.y).append(' ')
                .append(800 + 100 * i).append(" 800 0\n");
        }
        ImportedCircuit circuit = ImportedCircuit.read(text.toString());
        ImportedCircuitContractTest.check(circuit.netCount() == 3, "inputs of " + line);
        element.delete();
    }

    private static void chipRules() {
        ImportedCircuit circuit = ImportedCircuit.read(GATES);
        ImportedCircuitContractTest.check(circuit.problems().isEmpty(), "the gates read cleanly: " + circuit.problems());
        ImportedDesign design = ImportedDesign.of(circuit, "");
        ImportedCircuitContractTest.check(design.hasChip() && design.gates.size() == 2 &&
            "U1A".equals(design.gates.get(0).id) && "U1B".equals(design.gates.get(1).id),
            "two gates are the two halves of one chip");
        String[] nets = design.chipNets();
        ImportedCircuitContractTest.check("VCC".equals(nets[7]) && "GND".equals(nets[3]) && nets[6].equals(nets[4]) &&
            nets[4].equals(nets[5]), "the chip is powered from the supply and wired as drawn");
        String[] half = ImportedDesign.of(ImportedCircuit.read(COMPARE.replace(
            "401 256 320 336 320 0\n", "r 208 216 336 320 0 100000\nr 160 184 336 320 0 100000\n")),
            "").chipNets();
        ImportedCircuitContractTest.check("GND".equals(half[4]) && "GND".equals(half[5]) &&
            ImportedDesign.UNUSED_NET.equals(half[6]), "an unused half is tied off");

        ImportedCircuitContractTest.rejected(GATES.replace("151 448 200 528 200 0 2 5 5", "150 448 200 528 200 0 2 5 5"), "",
            "AND gate is not supported");
        ImportedCircuitContractTest.rejected(GATES.replace("151 448 200 528 200 0 2 5 5", "155 448 200 528 200 0 0"), "",
            "D flip-flop is not supported");
        ImportedCircuitContractTest.rejected(GATES.replace("0 2 0 5\n", "2 2 0 5\n"), "", "Schmitt");
        ImportedCircuitContractTest.rejected(GATES.replace("0 2 0 5\n", "0 3 0 5\n"), "", "two-input");
        ImportedCircuitContractTest.rejected(GATES.replace("0 2 0 5\n", "0 2 0 9\n"), "", "High Voltage");
        ImportedCircuitContractTest.rejected(GATES.replace("40 5 0", "40 9 0").replace("0 2 0 5\n", "0 2 0 9\n")
            .replace("0 2 5 5\n", "0 2 9 9\n"), "", "between 2 V and 6 V");
        ImportedCircuitContractTest.rejected(GATES + "401 700 96 780 96 0\n", "", "not both");

        ImportedCircuitContractTest.refusedByChecking(GATES.replace("r 192 96 192 320 0 10000\n", ""), "", "10/10/10/01",
            "nothing holds high or low");
        ImportedCircuitContractTest.refusedByChecking(GATES.replace("r 192 96 192 320 0 10000\n",
            "r 192 96 192 320 0 10000\nr 96 96 192 96 0 10000\n"), "", "10/10/10/01",
            "neither high nor low");
        ImportedCircuitContractTest.refusedByChecking(GATES.replace("r 528 200 592 200 0 330\n",
            "r 528 200 592 200 0 330\nr 528 200 528 64 0 100\nw 528 64 96 96 0\n"), "",
            "10/10/10/01", "more than 20 mA");
        ImportedCircuitContractTest.refusedByChecking(COMPARE.replace("r 208 216 208 400 0 4700\n",
            "r 208 216 208 400 0 4700\nr 208 96 208 216 0 4700\n"), "", "10/01", "nearly equal");
        ImportedCircuitContractTest.refusedByChecking(LATCH, "", "10/10/11/01", "depends on what happened before");
        ImportedCircuitContractTest.refusedByChecking(RINGING, "", "1", "");
    }

    /** Two cross-coupled gates remember which switch was closed last. */
    private static final String LATCH = "R 96 96 96 64 0 0 40 5 0 0 0.5\n" +
        "r 96 96 192 104 0 10000\n" +
        "r 96 96 192 232 0 10000\n" +
        "s 192 104 192 400 0 0 false\n" +
        "s 192 232 144 400 0 1 false\n" +
        "w 192 104 256 104 0\n" +
        "151 256 120 336 120 0 2 5 5\n" +
        "151 256 216 336 216 0 2 0 5\n" +
        "w 192 232 256 232 0\n" +
        "w 336 120 256 200 0\n" +
        "w 336 216 256 136 0\n" +
        "r 336 120 400 120 0 330\n" +
        "162 400 120 400 400 2 default-led 1 0 0 0.01\n" +
        "r 336 216 464 216 0 330\n" +
        "162 464 216 464 400 2 default-led 1 0 0 0.01\n" +
        "w 144 400 192 400 0\n" +
        "w 192 400 400 400 0\n" +
        "w 400 400 464 400 0\n" +
        "g 144 400 144 432 0\n";

    /** A gate fed by its own output never settles. */
    private static final String RINGING = "R 96 96 96 64 0 0 40 5 0 0 0.5\n" +
        "151 256 120 336 120 0 2 0 5\n" +
        "w 336 120 256 104 0\n" +
        "w 336 120 256 136 0\n" +
        "r 336 120 400 120 0 330\n" +
        "162 400 120 400 400 2 default-led 1 0 0 0.01\n" +
        "g 400 400 400 432 0\n" +
        "r 96 96 96 400 0 10000\n" +
        "w 96 400 400 400 0\n";
}
