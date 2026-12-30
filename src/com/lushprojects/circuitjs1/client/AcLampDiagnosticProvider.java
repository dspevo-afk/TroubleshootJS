package com.lushprojects.circuitjs1.client;

/**
 * Production diagnostic recipe for the AC lamp board: with the switch on, DC volts
 * at the coupler's LED and AC volts at the gate, the triac and the lamp; AC volts
 * at the triac with the switch off; then, with both supplies off, resistance across
 * the two series resistors and the triac.
 */
final class AcLampDiagnosticProvider extends LeafDiagnosticProvider {
    AcLampDiagnosticProvider(long seed) { super(seed); }

    public String getProviderId() { return "ac-lamp-diagnostic@1"; }

    public GeneratedDiagnosticPlan getDiagnosticPlan() {
        return new GeneratedDiagnosticPlan("AC_LAMP_SWITCH", "J1.2",
            new String[] { "J1.1", "U1.A", "Q1.MT1", "Q1.MT2", "Q1.G", "J3.1", "J3.2", "R1.1", "R1.2",
                "R2.1", "R2.2" },
            new String[] { "DC_VOLTAGE", "AC_VOLTAGE", "RESISTANCE", "CONTINUITY" },
            new String[] { GeneratedBoardOperationIds.LAMP_SWITCH_ON,
                GeneratedBoardOperationIds.LAMP_SWITCH_OFF, "BOARD_POWER_OFF", "BOARD_POWER_ON" },
            new String[] { WorkbenchOperation.REMOVE },
            new String[] { WorkbenchOperation.CATALOG_INSTALL },
            new String[] { WorkbenchOperation.RECONNECT_LEAD },
            new String[] { GeneratedBoardOperationIds.LAMP_SWITCH_ON,
                GeneratedBoardOperationIds.LAMP_SWITCH_OFF, GeneratedBoardOperationIds.CUSTOMER_RETEST },
            new String[] { "AC_LAMP_SWITCH_SAMPLE" }, new String[] { "VCC", "GND", "LINE" }, 8, false,
            true, "NONE");
    }

    public GeneratedBoardInstance generateHypothesis(GeneratedFaultCandidate hypothesis) {
        return new AcLampGenerator().generateForHypothesis(seed, hypothesis.getHypothesisKey());
    }

    public String getCorrectCatalogId(GeneratedBoardInstance instance, String componentId) {
        if ("U1".equals(componentId)) return ServiceChipSpecification.MOC3063.catalogId();
        if ("Q1".equals(componentId)) return ServiceChipSpecification.BT136.catalogId();
        return super.getCorrectCatalogId(instance, componentId);
    }

    public GeneratedDiagnosticProgram getObservationProgram() {
        GeneratedDiagnosticProgram.Builder program =
            GeneratedDiagnosticProgram.builder(getDiagnosticPlan());
        program.input(GeneratedBoardOperationIds.LAMP_SWITCH_ON);
        program.measure(GeneratedDiagnosticProgram.Kind.DC_VOLTAGE, "ON_DC_LED", "U1.A", "J1.2")
            .measure(GeneratedDiagnosticProgram.Kind.AC_VOLTAGE, "ON_AC_GATE", "Q1.G", "Q1.MT1")
            .measure(GeneratedDiagnosticProgram.Kind.AC_VOLTAGE, "ON_AC_SWITCH", "Q1.MT2", "Q1.MT1")
            .measure(GeneratedDiagnosticProgram.Kind.AC_VOLTAGE, "ON_AC_LAMP", "J3.1", "J3.2");
        program.input(GeneratedBoardOperationIds.LAMP_SWITCH_OFF);
        program.measure(GeneratedDiagnosticProgram.Kind.AC_VOLTAGE, "OFF_AC_SWITCH", "Q1.MT2", "Q1.MT1");
        program.power("BOARD_POWER_OFF", BoardPowerState.UNPOWERED).settle();
        passivePair(program, "R1.1", "R1.2");
        passivePair(program, "R2.1", "R2.2");
        passivePair(program, "Q1.MT2", "Q1.MT1");
        return program.build();
    }
}
