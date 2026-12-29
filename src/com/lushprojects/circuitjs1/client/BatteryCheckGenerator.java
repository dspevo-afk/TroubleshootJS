package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * E12 battery check: a TL431 compares the divider R1 and R2 against its own
 * reference and lights the OK lamp through R3 while the supply is good. The seed
 * picks a 9 V board, whose lamp goes out near 8 V, or a 12 V board, near 10.7 V.
 */
final class BatteryCheckGenerator {
    static final String FAMILY_ID = "BATTERY_CHECK";
    static final String VARIANT = "TL431_OK_LAMP";
    private static final double[] SUPPLY_VOLTAGES = { 9, 12 };
    private static final double[] UPPER = { 22000, 33000 };
    private static final double[] LED_RESISTORS = { 470, 820 };
    private static final double LOWER = 10000;
    private static final String[] PINS = ShuntReferenceElm.PINS;

    GeneratedBoardInstance generate(long seed) { return generate(seed, null); }

    GeneratedBoardInstance generateForHypothesis(long seed, String hypothesisKey) {
        if (hypothesisKey == null || hypothesisKey.length() == 0)
            throw new IllegalArgumentException("Missing battery check hypothesis");
        return generate(seed, hypothesisKey);
    }

    private GeneratedBoardInstance generate(long seed, String hypothesisKey) {
        int index = (int) (seed & 1L);
        double volts = SUPPLY_VOLTAGES[index];
        ServiceChipSpecification chipSpec = ServiceChipSpecification.TL431;
        TroubleshootBoard board = createBoard();
        BoardPhysicalSpecifications specs = new BoardPhysicalSpecifications();
        ServiceBoardKit.connectorSpec(specs, "J1", "Power input connector");
        ServiceBoardKit.chipSpec(specs, "U1", chipSpec);
        specs.addPowerInputNameplate(new PowerInputNameplate("VIN_INPUT", volts));
        ServiceBoardKit.resistorSpec(specs, "R1", UPPER[index]);
        ServiceBoardKit.resistorSpec(specs, "R2", LOWER);
        ServiceBoardKit.resistorSpec(specs, "R3", LED_RESISTORS[index]);
        ServiceBoardKit.ledSpec(specs, "LED1");

        ServiceBoardKit kit = new ServiceBoardKit();
        kit.powerInput(volts);
        Point sense = new Point(560, 240), lampNet = new Point(704, 240), sink = new Point(928, 96);
        ServiceBoardKit.Chip u1 = kit.chip("U1", chipSpec, PINS, new Point[] { sense, kit.gnd, sink },
            896, 400);
        ServiceBoardKit.Resistor r1 = kit.resistor("R1", kit.vcc, sense, UPPER[index], 320, 400);
        ServiceBoardKit.Resistor r2 = kit.resistor("R2", sense, kit.gnd, LOWER, 320, 480);
        ServiceBoardKit.Resistor r3 = kit.resistor("R3", kit.vcc, lampNet, LED_RESISTORS[index], 320, 560);
        ServiceBoardKit.Lamp lamp = kit.lamp(specs, "LED1", lampNet, sink, 1120, 224);

        GeneratedComponentBindings components = new GeneratedComponentBindings(board);
        components.bindComponent("U1", u1.element);
        for (ServiceBoardKit.Resistor resistor : new ServiceBoardKit.Resistor[] { r1, r2, r3 })
            components.bindComponent(resistor.id, resistor.element);
        components.bindComponent("LED1", lamp.led);
        GeneratedComponentOperationalStates operational = new GeneratedComponentOperationalStates();
        operational.bindLed("LED1", lamp.led);

        Vector<GeneratedFaultCandidate> faults = new Vector<GeneratedFaultCandidate>();
        for (ServiceBoardKit.Resistor resistor : new ServiceBoardKit.Resistor[] { r1, r2, r3 })
            faults.add(GeneratedFaultEngine.resistorOpen("BATTERY_" + resistor.id + "_OPEN", FAMILY_ID,
                seed, resistor.id, resistor.openSwitch));
        faults.add(GeneratedFaultEngine.ledOpen("BATTERY_LED1_OPEN", FAMILY_ID, seed, "LED1",
            lamp.isolation));
        faults.add(GeneratedFaultEngine.chipFailed("BATTERY_U1_NEVER_CONDUCTS", FAMILY_ID, seed, "U1",
            u1.element, ShuntReferenceElm.NEVER_CONDUCTS));
        faults.add(GeneratedFaultEngine.chipFailed("BATTERY_U1_SHORTED", FAMILY_ID, seed, "U1",
            u1.element, ShuntReferenceElm.SHORTED));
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
        CircuitPostMeasurementEndpoint atSense = ServiceBoardKit.post(u1.copper[0], 0);
        bindings.bindPad("J1.1", atVcc);
        bindings.bindPad("J1.2", atGround);
        for (int i = 0; i < PINS.length; i++)
            bindings.bindPad("U1." + PINS[i], ServiceBoardKit.post(u1.copper[i], 1));
        bindings.bindPad("R1.1", atVcc);
        bindings.bindPad("R1.2", atSense);
        bindings.bindPad("R2.1", atSense);
        bindings.bindPad("R2.2", atGround);
        bindings.bindPad("R3.1", atVcc);
        bindings.bindPad("R3.2", ServiceBoardKit.post(lamp.anodeTrace, 0));
        bindings.bindPad("LED1.A", ServiceBoardKit.post(lamp.anodeTrace, 1));
        bindings.bindPad("LED1.K", ServiceBoardKit.post(u1.copper[2], 0));

        PhysicalBoardRuntime runtime = new PhysicalBoardRuntime(board);
        PhysicalBoardSlot j1Slot = runtime.createSlot("J1");
        PhysicalBoardSlot u1Slot = runtime.createSlot("U1");
        GeneratedComponentConnectionBindings connections = new GeneratedComponentConnectionBindings(board);
        for (ServiceBoardKit.Resistor resistor : new ServiceBoardKit.Resistor[] { r1, r2, r3 })
            kit.install(runtime, specs, components, connections, bindings, resistor,
                resistor.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        kit.install(runtime, specs, connections, bindings, lamp,
            "LED1".equals(fault.getTargetComponentId()) ? faultBinding : null);
        j1Slot.install(ServiceBoardKit.connector("J1", specs, bindings, kit.vinInput));
        kit.install(u1Slot, specs, connections, bindings, u1,
            "U1".equals(fault.getTargetComponentId()) ? faultBinding : null);

        GeneratedExternalPowerBindings power = new GeneratedExternalPowerBindings(board);
        Vector<CircuitElm> powerElements = new Vector<CircuitElm>();
        powerElements.add(kit.supply); powerElements.add(kit.powerSwitch);
        power.bindPowerInput("VIN_INPUT", new ExternalPowerSimulationBinding(powerElements,
            new SwitchExternalPowerControl(kit.powerSwitch)));

        runtime.registerCapability(new StoredEnergyMeasurementReadinessCapability(runtime, bindings));
        GeneratedChallengeBehaviorContract behavior = new GeneratedChallengeBehaviorAdapter(
            new SweptBoardValidator("U1.REF", "SENSE", "U1.A", "GND", "U1.K", "SINK", "LED1.K", "SINK"),
            new SweptFaultValidator(), new SweptRepairValidator());
        connections.declareConnectorHarness("J1", kit.vinInput, 1, kit.supply, 0);
        TwoStateLampFamilyState state = new TwoStateLampFamilyState(
            "BATTERY_CHECK_CUSTOMER_RETEST",
            "Run the board at full supply and then low. The OK lamp should light at full supply " +
                "and go out when it is low.",
            GeneratedBoardOperationIds.SUPPLY_NORMAL, "Supply normal",
            GeneratedBoardOperationIds.SUPPLY_SAGGED, "Supply low",
            TwoStateLampFamilyState.supplySag(kit.supply), new TwoStateLampFamilyState.Judgement() {
                public boolean healthy(int normal, int low) { return normal == 1 && low == 0; }
                public boolean seenInSecond(GeneratedObservedBehavior behavior) {
                    return behavior == GeneratedObservedBehavior.BATTERY_LAMP_ALWAYS;
                }
                public boolean shows(int normal, int low, GeneratedObservedBehavior behavior) {
                    if (behavior == GeneratedObservedBehavior.BATTERY_LAMP_NEVER)
                        return normal == 0 && low == 0;
                    return behavior == GeneratedObservedBehavior.BATTERY_LAMP_ALWAYS &&
                        normal == 1 && low == 1;
                }
            });
        return new GeneratedBoardInstance(board, kit.elements, seed, FAMILY_ID, VARIANT,
            "Generated battery check board, seed " + seed + ", " + volts + " V",
            components, power, connections, behavior,
            ProceduralPcbLayout.generate(board, seed, FAMILY_ID), specs, faultBinding, operational,
            new GeneratedChallengeDefinition("BATTERY_CHECK_TL431", FAMILY_ID, VARIANT, seed,
                GeneratedScenarioLibrary.batteryCheck(),
                "Repair verified. The OK lamp follows the supply.",
                fault, faultBinding, behavior),
            state, runtime, null, false, faults, null,
            new ServiceBoardDiagnosticProvider(seed, "battery-check-diagnostic@1", "BATTERY_CHECK_SWEEP",
                GeneratedBoardOperationIds.SUPPLY_NORMAL, GeneratedBoardOperationIds.SUPPLY_SAGGED,
                new String[] { "J1.1", "U1.REF", "U1.K", "LED1.A", "R1.1", "R1.2", "R2.1", "R2.2",
                    "R3.1", "R3.2" },
                new String[] { "VCC", "SENSE", "GND" }, new String[] { "R1", "R2", "R3" },
                chipSpec.catalogId(), new ServiceBoardDiagnosticProvider.Builder() {
                    public GeneratedBoardInstance build(long s, String key) {
                        return new BatteryCheckGenerator().generateForHypothesis(s, key);
                    }
                }));
    }

    /** The board's parts and nets, which no seed changes, for routing it ahead of assembly. */
    static TroubleshootBoard routingBoard() { return new BatteryCheckGenerator().createBoard(); }

    private TroubleshootBoard createBoard() {
        return ServiceBoardKit.board(FAMILY_ID, "TSJ BATTERY",
            new String[] { "VCC", "GND", "SENSE", "LAMP", "SINK" },
            new Object[][] {
                { "J1", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2 },
                { "U1", "REFERENCE", PhysicalPackages.REFERENCE_TO92 },
                { "R1", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R2", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R3", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "LED1", "LED", PhysicalPackages.THROUGH_HOLE_LED, "LED1 OK" } },
            new String[] { "J1.1", "VCC", "J1.2", "GND",
                "U1.REF", "SENSE", "U1.A", "GND", "U1.K", "SINK",
                "R1.1", "VCC", "R1.2", "SENSE", "R2.1", "SENSE", "R2.2", "GND",
                "R3.1", "VCC", "R3.2", "LAMP", "LED1.A", "LAMP", "LED1.K", "SINK" });
    }
}
