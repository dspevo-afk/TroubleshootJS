package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * X03: a filtered supply with a power lamp. The filter capacitor and two clamp diodes all
 * sit across the same rail, and one of them leaks. Volts and ohms read the same at all
 * three, so the leaking one is found by its warmth, or by lifting them in turn. The series
 * resistor runs hot as well and is not at fault.
 */
final class WarmRailGenerator {
    static final String FAMILY_ID = "WARM_RAIL";
    static final String VARIANT = "SHARED_RAIL_LEAK";
    private static final double[] SUPPLY_VOLTAGES = { 9, 12 };
    private static final double[] SERIES_OHMS = { 47, 68 };
    private static final double[] LAMP_OHMS = { 470, 680 };
    private static final double BLEED_OHMS = 1000, LEAK_OHMS = 33;
    private static final double FILTER_FARADS = 33e-6;
    /** A healthy lamp carries 12 mA or more; the whole board draws under 25 mA. */
    static final double LAMP_AMPS = .010, LOADED_AMPS = .040;
    /** 20 ms of board time, many times the rail's time constant. */
    private static final int SETTLE_STEPS = 4000;

    GeneratedBoardInstance generate(long seed) { return generate(seed, null); }

    GeneratedBoardInstance generateForHypothesis(long seed, String hypothesisKey) {
        if (hypothesisKey == null || hypothesisKey.length() == 0)
            throw new IllegalArgumentException("Missing warm rail hypothesis");
        return generate(seed, hypothesisKey);
    }

    private GeneratedBoardInstance generate(long seed, String hypothesisKey) {
        int index = (int) (seed & 1L);
        double volts = SUPPLY_VOLTAGES[index];
        TroubleshootBoard board = createBoard();
        BoardPhysicalSpecifications specs = new BoardPhysicalSpecifications();
        ServiceBoardKit.connectorSpec(specs, "J1", "Power input connector");
        specs.addPowerInputNameplate(new PowerInputNameplate("VIN_INPUT", volts));
        StandardPhysicalDefinitionProviders.RESISTOR.add(specs,
            new ResistorNameplate("R1", SERIES_OHMS[index], 5, 2));
        ServiceBoardKit.resistorSpec(specs, "R2", LAMP_OHMS[index]);
        ServiceBoardKit.resistorSpec(specs, "R3", BLEED_OHMS);
        StandardPhysicalDefinitionProviders.CAPACITOR.add(specs, new CapacitorSpecification("C1",
            FILTER_FARADS, 20, 16, PhysicalPackages.RADIAL_ELECTROLYTIC_CAPACITOR,
            new CapacitorNameplate("Electrolytic capacitor", "33 uF 16 V")));
        for (String id : new String[] { "D1", "D2" })
            StandardPhysicalDefinitionProviders.DIODE.add(specs,
                new DiodeNameplate(id, "Generic silicon diode", "default"));
        ServiceBoardKit.ledSpec(specs, "LED1");

        ServiceBoardKit kit = new ServiceBoardKit();
        kit.powerInput(volts);
        Point rail = new Point(560, 240), lampNet = new Point(704, 240);
        ServiceBoardKit.Resistor r1 = kit.resistor("R1", kit.vcc, rail, SERIES_OHMS[index], 320, 400);
        r1.ratedWatts = 2;
        ServiceBoardKit.Resistor r2 = kit.resistor("R2", rail, lampNet, LAMP_OHMS[index], 320, 480);
        ServiceBoardKit.Resistor r3 = kit.resistor("R3", rail, kit.gnd, BLEED_OHMS, 320, 560);
        ServiceBoardKit.Capacitor c1 = kit.capacitor("C1", rail, kit.gnd, FILTER_FARADS, 640, 400);
        // Both reverse biased while the supply is the right way round.
        ServiceBoardKit.Diode d1 = kit.diode("D1", kit.gnd, rail, 640, 480);
        ServiceBoardKit.Diode d2 = kit.diode("D2", kit.gnd, rail, 640, 560);
        ServiceBoardKit.Lamp lamp = kit.lamp(specs, "LED1", lampNet, kit.gnd, 1120, 224);
        // A run of rail copper that stays when any part on the rail is lifted.
        WireElm railTrace = kit.copper(rail, 592, 240);
        ResistorElm c1Leak = across(kit, c1.element), d1Leak = across(kit, d1.element),
            d2Leak = across(kit, d2.element);

        GeneratedComponentBindings components = new GeneratedComponentBindings(board);
        for (ServiceBoardKit.Resistor resistor : new ServiceBoardKit.Resistor[] { r1, r2, r3 })
            components.bindComponent(resistor.id, resistor.element);
        components.bindComponent("C1", c1.element);
        components.bindComponent("D1", d1.element);
        components.bindComponent("D2", d2.element);
        components.bindComponent("LED1", lamp.led);
        GeneratedComponentOperationalStates operational = new GeneratedComponentOperationalStates();
        operational.bindLed("LED1", lamp.led);

        Vector<GeneratedFaultCandidate> faults = new Vector<GeneratedFaultCandidate>();
        faults.add(GeneratedFaultEngine.leak("RAIL_C1_LEAK", GeneratedFaultType.CAPACITOR_LEAK,
            FAMILY_ID, seed, "C1", c1Leak, LEAK_OHMS));
        faults.add(GeneratedFaultEngine.leak("RAIL_D1_LEAK", GeneratedFaultType.DIODE_LEAK,
            FAMILY_ID, seed, "D1", d1Leak, LEAK_OHMS));
        faults.add(GeneratedFaultEngine.leak("RAIL_D2_LEAK", GeneratedFaultType.DIODE_LEAK,
            FAMILY_ID, seed, "D2", d2Leak, LEAK_OHMS));
        GeneratedFaultEngine.clearAll(faults);
        GeneratedFaultCandidate selected = hypothesisKey != null ?
            GeneratedFaultEngine.selectHypothesis(hypothesisKey, faults) :
            GeneratedFaultEngine.select(seed >> 1, faults);
        GeneratedFault fault = selected.getFault();
        GeneratedFaultBinding faultBinding = selected.getBinding();

        BoardSimulationBindings bindings = board.getSimulationBindings();
        CircuitPostMeasurementEndpoint atVcc = ServiceBoardKit.post(kit.vinInput, 1);
        CircuitPostMeasurementEndpoint atGround = ServiceBoardKit.post(kit.ground, 0);
        CircuitPostMeasurementEndpoint atRail = ServiceBoardKit.post(railTrace, 0);
        bindings.bindPad("J1.1", atVcc);
        bindings.bindPad("J1.2", atGround);
        bindings.bindPad("R1.1", atVcc);
        bindings.bindPad("R1.2", atRail);
        bindings.bindPad("R2.1", atRail);
        bindings.bindPad("R2.2", ServiceBoardKit.post(lamp.anodeTrace, 0));
        bindings.bindPad("R3.1", atRail);
        bindings.bindPad("R3.2", atGround);
        bindings.bindPad("C1.+", atRail);
        bindings.bindPad("C1.-", atGround);
        bindings.bindPad("D1.A", atGround);
        bindings.bindPad("D1.K", atRail);
        bindings.bindPad("D2.A", atGround);
        bindings.bindPad("D2.K", atRail);
        bindings.bindPad("LED1.A", ServiceBoardKit.post(lamp.anodeTrace, 1));
        bindings.bindPad("LED1.K", atGround);

        PhysicalBoardRuntime runtime = new PhysicalBoardRuntime(board);
        PhysicalBoardSlot j1Slot = runtime.createSlot("J1");
        GeneratedComponentConnectionBindings connections = new GeneratedComponentConnectionBindings(board);
        for (ServiceBoardKit.Resistor resistor : new ServiceBoardKit.Resistor[] { r1, r2, r3 })
            kit.install(runtime, specs, components, connections, bindings, resistor, null);
        kit.install(runtime, specs, connections, bindings, c1,
            "C1".equals(fault.getTargetComponentId()) ? faultBinding : null);
        kit.install(runtime, specs, connections, bindings, d1,
            "D1".equals(fault.getTargetComponentId()) ? faultBinding : null);
        kit.install(runtime, specs, connections, bindings, d2,
            "D2".equals(fault.getTargetComponentId()) ? faultBinding : null);
        kit.install(runtime, specs, connections, bindings, lamp, null);
        j1Slot.install(ServiceBoardKit.connector("J1", specs, bindings, kit.vinInput));

        GeneratedExternalPowerBindings power = new GeneratedExternalPowerBindings(board);
        Vector<CircuitElm> powerElements = new Vector<CircuitElm>();
        powerElements.add(kit.supply); powerElements.add(kit.powerSwitch);
        power.bindPowerInput("VIN_INPUT", new ExternalPowerSimulationBinding(powerElements,
            new SwitchExternalPowerControl(kit.powerSwitch)));

        runtime.registerCapability(new StoredEnergyMeasurementReadinessCapability(runtime, bindings));
        GeneratedChallengeBehaviorContract behavior = new GeneratedChallengeBehaviorAdapter(
            new SweptBoardValidator("R1.2", "RAIL", "C1.+", "RAIL", "D1.K", "RAIL",
                "D2.K", "RAIL", "D1.A", "GND"), new SweptFaultValidator(),
            new SweptRepairValidator());
        connections.declareConnectorHarness("J1", kit.vinInput, 1, kit.supply, 0);
        return new GeneratedBoardInstance(board, kit.elements, seed, FAMILY_ID, VARIANT,
            "Generated shared rail board, seed " + seed + ", " + volts + " V",
            components, power, connections, behavior,
            ProceduralPcbLayout.generate(board, seed, FAMILY_ID), specs, faultBinding, operational,
            new GeneratedChallengeDefinition("WARM_RAIL_LEAK", FAMILY_ID, VARIANT, seed,
                GeneratedScenarioLibrary.warmRail(),
                "Repair verified. The lamp is bright again and the board draws its normal current.",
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
    static TroubleshootBoard routingBoard() { return new WarmRailGenerator().createBoard(); }

    private TroubleshootBoard createBoard() {
        return ServiceBoardKit.board(FAMILY_ID, "TSJ SHARED RAIL",
            new String[] { "VCC", "GND", "RAIL", "LAMP" },
            new Object[][] {
                { "J1", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2 },
                { "R1", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R2", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R3", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "C1", "CAPACITOR", PhysicalPackages.RADIAL_ELECTROLYTIC_CAPACITOR },
                { "D1", "DIODE", PhysicalPackages.AXIAL_DIODE },
                { "D2", "DIODE", PhysicalPackages.AXIAL_DIODE },
                { "LED1", "LED", PhysicalPackages.THROUGH_HOLE_LED, "LED1 PWR" } },
            new String[] { "J1.1", "VCC", "J1.2", "GND",
                "R1.1", "VCC", "R1.2", "RAIL", "R2.1", "RAIL", "R2.2", "LAMP",
                "R3.1", "RAIL", "R3.2", "GND", "C1.+", "RAIL", "C1.-", "GND",
                "D1.A", "GND", "D1.K", "RAIL", "D2.A", "GND", "D2.K", "RAIL",
                "LED1.A", "LAMP", "LED1.K", "GND" }, clampsBesideTheFilter());
    }

    /** The clamp diodes are placed with the parts they protect, which packs the board tighter. */
    private static java.util.Map<String, String> clampsBesideTheFilter() {
        java.util.Map<String, String> groups = new java.util.HashMap<String, String>();
        groups.put("D1", "Passives");
        groups.put("D2", "Passives");
        return groups;
    }

    /** No test control: the retest powers the board and watches the lamp and supply current. */
    static final class FamilyState implements SweptFamilyState {
        private static final String RETEST_TEXT =
            "Power the board. The lamp should be bright and the supply current normal.";
        private final DCVoltageElm supply;
        private final GeneratedBoardOperationCatalog operations = new GeneratedBoardOperationCatalog();
        private final GeneratedCustomerRetestProfile retestProfile;

        FamilyState(DCVoltageElm supply) {
            this.supply = supply;
            retestProfile = new GeneratedCustomerRetestProfile("WARM_RAIL_CUSTOMER_RETEST",
                RETEST_TEXT, "Board powered during the functional check.", "None.",
                "The board's lamp and its supply current.", "One steady powered reading.",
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

        /** Lamp and supply current after the rail has had time to charge. */
        private double[] read(CirSim sim, GeneratedBoardInstance instance) {
            if (sim != null) sim.beginObservationalValidation();
            try {
                if (sim != null) {
                    sim.analyzeCircuit();
                    sim.solverExecutor.advanceSteps(SETTLE_STEPS);
                }
                return new double[] { instance.getOperationalStates().getLedCurrent("LED1"),
                    Math.abs(supply.getCurrent()) };
            } finally {
                if (sim != null) sim.endObservationalValidation();
            }
        }

        public boolean sweepHealthy(CirSim sim, GeneratedBoardInstance instance) {
            double[] amps = read(sim, instance);
            return amps[0] >= LAMP_AMPS && amps[1] <= LOADED_AMPS;
        }

        public boolean sweepShows(CirSim sim, GeneratedBoardInstance instance,
                GeneratedObservedBehavior behavior) {
            double[] amps = read(sim, instance);
            return behavior == GeneratedObservedBehavior.SUPPLY_RAIL_LOADED &&
                amps[0] < LAMP_AMPS && amps[1] > LOADED_AMPS;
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
     * DC volts powered, the temperature of the three parts across the rail, then resistance
     * with power off. Only the temperatures tell those three apart.
     */
    static final class Diagnostic extends LeafDiagnosticProvider {
        private static final String[] PROBES = { "J1.1", "R1.2", "C1.+", "C1.-", "D1.A", "D1.K",
            "D2.A", "D2.K", "R2.2", "LED1.A", "J1.2", "R1.1", "R2.1", "R3.1", "R3.2" };

        Diagnostic(long seed) { super(seed); }

        public String getProviderId() { return "warm-rail-diagnostic@1"; }

        public GeneratedDiagnosticPlan getDiagnosticPlan() {
            return new GeneratedDiagnosticPlan("WARM_RAIL_SWEEP", "J1.2", PROBES,
                new String[] { "DC_VOLTAGE", "RESISTANCE", "CONTINUITY", "TEMPERATURE" },
                new String[] { "BOARD_POWER_OFF", "BOARD_POWER_ON" },
                new String[] { WorkbenchOperation.REMOVE },
                new String[] { WorkbenchOperation.CATALOG_INSTALL },
                new String[] { WorkbenchOperation.RECONNECT_LEAD },
                new String[] { GeneratedBoardOperationIds.CUSTOMER_RETEST },
                new String[] { "WARM_RAIL_CHARGE", "WARM_RAIL_DISCHARGE" },
                new String[] { "VCC", "RAIL", "GND" }, 8, true, true, "NONE");
        }

        public GeneratedBoardInstance generateHypothesis(GeneratedFaultCandidate hypothesis) {
            return new WarmRailGenerator().generateForHypothesis(seed, hypothesis.getHypothesisKey());
        }

        public String getCorrectCatalogId(GeneratedBoardInstance instance, String componentId) {
            if ("C1".equals(componentId)) return "C_CATALOG_33UF_16V";
            if (componentId.startsWith("D")) return DiodeReplacementCatalog.CORRECT;
            return super.getCorrectCatalogId(instance, componentId);
        }

        public GeneratedDiagnosticProgram getObservationProgram() {
            GeneratedDiagnosticPlan plan = getDiagnosticPlan();
            GeneratedDiagnosticProgram.Builder program = GeneratedDiagnosticProgram.builder(plan);
            program.power("BOARD_POWER_ON", BoardPowerState.POWERED).settle();
            program.waitSample("WARM_RAIL_CHARGE", .02);
            dcSweep(program, plan, "POWERED");
            program.measure(GeneratedDiagnosticProgram.Kind.TEMPERATURE, "HEAT_C1", "C1.+", "C1.-");
            program.measure(GeneratedDiagnosticProgram.Kind.TEMPERATURE, "HEAT_D1", "D1.K", "D1.A");
            program.measure(GeneratedDiagnosticProgram.Kind.TEMPERATURE, "HEAT_D2", "D2.K", "D2.A");
            program.power("BOARD_POWER_OFF", BoardPowerState.UNPOWERED).settle();
            program.waitSample("WARM_RAIL_DISCHARGE", .1);
            passivePair(program, "R1.1", "R1.2");
            passivePair(program, "R2.1", "R2.2");
            passivePair(program, "C1.+", "C1.-");
            passivePair(program, "D1.K", "D1.A");
            passivePair(program, "D2.K", "D2.A");
            return program.build();
        }
    }
}
