package com.lushprojects.circuitjs1.client;

/** Production diagnostic recipe: sweep the sensor powered, then ohm the fitted resistors. */
final class LevelMonitorDiagnosticProvider extends LeafDiagnosticProvider {
    LevelMonitorDiagnosticProvider(long seed) { super(seed); }

    public String getProviderId() { return "level-monitor-diagnostic@1"; }

    public GeneratedDiagnosticPlan getDiagnosticPlan() {
        String[] sweep = { GeneratedBoardOperationIds.SENSOR_CONDITION_LOW,
            GeneratedBoardOperationIds.SENSOR_CONDITION_MID,
            GeneratedBoardOperationIds.SENSOR_CONDITION_HIGH };
        return new GeneratedDiagnosticPlan("LEVEL_MONITOR_SWEEP", "J1.2",
            new String[] { "J1.1", "J2.1", "U1.IN1-", "U1.IN2+", "U1.OUT1", "U1.OUT2",
                "LED1.A", "LED2.A", "R1.1", "R1.2", "R2.1", "R2.2", "R4.1", "R4.2",
                "R5.1", "R5.2" },
            new String[] { "DC_VOLTAGE", "RESISTANCE", "CONTINUITY" },
            new String[] { sweep[0], sweep[1], sweep[2], "BOARD_POWER_OFF", "BOARD_POWER_ON" },
            new String[] { WorkbenchOperation.REMOVE },
            new String[] { WorkbenchOperation.CATALOG_INSTALL },
            new String[] { WorkbenchOperation.RECONNECT_LEAD },
            new String[] { sweep[0], sweep[1], sweep[2], GeneratedBoardOperationIds.CUSTOMER_RETEST },
            new String[] { "LEVEL_LOW_SAMPLE", "LEVEL_NORMAL_SAMPLE", "LEVEL_HIGH_SAMPLE" },
            new String[] { "VCC", "SENSE", "GND" }, 8, false, true, "NONE");
    }

    public GeneratedBoardInstance generateHypothesis(GeneratedFaultCandidate hypothesis) {
        return new LevelMonitorGenerator().generateForHypothesis(seed, hypothesis.getHypothesisKey());
    }

    public String getCorrectCatalogId(GeneratedBoardInstance instance, String componentId) {
        if (componentId.startsWith("LED")) return LedReplacementCatalog.CORRECT;
        if ("U1".equals(componentId))
            return PoweredChipSpecification.LM393.getSpecificationId() + "_STANDARD";
        return super.getCorrectCatalogId(instance, componentId);
    }

    public GeneratedDiagnosticProgram getObservationProgram() {
        GeneratedDiagnosticPlan plan = getDiagnosticPlan();
        GeneratedDiagnosticProgram.Builder program = GeneratedDiagnosticProgram.builder(plan);
        program.input(GeneratedBoardOperationIds.SENSOR_CONDITION_LOW);
        dcSweep(program, plan, "LEVEL_LOW");
        program.input(GeneratedBoardOperationIds.SENSOR_CONDITION_MID);
        dcSweep(program, plan, "LEVEL_NORMAL");
        program.input(GeneratedBoardOperationIds.SENSOR_CONDITION_HIGH);
        dcSweep(program, plan, "LEVEL_HIGH");
        program.power("BOARD_POWER_OFF", BoardPowerState.UNPOWERED).settle();
        for (String id : new String[] { "R1", "R2", "R4", "R5" })
            passivePair(program, id + ".1", id + ".2");
        return program.build();
    }
}
