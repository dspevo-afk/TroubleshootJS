package com.lushprojects.circuitjs1.client;

/**
 * IMPORT-4: a CircuitJS relay becomes a serviceable 5 V or 12 V relay, a second source plugs in
 * beside the first, and drawings a relay or two sources could not survive are refused.
 */
public final class ImportedRelayContractTest {
    /** S1 pulls in a 12 V relay; its contacts move the light from LED2 to LED1. */
    private static final String RELAY = "v 96 400 96 96 0 0 40 12 0 0 0.5\n" +
        "w 96 96 256 96 0\n" +
        "s 96 96 96 160 0 1 false\n" +
        "w 96 160 192 160 0\n" +
        "w 192 160 256 160 0\n" +
        "w 256 176 256 400 0\n" +
        "d 192 400 192 160 2 default\n" +
        "w 256 96 256 128 0\n" +
        "178 256 128 320 128 0 1 0.2 0 0.05 1000000 0.02 720\n" +
        "r 320 144 384 144 0 1000\n" +
        "162 384 144 384 400 2 default-led 1 0 0 0.01\n" +
        "r 320 112 448 112 0 1000\n" +
        "162 448 112 448 400 2 default-led 1 0 0 0.01\n" +
        "w 96 400 192 400 0\n" +
        "w 192 400 256 400 0\n" +
        "w 256 400 384 400 0\n" +
        "w 384 400 448 400 0\n" +
        "g 96 400 96 432 0\n";

    /** A 5 V coil switches a lamp on a 12 V circuit that shares nothing with it. */
    private static final String ISOLATED = "v 96 400 96 96 0 0 40 5 0 0 0.5\n" +
        "s 96 96 96 160 0 1 false\n" +
        "w 96 160 192 160 0\n" +
        "w 192 160 256 160 0\n" +
        "w 256 176 256 400 0\n" +
        "d 192 400 192 160 2 default\n" +
        "178 256 128 320 128 0 1 0.2 0 0.05 1000000 0.02 125\n" +
        "v 512 400 512 64 0 0 40 12 0 0 0.5\n" +
        "w 512 64 256 64 0\n" +
        "w 256 64 256 128 0\n" +
        "r 320 144 384 144 0 1000\n" +
        "162 384 144 384 400 2 default-led 1 0 0 0.01\n" +
        "w 384 400 512 400 0\n" +
        "w 96 400 192 400 0\n" +
        "w 192 400 256 400 0\n" +
        "g 96 400 96 432 0\n";

    /** S1 starts, S2 (normally closed) stops, and the relay's own contact holds it in. */
    private static final String SEAL_IN = "v 96 400 96 96 0 0 40 12 0 0 0.5\n" +
        "s 192 96 192 160 0 1 true\n" +
        "s 96 96 192 96 0 0 true\n" +
        "w 192 96 256 128 0\n" +
        "178 256 128 320 128 0 1 0.2 0 0.05 1000000 0.02 720\n" +
        "w 192 160 256 160 0\n" +
        "w 320 144 256 160 0\n" +
        "w 256 176 256 400 0\n" +
        "d 192 400 192 160 2 default\n" +
        "r 256 160 448 160 0 1000\n" +
        "162 448 160 448 400 2 default-led 1 0 0 0.01\n" +
        "w 96 400 192 400 0\n" +
        "w 192 400 256 400 0\n" +
        "w 256 400 448 400 0\n" +
        "g 96 400 96 432 0\n";

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            ImportedCircuitContractTest.configure(new Q30ServiceFlowContractTest.NativeServiceCirSim());
            relayPosts();
            relayRules();
            ImportedCircuitContractTest.preparingAndPlaying(RELAY, "", "01/10",
                new String[] { "R1", "R2", "LED1", "LED2", "D1!", "K1", "K1:C" });
            ImportedCircuitContractTest.preparingAndPlaying(ISOLATED, "", "0/1",
                new String[] { "R1", "LED1", "D1!", "K1", "K1:C" });
            separateReturns();
            buttons();
            ImportedCircuitContractTest.preparingAndPlaying(SEAL_IN, "", "0/1/1/0/0/1/1",
                new String[] { "R1", "LED1", "D1!", "K1", "K1:C" });
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: imported relay contracts assertions=" +
            ImportedCircuitContractTest.assertions);
    }

    /** The reader places a relay's five posts exactly where CircuitJS does, either way round. */
    private static void relayPosts() {
        int[][] ends = { { 96, 0 }, { -96, 0 }, { 0, 96 }, { 0, -96 } };
        for (int[] end : ends)
            for (int flags = 0; flags < 2; flags++) {
                int x = 512 + end[0], y = 512 + end[1];
                String line = "178 512 512 " + x + " " + y + " " + flags + " 1 0.2 0 0.05 1000000 0.02 720\n";
                RelayElm element = new RelayElm(512, 512, x, y, flags,
                    new StringTokenizer("1 0.2 0 0.05 1000000 0.02 720"));
                element.setPoints();
                StringBuilder text = new StringBuilder(line);
                for (int i = 0; i < 5; i++) {
                    Point post = element.getPost(i);
                    // A wire from each post: the reader joins it only if it put the post there too.
                    text.append("w ").append(post.x).append(' ').append(post.y).append(' ')
                        .append(1600 + 100 * i).append(" 1600 0\n");
                }
                ImportedCircuitContractTest.check(
                    ImportedCircuit.read(text.toString()).netCount() == 5, "posts of " + line);
                element.delete();
            }
    }

    private static void relayRules() {
        ImportedCircuit circuit = ImportedCircuit.read(RELAY);
        ImportedCircuitContractTest.check(circuit.problems().isEmpty(), "the relay reads cleanly: " +
            circuit.problems());
        ImportedDesign design = ImportedDesign.of(circuit, "");
        ImportedCircuitContractTest.check(design.relays.size() == 1 && design.dynamic() &&
            !design.timed() && design.relays.get(0).value == 12, "one 12 V relay");
        ImportedDesign two = ImportedDesign.of(ImportedCircuit.read(ISOLATED), "");
        ImportedCircuitContractTest.check(two.isolated && two.volts == 5 && two.secondVolts == 12 &&
            "J3".equals(two.secondConnector()) && two.onSecondSide("VCC2") && two.onSecondSide("GND2") &&
            !two.onSecondSide("VCC") && "J3.2".equals(two.referencePad("VCC2")) &&
            "J1.2".equals(two.referencePad("VCC")) &&
            two.supplyVolts(two.leds.get(0)) == 12, "two circuits with their own returns");

        ImportedCircuitContractTest.rejected(RELAY.replace("0.02 720", "0.02 20"), "", "set the coil resistance");
        ImportedCircuitContractTest.rejected(RELAY + "209 192 160 192 400 4 0.00022 0.001 0.001 1\n", "",
            "A relay and a capacitor together");
        ImportedCircuitContractTest.rejected(RELAY.replace("0 1 0.2 0 0.05", "0 2 0.2 0 0.05"), "", "single-pole");
        ImportedCircuitContractTest.rejected(RELAY + "178 700 128 764 128 0 1 0.2 0 0.05 1000000 0.02 720\n",
            "", "at most 1 relay");
        ImportedCircuitContractTest.rejected(RELAY.replace("d 192 400 192 160 2 default\n",
            "r 192 400 192 160 0 1000\n"), "", "Add a diode across K1");
        ImportedCircuitContractTest.rejected(ISOLATED + "v 600 400 600 96 0 0 40 5 0 0 0.5\n" +
            "r 600 96 600 400 0 1000\n", "", "at most two DC sources");
        ImportedCircuitContractTest.rejected(ISOLATED.replace("w 384 400 512 400 0\n",
            "w 384 400 512 400 0\nr 512 400 256 400 0 1000\n"), "", "same ground");
        ImportedCircuitContractTest.rejected(ISOLATED + "151 700 96 780 96 0 2 0 5\n", "",
            "not supported yet");

        ImportedCircuitContractTest.refusedByChecking(RELAY.replace("40 12 0", "40 5 0"), "", "01/10",
            "too little voltage");
        ImportedCircuitContractTest.refusedByChecking(RELAY.replace("0.02 720", "0.02 125"), "", "01/10",
            "rating");
        ImportedCircuitContractTest.refusedByChecking(RELAY.replace("d 192 400 192 160 2 default",
            "d 192 160 192 400 2 default"), "", "01/10", "wrong way round");
        // A contact that keeps its own coil fed remembers that S1 was closed.
        ImportedCircuitContractTest.refusedByChecking(RELAY.replace("w 96 160 192 160 0\n",
            "w 96 160 192 160 0\nw 192 160 320 144 0\n"), "", "01/10", "depends on what happened before");
        // A 12 V source held against a 5 V source through a resistor pushes current back into it.
        ImportedCircuitContractTest.refusedByChecking("v 96 400 96 96 0 0 40 5 0 0 0.5\n" +
            "v 512 400 512 96 0 0 40 12 0 0 0.5\n" +
            "r 96 96 512 96 0 1000\n" +
            "r 96 96 192 96 0 1000\n" +
            "162 192 96 192 400 2 default-led 1 0 0 0.01\n" +
            "w 96 400 192 400 0\n" +
            "w 192 400 512 400 0\n" +
            "g 96 400 96 432 0\n", "", "1", "pushed back into a source");
    }

    /** With push buttons, what is declared is a sequence from switch-on. */
    private static void buttons() {
        ImportedDesign design = ImportedDesign.of(ImportedCircuit.read(SEAL_IN), "");
        ImportedCircuitContractTest.check(design.sequenced() && design.stateCount() == 7,
            "two buttons make seven steps");
        String[] words = { "At first", "While S1 is held", "After S1 is released", "While S2 is held",
            "After S2 is released", "While S1 is held again", "After S1 is released again" };
        for (int step = 0; step < words.length; step++)
            ImportedCircuitContractTest.check(words[step].equals(design.when(step)), design.when(step));
        // S1 is normally open and S2 normally closed.
        ImportedCircuitContractTest.check(!design.closed(0, 0) && design.closed(0, 1) &&
            design.closed(1, 0) && !design.closed(3, 1), "holding a button flips it");
        ImportedCircuitContractTest.refusedByChecking(SEAL_IN.replace("w 320 144 256 160 0\n", ""), "",
            "0/1/1/0/0/1/1", "After S1 is released, you said LED1 should be on");
        ImportedCircuitContractTest.rejected(SEAL_IN + "401 700 96 780 96 0\n", "",
            "not supported yet");
    }

    /** The meter has no reading between circuits that share nothing. */
    private static void separateReturns() {
        ImportedAnalysis result = ImportedCircuitContractTest.analysis(ISOLATED, "", "0/1");
        GeneratedBoardInstance owner = new ImportedBoardGenerator(result).generate(1);
        BoardSimulationBindings bindings = owner.getBoard().getSimulationBindings();
        ImportedCircuitContractTest.check(reference(owner, bindings, "J3.1", "J1.2") ==
            MeasurementReferencePolicy.Decision.REJECTED, "no reading across the two circuits");
        ImportedCircuitContractTest.check(reference(owner, bindings, "J3.1", "J3.2") ==
            MeasurementReferencePolicy.Decision.ADMITTED, "a reading within the second circuit");
        for (CircuitElm element : owner.getSimulationElements()) element.delete();
    }

    private static MeasurementReferencePolicy.Decision reference(GeneratedBoardInstance owner,
            BoardSimulationBindings bindings, String red, String black) {
        return owner.getPhysicalBoardRuntime().assessMeasurementReference(
            MeasurementReferencePolicy.Mode.DIFFERENTIAL,
            (CircuitPostMeasurementEndpoint) bindings.getEndpoint(red),
            (CircuitPostMeasurementEndpoint) bindings.getEndpoint(black)).getDecision();
    }
}
