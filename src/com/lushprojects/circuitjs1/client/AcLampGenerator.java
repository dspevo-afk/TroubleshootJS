package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * E13 AC lamp switch: a low-voltage switch on J4 lights the LED of a zero-cross
 * optotriac through R1, the optotriac feeds the triac's gate from the switched side
 * through R2, and the triac switches the off-board lamp on J3 from the 120 V AC
 * input on J2. R3 holds the gate to the neutral. The two supplies share nothing:
 * only light crosses the coupler. The seed picks a 5 or 12 V control supply.
 */
final class AcLampGenerator {
    static final String FAMILY_ID = "AC_LAMP";
    static final String VARIANT = "ZERO_CROSS_TRIAC";
    static final String AC_INPUT = "AC_INPUT";
    private static final double[] SUPPLY_VOLTAGES = { 5, 12 };
    private static final double[] LED_RESISTORS = { 330, 1000 };
    private static final double GATE_FEED_OHMS = 1000, GATE_PULL_OHMS = 330, LAMP_OHMS = 240;

    GeneratedBoardInstance generate(long seed) { return generate(seed, null); }

    GeneratedBoardInstance generateForHypothesis(long seed, String hypothesisKey) {
        if (hypothesisKey == null || hypothesisKey.length() == 0)
            throw new IllegalArgumentException("Missing AC lamp hypothesis");
        return generate(seed, hypothesisKey);
    }

    private GeneratedBoardInstance generate(long seed, String hypothesisKey) {
        int index = (int) (seed & 1L);
        double volts = SUPPLY_VOLTAGES[index];
        TroubleshootBoard board = createBoard();
        BoardPhysicalSpecifications specs = new BoardPhysicalSpecifications();
        ServiceBoardKit.connectorSpec(specs, "J1", "Control supply connector");
        ServiceBoardKit.connectorSpec(specs, "J2", "AC input connector: 120 V");
        ServiceBoardKit.connectorSpec(specs, "J3", "Lamp connector: 240 ohm lamp");
        ServiceBoardKit.connectorSpec(specs, "J4", "Lamp switch connector");
        ServiceBoardKit.chipSpec(specs, "U1", ServiceChipSpecification.MOC3063);
        ServiceBoardKit.chipSpec(specs, "Q1", ServiceChipSpecification.BT136);
        ServiceBoardKit.resistorSpec(specs, "R1", LED_RESISTORS[index]);
        ServiceBoardKit.resistorSpec(specs, "R2", GATE_FEED_OHMS);
        ServiceBoardKit.resistorSpec(specs, "R3", GATE_PULL_OHMS);
        specs.addPowerInputNameplate(new PowerInputNameplate("VIN_INPUT", volts));
        specs.addPowerInputNameplate(PowerInputNameplate.acRms(AC_INPUT, E05AcInputModel.RMS_VOLTS,
            E05AcInputModel.FREQUENCY_HZ));

        ServiceBoardKit kit = new ServiceBoardKit();
        kit.powerInput(volts);
        Point control = new Point(480, 96), ledNet = new Point(560, 240);
        Point line = new Point(928, 96), neutral = new Point(1008, 96), lampNet = new Point(928, 240);
        Point feed = new Point(704, 240), gate = new Point(784, 240);
        E05AcInputModel.Input ac = E05AcInputModel.create(64, 800, line, neutral);
        kit.elements.addAll(ac.elements);

        ServiceBoardKit.Chip u1 = kit.chip("U1", ServiceChipSpecification.MOC3063,
            ZeroCrossOptoTriacElm.PINS, new Point[] { ledNet, kit.gnd, null, gate, null, feed }, 896, 400);
        ServiceBoardKit.Chip q1 = kit.chip("Q1", ServiceChipSpecification.BT136, TriacChipElm.PINS,
            new Point[] { neutral, lampNet, gate }, 896, 560);
        ServiceBoardKit.Resistor r1 = kit.resistor("R1", control, ledNet, LED_RESISTORS[index], 320, 400);
        ServiceBoardKit.Resistor r2 = kit.resistor("R2", lampNet, feed, GATE_FEED_OHMS, 320, 480);
        ServiceBoardKit.Resistor r3 = kit.resistor("R3", gate, neutral, GATE_PULL_OHMS, 320, 560);
        ServiceBoardKit.Resistor[] resistors = { r1, r2, r3 };

        SwitchElm lampSwitch = new SwitchElm(480, 304); lampSwitch.drag(480, 368);
        lampSwitch.position = 1;
        WireElm controlCopper = ServiceBoardKit.wire(control.x, control.y, 480, 368);
        kit.add(ServiceBoardKit.wire(kit.vcc.x, kit.vcc.y, 480, 304), controlCopper, lampSwitch);
        ResistorElm lamp = new ResistorElm(608, 304); lamp.drag(608, 368);
        lamp.setResistance(LAMP_OHMS);
        kit.add(ServiceBoardKit.wire(line.x, line.y, 608, 304),
            ServiceBoardKit.wire(lampNet.x, lampNet.y, 608, 368), lamp);

        GeneratedComponentBindings components = new GeneratedComponentBindings(board);
        components.bindComponent("U1", u1.element);
        components.bindComponent("Q1", q1.element);
        for (ServiceBoardKit.Resistor resistor : resistors)
            components.bindComponent(resistor.id, resistor.element);
        GeneratedComponentOperationalStates operational = new GeneratedComponentOperationalStates();

        Vector<GeneratedFaultCandidate> faults = new Vector<GeneratedFaultCandidate>();
        faults.add(GeneratedFaultEngine.resistorOpen("AC_LAMP_R1_OPEN", FAMILY_ID, seed, "R1", r1.openSwitch));
        faults.add(GeneratedFaultEngine.resistorOpen("AC_LAMP_R2_OPEN", FAMILY_ID, seed, "R2", r2.openSwitch));
        faults.add(GeneratedFaultEngine.chipFailed("AC_LAMP_U1_LED_OPEN", FAMILY_ID, seed, "U1",
            u1.element, ZeroCrossOptoTriacElm.LED_OPEN));
        faults.add(GeneratedFaultEngine.chipFailed("AC_LAMP_U1_OUTPUT_OPEN", FAMILY_ID, seed, "U1",
            u1.element, ZeroCrossOptoTriacElm.OUTPUT_OPEN));
        faults.add(GeneratedFaultEngine.chipFailed("AC_LAMP_Q1_OPEN", FAMILY_ID, seed, "Q1",
            q1.element, TriacChipElm.MAIN_OPEN));
        faults.add(GeneratedFaultEngine.chipFailed("AC_LAMP_Q1_SHORT", FAMILY_ID, seed, "Q1",
            q1.element, TriacChipElm.MAIN_SHORT));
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
        bindings.bindPad("J2.1", ServiceBoardKit.post(ac.linePole, 1));
        bindings.bindPad("J2.2", ServiceBoardKit.post(ac.returnPole, 1));
        bindings.bindPad("J3.1", ServiceBoardKit.post(lamp, 0));
        bindings.bindPad("J3.2", ServiceBoardKit.post(lamp, 1));
        bindings.bindPad("J4.1", ServiceBoardKit.post(lampSwitch, 0));
        bindings.bindPad("J4.2", ServiceBoardKit.post(lampSwitch, 1));
        for (int pin = 0; pin < u1.pins.length; pin++)
            bindings.bindPad("U1." + u1.pins[pin], ServiceBoardKit.post(u1.copper[pin], 1));
        for (int pin = 0; pin < q1.pins.length; pin++)
            bindings.bindPad("Q1." + q1.pins[pin], ServiceBoardKit.post(q1.copper[pin], 1));
        bindings.bindPad("R1.1", ServiceBoardKit.post(controlCopper, 0));
        bindings.bindPad("R1.2", ServiceBoardKit.post(u1.copper[0], 0));
        bindings.bindPad("R2.1", ServiceBoardKit.post(q1.copper[1], 0));
        bindings.bindPad("R2.2", ServiceBoardKit.post(u1.copper[5], 0));
        bindings.bindPad("R3.1", ServiceBoardKit.post(q1.copper[2], 0));
        bindings.bindPad("R3.2", ServiceBoardKit.post(q1.copper[0], 0));

        PhysicalBoardRuntime runtime = new PhysicalBoardRuntime(board);
        PhysicalBoardSlot j1Slot = runtime.createSlot("J1");
        PhysicalBoardSlot j2Slot = runtime.createSlot("J2");
        PhysicalBoardSlot j3Slot = runtime.createSlot("J3");
        PhysicalBoardSlot j4Slot = runtime.createSlot("J4");
        PhysicalBoardSlot u1Slot = runtime.createSlot("U1");
        PhysicalBoardSlot q1Slot = runtime.createSlot("Q1");
        GeneratedComponentConnectionBindings connections = new GeneratedComponentConnectionBindings(board);
        for (ServiceBoardKit.Resistor resistor : resistors)
            kit.install(runtime, specs, components, connections, bindings, resistor,
                resistor.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        j1Slot.install(ServiceBoardKit.connector("J1", specs, bindings, kit.vinInput));
        j2Slot.install(ServiceBoardKit.connector("J2", specs, bindings, ac.linePole));
        j3Slot.install(ServiceBoardKit.connector("J3", specs, bindings, lamp));
        j4Slot.install(ServiceBoardKit.connector("J4", specs, bindings, lampSwitch));
        kit.install(u1Slot, specs, connections, bindings, u1,
            "U1".equals(fault.getTargetComponentId()) ? faultBinding : null);
        kit.install(q1Slot, specs, connections, bindings, q1,
            "Q1".equals(fault.getTargetComponentId()) ? faultBinding : null);

        GeneratedExternalPowerBindings power = new GeneratedExternalPowerBindings(board);
        Vector<CircuitElm> powerElements = new Vector<CircuitElm>();
        powerElements.add(kit.supply); powerElements.add(kit.powerSwitch);
        power.bindPowerInput("VIN_INPUT", new ExternalPowerSimulationBinding(powerElements,
            new SwitchExternalPowerControl(kit.powerSwitch)));
        power.bindPowerInput(AC_INPUT, ac.binding);

        runtime.registerCapability(new StoredEnergyMeasurementReadinessCapability(runtime, bindings));
        GeneratedChallengeBehaviorContract behavior = new GeneratedChallengeBehaviorAdapter(
            new SweptBoardValidator("U1.A", "LED", "U1.T1", "GATE", "U1.T2", "FEED", "Q1.MT1", "NEUTRAL",
                "Q1.MT2", "LAMP", "Q1.G", "GATE", "J2.1", "LINE", "J2.2", "NEUTRAL", "J3.2", "LAMP"),
            new SweptFaultValidator(), new SweptRepairValidator());
        connections.declareConnectorHarness("J1", kit.vinInput, 1, kit.supply, 0);
        connections.declareConnectorHarness("J2", ac.linePole, 1, ac.returnPole, 1);
        connections.declareConnectorHarness("J3", lamp, 0, lamp, 1);
        connections.declareConnectorHarness("J4", lampSwitch, 0, lampSwitch, 1);
        return new GeneratedBoardInstance(board, kit.elements, seed, FAMILY_ID, VARIANT,
            "Generated AC lamp switch board, seed " + seed + ", " + volts + " V control",
            components, power, connections, behavior,
            ProceduralPcbLayout.generate(board, seed, FAMILY_ID), specs, faultBinding, operational,
            new GeneratedChallengeDefinition("AC_LAMP_TRIAC", FAMILY_ID, VARIANT, seed,
                GeneratedScenarioLibrary.acLamp(),
                "Repair verified. The lamp follows the switch.", fault, faultBinding, behavior),
            new AcLampFamilyState(lampSwitch, lamp), runtime, null, false, faults, null,
            new AcLampDiagnosticProvider(seed));
    }

    /** The board's parts and nets, which no seed changes, for routing it ahead of assembly. */
    static TroubleshootBoard routingBoard() { return new AcLampGenerator().createBoard(); }

    private TroubleshootBoard createBoard() {
        TroubleshootBoard board = ServiceBoardKit.board(FAMILY_ID, "TSJ AC SWITCH",
            new String[] { "VCC", "GND", "CONTROL", "LED", "LINE", "NEUTRAL", "LAMP", "FEED", "GATE",
                "NC_U1_3", "NC_U1_5" },
            new Object[][] {
                { "J1", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2 },
                { "J2", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, "J2 120VAC" },
                { "J3", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, "J3 LAMP" },
                { "J4", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, "J4 SWITCH" },
                { "U1", "OPTOTRIAC", PhysicalPackages.OPTOTRIAC_DIP_6 },
                { "Q1", "TRIAC", PhysicalPackages.TRIAC_TO220_3 },
                { "R1", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R2", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R3", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR } },
            new String[] { "J1.1", "VCC", "J1.2", "GND", "J2.1", "LINE", "J2.2", "NEUTRAL", "J3.1", "LINE",
                "J3.2", "LAMP", "J4.1", "VCC", "J4.2", "CONTROL", "R1.1", "CONTROL", "R1.2", "LED",
                "U1.A", "LED", "U1.K", "GND", "U1.NC1", "NC_U1_3", "U1.T1", "GATE", "U1.NC2", "NC_U1_5",
                "U1.T2", "FEED", "R2.1", "LAMP", "R2.2", "FEED", "Q1.MT1", "NEUTRAL", "Q1.MT2", "LAMP",
                "Q1.G", "GATE", "R3.1", "GATE", "R3.2", "NEUTRAL" });
        board.addPowerInput(new ExternalBoardPowerInput(AC_INPUT, "J2.1", "J2.2", "LINE", "NEUTRAL"));
        board.validate();
        return board;
    }
}
