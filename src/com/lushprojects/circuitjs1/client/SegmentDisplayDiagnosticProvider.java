package com.lushprojects.circuitjs1.client;

/** Production diagnostic recipe: read the segment pins with the switch at 7, then ohm. */
final class SegmentDisplayDiagnosticProvider extends LeafDiagnosticProvider {
    SegmentDisplayDiagnosticProvider(long seed) { super(seed); }

    public String getProviderId() { return "segment-display-diagnostic@1"; }

    public GeneratedDiagnosticPlan getDiagnosticPlan() {
        String one = GeneratedBoardOperationIds.DIGIT_SELECT_ONE;
        String seven = GeneratedBoardOperationIds.DIGIT_SELECT_SEVEN;
        return new GeneratedDiagnosticPlan("SEGMENT_DISPLAY_DIGIT", "J1.2",
            new String[] { "J1.1", "J2.1", "J2.2", "DS1.A", "DS1.B", "DS1.C", "DS1.COM1",
                "R1.1", "R1.2", "R2.1", "R2.2", "R3.1", "R3.2" },
            new String[] { "DC_VOLTAGE", "RESISTANCE", "CONTINUITY" },
            new String[] { one, seven, "BOARD_POWER_OFF", "BOARD_POWER_ON" },
            new String[] { WorkbenchOperation.REMOVE },
            new String[] { WorkbenchOperation.CATALOG_INSTALL },
            new String[] { WorkbenchOperation.RECONNECT_LEAD },
            new String[] { one, seven, GeneratedBoardOperationIds.CUSTOMER_RETEST },
            new String[] { "DIGIT_SEVEN_SAMPLE" },
            new String[] { "VCC", "SWITCHED", "GND" }, 6, false, true, "NONE");
    }

    public GeneratedBoardInstance generateHypothesis(GeneratedFaultCandidate hypothesis) {
        return new SegmentDisplayGenerator().generateForHypothesis(seed, hypothesis.getHypothesisKey());
    }

    public String getCorrectCatalogId(GeneratedBoardInstance instance, String componentId) {
        if ("DS1".equals(componentId))
            return (SegmentDisplayGenerator.isCommonAnode(seed) ? SevenSegmentSpecification.COMMON_ANODE :
                SevenSegmentSpecification.COMMON_CATHODE).catalogId();
        return super.getCorrectCatalogId(instance, componentId);
    }

    public GeneratedDiagnosticProgram getObservationProgram() {
        GeneratedDiagnosticPlan plan = getDiagnosticPlan();
        GeneratedDiagnosticProgram.Builder program = GeneratedDiagnosticProgram.builder(plan);
        program.input(GeneratedBoardOperationIds.DIGIT_SELECT_SEVEN);
        dcSweep(program, plan, "DIGIT_SEVEN");
        program.power("BOARD_POWER_OFF", BoardPowerState.UNPOWERED).settle();
        for (String id : new String[] { "R1", "R2", "R3" })
            passivePair(program, id + ".1", id + ".2");
        return program.build();
    }
}
