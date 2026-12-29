package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * E14 motor driver: the switches on J2 and J3 ask for forward or reverse through R1
 * and R2 and an L9110 H-bridge drives the off-board motor on J4. There are no
 * direction lamps: across the motor they made routing on one copper face twenty times
 * slower, so the player reads the motor terminals. The seed picks 5 or 12 V.
 */
final class MotorDriverGenerator {
    static final String FAMILY_ID = "MOTOR_DRIVER";
    static final String VARIANT = "L9110_FORWARD_REVERSE";
    private static final double[] SUPPLY_VOLTAGES = { 5, 12 };
    private static final double INPUT_RESISTOR = 1000, WINDING_OHMS = 100;
    private static final String[] PINS = MotorBridgeElm.PINS;

    GeneratedBoardInstance generate(long seed) { return generate(seed, null); }

    GeneratedBoardInstance generateForHypothesis(long seed, String hypothesisKey) {
        if (hypothesisKey == null || hypothesisKey.length() == 0)
            throw new IllegalArgumentException("Missing motor driver hypothesis");
        return generate(seed, hypothesisKey);
    }

    private GeneratedBoardInstance generate(long seed, String hypothesisKey) {
        int index = (int) (seed & 1L);
        double volts = SUPPLY_VOLTAGES[index];
        ServiceChipSpecification chipSpec = ServiceChipSpecification.L9110;
        TroubleshootBoard board = createBoard();
        BoardPhysicalSpecifications specs = new BoardPhysicalSpecifications();
        ServiceBoardKit.connectorSpec(specs, "J1", "Power input connector");
        ServiceBoardKit.connectorSpec(specs, "J2", "Forward switch connector");
        ServiceBoardKit.connectorSpec(specs, "J3", "Reverse switch connector");
        ServiceBoardKit.connectorSpec(specs, "J4", "Motor connector: 100 ohm winding");
        ServiceBoardKit.chipSpec(specs, "U1", chipSpec);
        specs.addPowerInputNameplate(new PowerInputNameplate("VIN_INPUT", volts));
        ServiceBoardKit.resistorSpec(specs, "R1", INPUT_RESISTOR);
        ServiceBoardKit.resistorSpec(specs, "R2", INPUT_RESISTOR);

        ServiceBoardKit kit = new ServiceBoardKit();
        kit.powerInput(volts);
        Point switchedF = new Point(480, 96), switchedR = new Point(560, 240);
        Point inA = new Point(640, 96), inB = new Point(640, 240);
        Point outA = new Point(928, 96), outB = new Point(1008, 96);
        ServiceBoardKit.Chip u1 = kit.chip("U1", chipSpec, PINS,
            new Point[] { outA, kit.vcc, kit.vcc, outB, kit.gnd, inA, inB, kit.gnd }, 896, 400);
        ServiceBoardKit.Resistor r1 = kit.resistor("R1", switchedF, inA, INPUT_RESISTOR, 320, 400);
        ServiceBoardKit.Resistor r2 = kit.resistor("R2", switchedR, inB, INPUT_RESISTOR, 320, 480);
        SwitchElm forward = new SwitchElm(480, 304); forward.drag(480, 368);
        SwitchElm reverse = new SwitchElm(544, 304); reverse.drag(544, 368);
        WireElm forwardCopper = ServiceBoardKit.wire(switchedF.x, switchedF.y, 480, 368);
        WireElm reverseCopper = ServiceBoardKit.wire(switchedR.x, switchedR.y, 544, 368);
        kit.add(ServiceBoardKit.wire(kit.vcc.x, kit.vcc.y, 480, 304), forwardCopper, forward,
            ServiceBoardKit.wire(kit.vcc.x, kit.vcc.y, 544, 304), reverseCopper, reverse);
        ResistorElm motor = new ResistorElm(608, 304); motor.drag(608, 368);
        motor.setResistance(WINDING_OHMS);
        WireElm motorA = ServiceBoardKit.wire(outA.x, outA.y, 608, 304);
        WireElm motorB = ServiceBoardKit.wire(outB.x, outB.y, 608, 368);
        kit.add(motorA, motorB, motor);

        GeneratedComponentBindings components = new GeneratedComponentBindings(board);
        components.bindComponent("U1", u1.element);
        for (ServiceBoardKit.Resistor resistor : new ServiceBoardKit.Resistor[] { r1, r2 })
            components.bindComponent(resistor.id, resistor.element);
        GeneratedComponentOperationalStates operational = new GeneratedComponentOperationalStates();

        Vector<GeneratedFaultCandidate> faults = new Vector<GeneratedFaultCandidate>();
        for (ServiceBoardKit.Resistor resistor : new ServiceBoardKit.Resistor[] { r1, r2 })
            faults.add(GeneratedFaultEngine.resistorOpen("MOTOR_" + resistor.id + "_OPEN", FAMILY_ID,
                seed, resistor.id, resistor.openSwitch));
        String[] switches = { "A_HIGH", "A_LOW", "B_HIGH", "B_LOW" };
        for (int mode = 0; mode < switches.length; mode++)
            faults.add(GeneratedFaultEngine.chipFailed("MOTOR_U1_" + switches[mode] + "_OPEN", FAMILY_ID,
                seed, "U1", u1.element, mode));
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
        CircuitPostMeasurementEndpoint atVcc = ServiceBoardKit.post(kit.vinInput, 1);
        CircuitPostMeasurementEndpoint atGround = ServiceBoardKit.post(kit.ground, 0);
        bindings.bindPad("J1.1", atVcc);
        bindings.bindPad("J1.2", atGround);
        bindings.bindPad("J2.1", ServiceBoardKit.post(forward, 0));
        bindings.bindPad("J2.2", ServiceBoardKit.post(forward, 1));
        bindings.bindPad("J3.1", ServiceBoardKit.post(reverse, 0));
        bindings.bindPad("J3.2", ServiceBoardKit.post(reverse, 1));
        bindings.bindPad("J4.1", ServiceBoardKit.post(motor, 0));
        bindings.bindPad("J4.2", ServiceBoardKit.post(motor, 1));
        for (int i = 0; i < PINS.length; i++)
            bindings.bindPad("U1." + PINS[i], ServiceBoardKit.post(u1.copper[i], 1));
        bindings.bindPad("R1.1", ServiceBoardKit.post(forwardCopper, 0));
        bindings.bindPad("R1.2", ServiceBoardKit.post(u1.copper[5], 0));
        bindings.bindPad("R2.1", ServiceBoardKit.post(reverseCopper, 0));
        bindings.bindPad("R2.2", ServiceBoardKit.post(u1.copper[6], 0));

        PhysicalBoardRuntime runtime = new PhysicalBoardRuntime(board);
        PhysicalBoardSlot j1Slot = runtime.createSlot("J1");
        PhysicalBoardSlot j2Slot = runtime.createSlot("J2");
        PhysicalBoardSlot j3Slot = runtime.createSlot("J3");
        PhysicalBoardSlot j4Slot = runtime.createSlot("J4");
        PhysicalBoardSlot u1Slot = runtime.createSlot("U1");
        GeneratedComponentConnectionBindings connections = new GeneratedComponentConnectionBindings(board);
        for (ServiceBoardKit.Resistor resistor : new ServiceBoardKit.Resistor[] { r1, r2 })
            kit.install(runtime, specs, components, connections, bindings, resistor,
                resistor.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        j1Slot.install(ServiceBoardKit.connector("J1", specs, bindings, kit.vinInput));
        j2Slot.install(ServiceBoardKit.connector("J2", specs, bindings, forward));
        j3Slot.install(ServiceBoardKit.connector("J3", specs, bindings, reverse));
        j4Slot.install(ServiceBoardKit.connector("J4", specs, bindings, motor));
        kit.install(u1Slot, specs, connections, bindings, u1,
            "U1".equals(fault.getTargetComponentId()) ? faultBinding : null);

        GeneratedExternalPowerBindings power = new GeneratedExternalPowerBindings(board);
        Vector<CircuitElm> powerElements = new Vector<CircuitElm>();
        powerElements.add(kit.supply); powerElements.add(kit.powerSwitch);
        power.bindPowerInput("VIN_INPUT", new ExternalPowerSimulationBinding(powerElements,
            new SwitchExternalPowerControl(kit.powerSwitch)));

        runtime.registerCapability(new StoredEnergyMeasurementReadinessCapability(runtime, bindings));
        GeneratedChallengeBehaviorContract behavior = new GeneratedChallengeBehaviorAdapter(
            new SweptBoardValidator("U1.IA", "IN_A", "U1.IB", "IN_B", "U1.OA", "OUT_A", "U1.OB", "OUT_B",
                "U1.VCC", "VCC", "U1.GND", "GND"), new SweptFaultValidator(), new SweptRepairValidator());
        connections.declareConnectorHarness("J1", kit.vinInput, 1, kit.supply, 0);
        connections.declareConnectorHarness("J2", forward, 0, forward, 1);
        connections.declareConnectorHarness("J3", reverse, 0, reverse, 1);
        connections.declareConnectorHarness("J4", motor, 0, motor, 1);
        return new GeneratedBoardInstance(board, kit.elements, seed, FAMILY_ID, VARIANT,
            "Generated motor driver board, seed " + seed + ", " + volts + " V",
            components, power, connections, behavior,
            ProceduralPcbLayout.generate(board, seed, FAMILY_ID), specs, faultBinding, operational,
            new GeneratedChallengeDefinition("MOTOR_DRIVER_L9110", FAMILY_ID, VARIANT, seed,
                GeneratedScenarioLibrary.motorDrive(),
                "Repair verified. The motor follows stop, forward and reverse.",
                fault, faultBinding, behavior),
            new MotorDriveFamilyState(forward, reverse, motor), runtime, null, false, faults, null,
            new ServiceBoardDiagnosticProvider(seed, "motor-driver-diagnostic@1", "MOTOR_DRIVER_SWEEP",
                GeneratedBoardOperationIds.MOTOR_FORWARD, GeneratedBoardOperationIds.MOTOR_REVERSE,
                new String[] { "J1.1", "U1.IA", "U1.IB", "U1.OA", "U1.OB", "J2.2", "J3.2", "R1.1", "R1.2",
                    "R2.1", "R2.2" },
                new String[] { "VCC", "IN_A", "GND" }, new String[] { "R1", "R2" },
                chipSpec.catalogId(), new ServiceBoardDiagnosticProvider.Builder() {
                    public GeneratedBoardInstance build(long s, String key) {
                        return new MotorDriverGenerator().generateForHypothesis(s, key);
                    }
                }));
    }

    /** The board's parts and nets, which no seed changes, for routing it ahead of assembly. */
    static TroubleshootBoard routingBoard() { return new MotorDriverGenerator().createBoard(); }

    private TroubleshootBoard createBoard() {
        return ServiceBoardKit.board(FAMILY_ID, "TSJ MOTOR",
            new String[] { "VCC", "GND", "FORWARD", "REVERSE", "IN_A", "IN_B", "OUT_A", "OUT_B" },
            new Object[][] {
                { "J1", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2 },
                { "J2", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, "J2 FWD" },
                { "J3", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, "J3 REV" },
                { "J4", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, "J4 MOTOR" },
                { "U1", "MOTOR_DRIVER", PhysicalPackages.MOTOR_DIP_8 },
                { "R1", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R2", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR } },
            new String[] { "J1.1", "VCC", "J1.2", "GND", "J2.1", "VCC", "J2.2", "FORWARD",
                "J3.1", "VCC", "J3.2", "REVERSE", "J4.1", "OUT_A", "J4.2", "OUT_B",
                "U1.OA", "OUT_A", "U1.VCC", "VCC", "U1.VCC2", "VCC", "U1.OB", "OUT_B",
                "U1.GND", "GND", "U1.IA", "IN_A", "U1.IB", "IN_B", "U1.GND2", "GND",
                "R1.1", "FORWARD", "R1.2", "IN_A", "R2.1", "REVERSE", "R2.2", "IN_B" });
    }
}
