package com.lushprojects.circuitjs1.client;

/** Production diagnostic recipe: read the board after reset and after a press, then ohm. */
final class ToggleLightDiagnosticProvider extends LeafDiagnosticProvider {
    ToggleLightDiagnosticProvider(long seed) { super(seed); }

    public String getProviderId() { return "toggle-light-diagnostic@1"; }

    public GeneratedDiagnosticPlan getDiagnosticPlan() {
        String reset = GeneratedBoardOperationIds.RESET_BUTTON_PRESS;
        String press = GeneratedBoardOperationIds.LIGHT_BUTTON_PRESS;
        return new GeneratedDiagnosticPlan("PUSH_TOGGLE_PRESSES", "J1.2",
            new String[] { "J1.1", "U1.NQ", "U1.Q", "U1.NRST", "LED1.A", "LED2.A", "R2.1", "R2.2",
                "R3.1", "R3.2", "R4.1", "R4.2", "C1.1", "C1.2" },
            new String[] { "DC_VOLTAGE", "RESISTANCE", "CONTINUITY" },
            new String[] { reset, press, "BOARD_POWER_OFF", "BOARD_POWER_ON" },
            new String[] { WorkbenchOperation.REMOVE },
            new String[] { WorkbenchOperation.CATALOG_INSTALL },
            new String[] { WorkbenchOperation.RECONNECT_LEAD },
            new String[] { reset, press, GeneratedBoardOperationIds.CUSTOMER_RETEST },
            new String[] { "AFTER_RESET_SAMPLE", "AFTER_PRESS_SAMPLE", "TOGGLE_CAPACITOR_DECAY",
                "TOGGLE_RESET_PULL_DECAY" },
            new String[] { "VCC", "TOGGLE", "GND" }, 8, false, true, "NONE");
    }

    public GeneratedBoardInstance generateHypothesis(GeneratedFaultCandidate hypothesis) {
        return new ToggleLightGenerator().generateForHypothesis(seed, hypothesis.getHypothesisKey());
    }

    public String getCorrectCatalogId(GeneratedBoardInstance instance, String componentId) {
        if (componentId.startsWith("LED")) return LedReplacementCatalog.CORRECT;
        if ("C1".equals(componentId)) return "C_CERAMIC_100NF_25V";
        if ("U1".equals(componentId))
            return PoweredChipSpecification.LVC1G74.getSpecificationId() + "_STANDARD";
        return super.getCorrectCatalogId(instance, componentId);
    }

    public GeneratedDiagnosticProgram getObservationProgram() {
        GeneratedDiagnosticPlan plan = getDiagnosticPlan();
        GeneratedDiagnosticProgram.Builder program = GeneratedDiagnosticProgram.builder(plan);
        // Each read costs a generation step for every admitted fault, so read only
        // the points that tell those faults apart.
        program.input(GeneratedBoardOperationIds.RESET_BUTTON_PRESS);
        read(program, "AFTER_RESET", "J1.1", "U1.NRST", "U1.Q", "U1.NQ", "LED1.A", "LED2.A");
        program.input(GeneratedBoardOperationIds.LIGHT_BUTTON_PRESS);
        read(program, "AFTER_PRESS", "U1.Q", "LED1.A");
        program.power("BOARD_POWER_OFF", BoardPowerState.UNPOWERED).settle();
        // C1 has to be empty before any ohm check. It drains through R2, but the
        // ohmmeter's current charges it again and on a board with R2 open it then
        // has nowhere to drain, so C1 is read last and nothing across R2 or C1
        // takes a continuity reading.
        program.waitForReadinessSample("TOGGLE_CAPACITOR_DECAY",
            GeneratedDiagnosticProgram.Kind.RESISTANCE, "C1.1", "C1.2", 1.0).settle();
        program.measure(GeneratedDiagnosticProgram.Kind.RESISTANCE, "OHM_R3.1_R3.2", "R3.1", "R3.2")
            .measure(GeneratedDiagnosticProgram.Kind.RESISTANCE, "OHM_R4.1_R4.2", "R4.1", "R4.2")
            .measure(GeneratedDiagnosticProgram.Kind.RESISTANCE, "OHM_R2.1_R2.2", "R2.1", "R2.2")
            .waitForReadinessSample("TOGGLE_RESET_PULL_DECAY",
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
