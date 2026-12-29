package com.lushprojects.circuitjs1.client;

/**
 * Production diagnostic recipe for the E12 boards: DC volts at the declared pads
 * in the telling position, then resistance across each resistor with power off.
 */
final class ServiceBoardDiagnosticProvider extends LeafDiagnosticProvider {
    /** Rebuilds the board with one named fault. */
    interface Builder { GeneratedBoardInstance build(long seed, String hypothesisKey); }

    private final String providerId, templateId, input, otherInput, chipCatalogId;
    private final String[] probes, rails, resistors;
    private final Builder builder;

    ServiceBoardDiagnosticProvider(long seed, String providerId, String templateId, String input,
            String otherInput, String[] probes, String[] rails, String[] resistors, String chipCatalogId,
            Builder builder) {
        super(seed);
        this.providerId = providerId;
        this.templateId = templateId;
        this.input = input;
        this.otherInput = otherInput;
        this.probes = probes;
        this.rails = rails;
        this.resistors = resistors;
        this.chipCatalogId = chipCatalogId;
        this.builder = builder;
    }

    public String getProviderId() { return providerId; }

    public GeneratedDiagnosticPlan getDiagnosticPlan() {
        return new GeneratedDiagnosticPlan(templateId, "J1.2", probes,
            new String[] { "DC_VOLTAGE", "RESISTANCE", "CONTINUITY" },
            new String[] { input, otherInput, "BOARD_POWER_OFF", "BOARD_POWER_ON" },
            new String[] { WorkbenchOperation.REMOVE },
            new String[] { WorkbenchOperation.CATALOG_INSTALL },
            new String[] { WorkbenchOperation.RECONNECT_LEAD },
            new String[] { input, otherInput, GeneratedBoardOperationIds.CUSTOMER_RETEST },
            new String[] { templateId + "_SAMPLE" }, rails, 8, false, true, "NONE");
    }

    public GeneratedBoardInstance generateHypothesis(GeneratedFaultCandidate hypothesis) {
        return builder.build(seed, hypothesis.getHypothesisKey());
    }

    public String getCorrectCatalogId(GeneratedBoardInstance instance, String componentId) {
        if (componentId.startsWith("LED")) return LedReplacementCatalog.CORRECT;
        if (componentId.startsWith("U")) return chipCatalogId;
        return super.getCorrectCatalogId(instance, componentId);
    }

    public GeneratedDiagnosticProgram getObservationProgram() {
        GeneratedDiagnosticPlan plan = getDiagnosticPlan();
        GeneratedDiagnosticProgram.Builder program = GeneratedDiagnosticProgram.builder(plan);
        program.input(input);
        dcSweep(program, plan, "FIRST");
        program.input(otherInput);
        dcSweep(program, plan, "SECOND");
        program.power("BOARD_POWER_OFF", BoardPowerState.UNPOWERED).settle();
        for (String id : resistors) passivePair(program, id + ".1", id + ".2");
        return program.build();
    }
}
