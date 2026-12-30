package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * MCU-2 fan controller: a programmed controller reads the sensor on J2 and the guard switch
 * on J3, lights LED1 while it runs, and switches the fan on J4 through R4 and Q1. R1 holds
 * reset high, R3 is the lower half of the sensor divider and R5 limits the lamp. The guard
 * input's pull-down is inside the controller.
 */
final class FanControllerGenerator {
    static final String FAMILY_ID = "FAN_CONTROLLER";
    static final String VARIANT = "PROGRAMMED_FAN_V1";
    private static final double VOLTS = 5, PULL_UP = 10000, SENSE_PULL = 10000, BASE = 1000,
        LAMP = 330, FAN_OHMS = 100, BETA = 100;
    private static final String[] PINS = ApplianceControllerElm.PINS;

    GeneratedBoardInstance generate(long seed) { return generate(seed, null); }

    GeneratedBoardInstance generateForHypothesis(long seed, String hypothesisKey) {
        if (hypothesisKey == null || hypothesisKey.length() == 0)
            throw new IllegalArgumentException("Missing fan controller hypothesis");
        return generate(seed, hypothesisKey);
    }

    private GeneratedBoardInstance generate(long seed, String hypothesisKey) {
        ServiceChipSpecification chipSpec = ServiceChipSpecification.MCU_FAN;
        TroubleshootBoard board = createBoard();
        BoardPhysicalSpecifications specs = new BoardPhysicalSpecifications();
        ServiceBoardKit.connectorSpec(specs, "J1", "Power input connector");
        ServiceBoardKit.connectorSpec(specs, "J2", "Temperature sensor connector: 47 k cool, 3.3 k hot");
        ServiceBoardKit.connectorSpec(specs, "J3", "Guard switch connector: closed when fitted");
        ServiceBoardKit.connectorSpec(specs, "J4", "Fan connector: 100 ohm");
        ServiceBoardKit.chipSpec(specs, "U1", chipSpec);
        ServiceBoardKit.resistorSpec(specs, "R1", PULL_UP);
        ServiceBoardKit.resistorSpec(specs, "R3", SENSE_PULL);
        ServiceBoardKit.resistorSpec(specs, "R4", BASE);
        ServiceBoardKit.resistorSpec(specs, "R5", LAMP);
        ServiceBoardKit.ledSpec(specs, "LED1");
        StandardPhysicalDefinitionProviders.NPN.add(specs, new NpnSpecification("Q1", BETA));
        specs.addPowerInputNameplate(new PowerInputNameplate("VIN_INPUT", VOLTS));

        ServiceBoardKit kit = new ServiceBoardKit();
        kit.powerInput(VOLTS);
        Point reset = new Point(480, 96), sense = new Point(560, 96), guardNet = new Point(640, 96),
            lampDrive = new Point(720, 96), lamp = new Point(800, 96), drive = new Point(928, 96),
            base = new Point(1008, 96), fanNet = new Point(560, 240);
        ServiceBoardKit.Chip u1 = kit.chip("U1", chipSpec, PINS, new Point[] { kit.vcc, guardNet,
            drive, reset, sense, lampDrive, kit.gnd, kit.gnd }, 896, 400);
        ServiceBoardKit.Resistor r1 = kit.resistor("R1", kit.vcc, reset, PULL_UP, 320, 400);
        ServiceBoardKit.Resistor r3 = kit.resistor("R3", sense, kit.gnd, SENSE_PULL, 320, 480);
        ServiceBoardKit.Resistor r4 = kit.resistor("R4", drive, base, BASE, 320, 560);
        ServiceBoardKit.Resistor r5 = kit.resistor("R5", lampDrive, lamp, LAMP, 320, 640);
        ServiceBoardKit.Resistor[] resistors = { r1, r3, r4, r5 };
        ServiceBoardKit.Lamp led = kit.lamp(specs, "LED1", lamp, kit.gnd, 1120, 224);
        ServiceBoardKit.Npn q1 = kit.npn("Q1", base, fanNet, kit.gnd, BETA, 896, 560);

        // The customer's sensor, guard switch and fan, all off the board.
        ResistorElm sensor = new ResistorElm(608, 304); sensor.drag(608, 368);
        sensor.setResistance(FanControllerFamilyState.COOL_OHMS);
        SwitchElm guard = new SwitchElm(480, 304); guard.drag(480, 368);
        guard.position = 0;
        ResistorElm fan = new ResistorElm(672, 304); fan.drag(672, 368);
        fan.setResistance(FAN_OHMS);
        kit.add(ServiceBoardKit.wire(kit.vcc.x, kit.vcc.y, 608, 304),
            ServiceBoardKit.wire(sense.x, sense.y, 608, 368), sensor,
            ServiceBoardKit.wire(kit.vcc.x, kit.vcc.y, 480, 304),
            ServiceBoardKit.wire(guardNet.x, guardNet.y, 480, 368), guard,
            ServiceBoardKit.wire(kit.vcc.x, kit.vcc.y, 672, 304),
            ServiceBoardKit.wire(fanNet.x, fanNet.y, 672, 368), fan);

        GeneratedComponentBindings components = new GeneratedComponentBindings(board);
        components.bindComponent("U1", u1.element);
        for (ServiceBoardKit.Resistor resistor : resistors)
            components.bindComponent(resistor.id, resistor.element);
        components.bindComponent("LED1", led.led);
        components.bindComponent("Q1", q1.element);
        GeneratedComponentOperationalStates operational = new GeneratedComponentOperationalStates();
        operational.bindLed("LED1", led.led);

        Vector<GeneratedFaultCandidate> faults = new Vector<GeneratedFaultCandidate>();
        for (ServiceBoardKit.Resistor resistor : new ServiceBoardKit.Resistor[] { r1, r3, r4, r5 })
            faults.add(GeneratedFaultEngine.resistorOpen("FAN_" + resistor.id + "_OPEN", FAMILY_ID, seed,
                resistor.id, resistor.openSwitch));
        faults.add(GeneratedFaultEngine.transistorCollectorOpen("FAN_Q1_OPEN", FAMILY_ID, seed, "Q1",
            q1.collectorSwitch));
        faults.add(GeneratedFaultEngine.chipFailed("FAN_U1_OUT_DEAD", FAMILY_ID, seed, "U1", u1.element,
            ApplianceControllerElm.OUT_STAGE));
        faults.add(GeneratedFaultEngine.chipFailed("FAN_U1_LED_DEAD", FAMILY_ID, seed, "U1", u1.element,
            ApplianceControllerElm.LED_STAGE));
        GeneratedFaultEngine.clearAll(faults);
        GeneratedFaultCandidate selected = hypothesisKey != null ?
            GeneratedFaultEngine.selectHypothesis(hypothesisKey, faults) :
            GeneratedFaultEngine.select(seed, faults);
        for (GeneratedFaultCandidate candidate : faults)
            for (CircuitElm privateElement : candidate.getPrivateSimulationElements())
                if (!kit.elements.contains(privateElement)) kit.elements.add(privateElement);
        GeneratedFault fault = selected.getFault();
        GeneratedFaultBinding faultBinding = selected.getBinding();

        BoardSimulationBindings bindings = board.getSimulationBindings();
        bindings.bindPad("J1.1", ServiceBoardKit.post(kit.vinInput, 1));
        bindings.bindPad("J1.2", ServiceBoardKit.post(kit.ground, 0));
        bindings.bindPad("J2.1", ServiceBoardKit.post(sensor, 0));
        bindings.bindPad("J2.2", ServiceBoardKit.post(sensor, 1));
        bindings.bindPad("J3.1", ServiceBoardKit.post(guard, 0));
        bindings.bindPad("J3.2", ServiceBoardKit.post(guard, 1));
        bindings.bindPad("J4.1", ServiceBoardKit.post(fan, 0));
        bindings.bindPad("J4.2", ServiceBoardKit.post(fan, 1));
        for (int i = 0; i < PINS.length; i++)
            bindings.bindPad("U1." + PINS[i], ServiceBoardKit.post(u1.copper[i], 1));
        // Every other pad is read at its net's own copper, which stays when a part is lifted.
        Object[][] pads = { { "R1.1", kit.vinInput, 1 }, { "R1.2", u1.copper[3], 0 },
            { "R3.1", u1.copper[4], 0 }, { "R3.2", kit.ground, 0 }, { "R4.1", u1.copper[2], 0 },
            { "R4.2", q1.copper[0], 0 }, { "R5.1", u1.copper[5], 0 }, { "R5.2", led.anodeTrace, 0 },
            { "LED1.A", led.anodeTrace, 1 },
            { "LED1.K", kit.ground, 0 }, { "Q1.B", q1.copper[0], 1 }, { "Q1.C", q1.copper[1], 1 },
            { "Q1.E", q1.copper[2], 1 } };
        for (Object[] pad : pads)
            bindings.bindPad((String) pad[0],
                ServiceBoardKit.post((CircuitElm) pad[1], ((Integer) pad[2]).intValue()));

        PhysicalBoardRuntime runtime = new PhysicalBoardRuntime(board);
        PhysicalBoardSlot j1Slot = runtime.createSlot("J1");
        PhysicalBoardSlot j2Slot = runtime.createSlot("J2");
        PhysicalBoardSlot j3Slot = runtime.createSlot("J3");
        PhysicalBoardSlot j4Slot = runtime.createSlot("J4");
        PhysicalBoardSlot u1Slot = runtime.createSlot("U1");
        GeneratedComponentConnectionBindings connections = new GeneratedComponentConnectionBindings(board);
        for (ServiceBoardKit.Resistor resistor : resistors)
            kit.install(runtime, specs, components, connections, bindings, resistor,
                resistor.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        kit.install(runtime, specs, connections, bindings, led, null);
        kit.install(runtime, specs, connections, bindings, q1,
            "Q1".equals(fault.getTargetComponentId()) ? faultBinding : null);
        j1Slot.install(ServiceBoardKit.connector("J1", specs, bindings, kit.vinInput));
        j2Slot.install(ServiceBoardKit.connector("J2", specs, bindings, sensor));
        j3Slot.install(ServiceBoardKit.connector("J3", specs, bindings, guard));
        j4Slot.install(ServiceBoardKit.connector("J4", specs, bindings, fan));
        kit.install(u1Slot, specs, connections, bindings, u1,
            "U1".equals(fault.getTargetComponentId()) ? faultBinding : null);

        GeneratedExternalPowerBindings power = new GeneratedExternalPowerBindings(board);
        Vector<CircuitElm> powerElements = new Vector<CircuitElm>();
        powerElements.add(kit.supply); powerElements.add(kit.powerSwitch);
        power.bindPowerInput("VIN_INPUT", new ExternalPowerSimulationBinding(powerElements,
            new SwitchExternalPowerControl(kit.powerSwitch)));

        runtime.registerCapability(new StoredEnergyMeasurementReadinessCapability(runtime, bindings));
        Vector<String> wiring = new Vector<String>();
        String[] nets = { "VCC", "GUARD", "DRIVE", "RESET", "SENSE", "LAMP_DRIVE", "GND", "GND" };
        for (int i = 0; i < PINS.length; i++) { wiring.add("U1." + PINS[i]); wiring.add(nets[i]); }
        GeneratedChallengeBehaviorContract behavior = new GeneratedChallengeBehaviorAdapter(
            new SweptBoardValidator(wiring.toArray(new String[wiring.size()])), new SweptFaultValidator(),
            new SweptRepairValidator());
        connections.declareConnectorHarness("J1", kit.vinInput, 1, kit.supply, 0);
        connections.declareConnectorHarness("J2", sensor, 0, sensor, 1);
        connections.declareConnectorHarness("J3", guard, 0, guard, 1);
        connections.declareConnectorHarness("J4", fan, 0, fan, 1);
        return new GeneratedBoardInstance(board, kit.elements, seed, FAMILY_ID, VARIANT,
            "Generated fan controller board, seed " + seed + ", 5 V",
            components, power, connections, behavior,
            ProceduralPcbLayout.generate(board, seed, FAMILY_ID), specs, faultBinding, operational,
            new GeneratedChallengeDefinition("FAN_CONTROLLER_V1", FAMILY_ID, VARIANT, seed,
                GeneratedScenarioLibrary.fanController(),
                "Repair verified. The fan follows the sensor and the guard again.",
                fault, faultBinding, behavior),
            new FanControllerFamilyState(sensor, guard, fan), runtime, null, false, faults, null,
            new ServiceBoardDiagnosticProvider(seed, "fan-controller-diagnostic@1", "FAN_CONTROLLER_SWEEP",
                GeneratedBoardOperationIds.SENSOR_CONDITION_HIGH,
                GeneratedBoardOperationIds.SENSOR_CONDITION_LOW,
                new String[] { "J1.1", "U1.RST", "U1.SENSE", "U1.DOOR", "U1.LED", "U1.OUT", "Q1.B", "Q1.C",
                    "LED1.A", "R1.1", "R1.2", "R3.1", "R3.2", "R4.1", "R4.2", "R5.1", "R5.2" },
                new String[] { "VCC", "SENSE", "GND" }, new String[] { "R1", "R3", "R4", "R5" },
                chipSpec.catalogId(), new ServiceBoardDiagnosticProvider.Builder() {
                    public GeneratedBoardInstance build(long s, String key) {
                        return new FanControllerGenerator().generateForHypothesis(s, key);
                    }
                }));
    }

    /** The board's parts and nets, which no seed changes, for routing it ahead of assembly. */
    static TroubleshootBoard routingBoard() { return new FanControllerGenerator().createBoard(); }

    private TroubleshootBoard createBoard() {
        return ServiceBoardKit.board(FAMILY_ID, "TSJ FAN",
            new String[] { "VCC", "GND", "RESET", "SENSE", "GUARD", "LAMP_DRIVE", "LAMP", "DRIVE", "BASE",
                "FAN" },
            new Object[][] {
                { "J1", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2 },
                { "J2", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, "J2 SENSOR" },
                { "J3", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, "J3 GUARD" },
                { "J4", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, "J4 FAN" },
                { "U1", "CONTROLLER", PhysicalPackages.MCU_DIP_8 },
                { "Q1", "NPN", PhysicalPackages.TO92_NPN },
                { "R1", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R3", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R4", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R5", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "LED1", "LED", PhysicalPackages.THROUGH_HOLE_LED, "LED1 RUN" } },
            new String[] { "J1.1", "VCC", "J1.2", "GND", "J2.1", "VCC", "J2.2", "SENSE",
                "J3.1", "VCC", "J3.2", "GUARD", "J4.1", "VCC", "J4.2", "FAN",
                "U1.VDD", "VCC", "U1.DOOR", "GUARD", "U1.OUT", "DRIVE", "U1.RST", "RESET",
                "U1.SENSE", "SENSE", "U1.LED", "LAMP_DRIVE", "U1.TEST", "GND", "U1.VSS", "GND",
                "R1.1", "VCC", "R1.2", "RESET", "R3.1", "SENSE", "R3.2", "GND", "R4.1", "DRIVE",
                "R4.2", "BASE", "R5.1", "LAMP_DRIVE", "R5.2", "LAMP",
                "LED1.A", "LAMP", "LED1.K", "GND", "Q1.B", "BASE", "Q1.C", "FAN", "Q1.E", "GND" });
    }
}
