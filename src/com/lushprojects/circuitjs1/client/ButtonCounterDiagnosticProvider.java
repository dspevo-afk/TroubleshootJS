package com.lushprojects.circuitjs1.client;

/** Production diagnostic recipe: read the board at counts zero, one and two, then ohm. */
final class ButtonCounterDiagnosticProvider extends LeafDiagnosticProvider {
    ButtonCounterDiagnosticProvider(long seed) { super(seed); }

    public String getProviderId() { return "button-counter-diagnostic@1"; }

    public GeneratedDiagnosticPlan getDiagnosticPlan() {
        String reset = GeneratedBoardOperationIds.RESET_BUTTON_PRESS;
        String press = GeneratedBoardOperationIds.COUNT_BUTTON_PRESS;
        return new GeneratedDiagnosticPlan("PUSH_COUNTER_PRESSES", "J1.2",
            new String[] { "J1.1", "U1.1MR", "U1.1Q0", "U1.1Q1", "LED1.A", "LED2.A", "R2.1", "R2.2",
                "R3.1", "R3.2", "R4.1", "R4.2", "C1.1", "C1.2" },
            new String[] { "DC_VOLTAGE", "RESISTANCE", "CONTINUITY" },
            new String[] { reset, press, "BOARD_POWER_OFF", "BOARD_POWER_ON" },
            new String[] { WorkbenchOperation.REMOVE },
            new String[] { WorkbenchOperation.CATALOG_INSTALL },
            new String[] { WorkbenchOperation.RECONNECT_LEAD },
            new String[] { reset, press, GeneratedBoardOperationIds.CUSTOMER_RETEST },
            new String[] { "COUNT_ZERO_SAMPLE", "COUNT_ONE_SAMPLE", "COUNT_TWO_SAMPLE",
                "COUNTER_CAPACITOR_DECAY", "COUNTER_RESET_PULL_DECAY" },
            new String[] { "VCC", "RESET", "GND" }, 8, false, true, "NONE");
    }

    public GeneratedBoardInstance generateHypothesis(GeneratedFaultCandidate hypothesis) {
        return new ButtonCounterGenerator().generateForHypothesis(seed, hypothesis.getHypothesisKey());
    }

    public String getCorrectCatalogId(GeneratedBoardInstance instance, String componentId) {
        if (componentId.startsWith("LED")) return LedReplacementCatalog.CORRECT;
        if ("C1".equals(componentId)) return "C_CERAMIC_100NF_25V";
        if ("U1".equals(componentId))
            return PoweredChipSpecification.HC393.getSpecificationId() + "_STANDARD";
        return super.getCorrectCatalogId(instance, componentId);
    }

    public GeneratedDiagnosticProgram getObservationProgram() {
        GeneratedDiagnosticPlan plan = getDiagnosticPlan();
        GeneratedDiagnosticProgram.Builder program = GeneratedDiagnosticProgram.builder(plan);
        // Each read costs a generation step for every admitted fault, so read only
        // the points that tell those faults apart.
        program.input(GeneratedBoardOperationIds.RESET_BUTTON_PRESS);
        read(program, "AT_ZERO", "J1.1", "U1.1MR", "U1.1Q0", "U1.1Q1");
        program.input(GeneratedBoardOperationIds.COUNT_BUTTON_PRESS);
        read(program, "AT_ONE", "U1.1Q0", "LED1.A");
        program.input(GeneratedBoardOperationIds.COUNT_BUTTON_PRESS);
        read(program, "AT_TWO", "U1.1Q1", "LED2.A");
        program.power("BOARD_POWER_OFF", BoardPowerState.UNPOWERED).settle();
        // C1 is read last, for the reason given on the push-button light board.
        program.waitForReadinessSample("COUNTER_CAPACITOR_DECAY",
            GeneratedDiagnosticProgram.Kind.RESISTANCE, "C1.1", "C1.2", 1.0).settle();
        program.measure(GeneratedDiagnosticProgram.Kind.RESISTANCE, "OHM_R3.1_R3.2", "R3.1", "R3.2")
            .measure(GeneratedDiagnosticProgram.Kind.RESISTANCE, "OHM_R4.1_R4.2", "R4.1", "R4.2")
            .measure(GeneratedDiagnosticProgram.Kind.RESISTANCE, "OHM_R2.1_R2.2", "R2.1", "R2.2")
            .waitForReadinessSample("COUNTER_RESET_PULL_DECAY",
                GeneratedDiagnosticProgram.Kind.RESISTANCE, "C1.1", "C1.2", 1.0).settle()
            .measure(GeneratedDiagnosticProgram.Kind.RESISTANCE, "OHM_C1.1_C1.2", "C1.1", "C1.2");
        return program.build();
    }

    private static void read(GeneratedDiagnosticProgram.Builder program, String prefix,
            String... pads) {
        for (String pad : pads)
            program.measure(GeneratedDiagnosticProgram.Kind.DC_VOLTAGE, prefix + "_DC_" + pad, pad, "J1.2");
    }
}
