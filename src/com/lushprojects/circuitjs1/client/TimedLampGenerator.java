package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * X08: a lamp that comes on a moment after power. A resistor charges two equal capacitors
 * in parallel, one of them through a small series resistor, and the lamp lights when they
 * reach the transistor's level. A dried-out capacitor or a drifted resistor brings the lamp
 * on too soon. The two capacitors read alike in volts and on the scope, so only their
 * values, each measured on its own, tell them apart.
 */
final class TimedLampGenerator {
    static final String FAMILY_ID = "TIMED_LAMP";
    static final String VARIANT = "PARALLEL_TIMING_BANK";
    private static final double[] SUPPLY_VOLTAGES = { 9, 12 };
    private static final double[] TIMING_OHMS = { 47000, 68000 };
    private static final double[] LAMP_OHMS = { 680, 1000 };
    private static final double BASE_OHMS = 22000, BASE_PULL_OHMS = 10000, BETA = 100;
    /** Too small to change the timing: it limits the second capacitor's surge. */
    private static final double SERIES_OHMS = 100;
    private static final double TIMING_FARADS = 33e-6;
    /** A dried-out capacitor keeps a twentieth of its value; a drifted resistor a third. */
    private static final double WORN_FRACTION = .05, DRIFTED_FRACTION = .33;
    /** The lamp counts as on from this current. A sound board takes about 1.8 s to reach it. */
    static final double LAMP_AMPS = .003;
    static final double SOONEST_SECONDS = 1.35, LATEST_SECONDS = 2.4;
    /** Board time step: the delay is seconds long and the player watches it pass. */
    static final double STEP_SECONDS = .001;
    /** Long enough to drain the capacitors through the base resistors, then to settle. */
    private static final int DRAIN_STEPS = 10000, LIMIT_STEPS = 4000, SETTLE_STEPS = 3000;

    GeneratedBoardInstance generate(long seed) { return generate(seed, null); }

    GeneratedBoardInstance generateForHypothesis(long seed, String hypothesisKey) {
        if (hypothesisKey == null || hypothesisKey.length() == 0)
            throw new IllegalArgumentException("Missing timed lamp hypothesis");
        return generate(seed, hypothesisKey);
    }

    private GeneratedBoardInstance generate(long seed, String hypothesisKey) {
        int index = (int) (seed & 1L);
        double volts = SUPPLY_VOLTAGES[index];
        TroubleshootBoard board = createBoard();
        BoardPhysicalSpecifications specs = new BoardPhysicalSpecifications();
        ServiceBoardKit.connectorSpec(specs, "J1", "Power input connector");
        specs.addPowerInputNameplate(new PowerInputNameplate("VIN_INPUT", volts));
        ServiceBoardKit.resistorSpec(specs, "R1", TIMING_OHMS[index]);
        ServiceBoardKit.resistorSpec(specs, "R2", BASE_OHMS);
        ServiceBoardKit.resistorSpec(specs, "R3", BASE_PULL_OHMS);
        ServiceBoardKit.resistorSpec(specs, "R4", LAMP_OHMS[index]);
        ServiceBoardKit.resistorSpec(specs, "R5", SERIES_OHMS);
        for (String id : new String[] { "C1", "C2" })
            StandardPhysicalDefinitionProviders.CAPACITOR.add(specs, new CapacitorSpecification(id,
                TIMING_FARADS, 20, 16, PhysicalPackages.RADIAL_ELECTROLYTIC_CAPACITOR,
                new CapacitorNameplate("Electrolytic capacitor", "33 uF 16 V")));
        StandardPhysicalDefinitionProviders.NPN.add(specs, new NpnSpecification("Q1", BETA));
        ServiceBoardKit.ledSpec(specs, "LED1");

        ServiceBoardKit kit = new ServiceBoardKit();
        kit.powerInput(volts);
        Point timing = new Point(560, 240), base = new Point(640, 240),
            anode = new Point(736, 240), collector = new Point(832, 240), bank = new Point(560, 304);
        ServiceBoardKit.Resistor r1 = kit.resistor("R1", kit.vcc, timing, TIMING_OHMS[index],
            320, 400);
        ServiceBoardKit.Resistor r2 = kit.resistor("R2", timing, base, BASE_OHMS, 320, 480);
        ServiceBoardKit.Resistor r3 = kit.resistor("R3", base, kit.gnd, BASE_PULL_OHMS, 320, 560);
        ServiceBoardKit.Resistor r4 = kit.resistor("R4", kit.vcc, anode, LAMP_OHMS[index],
            320, 640);
        ServiceBoardKit.Resistor r5 = kit.resistor("R5", timing, bank, SERIES_OHMS, 320, 720);
        ServiceBoardKit.Resistor[] resistors = { r1, r2, r3, r4, r5 };
        ServiceBoardKit.Capacitor c1 = kit.capacitor("C1", timing, kit.gnd, TIMING_FARADS,
            640, 400);
        ServiceBoardKit.Capacitor c2 = kit.capacitor("C2", bank, kit.gnd, TIMING_FARADS,
            640, 480);
        ServiceBoardKit.Npn q1 = kit.npn("Q1", base, collector, kit.gnd, BETA, 896, 480);
        ServiceBoardKit.Lamp lamp = kit.lamp(specs, "LED1", anode, collector, 1120, 224);
        // A run of timing copper that stays when any part on that net is lifted.
        WireElm timingTrace = kit.copper(timing, 592, 240);
        WireElm bankTrace = kit.copper(bank, 592, 304);

        GeneratedComponentBindings components = new GeneratedComponentBindings(board);
        for (ServiceBoardKit.Resistor resistor : resistors)
            components.bindComponent(resistor.id, resistor.element);
        components.bindComponent("C1", c1.element);
        components.bindComponent("C2", c2.element);
        components.bindComponent("Q1", q1.element);
        components.bindComponent("LED1", lamp.led);
        GeneratedComponentOperationalStates operational = new GeneratedComponentOperationalStates();
        operational.bindLed("LED1", lamp.led);

        Vector<GeneratedFaultCandidate> faults = new Vector<GeneratedFaultCandidate>();
        faults.add(GeneratedFaultEngine.capacitorValue("TIMED_LAMP_C1_WORN", FAMILY_ID, seed, "C1",
            c1.element, TIMING_FARADS, TIMING_FARADS * WORN_FRACTION));
        faults.add(GeneratedFaultEngine.capacitorValue("TIMED_LAMP_C2_WORN", FAMILY_ID, seed, "C2",
            c2.element, TIMING_FARADS, TIMING_FARADS * WORN_FRACTION));
        faults.add(GeneratedFaultEngine.resistorIncorrectValue("TIMED_LAMP_R1_LOW", FAMILY_ID,
            seed, "R1", r1.element, TIMING_OHMS[index], TIMING_OHMS[index] * DRIFTED_FRACTION));
        GeneratedFaultEngine.clearAll(faults);
        GeneratedFaultCandidate selected = hypothesisKey != null ?
            GeneratedFaultEngine.selectHypothesis(hypothesisKey, faults) :
            GeneratedFaultEngine.select(seed >> 1, faults);
        GeneratedFault fault = selected.getFault();
        GeneratedFaultBinding faultBinding = selected.getBinding();

        BoardSimulationBindings bindings = board.getSimulationBindings();
        WireElm baseCopper = q1.copper[0], collectorCopper = q1.copper[1];
        Object[][] pads = {
            { "J1.1", kit.vinInput, 1 }, { "J1.2", kit.ground, 0 }, { "R1.1", kit.vinInput, 1 },
            { "R1.2", timingTrace, 0 }, { "R2.1", timingTrace, 0 }, { "R2.2", baseCopper, 0 },
            { "R3.1", baseCopper, 0 }, { "R3.2", kit.ground, 0 }, { "R4.1", kit.vinInput, 1 },
            { "R4.2", lamp.anodeTrace, 0 }, { "C1.+", timingTrace, 0 }, { "C1.-", kit.ground, 0 },
            { "C2.+", bankTrace, 0 }, { "C2.-", kit.ground, 0 },
            { "R5.1", timingTrace, 0 }, { "R5.2", bankTrace, 0 }, { "Q1.B", baseCopper, 1 },
            { "Q1.C", collectorCopper, 1 }, { "Q1.E", q1.copper[2], 1 },
            { "LED1.A", lamp.anodeTrace, 1 }, { "LED1.K", collectorCopper, 0 } };
        for (Object[] pad : pads)
            bindings.bindPad((String) pad[0],
                ServiceBoardKit.post((CircuitElm) pad[1], ((Integer) pad[2]).intValue()));

        PhysicalBoardRuntime runtime = new PhysicalBoardRuntime(board);
        PhysicalBoardSlot j1Slot = runtime.createSlot("J1");
        GeneratedComponentConnectionBindings connections = new GeneratedComponentConnectionBindings(board);
        for (ServiceBoardKit.Resistor resistor : resistors)
            kit.install(runtime, specs, components, connections, bindings, resistor,
                resistor.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        for (ServiceBoardKit.Capacitor capacitor : new ServiceBoardKit.Capacitor[] { c1, c2 })
            kit.install(runtime, specs, connections, bindings, capacitor,
                capacitor.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        kit.install(runtime, specs, connections, bindings, q1, null);
        kit.install(runtime, specs, connections, bindings, lamp, null);
        j1Slot.install(ServiceBoardKit.connector("J1", specs, bindings, kit.vinInput));

        GeneratedExternalPowerBindings power = new GeneratedExternalPowerBindings(board);
        Vector<CircuitElm> powerElements = new Vector<CircuitElm>();
        powerElements.add(kit.supply); powerElements.add(kit.powerSwitch);
        power.bindPowerInput("VIN_INPUT", new ExternalPowerSimulationBinding(powerElements,
            new SwitchExternalPowerControl(kit.powerSwitch)));

        runtime.registerCapability(new StoredEnergyMeasurementReadinessCapability(runtime, bindings));
        GeneratedChallengeBehaviorContract behavior = new GeneratedChallengeBehaviorAdapter(
            new SweptBoardValidator("R1.2", "TIMING", "C1.+", "TIMING", "C2.+", "BANK",
                "Q1.B", "BASE", "LED1.K", "LAMP_RETURN"), new SweptFaultValidator(),
            new SweptRepairValidator());
        connections.declareConnectorHarness("J1", kit.vinInput, 1, kit.supply, 0);
        return new GeneratedBoardInstance(board, kit.elements, seed, FAMILY_ID, VARIANT,
            "Generated delayed lamp board, seed " + seed + ", " + volts + " V",
            components, power, connections, behavior,
            ProceduralPcbLayout.generate(board, seed, FAMILY_ID), specs, faultBinding, operational,
            new GeneratedChallengeDefinition("TIMED_LAMP_EARLY", FAMILY_ID, VARIANT, seed,
                GeneratedScenarioLibrary.timedLamp(),
                "Repair verified. The lamp waits its full time before it comes on.",
                fault, faultBinding, behavior),
            new FamilyState(kit.supply, kit.powerSwitch), runtime, null, false, faults, null,
            new Diagnostic(seed));
    }

    /** The board's parts and nets, which no seed changes, for routing it ahead of assembly. */
    static TroubleshootBoard routingBoard() { return new TimedLampGenerator().createBoard(); }

    private TroubleshootBoard createBoard() {
        return ServiceBoardKit.board(FAMILY_ID, "TSJ DELAY LAMP",
            new String[] { "VCC", "GND", "TIMING", "BANK", "BASE", "LAMP", "LAMP_RETURN" },
            new Object[][] {
                { "J1", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2 },
                { "R1", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R2", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R3", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R4", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R5", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "C1", "CAPACITOR", PhysicalPackages.RADIAL_ELECTROLYTIC_CAPACITOR },
                { "C2", "CAPACITOR", PhysicalPackages.RADIAL_ELECTROLYTIC_CAPACITOR },
                { "Q1", "NPN", PhysicalPackages.TO92_NPN },
                { "LED1", "LED", PhysicalPackages.THROUGH_HOLE_LED, "LED1 DELAY" } },
            new String[] { "J1.1", "VCC", "J1.2", "GND",
                "R1.1", "VCC", "R1.2", "TIMING", "R2.1", "TIMING", "R2.2", "BASE",
                "R3.1", "BASE", "R3.2", "GND", "R4.1", "VCC", "R4.2", "LAMP",
                "C1.+", "TIMING", "C1.-", "GND", "C2.+", "BANK", "C2.-", "GND",
                "R5.1", "TIMING", "R5.2", "BANK",
                "Q1.B", "BASE", "Q1.C", "LAMP_RETURN", "Q1.E", "GND",
                "LED1.A", "LAMP", "LED1.K", "LAMP_RETURN" }, onePocket());
    }

    /** The transistor and lamp are placed with the parts that drive them, which packs tighter. */
    private static java.util.Map<String, String> onePocket() {
        java.util.Map<String, String> groups = new java.util.HashMap<String, String>();
        groups.put("Q1", "Passives");
        groups.put("LED1", "Passives");
        return groups;
    }

    /** No test control: the retest drains the board, powers it and times the lamp. */
    static final class FamilyState implements SweptFamilyState, GeneratedLiveTemporalSimulation {
        private static final String RETEST_TEXT =
            "Power the board from cold. The lamp should wait about two seconds, then come on.";
        private final DCVoltageElm supply;
        private final SwitchElm powerSwitch;
        private final GeneratedBoardOperationCatalog operations = new GeneratedBoardOperationCatalog();
        private final GeneratedCustomerRetestProfile retestProfile;

        FamilyState(DCVoltageElm supply, SwitchElm powerSwitch) {
            this.supply = supply;
            this.powerSwitch = powerSwitch;
            retestProfile = new GeneratedCustomerRetestProfile("TIMED_LAMP_CUSTOMER_RETEST",
                RETEST_TEXT, "Board powered during the functional check.", "None.",
                "The board's lamp and how long it takes to come on.", "One start from cold.",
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

        /** The player watches the delay in roughly real time. */
        public double getLiveSolverAdvanceSeconds() { return .016; }

        private static void useStep(CirSim sim) {
            sim.timeStep = sim.maxTimeStep = STEP_SECONDS;
            if (sim.cv == null) {
                // Native contract harnesses have no canvas to schedule a repaint on.
                sim.solverExecutor.invalidate();
                sim.analyzeFlag = true;
            } else sim.needAnalyze();
            sim.analyzeCircuit();
        }

        private static void advance(CirSim sim, int steps) {
            // In slices, so one long wait is not one long solver call.
            for (int done = 0; done < steps; done += 500)
                sim.solverExecutor.advanceSteps(Math.min(500, steps - done));
        }

        /**
         * Drain the board, switch it on and time the lamp. Returns seconds of board time, or
         * -1 if the lamp never came on. The board is left powered and settled.
         */
        double secondsToLight(CirSim sim, GeneratedBoardInstance instance) {
            if (sim == null) return -1;
            sim.beginObservationalValidation();
            int position = powerSwitch.position;
            try {
                // A CircuitJS switch conducts in position 0.
                powerSwitch.position = 1;
                useStep(sim);
                advance(sim, DRAIN_STEPS);
                powerSwitch.position = 0;
                useStep(sim);
                double start = sim.t, lit = -1;
                for (int step = 0; step < LIMIT_STEPS && lit < 0; step++) {
                    sim.solverExecutor.advanceSteps(1);
                    if (instance.getOperationalStates().getLedCurrent("LED1") >= LAMP_AMPS)
                        lit = sim.t - start;
                }
                advance(sim, SETTLE_STEPS);
                return lit;
            } finally {
                if (powerSwitch.position != position) {
                    powerSwitch.position = position;
                    useStep(sim);
                }
                sim.endObservationalValidation();
            }
        }

        public boolean sweepHealthy(CirSim sim, GeneratedBoardInstance instance) {
            double seconds = secondsToLight(sim, instance);
            return seconds >= SOONEST_SECONDS && seconds <= LATEST_SECONDS;
        }

        public boolean sweepShows(CirSim sim, GeneratedBoardInstance instance,
                GeneratedObservedBehavior behavior) {
            double seconds = secondsToLight(sim, instance);
            return behavior == GeneratedObservedBehavior.LAMP_DELAY_TOO_SHORT &&
                seconds >= 0 && seconds < SOONEST_SECONDS;
        }

        public void present(CirSim sim, GeneratedBoardInstance instance,
                GeneratedObservedBehavior behavior) {
            if (sim != null) useStep(sim);
        }

        public void requireOwnedBy(GeneratedBoardInstance instance) {
            if (!instance.getSimulationElements().contains(supply) ||
                    !instance.getSimulationElements().contains(powerSwitch))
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
     * DC volts powered, then, drained, each capacitor's own value with a lead lifted, then
     * resistance. Only the lifted readings tell the two capacitors apart.
     */
    static final class Diagnostic extends LeafDiagnosticProvider {
        private static final String[] PROBES = { "J1.1", "J1.2", "R1.2", "Q1.B", "Q1.C",
            "LED1.A", "R1.1", "R2.1", "R2.2", "R3.1", "R3.2", "R5.1", "R5.2", "C1.+", "C1.-",
            "C2.+", "C2.-" };

        Diagnostic(long seed) { super(seed); }

        public String getProviderId() { return "timed-lamp-diagnostic@1"; }

        public GeneratedDiagnosticPlan getDiagnosticPlan() {
            return new GeneratedDiagnosticPlan("TIMED_LAMP_BANK", "J1.2", PROBES,
                new String[] { "DC_VOLTAGE", "RESISTANCE", "CONTINUITY", "CAPACITANCE" },
                new String[] { "BOARD_POWER_OFF", "BOARD_POWER_ON" },
                new String[] { WorkbenchOperation.LIFT_LEAD, WorkbenchOperation.REMOVE },
                new String[] { WorkbenchOperation.CATALOG_INSTALL },
                new String[] { WorkbenchOperation.RECONNECT_LEAD },
                new String[] { GeneratedBoardOperationIds.CUSTOMER_RETEST },
                new String[] { "TIMED_LAMP_CHARGE", "TIMED_LAMP_DRAIN" },
                new String[] { "VCC", "TIMING", "BANK", "GND" }, 8, true, true, "NONE");
        }

        public GeneratedBoardInstance generateHypothesis(GeneratedFaultCandidate hypothesis) {
            return new TimedLampGenerator().generateForHypothesis(seed,
                hypothesis.getHypothesisKey());
        }

        public String getCorrectCatalogId(GeneratedBoardInstance instance, String componentId) {
            if (componentId.startsWith("C")) return "C_CATALOG_33UF_16V";
            return super.getCorrectCatalogId(instance, componentId);
        }

        public GeneratedDiagnosticProgram getObservationProgram() {
            GeneratedDiagnosticPlan plan = getDiagnosticPlan();
            GeneratedDiagnosticProgram.Builder program = GeneratedDiagnosticProgram.builder(plan);
            program.power("BOARD_POWER_ON", BoardPowerState.POWERED).settle();
            for (int i = 0; i < 2; i++) program.waitSample("TIMED_LAMP_CHARGE", 1);
            dcSweep(program, plan, "POWERED");
            program.power("BOARD_POWER_OFF", BoardPowerState.UNPOWERED).settle();
            for (int i = 0; i < 7; i++) program.waitSample("TIMED_LAMP_DRAIN", 1);
            program.measure(GeneratedDiagnosticProgram.Kind.CAPACITANCE, "FARADS_C1", "C1.+", "C1.-");
            program.measure(GeneratedDiagnosticProgram.Kind.CAPACITANCE, "FARADS_C2", "C2.+", "C2.-");
            passivePair(program, "R1.1", "R1.2");
            passivePair(program, "R2.1", "R2.2");
            passivePair(program, "R3.1", "R3.2");
            passivePair(program, "R5.1", "R5.2");
            return program.build();
        }
    }
}
