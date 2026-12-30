package com.lushprojects.circuitjs1.client;

/**
 * Production diagnostic recipe for the signal preamp: DC volts on the transistor's three legs;
 * then the bench generator stands in for the missing sensor and AC volts trace it through the
 * base, the collector and the output; then, powered off, resistance across the resistors that set
 * the bias. The coupling capacitors only show in the signal trace.
 */
final class SignalAmpDiagnosticProvider extends LeafDiagnosticProvider {
    SignalAmpDiagnosticProvider(long seed) { super(seed); }

    public String getProviderId() { return "signal-amp-diagnostic@1"; }

    public GeneratedDiagnosticPlan getDiagnosticPlan() {
        return new GeneratedDiagnosticPlan("SIGNAL_AMP_TRACE", "J1.2",
            new String[] { "J1.1", "J2.1", "J2.2", "J3.1", "Q1.B", "Q1.C", "Q1.E", "R1.1", "R1.2",
                "R3.1", "R3.2", "R4.1", "R4.2", "C2.1", "C2.2" },
            new String[] { "DC_VOLTAGE", "AC_VOLTAGE", "RESISTANCE" },
            new String[] { "BOARD_POWER_OFF", "BOARD_POWER_ON" },
            new String[] { WorkbenchOperation.REMOVE },
            new String[] { WorkbenchOperation.CATALOG_INSTALL },
            new String[] { WorkbenchOperation.RECONNECT_LEAD },
            new String[] { GeneratedBoardOperationIds.CUSTOMER_RETEST },
            new String[] { "AMP_POWER_UP", "AMP_SIGNAL_SETTLE", "AMP_DECAY_R1", "AMP_DECAY_R3",
                "AMP_DECAY_R4" },
            new String[] { "VCC", "GND", "BASE" }, 8, false, true, "NONE");
    }

    public GeneratedBoardInstance generateHypothesis(GeneratedFaultCandidate hypothesis) {
        return new SignalAmpGenerator().generateForHypothesis(seed, hypothesis.getHypothesisKey());
    }

    public String getCorrectCatalogId(GeneratedBoardInstance instance, String componentId) {
        if (componentId.startsWith("C")) return "C_CERAMIC_1UF_25V";
        if ("Q1".equals(componentId)) return NpnReplacementCatalog.CORRECT;
        return super.getCorrectCatalogId(instance, componentId);
    }

    public GeneratedDiagnosticProgram getObservationProgram() {
        GeneratedDiagnosticProgram.Builder program =
            GeneratedDiagnosticProgram.builder(getDiagnosticPlan());
        program.waitSample("AMP_POWER_UP", .2);
        for (String leg : new String[] { "Q1.B", "Q1.C", "Q1.E" })
            program.measure(GeneratedDiagnosticProgram.Kind.DC_VOLTAGE, "DC_" + leg, leg, "J1.2");
        program.generatorOn("AMP_SIGNAL_ON", "J2.1", "J2.2");
        program.waitSample("AMP_SIGNAL_SETTLE", .1);
        for (String point : new String[] { "Q1.B", "Q1.C", "J3.1" })
            program.measure(GeneratedDiagnosticProgram.Kind.AC_VOLTAGE, "AC_" + point, point, "J1.2");
        program.generatorOff("AMP_SIGNAL_OFF");
        program.power("BOARD_POWER_OFF", BoardPowerState.UNPOWERED).settle();
        // Both coupling capacitors drain slowly through the bias resistors, and the ohmmeter's own
        // current charges them again, so each resistor waits for its turn.
        for (String id : new String[] { "R1", "R3", "R4" }) {
            program.waitForReadinessSample("AMP_DECAY_" + id,
                GeneratedDiagnosticProgram.Kind.RESISTANCE, id + ".1", id + ".2", 1.0).settle();
            program.measure(GeneratedDiagnosticProgram.Kind.RESISTANCE, "OHM_" + id, id + ".1", id + ".2");
        }
        return program.build();
    }
}
