package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * E12 brownout warning: an MCP120 reset supervisor, fed through R3, pulls its
 * open-drain output low while the supply is sagged, which lights the warning lamp
 * through R2. R1 holds the output high otherwise. The seed picks a 3.3 V board
 * with the 2.90 V part or a 5 V board with the 4.50 V part.
 */
final class SupplyWarningGenerator {
    static final String FAMILY_ID = "SUPPLY_WARNING";
    static final String VARIANT = "MCP120_BROWNOUT_LAMP";
    private static final double[] SUPPLY_VOLTAGES = { 3.3, 5 };
    private static final double[] LED_RESISTORS = { 68, 180 };
    private static final double PULL_UP = 10000, FILTER = 100;
    private static final String[] PINS = VoltageSupervisorElm.PINS;

    static ServiceChipSpecification supervisor(long seed) {
        return (seed & 1L) == 0 ? ServiceChipSpecification.SUPERVISOR_290 :
            ServiceChipSpecification.SUPERVISOR_450;
    }

    GeneratedBoardInstance generate(long seed) { return generate(seed, null); }

    GeneratedBoardInstance generateForHypothesis(long seed, String hypothesisKey) {
        if (hypothesisKey == null || hypothesisKey.length() == 0)
            throw new IllegalArgumentException("Missing supply warning hypothesis");
        return generate(seed, hypothesisKey);
    }

    private GeneratedBoardInstance generate(long seed, String hypothesisKey) {
        int index = (int) (seed & 1L);
        double volts = SUPPLY_VOLTAGES[index];
        ServiceChipSpecification chipSpec = supervisor(seed);
        TroubleshootBoard board = createBoard();
        BoardPhysicalSpecifications specs = new BoardPhysicalSpecifications();
        ServiceBoardKit.connectorSpec(specs, "J1", "Power input connector");
        ServiceBoardKit.chipSpec(specs, "U1", chipSpec);
        specs.addPowerInputNameplate(new PowerInputNameplate("VIN_INPUT", volts));
        ServiceBoardKit.resistorSpec(specs, "R1", PULL_UP);
        ServiceBoardKit.resistorSpec(specs, "R2", LED_RESISTORS[index]);
        ServiceBoardKit.resistorSpec(specs, "R3", FILTER);
        ServiceBoardKit.ledSpec(specs, "LED1");

        ServiceBoardKit kit = new ServiceBoardKit();
        kit.powerInput(volts);
        Point reset = new Point(560, 240), sense = new Point(640, 96), lampNet = new Point(704, 240);
        ServiceBoardKit.Chip u1 = kit.chip("U1", chipSpec, PINS, new Point[] { reset, sense, kit.gnd },
            896, 400);
        ServiceBoardKit.Resistor r1 = kit.resistor("R1", kit.vcc, reset, PULL_UP, 320, 400);
        ServiceBoardKit.Resistor r2 = kit.resistor("R2", kit.vcc, lampNet, LED_RESISTORS[index], 320, 480);
        ServiceBoardKit.Resistor r3 = kit.resistor("R3", kit.vcc, sense, FILTER, 320, 560);
        ServiceBoardKit.Lamp lamp = kit.lamp(specs, "LED1", lampNet, reset, 1120, 224);

        GeneratedComponentBindings components = new GeneratedComponentBindings(board);
        components.bindComponent("U1", u1.element);
        for (ServiceBoardKit.Resistor resistor : new ServiceBoardKit.Resistor[] { r1, r2, r3 })
            components.bindComponent(resistor.id, resistor.element);
        components.bindComponent("LED1", lamp.led);
        GeneratedComponentOperationalStates operational = new GeneratedComponentOperationalStates();
        operational.bindLed("LED1", lamp.led);

        Vector<GeneratedFaultCandidate> faults = new Vector<GeneratedFaultCandidate>();
        for (ServiceBoardKit.Resistor resistor : new ServiceBoardKit.Resistor[] { r2, r3 })
            faults.add(GeneratedFaultEngine.resistorOpen("WARNING_" + resistor.id + "_OPEN", FAMILY_ID,
                seed, resistor.id, resistor.openSwitch));
        faults.add(GeneratedFaultEngine.ledOpen("WARNING_LED1_OPEN", FAMILY_ID, seed, "LED1",
            lamp.isolation));
        faults.add(GeneratedFaultEngine.chipFailed("WARNING_U1_NEVER_ASSERTS", FAMILY_ID, seed, "U1",
            u1.element, VoltageSupervisorElm.NEVER_ASSERTS));
        faults.add(GeneratedFaultEngine.chipFailed("WARNING_U1_STUCK_ASSERTED", FAMILY_ID, seed, "U1",
            u1.element, VoltageSupervisorElm.STUCK_ASSERTED));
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
        CircuitPostMeasurementEndpoint atReset = ServiceBoardKit.post(u1.copper[0], 0);
        bindings.bindPad("J1.1", atVcc);
        bindings.bindPad("J1.2", atGround);
        for (int i = 0; i < PINS.length; i++)
            bindings.bindPad("U1." + PINS[i], ServiceBoardKit.post(u1.copper[i], 1));
        bindings.bindPad("R1.1", atVcc);
        bindings.bindPad("R1.2", atReset);
        bindings.bindPad("R2.1", atVcc);
        bindings.bindPad("R2.2", ServiceBoardKit.post(lamp.anodeTrace, 0));
        bindings.bindPad("R3.1", atVcc);
        bindings.bindPad("R3.2", ServiceBoardKit.post(u1.copper[1], 0));
        bindings.bindPad("LED1.A", ServiceBoardKit.post(lamp.anodeTrace, 1));
        bindings.bindPad("LED1.K", atReset);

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
            new SweptBoardValidator("U1.RST", "RESET", "U1.VCC", "SENSE", "U1.GND", "GND",
                "LED1.K", "RESET"), new SweptFaultValidator(), new SweptRepairValidator());
        connections.declareConnectorHarness("J1", kit.vinInput, 1, kit.supply, 0);
        TwoStateLampFamilyState state = new TwoStateLampFamilyState(
            "SUPPLY_WARNING_CUSTOMER_RETEST",
            "Run the board at full supply and then sagged. The warning lamp should light only " +
                "while the supply is sagged.",
            GeneratedBoardOperationIds.SUPPLY_NORMAL, "Supply normal",
            GeneratedBoardOperationIds.SUPPLY_SAGGED, "Supply sagged",
            TwoStateLampFamilyState.supplySag(kit.supply), new TwoStateLampFamilyState.Judgement() {
                public boolean healthy(int normal, int sagged) { return normal == 0 && sagged == 1; }
                public boolean seenInSecond(GeneratedObservedBehavior behavior) {
                    return behavior == GeneratedObservedBehavior.WARNING_LAMP_NEVER;
                }
                public boolean shows(int normal, int sagged, GeneratedObservedBehavior behavior) {
                    if (behavior == GeneratedObservedBehavior.WARNING_LAMP_NEVER)
                        return normal == 0 && sagged == 0;
                    return behavior == GeneratedObservedBehavior.WARNING_LAMP_ALWAYS &&
                        normal == 1 && sagged == 1;
                }
            });
        final String chipCatalog = chipSpec.catalogId();
        return new GeneratedBoardInstance(board, kit.elements, seed, FAMILY_ID, VARIANT,
            "Generated supply warning board, seed " + seed + ", " + volts + " V",
            components, power, connections, behavior,
            ProceduralPcbLayout.generate(board, seed, FAMILY_ID), specs, faultBinding, operational,
            new GeneratedChallengeDefinition("SUPPLY_WARNING_MCP120", FAMILY_ID, VARIANT, seed,
                GeneratedScenarioLibrary.supplyWarning(),
                "Repair verified. The warning lamp lights only when the supply sags.",
                fault, faultBinding, behavior),
            state, runtime, null, false, faults, null,
            new ServiceBoardDiagnosticProvider(seed, "supply-warning-diagnostic@1", "SUPPLY_WARNING_SWEEP",
                GeneratedBoardOperationIds.SUPPLY_NORMAL, GeneratedBoardOperationIds.SUPPLY_SAGGED,
                new String[] { "J1.1", "U1.RST", "U1.VCC", "LED1.A", "R1.1", "R1.2", "R2.1", "R2.2",
                    "R3.1", "R3.2" },
                new String[] { "VCC", "SENSE", "GND" }, new String[] { "R1", "R2", "R3" }, chipCatalog,
                new ServiceBoardDiagnosticProvider.Builder() {
                    public GeneratedBoardInstance build(long s, String key) {
                        return new SupplyWarningGenerator().generateForHypothesis(s, key);
                    }
                }));
    }

    /** The board's parts and nets, which no seed changes, for routing it ahead of assembly. */
    static TroubleshootBoard routingBoard() { return new SupplyWarningGenerator().createBoard(); }

    private TroubleshootBoard createBoard() {
        return ServiceBoardKit.board(FAMILY_ID, "TSJ BROWNOUT",
            new String[] { "VCC", "GND", "RESET", "SENSE", "LAMP" },
            new Object[][] {
                { "J1", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2 },
                { "U1", "SUPERVISOR", PhysicalPackages.SUPERVISOR_TO92 },
                { "R1", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R2", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "R3", "RESISTOR", PhysicalPackages.AXIAL_RESISTOR },
                { "LED1", "LED", PhysicalPackages.THROUGH_HOLE_LED, "LED1 LOW" } },
            new String[] { "J1.1", "VCC", "J1.2", "GND",
                "U1.RST", "RESET", "U1.VCC", "SENSE", "U1.GND", "GND",
                "R1.1", "VCC", "R1.2", "RESET", "R2.1", "VCC", "R2.2", "LAMP",
                "R3.1", "VCC", "R3.2", "SENSE", "LED1.A", "LAMP", "LED1.K", "RESET" });
    }
}
