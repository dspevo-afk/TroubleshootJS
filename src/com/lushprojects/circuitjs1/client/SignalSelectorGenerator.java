package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * E12 selector: R1 feeds the common terminal of an analog switch, which passes it
 * to lamp 1, or to lamp 2 while the switch on J2 raises the select input through
 * R2. R3 holds the select input low otherwise. The seed picks 3.3 or 5 V.
 */
final class SignalSelectorGenerator {
    static final String FAMILY_ID = "SIGNAL_SELECTOR";
    static final String VARIANT = "LVC1G3157_TWO_LAMPS";
    private static final double[] SUPPLY_VOLTAGES = { 3.3, 5 };
    private static final double[] LED_RESISTORS = { 150, 330 };
    private static final double SELECT_RESISTOR = 1000, PULL_DOWN = 100000;
    private static final String[] PINS = AnalogSpdtElm.PINS;

    GeneratedBoardInstance generate(long seed) { return generate(seed, null); }

    GeneratedBoardInstance generateForHypothesis(long seed, String hypothesisKey) {
        if (hypothesisKey == null || hypothesisKey.length() == 0)
            throw new IllegalArgumentException("Missing signal selector hypothesis");
        return generate(seed, hypothesisKey);
    }

    private GeneratedBoardInstance generate(long seed, String hypothesisKey) {
        int index = (int) (seed & 1L);
        double volts = SUPPLY_VOLTAGES[index];
        ServiceChipSpecification chipSpec = ServiceChipSpecification.ANALOG_SPDT;
        TroubleshootBoard board = createBoard();
        BoardPhysicalSpecifications specs = new BoardPhysicalSpecifications();
        ServiceBoardKit.connectorSpec(specs, "J1", "Power input connector");
        ServiceBoardKit.connectorSpec(specs, "J2", "Select switch connector");
        ServiceBoardKit.chipSpec(specs, "U1", chipSpec);
        specs.addPowerInputNameplate(new PowerInputNameplate("VIN_INPUT", volts));
        ServiceBoardKit.resistorSpec(specs, "R1", LED_RESISTORS[index]);
        ServiceBoardKit.resistorSpec(specs, "R2", SELECT_RESISTOR);
        ServiceBoardKit.resistorSpec(specs, "R3", PULL_DOWN);
        ServiceBoardKit.ledSpec(specs, "LED1");
        ServiceBoardKit.ledSpec(specs, "LED2");

        ServiceBoardKit kit = new ServiceBoardKit();
        kit.powerInput(volts);
        Point switched = new Point(480, 96), select = new Point(640, 96), common = new Point(704, 240);
        Point one = new Point(928, 96), two = new Point(1008, 96);
        ServiceBoardKit.Chip u1 = kit.chip("U1", chipSpec, PINS,
            new Point[] { two, kit.gnd, one, null, common, null, kit.vcc, select }, 896, 400);
        ServiceBoardKit.Resistor r1 = kit.resistor("R1", kit.vcc, common, LED_RESISTORS[index], 320, 400);
        ServiceBoardKit.Resistor r2 = kit.resistor("R2", switched, select, SELECT_RESISTOR, 320, 480);
        ServiceBoardKit.Resistor r3 = kit.resistor("R3", select, kit.gnd, PULL_DOWN, 320, 560);
        SwitchElm contact = new SwitchElm(480, 304); contact.drag(480, 368);
        WireElm contactCopper = ServiceBoardKit.wire(switched.x, switched.y, 480, 368);
        kit.add(ServiceBoardKit.wire(kit.vcc.x, kit.vcc.y, 480, 304), contactCopper, contact);
        ServiceBoardKit.Lamp lamp1 = kit.lamp(specs, "LED1", one, kit.gnd, 1120, 224);
        ServiceBoardKit.Lamp lamp2 = kit.lamp(specs, "LED2", two, kit.gnd, 1120, 336);

        GeneratedComponentBindings components = new GeneratedComponentBindings(board);
        components.bindComponent("U1", u1.element);
        for (ServiceBoardKit.Resistor resistor : new ServiceBoardKit.Resistor[] { r1, r2, r3 })
            components.bindComponent(resistor.id, resistor.element);
        components.bindComponent("LED1", lamp1.led);
        components.bindComponent("LED2", lamp2.led);
        GeneratedComponentOperationalStates operational = new GeneratedComponentOperationalStates();
        operational.bindLed("LED1", lamp1.led);
        operational.bindLed("LED2", lamp2.led);

        Vector<GeneratedFaultCandidate> faults = new Vector<GeneratedFaultCandidate>();
        for (ServiceBoardKit.Resistor resistor : new ServiceBoardKit.Resistor[] { r1, r2 })
            faults.add(GeneratedFaultEngine.resistorOpen("SELECTOR_" + resistor.id + "_OPEN", FAMILY_ID,
                seed, resistor.id, resistor.openSwitch));
        faults.add(GeneratedFaultEngine.ledOpen("SELECTOR_LED1_OPEN", FAMILY_ID, seed, "LED1",
            lamp1.isolation));
        faults.add(GeneratedFaultEngine.ledOpen("SELECTOR_LED2_OPEN", FAMILY_ID, seed, "LED2",
            lamp2.isolation));
        faults.add(GeneratedFaultEngine.chipFailed("SELECTOR_U1_B1_DEAD", FAMILY_ID, seed, "U1",
            u1.element, AnalogSpdtElm.B1_DEAD));
        faults.add(GeneratedFaultEngine.chipFailed("SELECTOR_U1_B2_DEAD", FAMILY_ID, seed, "U1",
            u1.element, AnalogSpdtElm.B2_DEAD));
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
        CircuitPostMeasurementEndpoint atSelect = ServiceBoardKit.post(u1.copper[7], 0);
        bindings.bindPad("J1.1", atVcc);
        bindings.bindPad("J1.2", atGround);
        bindings.bindPad("J2.1", ServiceBoardKit.post(contact, 0));
        bindings.bindPad("J2.2", ServiceBoardKit.post(contact, 1));
        for (int i = 0; i < PINS.length; i++)
            bindings.bindPad("U1." + PINS[i], ServiceBoardKit.post(u1.copper[i], 1));
        bindings.bindPad("R1.1", atVcc);
        bindings.bindPad("R1.2", ServiceBoardKit.post(u1.copper[4], 0));
        bindings.bindPad("R2.1", ServiceBoardKit.post(contactCopper, 0));
        bindings.bindPad("R2.2", atSelect);
        bindings.bindPad("R3.1", atSelect);
        bindings.bindPad("R3.2", atGround);
        bindings.bindPad("LED1.A", ServiceBoardKit.post(lamp1.anodeTrace, 1));
        bindings.bindPad("LED1.K", atGround);
        bindings.bindPad("LED2.A", ServiceBoardKit.post(lamp2.anodeTrace, 1));
        bindings.bindPad("LED2.K", atGround);

        PhysicalBoardRuntime runtime = new PhysicalBoardRuntime(board);
        PhysicalBoardSlot j1Slot = runtime.createSlot("J1");
        PhysicalBoardSlot j2Slot = runtime.createSlot("J2");
        PhysicalBoardSlot u1Slot = runtime.createSlot("U1");
        GeneratedComponentConnectionBindings connections = new GeneratedComponentConnectionBindings(board);
        for (ServiceBoardKit.Resistor resistor : new ServiceBoardKit.Resistor[] { r1, r2, r3 })
            kit.install(runtime, specs, components, connections, bindings, resistor,
                resistor.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        kit.install(runtime, specs, connections, bindings, lamp1,
            "LED1".equals(fault.getTargetComponentId()) ? faultBinding : null);
        kit.install(runtime, specs, connections, bindings, lamp2,
            "LED2".equals(fault.getTargetComponentId()) ? faultBinding : null);
        j1Slot.install(ServiceBoardKit.connector("J1", specs, bindings, kit.vinInput));
        j2Slot.install(ServiceBoardKit.connector("J2", specs, bindings, contact));
        kit.install(u1Slot, specs, connections, bindings, u1,
            "U1".equals(fault.getTargetComponentId()) ? faultBinding : null);

        GeneratedExternalPowerBindings power = new GeneratedExternalPowerBindings(board);
        Vector<CircuitElm> powerElements = new Vector<CircuitElm>();
        powerElements.add(kit.supply); powerElements.add(kit.powerSwitch);
        power.bindPowerInput("VIN_INPUT", new ExternalPowerSimulationBinding(powerElements,
            new SwitchExternalPowerControl(kit.powerSwitch)));

        runtime.registerCapability(new StoredEnergyMeasurementReadinessCapability(runtime, bindings));
        GeneratedChallengeBehaviorContract behavior = new GeneratedChallengeBehaviorAdapter(
            new SweptBoardValidator("U1.A", "COMMON", "U1.B1", "ONE", "U1.B2", "TWO", "U1.S", "SELECT",
                "U1.VCC", "VCC", "U1.GND", "GND"),
            new SweptFaultValidator(), new SweptRepairValidator());
        connections.declareConnectorHarness("J1", kit.vinInput, 1, kit.supply, 0);
        connections.declareConnectorHarness("J2", contact, 0, contact, 1);
        TwoStateLampFamilyState state = new TwoStateLampFamilyState(
            "SIGNAL_SELECTOR_CUSTOMER_RETEST",
            "Try both switch positions. Lamp 1 alone should light in the first and lamp 2 alone " +
                "in the second.",
            GeneratedBoardOperationIds.SELECT_LAMP_ONE, "Select lamp 1",
            GeneratedBoardOperationIds.SELECT_LAMP_TWO, "Select lamp 2",
            TwoStateLampFamilyState.toggle(contact), new TwoStateLampFamilyState.Judgement() {
                public boolean healthy(int first, int second) { return first == 1 && second == 2; }
                public boolean seenInSecond(GeneratedObservedBehavior behavior) {
                    return behavior == GeneratedObservedBehavior.SELECTOR_TWO_DEAD;
                }
                public boolean shows(int first, int second, GeneratedObservedBehavior behavior) {
                    int ever = first | second;
                    if (behavior == GeneratedObservedBehavior.SELECTOR_BOTH_DEAD) return ever == 0;
                    if (behavior == GeneratedObservedBehavior.SELECTOR_ONE_DEAD)
                        return (ever & 1) == 0 && (ever & 2) != 0;
                    return behavior == GeneratedObservedBehavior.SELECTOR_TWO_DEAD &&
                        (ever & 2) == 0 && (ever & 1) != 0;
                }
            });
        return new GeneratedBoardInstance(board, kit.elements, seed, FAMILY_ID, VARIANT,
            "Generated signal selector board, seed " + seed + ", " + volts + " V",
            components, power, connections, behavior,
            ProceduralPcbLayout.generate(board, seed, FAMILY_ID), specs, faultBinding, operational,
            new GeneratedChallengeDefinition("SIGNAL_SELECTOR_LVC1G3157", FAMILY_ID, VARIANT, seed,
                GeneratedScenarioLibrary.signalSelector(),
                "Repair verified. The switch moves the signal from one lamp to the other.",
                fault, faultBinding, behavior),
            state, runtime, null, false, faults, null,
            new ServiceBoardDiagnosticProvider(seed, "signal-selector-diagnostic@1",
                "SIGNAL_SELECTOR_SWEEP", GeneratedBoardOperationIds.SELECT_LAMP_ONE,
                GeneratedBoardOperationIds.SELECT_LAMP_TWO,
                new String[] { "J1.1", "J2.2", "U1.A", "U1.B1", "U1.B2", "U1.S", "R1.1", "R1.2", "R2.1",
                    "R2.2", "LED1.A", "LED2.A" },
                new String[] { "VCC", "SELECT", "GND" }, new String[] { "R1", "R2" },
                chipSpec.catalogId(), new ServiceBoardDiagnosticProvider.Builder() {
                    public GeneratedBoardInstance build(long s, String key) {
                        return new SignalSelectorGenerator().generateForHypothesis(s, key);
                    }
                }));
    }

    /** The board's parts and nets, which no seed changes, for routing it ahead of assembly. */
    static TroubleshootBoard routingBoard() { return new SignalSelectorGenerator().createBoard(); }

    private TroubleshootBoard createBoard() {
        return ServiceBoardKit.board(FAMILY_ID, "TSJ SELECT",
            new String[] { "VCC", "GND", "SWITCHED", "SELECT", "COMMON", "ONE", "TWO", "NC_1", "NC_2" },
            new Object[][] {
                { "J1", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2 },
                { "J2", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, "J2 SELECT" },
                { "U1", "SWITCH", PhysicalPackages.SWITCH_DIP_8 },
                { "R1", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R2", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R3", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "LED1", "LED", PhysicalPackages.THROUGH_HOLE_LED, "LED1 ONE" },
                { "LED2", "LED", PhysicalPackages.THROUGH_HOLE_LED, "LED2 TWO" } },
            new String[] { "J1.1", "VCC", "J1.2", "GND", "J2.1", "VCC", "J2.2", "SWITCHED",
                "U1.B2", "TWO", "U1.GND", "GND", "U1.B1", "ONE", "U1.NC1", "NC_1", "U1.A", "COMMON",
                "U1.NC2", "NC_2", "U1.VCC", "VCC", "U1.S", "SELECT",
                "R1.1", "VCC", "R1.2", "COMMON", "R2.1", "SWITCHED", "R2.2", "SELECT",
                "R3.1", "SELECT", "R3.2", "GND",
                "LED1.A", "ONE", "LED1.K", "GND", "LED2.A", "TWO", "LED2.K", "GND" });
    }
}
