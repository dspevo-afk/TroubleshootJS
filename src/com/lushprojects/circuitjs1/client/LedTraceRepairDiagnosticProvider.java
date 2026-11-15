package com.lushprojects.circuitjs1.client;

/**
 * Production diagnostic recipe for the LED indicator with a cracked trace (E08). The population
 * is two trace cracks plus the R1 and LED open decoys; the player tells them apart with DC
 * readings and continuity across the suspect copper, then bypasses a crack with a jumper or
 * replaces the failed part.
 */
final class LedTraceRepairDiagnosticProvider extends LeafDiagnosticProvider {
    LedTraceRepairDiagnosticProvider(long seed) { super(seed); }
    public String getProviderId() { return "led-trace-repair-diagnostic@1"; }

    public GeneratedDiagnosticPlan getDiagnosticPlan() {
        return new GeneratedDiagnosticPlan("STEADY_STATE_COMPONENT_PATH", "J1.2",
                new String[] { "J1.1", "R1.1", "R1.2", "LED1.A", "LED1.K" },
                new String[] { "DC_VOLTAGE", "RESISTANCE", "CONTINUITY" },
                new String[] { "BOARD_POWER_ON_INITIAL", "BOARD_POWER_OFF", "BOARD_POWER_ON_RETEST" },
                new String[] { WorkbenchOperation.REMOVE },
                new String[] { WorkbenchOperation.CATALOG_INSTALL, WorkbenchOperation.SOLDER_JUMPER },
                new String[] { GeneratedBoardOperationIds.CUSTOMER_RETEST },
                new String[] { "STEADY_STATE_SAMPLE" },
                new String[] { "VIN", "LED_NODE", "GND" }, 4, false, false, "NONE");
    }

    public GeneratedBoardInstance generateHypothesis(GeneratedFaultCandidate hypothesis) {
        return new LedIndicatorGenerator().generateTraceRepairHypothesis(seed,
            hypothesis.getHypothesisKey());
    }

    public String getCorrectCatalogId(GeneratedBoardInstance instance, String componentId) {
        if ("LED1".equals(componentId)) return LedReplacementCatalog.CORRECT;
        return super.getCorrectCatalogId(instance, componentId);
    }

    public GeneratedDiagnosticProgram getObservationProgram() {
        GeneratedDiagnosticPlan plan = getDiagnosticPlan();
        GeneratedDiagnosticProgram.Builder program = GeneratedDiagnosticProgram.builder(plan);
        dcSweep(program, plan, "STEADY_STATE");
        program.power("BOARD_POWER_OFF", BoardPowerState.UNPOWERED).settle();
        passivePair(program, "J1.1", "R1.1");
        passivePair(program, "R1.1", "R1.2");
        passivePair(program, "R1.2", "LED1.A");
        return program.build();
    }
}
