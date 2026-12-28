package com.lushprojects.circuitjs1.client;

/** Production diagnostic recipe: read the powered board in two switch positions, then ohm. */
final class InterlockDiagnosticProvider extends LeafDiagnosticProvider {
    InterlockDiagnosticProvider(long seed) { super(seed); }

    public String getProviderId() { return "interlock-diagnostic@1"; }

    public GeneratedDiagnosticPlan getDiagnosticPlan() {
        String[] inputs = { GeneratedBoardOperationIds.DOOR_OPEN,
            GeneratedBoardOperationIds.DOOR_CLOSED, GeneratedBoardOperationIds.GUARD_CLOSED };
        return new GeneratedDiagnosticPlan("DOOR_INTERLOCK_SWEEP", "J1.2",
            new String[] { "J1.1", "J2.2", "J3.2", "U1.1A", "U1.1B", "U1.1Y", "U1.2Y",
                "LED1.A", "LED2.A", "R3.1", "R3.2", "R4.1", "R4.2" },
            new String[] { "DC_VOLTAGE", "RESISTANCE", "CONTINUITY" },
            new String[] { inputs[0], inputs[1], inputs[2], "BOARD_POWER_OFF", "BOARD_POWER_ON" },
            new String[] { WorkbenchOperation.REMOVE },
            new String[] { WorkbenchOperation.CATALOG_INSTALL },
            new String[] { WorkbenchOperation.RECONNECT_LEAD },
            new String[] { inputs[0], inputs[1], inputs[2], GeneratedBoardOperationIds.CUSTOMER_RETEST },
            new String[] { "DOOR_OPEN_SAMPLE", "BOTH_CLOSED_SAMPLE" },
            new String[] { "VCC", "NOT_READY", "GND" }, 8, false, true, "NONE");
    }

    public GeneratedBoardInstance generateHypothesis(GeneratedFaultCandidate hypothesis) {
        return new InterlockGenerator().generateForHypothesis(seed, hypothesis.getHypothesisKey());
    }

    public String getCorrectCatalogId(GeneratedBoardInstance instance, String componentId) {
        if (componentId.startsWith("LED")) return LedReplacementCatalog.CORRECT;
        if ("U1".equals(componentId))
            return PoweredChipSpecification.HC2G00.getSpecificationId() + "_STANDARD";
        return super.getCorrectCatalogId(instance, componentId);
    }

    public GeneratedDiagnosticProgram getObservationProgram() {
        GeneratedDiagnosticPlan plan = getDiagnosticPlan();
        GeneratedDiagnosticProgram.Builder program = GeneratedDiagnosticProgram.builder(plan);
        program.input(GeneratedBoardOperationIds.GUARD_CLOSED);
        program.input(GeneratedBoardOperationIds.DOOR_OPEN);
        dcSweep(program, plan, "DOOR_OPEN");
        program.input(GeneratedBoardOperationIds.DOOR_CLOSED);
        dcSweep(program, plan, "BOTH_CLOSED");
        program.power("BOARD_POWER_OFF", BoardPowerState.UNPOWERED).settle();
        for (String id : new String[] { "R3", "R4" })
            passivePair(program, id + ".1", id + ".2");
        return program.build();
    }
}
