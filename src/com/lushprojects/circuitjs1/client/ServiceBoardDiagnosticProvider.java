package com.lushprojects.circuitjs1.client;

/**
 * Production diagnostic recipe for the service-chip and motor boards: DC volts at
 * the declared pads in two positions of the test control, then resistance across
 * each resistor or relay coil with power off.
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
            waitSamples(), rails, 8, false, true, "NONE");
    }

    /** A relay coil is read only after its current has died, which takes its own wait. */
    private String[] waitSamples() {
        java.util.Vector<String> samples = new java.util.Vector<String>();
        samples.add(templateId + "_SAMPLE");
        for (String id : resistors)
            if (id.startsWith("K")) samples.add(coilWait(id));
        return samples.toArray(new String[samples.size()]);
    }

    private String coilWait(String pair) {
        return templateId + "_DECAY_" + pair.substring(0, pair.indexOf('.'));
    }

    public GeneratedBoardInstance generateHypothesis(GeneratedFaultCandidate hypothesis) {
        return builder.build(seed, hypothesis.getHypothesisKey());
    }

    public String getCorrectCatalogId(GeneratedBoardInstance instance, String componentId) {
        if (componentId.startsWith("LED")) return LedReplacementCatalog.CORRECT;
        if (componentId.startsWith("U") || componentId.startsWith("K")) return chipCatalogId;
        if (componentId.startsWith("Q")) return NpnReplacementCatalog.CORRECT;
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
        // A resistor's id stands for its two pads; anything else is written "pad:pad".
        for (String id : resistors) {
            int colon = id.indexOf(':');
            if (colon < 0) passivePair(program, id + ".1", id + ".2");
            else {
                String red = id.substring(0, colon), black = id.substring(colon + 1);
                if (id.startsWith("K"))
                    program.waitForReadinessSample(coilWait(id), GeneratedDiagnosticProgram.Kind.RESISTANCE,
                        red, black, 1.0).settle();
                passivePair(program, red, black);
            }
        }
        return program.build();
    }
}
