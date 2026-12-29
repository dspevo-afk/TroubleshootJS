package com.lushprojects.circuitjs1.client;

/** Production diagnostic recipe: read the board with both switches on, then ohm the resistors. */
final class LampDriverDiagnosticProvider extends LeafDiagnosticProvider {
    LampDriverDiagnosticProvider(long seed) { super(seed); }

    public String getProviderId() { return "lamp-driver-diagnostic@1"; }

    public GeneratedDiagnosticPlan getDiagnosticPlan() {
        String a = GeneratedBoardOperationIds.SWITCH_A_ON, b = GeneratedBoardOperationIds.SWITCH_B_ON;
        return new GeneratedDiagnosticPlan("LAMP_DRIVER_SWEEP", "J1.2",
            new String[] { "J1.1", "U1.1B", "U1.2B", "U1.1C", "U1.2C", "LED1.A", "LED2.A",
                "R1.1", "R1.2", "R2.1", "R2.2", "R3.1", "R3.2", "R4.1", "R4.2" },
            new String[] { "DC_VOLTAGE", "RESISTANCE", "CONTINUITY" },
            new String[] { a, b, "BOARD_POWER_OFF", "BOARD_POWER_ON" },
            new String[] { WorkbenchOperation.REMOVE },
            new String[] { WorkbenchOperation.CATALOG_INSTALL },
            new String[] { WorkbenchOperation.RECONNECT_LEAD },
            new String[] { a, b, GeneratedBoardOperationIds.CUSTOMER_RETEST },
            new String[] { "BOTH_ON_SAMPLE" },
            new String[] { "VCC", "IN_A", "GND" }, 8, false, true, "NONE");
    }

    public GeneratedBoardInstance generateHypothesis(GeneratedFaultCandidate hypothesis) {
        return new LampDriverGenerator().generateForHypothesis(seed, hypothesis.getHypothesisKey());
    }

    public String getCorrectCatalogId(GeneratedBoardInstance instance, String componentId) {
        if (componentId.startsWith("LED")) return LedReplacementCatalog.CORRECT;
        if ("U1".equals(componentId))
            return ServiceChipSpecification.ULN2003.catalogId();
        return super.getCorrectCatalogId(instance, componentId);
    }

    public GeneratedDiagnosticProgram getObservationProgram() {
        GeneratedDiagnosticPlan plan = getDiagnosticPlan();
        GeneratedDiagnosticProgram.Builder program = GeneratedDiagnosticProgram.builder(plan);
        program.input(GeneratedBoardOperationIds.SWITCH_A_ON);
        program.input(GeneratedBoardOperationIds.SWITCH_B_ON);
        dcSweep(program, plan, "BOTH_ON");
        program.power("BOARD_POWER_OFF", BoardPowerState.UNPOWERED).settle();
        for (String id : new String[] { "R1", "R2", "R3", "R4" })
            passivePair(program, id + ".1", id + ".2");
        return program.build();
    }
}
