package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * X04: two lamps, each behind its own feed resistor and filter capacitor. A feed resistor is
 * open. Sometimes it simply failed; sometimes the capacitor behind it leaks and burned it,
 * and then a new resistor lights the lamp, runs over its rating and fails again in service.
 * Ohms across the capacitor tell the two apart before anything is replaced.
 */
final class TwinLampGenerator {
    static final String FAMILY_ID = "TWIN_LAMP";
    static final String VARIANT = "FEED_RESISTOR_BURNED";
    private static final double[] SUPPLY_VOLTAGES = { 9, 12 };
    private static final double[] LAMP_OHMS = { 680, 1000 };
    /** Low enough to keep the lamp visibly working, high enough to overheat the feed. */
    private static final double[] LEAK_OHMS = { 68, 100 };
    private static final double FEED_OHMS = 33, BLEED_OHMS = 1000;
    private static final double FILTER_FARADS = 1e-6;
    /** A sound lamp carries 8 mA or more; one behind a leak still carries over 4 mA. */
    static final double LAMP_AMPS = .004, DARK_AMPS = .001;
    /** 20 ms of board time, many times either rail's time constant. */
    private static final int SETTLE_STEPS = 4000;

    GeneratedBoardInstance generate(long seed) { return generate(seed, null); }

    GeneratedBoardInstance generateForHypothesis(long seed, String hypothesisKey) {
        if (hypothesisKey == null || hypothesisKey.length() == 0)
            throw new IllegalArgumentException("Missing twin lamp hypothesis");
        return generate(seed, hypothesisKey);
    }

    private GeneratedBoardInstance generate(long seed, String hypothesisKey) {
        int index = (int) (seed & 1L);
        double volts = SUPPLY_VOLTAGES[index];
        TroubleshootBoard board = createBoard();
        BoardPhysicalSpecifications specs = new BoardPhysicalSpecifications();
        ServiceBoardKit.connectorSpec(specs, "J1", "Power input connector");
        specs.addPowerInputNameplate(new PowerInputNameplate("VIN_INPUT", volts));
        ServiceBoardKit.resistorSpec(specs, "R1", FEED_OHMS);
        ServiceBoardKit.resistorSpec(specs, "R2", FEED_OHMS);
        ServiceBoardKit.resistorSpec(specs, "R3", LAMP_OHMS[index]);
        ServiceBoardKit.resistorSpec(specs, "R4", LAMP_OHMS[index]);
        ServiceBoardKit.resistorSpec(specs, "R5", BLEED_OHMS);
        ServiceBoardKit.resistorSpec(specs, "R6", BLEED_OHMS);
        for (String id : new String[] { "C1", "C2" })
            StandardPhysicalDefinitionProviders.CAPACITOR.add(specs, new CapacitorSpecification(id,
                FILTER_FARADS, 20, 25, PhysicalPackages.RADIAL_CERAMIC_CAPACITOR,
                new CapacitorNameplate("Ceramic capacitor", "1 uF 25 V")));
        ServiceBoardKit.ledSpec(specs, "LED1");
        ServiceBoardKit.ledSpec(specs, "LED2");

        ServiceBoardKit kit = new ServiceBoardKit();
        kit.powerInput(volts);
        Point railA = new Point(560, 240), lampA = new Point(704, 240);
        Point railB = new Point(560, 176), lampB = new Point(704, 176);
        ServiceBoardKit.Resistor r1 = kit.resistor("R1", kit.vcc, railA, FEED_OHMS, 320, 400);
        ServiceBoardKit.Resistor r2 = kit.resistor("R2", kit.vcc, railB, FEED_OHMS, 320, 480);
        ServiceBoardKit.Resistor r3 = kit.resistor("R3", railA, lampA, LAMP_OHMS[index], 320, 560);
        ServiceBoardKit.Resistor r4 = kit.resistor("R4", railB, lampB, LAMP_OHMS[index], 320, 640);
        ServiceBoardKit.Resistor r5 = kit.resistor("R5", railA, kit.gnd, BLEED_OHMS, 320, 720);
        ServiceBoardKit.Resistor r6 = kit.resistor("R6", railB, kit.gnd, BLEED_OHMS, 320, 800);
        ServiceBoardKit.Capacitor c1 = kit.capacitor("C1", railA, kit.gnd, FILTER_FARADS, 640, 400);
        ServiceBoardKit.Capacitor c2 = kit.capacitor("C2", railB, kit.gnd, FILTER_FARADS, 640, 480);
        ServiceBoardKit.Lamp led1 = kit.lamp(specs, "LED1", lampA, kit.gnd, 1120, 224);
        ServiceBoardKit.Lamp led2 = kit.lamp(specs, "LED2", lampB, kit.gnd, 1120, 320);
        // Runs of rail copper that stay when any part on a rail is lifted.
        WireElm traceA = kit.copper(railA, 592, 240), traceB = kit.copper(railB, 592, 176);
        ResistorElm c1Leak = across(kit, c1.element), c2Leak = across(kit, c2.element);

        GeneratedComponentBindings components = new GeneratedComponentBindings(board);
        ServiceBoardKit.Resistor[] resistors = { r1, r2, r3, r4, r5, r6 };
        for (ServiceBoardKit.Resistor resistor : resistors)
            components.bindComponent(resistor.id, resistor.element);
        components.bindComponent("C1", c1.element);
        components.bindComponent("C2", c2.element);
        components.bindComponent("LED1", led1.led);
        components.bindComponent("LED2", led2.led);
        GeneratedComponentOperationalStates operational = new GeneratedComponentOperationalStates();
        operational.bindLed("LED1", led1.led);
        operational.bindLed("LED2", led2.led);

        GeneratedFaultBinding leakA = GeneratedFaultEngine.leak("FEED_A_FILTER_LEAK",
            GeneratedFaultType.CAPACITOR_LEAK, FAMILY_ID, seed, "C1", c1Leak,
            LEAK_OHMS[index]).getBinding();
        GeneratedFaultBinding leakB = GeneratedFaultEngine.leak("FEED_B_FILTER_LEAK",
            GeneratedFaultType.CAPACITOR_LEAK, FAMILY_ID, seed, "C2", c2Leak,
            LEAK_OHMS[index]).getBinding();
        Vector<GeneratedFaultCandidate> faults = new Vector<GeneratedFaultCandidate>();
        faults.add(GeneratedFaultEngine.resistorBurnedByLeak("FEED_A_BURNED", FAMILY_ID, seed,
            "R1", r1.openSwitch, leakA));
        faults.add(GeneratedFaultEngine.resistorBurnedByLeak("FEED_B_BURNED", FAMILY_ID, seed,
            "R2", r2.openSwitch, leakB));
        faults.add(GeneratedFaultEngine.resistorOpen("FEED_A_OPEN", FAMILY_ID, seed,
            "R1", r1.openSwitch));
        faults.add(GeneratedFaultEngine.resistorOpen("FEED_B_OPEN", FAMILY_ID, seed,
            "R2", r2.openSwitch));
        GeneratedFaultEngine.clearAll(faults);
        GeneratedFaultCandidate selected = hypothesisKey != null ?
            GeneratedFaultEngine.selectHypothesis(hypothesisKey, faults) :
            GeneratedFaultEngine.select(seed >> 1, faults);
        GeneratedFault fault = selected.getFault();
        GeneratedFaultBinding faultBinding = selected.getBinding();

        BoardSimulationBindings bindings = board.getSimulationBindings();
        CircuitPostMeasurementEndpoint atVcc = ServiceBoardKit.post(kit.vinInput, 1);
        CircuitPostMeasurementEndpoint atGround = ServiceBoardKit.post(kit.ground, 0);
        CircuitPostMeasurementEndpoint atRailA = ServiceBoardKit.post(traceA, 0);
        CircuitPostMeasurementEndpoint atRailB = ServiceBoardKit.post(traceB, 0);
        bindings.bindPad("J1.1", atVcc);
        bindings.bindPad("J1.2", atGround);
        bindings.bindPad("R1.1", atVcc);
        bindings.bindPad("R1.2", atRailA);
        bindings.bindPad("R2.1", atVcc);
        bindings.bindPad("R2.2", atRailB);
        bindings.bindPad("R3.1", atRailA);
        bindings.bindPad("R3.2", ServiceBoardKit.post(led1.anodeTrace, 0));
        bindings.bindPad("R4.1", atRailB);
        bindings.bindPad("R4.2", ServiceBoardKit.post(led2.anodeTrace, 0));
        bindings.bindPad("R5.1", atRailA);
        bindings.bindPad("R5.2", atGround);
        bindings.bindPad("R6.1", atRailB);
        bindings.bindPad("R6.2", atGround);
        bindings.bindPad("C1.1", atRailA);
        bindings.bindPad("C1.2", atGround);
        bindings.bindPad("C2.1", atRailB);
        bindings.bindPad("C2.2", atGround);
        bindings.bindPad("LED1.A", ServiceBoardKit.post(led1.anodeTrace, 1));
        bindings.bindPad("LED1.K", atGround);
        bindings.bindPad("LED2.A", ServiceBoardKit.post(led2.anodeTrace, 1));
        bindings.bindPad("LED2.K", atGround);

        PhysicalBoardRuntime runtime = new PhysicalBoardRuntime(board);
        PhysicalBoardSlot j1Slot = runtime.createSlot("J1");
        GeneratedComponentConnectionBindings connections = new GeneratedComponentConnectionBindings(board);
        for (ServiceBoardKit.Resistor resistor : resistors)
            kit.install(runtime, specs, components, connections, bindings, resistor,
                resistor.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        // Both capacitors can carry their leak, so a sound board is built the same way.
        kit.install(runtime, specs, connections, bindings, c1, leakA);
        kit.install(runtime, specs, connections, bindings, c2, leakB);
        kit.install(runtime, specs, connections, bindings, led1, null);
        kit.install(runtime, specs, connections, bindings, led2, null);
        j1Slot.install(ServiceBoardKit.connector("J1", specs, bindings, kit.vinInput));

        GeneratedExternalPowerBindings power = new GeneratedExternalPowerBindings(board);
        Vector<CircuitElm> powerElements = new Vector<CircuitElm>();
        powerElements.add(kit.supply); powerElements.add(kit.powerSwitch);
        power.bindPowerInput("VIN_INPUT", new ExternalPowerSimulationBinding(powerElements,
            new SwitchExternalPowerControl(kit.powerSwitch)));

        runtime.registerCapability(new StoredEnergyMeasurementReadinessCapability(runtime, bindings));
        GeneratedChallengeBehaviorContract behavior = new GeneratedChallengeBehaviorAdapter(
            new SweptBoardValidator("R1.2", "RAIL_A", "C1.1", "RAIL_A", "R2.2", "RAIL_B",
                "C2.1", "RAIL_B", "R3.2", "LAMP_A", "R4.2", "LAMP_B"),
            new SweptFaultValidator(), new SweptRepairValidator());
        connections.declareConnectorHarness("J1", kit.vinInput, 1, kit.supply, 0);
        return new GeneratedBoardInstance(board, kit.elements, seed, FAMILY_ID, VARIANT,
            "Generated twin lamp panel, seed " + seed + ", " + volts + " V",
            components, power, connections, behavior,
            ProceduralPcbLayout.generate(board, seed, FAMILY_ID), specs, faultBinding, operational,
            new GeneratedChallengeDefinition("TWIN_LAMP_FEED", FAMILY_ID, VARIANT, seed,
                GeneratedScenarioLibrary.twinLamp(),
                "Repair verified. Both lamps light.",
                fault, faultBinding, behavior),
            new FamilyState(kit.supply), runtime, null, false, faults, null,
            new Diagnostic(seed));
    }

    /** A leak path across a part's own posts, so it leaves the board with the part. */
    private static ResistorElm across(ServiceBoardKit kit, CircuitElm part) {
        ResistorElm leak = new ResistorElm(part.x, part.y);
        leak.drag(part.x2, part.y2);
        kit.add(leak);
        return leak;
    }

    /** The board's parts and nets, which no seed changes, for routing it ahead of assembly. */
    static TroubleshootBoard routingBoard() { return new TwinLampGenerator().createBoard(); }

    private TroubleshootBoard createBoard() {
        return ServiceBoardKit.board(FAMILY_ID, "TSJ TWIN LAMP",
            new String[] { "VCC", "GND", "RAIL_A", "RAIL_B", "LAMP_A", "LAMP_B" },
            new Object[][] {
                { "J1", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2 },
                { "R1", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R2", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R3", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R4", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R5", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R6", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "C1", "CAPACITOR", PhysicalPackages.RADIAL_CERAMIC_CAPACITOR },
                { "C2", "CAPACITOR", PhysicalPackages.RADIAL_CERAMIC_CAPACITOR },
                { "LED1", "LED", PhysicalPackages.THROUGH_HOLE_LED, "LED1 LEFT" },
                { "LED2", "LED", PhysicalPackages.THROUGH_HOLE_LED, "LED2 RIGHT" } },
            new String[] { "J1.1", "VCC", "J1.2", "GND",
                "R1.1", "VCC", "R1.2", "RAIL_A", "R2.1", "VCC", "R2.2", "RAIL_B",
                "R3.1", "RAIL_A", "R3.2", "LAMP_A", "R4.1", "RAIL_B", "R4.2", "LAMP_B",
                "R5.1", "RAIL_A", "R5.2", "GND", "R6.1", "RAIL_B", "R6.2", "GND",
                "C1.1", "RAIL_A", "C1.2", "GND", "C2.1", "RAIL_B", "C2.2", "GND",
                "LED1.A", "LAMP_A", "LED1.K", "GND", "LED2.A", "LAMP_B", "LED2.K", "GND" },
            new java.util.HashMap<String, String>());
    }

    /** No test control: the retest powers the board and looks at both lamps. */
    static final class FamilyState implements SweptFamilyState {
        private static final String RETEST_TEXT = "Power the board. Both lamps should light.";
        private final DCVoltageElm supply;
        private final GeneratedBoardOperationCatalog operations = new GeneratedBoardOperationCatalog();
        private final GeneratedCustomerRetestProfile retestProfile;

        FamilyState(DCVoltageElm supply) {
            this.supply = supply;
            retestProfile = new GeneratedCustomerRetestProfile("TWIN_LAMP_CUSTOMER_RETEST",
                RETEST_TEXT, "Board powered during the functional check.", "None.",
                "Both lamps.", "One steady powered reading.",
                "No physical lead is left lifted and no board source is changed.",
                new GeneratedCustomerRetestProfile.Executor() {
                public GeneratedCustomerRetestResult execute(CirSim sim,
                        GeneratedBoardInstance instance) {
                    if (!GeneratedCustomerRetestSupport.isReadyForPoweredObservation(sim, instance))
                        return GeneratedCustomerRetestSupport.failure();
                    return sweepHealthy(sim, instance) ? GeneratedCustomerRetestSupport.success() :
                        GeneratedCustomerRetestSupport.failure();
                }
            });
            operations.add(new GeneratedBoardOperation(GeneratedBoardOperationIds.CUSTOMER_RETEST,
                "Retest Customer", new GeneratedBoardOperation.Executor() {
                public GeneratedCustomerRetestResult execute(CirSim sim,
                        GeneratedBoardInstance instance) {
                    return retestProfile.execute(sim, instance);
                }
            }));
        }

        /** Both lamp currents after the rails have had time to charge. */
        private double[] read(CirSim sim, GeneratedBoardInstance instance) {
            if (sim != null) sim.beginObservationalValidation();
            try {
                if (sim != null) {
                    sim.analyzeCircuit();
                    sim.solverExecutor.advanceSteps(SETTLE_STEPS);
                }
                return new double[] { instance.getOperationalStates().getLedCurrent("LED1"),
                    instance.getOperationalStates().getLedCurrent("LED2") };
            } finally {
                if (sim != null) sim.endObservationalValidation();
            }
        }

        public boolean sweepHealthy(CirSim sim, GeneratedBoardInstance instance) {
            double[] amps = read(sim, instance);
            return amps[0] >= LAMP_AMPS && amps[1] >= LAMP_AMPS;
        }

        public boolean sweepShows(CirSim sim, GeneratedBoardInstance instance,
                GeneratedObservedBehavior behavior) {
            double[] amps = read(sim, instance);
            return behavior == GeneratedObservedBehavior.ONE_LAMP_DARK &&
                (amps[0] < DARK_AMPS) != (amps[1] < DARK_AMPS);
        }

        public void present(CirSim sim, GeneratedBoardInstance instance,
                GeneratedObservedBehavior behavior) { }

        public void requireOwnedBy(GeneratedBoardInstance instance) {
            if (!instance.getSimulationElements().contains(supply))
                throw new IllegalArgumentException("Fresh board state captures a foreign supply");
        }

        public boolean isFaultedTargetInstalled(GeneratedBoardInstance instance,
                String componentId) {
            return GeneratedBoardFamilyPolicy.isFaultedTargetInstalled(instance, componentId);
        }

        public String getSessionInputSignature() { return "NO_TEST_CONTROL"; }
        public boolean isInputOperationActive(String operationId) { return false; }
        public GeneratedBoardOperationCatalog getOperationCatalog() { return operations; }
        public GeneratedCustomerRetestProfile getCustomerRetestProfile() { return retestProfile; }
    }

    /**
     * DC volts powered show which lamp lost its feed; resistance with power off shows the
     * open resistor and whether the capacitor behind it still holds off the supply.
     */
    static final class Diagnostic extends LeafDiagnosticProvider {
        private static final String[] PROBES = { "J1.1", "R1.2", "R2.2", "C1.1", "C1.2",
            "C2.1", "C2.2", "R3.2", "R4.2", "J1.2", "R1.1", "R2.1" };

        Diagnostic(long seed) { super(seed); }

        public String getProviderId() { return "twin-lamp-diagnostic@1"; }

        public GeneratedDiagnosticPlan getDiagnosticPlan() {
            return new GeneratedDiagnosticPlan("TWIN_LAMP_SWEEP", "J1.2", PROBES,
                new String[] { "DC_VOLTAGE", "RESISTANCE" },
                new String[] { "BOARD_POWER_OFF", "BOARD_POWER_ON" },
                new String[] { WorkbenchOperation.REMOVE },
                new String[] { WorkbenchOperation.CATALOG_INSTALL },
                new String[] { WorkbenchOperation.RECONNECT_LEAD },
                new String[] { GeneratedBoardOperationIds.CUSTOMER_RETEST },
                new String[] { "TWIN_LAMP_CHARGE", "TWIN_LAMP_DISCHARGE_R1",
                    "TWIN_LAMP_DISCHARGE_R2", "TWIN_LAMP_DISCHARGE_C1",
                    "TWIN_LAMP_DISCHARGE_C2" },
                new String[] { "VCC", "RAIL_A", "RAIL_B", "GND" }, 8, true, true, "NONE");
        }

        public GeneratedBoardInstance generateHypothesis(GeneratedFaultCandidate hypothesis) {
            return new TwinLampGenerator().generateForHypothesis(seed, hypothesis.getHypothesisKey());
        }

        public String getCorrectCatalogId(GeneratedBoardInstance instance, String componentId) {
            if (componentId.startsWith("C")) return "C_CERAMIC_1UF_25V";
            return super.getCorrectCatalogId(instance, componentId);
        }

        public GeneratedDiagnosticProgram getObservationProgram() {
            GeneratedDiagnosticPlan plan = getDiagnosticPlan();
            GeneratedDiagnosticProgram.Builder program = GeneratedDiagnosticProgram.builder(plan);
            program.power("BOARD_POWER_ON", BoardPowerState.POWERED).settle();
            program.waitSample("TWIN_LAMP_CHARGE", .02);
            dcSweep(program, plan, "POWERED");
            program.power("BOARD_POWER_OFF", BoardPowerState.UNPOWERED).settle();
            // The ohms test itself charges the filters through the other feed, so each
            // reading waits for them to drain.
            ohms(program, "R1", "R1.1", "R1.2");
            ohms(program, "R2", "R2.1", "R2.2");
            ohms(program, "C1", "C1.1", "C1.2");
            ohms(program, "C2", "C2.1", "C2.2");
            return program.build();
        }

        private static void ohms(GeneratedDiagnosticProgram.Builder program, String part,
                String red, String black) {
            program.waitForReadinessSample("TWIN_LAMP_DISCHARGE_" + part,
                GeneratedDiagnosticProgram.Kind.RESISTANCE, red, black, 1.0).settle();
            program.measure(GeneratedDiagnosticProgram.Kind.RESISTANCE, "OHM_" + part,
                red, black);
        }
    }
}
