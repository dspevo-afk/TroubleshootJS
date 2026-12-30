package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * U11 signal preamp: one NPN stage. R1 and R2 bias the base, R3 is the collector load and R4 the
 * emitter resistor. C1 brings the sensor's signal in from J2, C2 takes it out to J3, and R5 holds
 * the input at ground. R6 drains C2 when the board is off, whatever has failed, so the capacitor
 * never leaves the ohmmeter locked out. The sensor itself stays with the customer, so a broken coupling capacitor,
 * which moves no DC voltage, can only be found by injecting a signal. The seed picks 9 or 12 V.
 */
final class SignalAmpGenerator {
    static final String FAMILY_ID = "SIGNAL_AMP";
    static final String VARIANT = "NPN_PREAMP";
    private static final double[] SUPPLY_VOLTAGES = { 9, 12 };
    private static final double BIAS_TOP = 47000, BIAS_BOTTOM = 10000, COLLECTOR = 4700,
        EMITTER = 1000, INPUT_PULL = 47000, DRAIN = 100000, LOAD = 10000, COUPLING_FARADS = 1e-6, BETA = 100;

    GeneratedBoardInstance generate(long seed) { return generate(seed, null); }

    GeneratedBoardInstance generateForHypothesis(long seed, String hypothesisKey) {
        if (hypothesisKey == null || hypothesisKey.length() == 0)
            throw new IllegalArgumentException("Missing signal preamp hypothesis");
        return generate(seed, hypothesisKey);
    }

    private GeneratedBoardInstance generate(long seed, String hypothesisKey) {
        double volts = SUPPLY_VOLTAGES[(int) (seed & 1L)];
        TroubleshootBoard board = createBoard();
        BoardPhysicalSpecifications specs = new BoardPhysicalSpecifications();
        ServiceBoardKit.connectorSpec(specs, "J1", "Power input connector");
        ServiceBoardKit.connectorSpec(specs, "J2", "Sensor input connector: 100 mV, 100 Hz");
        ServiceBoardKit.connectorSpec(specs, "J3", "Output connector: 10 k load");
        double[] ohms = { BIAS_TOP, BIAS_BOTTOM, COLLECTOR, EMITTER, INPUT_PULL, DRAIN };
        for (int i = 0; i < ohms.length; i++)
            ServiceBoardKit.resistorSpec(specs, "R" + (i + 1), ohms[i]);
        for (String id : new String[] { "C1", "C2" })
            StandardPhysicalDefinitionProviders.CAPACITOR.add(specs, new CapacitorSpecification(id,
                COUPLING_FARADS, 20, 25, PhysicalPackages.RADIAL_CERAMIC_CAPACITOR,
                new CapacitorNameplate("Ceramic capacitor", "105")));
        StandardPhysicalDefinitionProviders.NPN.add(specs, new NpnSpecification("Q1", BETA));
        specs.addPowerInputNameplate(new PowerInputNameplate("VIN_INPUT", volts));

        ServiceBoardKit kit = new ServiceBoardKit();
        kit.powerInput(volts);
        Point input = new Point(480, 96), base = new Point(560, 240), collector = new Point(704, 240),
            emitter = new Point(784, 240), output = new Point(928, 96);

        ServiceBoardKit.Resistor r1 = kit.resistor("R1", kit.vcc, base, BIAS_TOP, 320, 400);
        ServiceBoardKit.Resistor r2 = kit.resistor("R2", base, kit.gnd, BIAS_BOTTOM, 320, 480);
        ServiceBoardKit.Resistor r3 = kit.resistor("R3", kit.vcc, collector, COLLECTOR, 320, 560);
        ServiceBoardKit.Resistor r4 = kit.resistor("R4", emitter, kit.gnd, EMITTER, 320, 640);
        ServiceBoardKit.Resistor r5 = kit.resistor("R5", input, kit.gnd, INPUT_PULL, 320, 720);
        ServiceBoardKit.Resistor r6 = kit.resistor("R6", collector, kit.gnd, DRAIN, 320, 800);
        ServiceBoardKit.Resistor[] resistors = { r1, r2, r3, r4, r5, r6 };
        ServiceBoardKit.Capacitor c1 = kit.capacitor("C1", input, base, COUPLING_FARADS, 512, 480);
        ServiceBoardKit.Capacitor c2 = kit.capacitor("C2", collector, output, COUPLING_FARADS, 512, 560);
        ServiceBoardKit.Npn q1 = kit.npn("Q1", base, collector, emitter, BETA, 896, 480);

        // The customer's sensor: off the bench, so unplugged except while the customer retests.
        VoltageElm signal = new VoltageElm(640, 400, VoltageElm.WF_AC);
        signal.x2 = 640; signal.y2 = 336; signal.setPoints();
        signal.frequency = SignalAmpFamilyState.SIGNAL_HZ;
        signal.maxVoltage = SignalAmpFamilyState.SIGNAL_PEAK_VOLTS;
        signal.bias = signal.phaseShift = 0;
        ResistorElm sensorOhms = new ResistorElm(640, 336); sensorOhms.drag(704, 336);
        sensorOhms.setResistance(SignalAmpFamilyState.SIGNAL_OHMS);
        SwitchElm sensorPlug = new SwitchElm(704, 336); sensorPlug.drag(768, 336);
        sensorPlug.position = 1;
        // The two wires of the sensor's cable, as they arrive at J2.
        WireElm sensorCable = ServiceBoardKit.wire(768, 336, input.x, input.y);
        WireElm sensorReturn = ServiceBoardKit.wire(640, 400, kit.gnd.x, kit.gnd.y);
        kit.add(signal, sensorOhms, sensorPlug, sensorCable, sensorReturn);
        // The load on J3, standing for the amplifier this feeds.
        ResistorElm load = new ResistorElm(1040, 304); load.drag(1040, 368);
        load.setResistance(LOAD);
        WireElm outputCopper = ServiceBoardKit.wire(output.x, output.y, 1040, 304);
        kit.add(outputCopper, ServiceBoardKit.wire(kit.gnd.x, kit.gnd.y, 1040, 368), load);

        GeneratedComponentBindings components = new GeneratedComponentBindings(board);
        for (ServiceBoardKit.Resistor resistor : resistors)
            components.bindComponent(resistor.id, resistor.element);
        components.bindComponent("C1", c1.element);
        components.bindComponent("C2", c2.element);
        components.bindComponent("Q1", q1.element);
        GeneratedComponentOperationalStates operational = new GeneratedComponentOperationalStates();

        Vector<GeneratedFaultCandidate> faults = new Vector<GeneratedFaultCandidate>();
        for (ServiceBoardKit.Resistor resistor : new ServiceBoardKit.Resistor[] { r1, r3, r4 })
            faults.add(GeneratedFaultEngine.resistorOpen("SIGNAL_AMP_" + resistor.id + "_OPEN",
                FAMILY_ID, seed, resistor.id, resistor.openSwitch));
        faults.add(GeneratedFaultEngine.ceramicCapacitorOpen("SIGNAL_AMP_C1_OPEN", FAMILY_ID, seed, "C1",
            c1.openSwitch));
        faults.add(GeneratedFaultEngine.ceramicCapacitorOpen("SIGNAL_AMP_C2_OPEN", FAMILY_ID, seed, "C2",
            c2.openSwitch));
        faults.add(GeneratedFaultEngine.transistorCollectorOpen("SIGNAL_AMP_Q1_OPEN", FAMILY_ID, seed,
            "Q1", q1.collectorSwitch));
        GeneratedFaultEngine.clearAll(faults);
        GeneratedFaultCandidate selected = hypothesisKey != null ?
            GeneratedFaultEngine.selectHypothesis(hypothesisKey, faults) :
            GeneratedFaultEngine.select(seed >> 1, faults);
        for (GeneratedFaultCandidate candidate : faults)
            for (CircuitElm privateElement : candidate.getPrivateSimulationElements())
                if (!kit.elements.contains(privateElement)) kit.elements.add(privateElement);
        GeneratedFault fault = selected.getFault();
        GeneratedFaultBinding faultBinding = selected.getBinding();

        BoardSimulationBindings bindings = board.getSimulationBindings();
        bindings.bindPad("J1.1", ServiceBoardKit.post(kit.vinInput, 1));
        bindings.bindPad("J1.2", ServiceBoardKit.post(kit.ground, 0));
        bindings.bindPad("J2.1", ServiceBoardKit.post(sensorCable, 1));
        bindings.bindPad("J2.2", ServiceBoardKit.post(sensorReturn, 1));
        bindings.bindPad("J3.1", ServiceBoardKit.post(load, 0));
        bindings.bindPad("J3.2", ServiceBoardKit.post(load, 1));
        // Every other pad is read at its net's own copper, which stays when a part is lifted.
        WireElm baseCopper = q1.copper[0], collectorCopper = q1.copper[1], emitterCopper = q1.copper[2];
        Object[][] pads = {
            { "R1.1", kit.vinInput, 1 }, { "R1.2", baseCopper, 0 }, { "R2.1", baseCopper, 0 },
            { "R2.2", kit.ground, 0 }, { "R3.1", kit.vinInput, 1 }, { "R3.2", collectorCopper, 0 },
            { "R4.1", emitterCopper, 0 }, { "R4.2", kit.ground, 0 }, { "R5.1", sensorCable, 1 },
            { "R5.2", kit.ground, 0 }, { "R6.1", collectorCopper, 0 }, { "R6.2", kit.ground, 0 }, { "C1.1", sensorCable, 1 }, { "C1.2", baseCopper, 0 },
            { "C2.1", collectorCopper, 0 }, { "C2.2", outputCopper, 0 }, { "Q1.B", baseCopper, 1 },
            { "Q1.C", collectorCopper, 1 }, { "Q1.E", emitterCopper, 1 } };
        for (Object[] pad : pads)
            bindings.bindPad((String) pad[0],
                ServiceBoardKit.post((CircuitElm) pad[1], ((Integer) pad[2]).intValue()));

        PhysicalBoardRuntime runtime = new PhysicalBoardRuntime(board);
        PhysicalBoardSlot j1Slot = runtime.createSlot("J1");
        PhysicalBoardSlot j2Slot = runtime.createSlot("J2");
        PhysicalBoardSlot j3Slot = runtime.createSlot("J3");
        GeneratedComponentConnectionBindings connections = new GeneratedComponentConnectionBindings(board);
        for (ServiceBoardKit.Resistor resistor : resistors)
            kit.install(runtime, specs, components, connections, bindings, resistor,
                resistor.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        for (ServiceBoardKit.Capacitor capacitor : new ServiceBoardKit.Capacitor[] { c1, c2 })
            kit.install(runtime, specs, connections, bindings, capacitor,
                capacitor.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        kit.install(runtime, specs, connections, bindings, q1,
            "Q1".equals(fault.getTargetComponentId()) ? faultBinding : null);
        j1Slot.install(ServiceBoardKit.connector("J1", specs, bindings, kit.vinInput));
        j2Slot.install(ServiceBoardKit.connector("J2", specs, bindings, sensorCable));
        j3Slot.install(ServiceBoardKit.connector("J3", specs, bindings, load));

        GeneratedExternalPowerBindings power = new GeneratedExternalPowerBindings(board);
        Vector<CircuitElm> powerElements = new Vector<CircuitElm>();
        powerElements.add(kit.supply); powerElements.add(kit.powerSwitch);
        power.bindPowerInput("VIN_INPUT", new ExternalPowerSimulationBinding(powerElements,
            new SwitchExternalPowerControl(kit.powerSwitch)));

        runtime.registerCapability(new StoredEnergyMeasurementReadinessCapability(runtime, bindings));
        GeneratedChallengeBehaviorContract behavior = new GeneratedChallengeBehaviorAdapter(
            new SweptBoardValidator("R1.2", "BASE", "R2.1", "BASE", "R3.2", "COLLECTOR", "R4.1",
                "EMITTER", "C1.1", "INPUT", "C1.2", "BASE", "C2.1", "COLLECTOR", "C2.2", "OUTPUT",
                "Q1.B", "BASE", "Q1.C", "COLLECTOR", "Q1.E", "EMITTER", "J2.1", "INPUT", "J3.1", "OUTPUT"),
            new SweptFaultValidator(), new SweptRepairValidator());
        connections.declareConnectorHarness("J1", kit.vinInput, 1, kit.supply, 0);
        connections.declareConnectorHarness("J2", sensorCable, 1, sensorReturn, 1);
        connections.declareConnectorHarness("J3", load, 0, load, 1);
        return new GeneratedBoardInstance(board, kit.elements, seed, FAMILY_ID, VARIANT,
            "Generated signal preamp board, seed " + seed + ", " + volts + " V",
            components, power, connections, behavior,
            ProceduralPcbLayout.generate(board, seed, FAMILY_ID), specs, faultBinding, operational,
            new GeneratedChallengeDefinition("SIGNAL_AMP_PREAMP", FAMILY_ID, VARIANT, seed,
                GeneratedScenarioLibrary.signalAmp(),
                "Repair verified. The sensor's signal comes out again.", fault, faultBinding, behavior),
            new SignalAmpFamilyState(sensorPlug, load), runtime, null, false, faults, null,
            new SignalAmpDiagnosticProvider(seed));
    }

    /** The board's parts and nets, which no seed changes, for routing it ahead of assembly. */
    static TroubleshootBoard routingBoard() { return new SignalAmpGenerator().createBoard(); }

    private TroubleshootBoard createBoard() {
        return ServiceBoardKit.board(FAMILY_ID, "TSJ PREAMP",
            new String[] { "VCC", "GND", "INPUT", "BASE", "COLLECTOR", "EMITTER", "OUTPUT" },
            new Object[][] {
                { "J1", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2 },
                { "J2", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, "J2 SIGNAL IN" },
                { "J3", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, "J3 OUT" },
                { "Q1", "NPN", PhysicalPackages.TO92_NPN },
                { "C1", "CAPACITOR", PhysicalPackages.RADIAL_CERAMIC_CAPACITOR },
                { "C2", "CAPACITOR", PhysicalPackages.RADIAL_CERAMIC_CAPACITOR },
                { "R1", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R2", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R3", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R4", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R5", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R6", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR } },
            new String[] { "J1.1", "VCC", "J1.2", "GND", "J2.1", "INPUT", "J2.2", "GND",
                "J3.1", "OUTPUT", "J3.2", "GND", "R1.1", "VCC", "R1.2", "BASE", "R2.1", "BASE",
                "R2.2", "GND", "R3.1", "VCC", "R3.2", "COLLECTOR", "R4.1", "EMITTER", "R4.2", "GND",
                "R5.1", "INPUT", "R5.2", "GND", "R6.1", "COLLECTOR", "R6.2", "GND", "C1.1", "INPUT", "C1.2", "BASE",
                "C2.1", "COLLECTOR", "C2.2", "OUTPUT", "Q1.B", "BASE", "Q1.C", "COLLECTOR",
                "Q1.E", "EMITTER" });
    }
}
