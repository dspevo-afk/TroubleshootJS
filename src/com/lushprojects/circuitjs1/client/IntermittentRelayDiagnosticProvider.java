package com.lushprojects.circuitjs1.client;

/** X01: every hypothesis is separated by live readings taken early, held and on a second switch-on. */
final class IntermittentRelayDiagnosticProvider extends LeafDiagnosticProvider {
    IntermittentRelayDiagnosticProvider(long seed) { super(seed); }
    public String getProviderId() { return "intermittent-relay-diagnostic@1"; }
    public GeneratedDiagnosticPlan getDiagnosticPlan() {
        return new GeneratedDiagnosticPlan("INTERMITTENT_RELAY_OWNERS", "J1.2",
            new String[] { "J1.1", "J2.1", "K1.A1", "K1.A2", "K1.COM", "K1.NC", "K1.NO",
                "J4.1", "J4.2", "RDRIVE.1", "RDRIVE.2" },
            new String[] { "DC_VOLTAGE", "RESISTANCE", "CONTINUITY" },
            new String[] { "CONTROL_INPUT_HIGH", "CONTROL_INPUT_LOW", "BOARD_POWER_OFF", "BOARD_POWER_ON" },
            new String[] { WorkbenchOperation.REMOVE }, new String[] { WorkbenchOperation.CATALOG_INSTALL },
            new String[] { WorkbenchOperation.INSTALL },
            new String[] { "CONTROL_INPUT_HIGH", "CONTROL_INPUT_LOW", "CUSTOMER_RETEST" },
            new String[] { "COIL_DISCHARGE" }, new String[] { "CTRL_SUPPLY", "CONTACT_SUPPLY" },
            6, false, false, "NONE");
    }
    public GeneratedBoardInstance generateHypothesis(GeneratedFaultCandidate hypothesis) {
        if (hypothesis == null) throw new IllegalArgumentException("Missing relay hypothesis");
        return new RelayOutputGenerator().generateIntermittent(seed, hypothesis.getFault().getType());
    }
    public String getCorrectCatalogId(GeneratedBoardInstance owner, String componentId) {
        return "K1".equals(componentId) ? ReplaceableRelayCapability.COIL_5V :
            super.getCorrectCatalogId(owner, componentId);
    }
    public GeneratedDiagnosticProgram getObservationProgram() {
        GeneratedDiagnosticProgram.Builder program = GeneratedDiagnosticProgram.builder(getDiagnosticPlan());
        // Start rested, watch the first switch-on, hold it, then switch on a second time.
        program.input(GeneratedBoardOperationIds.CONTROL_INPUT_LOW);
        program.waitSample("COIL_DISCHARGE", RelayOutputBehavior.REST_SECONDS);
        program.input(GeneratedBoardOperationIds.CONTROL_INPUT_HIGH);
        read(program, "FIRST");
        program.waitSample("COIL_DISCHARGE", .475);
        read(program, "HELD");
        program.waitSample("COIL_DISCHARGE", .5);
        read(program, "WARM");
        program.input(GeneratedBoardOperationIds.CONTROL_INPUT_LOW);
        program.waitSample("COIL_DISCHARGE", RelayOutputBehavior.REST_SECONDS);
        program.input(GeneratedBoardOperationIds.CONTROL_INPUT_HIGH);
        read(program, "SECOND");
        program.power("BOARD_POWER_OFF", BoardPowerState.UNPOWERED)
            .waitSample("COIL_DISCHARGE", .025).settle();
        passivePair(program, "K1.A1", "K1.A2"); passivePair(program, "RDRIVE.1", "RDRIVE.2");
        return program.build();
    }
    private void read(GeneratedDiagnosticProgram.Builder program, String when) {
        program.measure(GeneratedDiagnosticProgram.Kind.DC_VOLTAGE, when + "_LOAD", "J4.1", "J4.2");
        program.measure(GeneratedDiagnosticProgram.Kind.DC_VOLTAGE, when + "_COIL", "K1.A1", "K1.A2");
        program.measure(GeneratedDiagnosticProgram.Kind.DC_VOLTAGE, when + "_DRIVE", "RDRIVE.2", "J1.2");
    }
}
