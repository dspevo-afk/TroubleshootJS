package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * E09 analog family: one LM393 dual comparator watches an off-board sensor on J2.
 * R1 pulls the sensor input up; R2-R4 set two thresholds at two thirds and one
 * third of the supply. LED1 lights below the low threshold and LED2 above the
 * high one, each pulled low by its own open-collector output through the shared R5.
 */
final class LevelMonitorGenerator {
    static final String FAMILY_ID = "LEVEL_MONITOR";
    static final String VARIANT = "LM393_WINDOW";
    private static final double[] SUPPLY_VOLTAGES = { 9, 12 };
    private static final double[] LED_RESISTORS = { 1000, 1500 };
    private static final double PULL_UP = 10000, DIVIDER = 10000;
    private static final String[] U1_TERMINALS =
        { "OUT1", "IN1-", "IN1+", "GND", "IN2+", "IN2-", "OUT2", "VCC" };

    GeneratedBoardInstance generate(long seed) { return generate(seed, null); }

    GeneratedBoardInstance generateForHypothesis(long seed, String hypothesisKey) {
        if (hypothesisKey == null || hypothesisKey.length() == 0)
            throw new IllegalArgumentException("Missing level monitor hypothesis");
        return generate(seed, hypothesisKey);
    }

    private GeneratedBoardInstance generate(long seed, String hypothesisKey) {
        int index = (int) (seed & 1L);
        double supplyVoltage = SUPPLY_VOLTAGES[index];
        TroubleshootBoard board = createBoard();
        BoardPhysicalSpecifications specs = createSpecifications(supplyVoltage, LED_RESISTORS[index]);
        Vector<CircuitElm> elements = new Vector<CircuitElm>();

        // Net anchor points, kept clear of every chip post.
        Point vcc = new Point(288, 160), gnd = new Point(1024, 640);
        Point sense = new Point(640, 96), high = new Point(480, 96), low = new Point(560, 240);
        Point out1 = new Point(800, 96), out2 = new Point(912, 96);
        Point lamp = new Point(704, 240);

        DCVoltageElm supply = new LimitedDcSupplyElm(160, 320); supply.drag(160, 160);
        supply.maxVoltage = supplyVoltage;
        SwitchElm powerSwitch = new SwitchElm(160, 160); powerSwitch.drag(240, 160);
        ResistorElm sourceImpedance = new ResistorElm(240, 160); sourceImpedance.drag(272, 160);
        sourceImpedance.setResistance(1);
        WireElm vinInput = wire(272, 160, vcc.x, vcc.y);
        GroundElm ground = new GroundElm(gnd.x, gnd.y); ground.drag(gnd.x, gnd.y + 32);
        WireElm supplyReturn = wire(160, 320, gnd.x, gnd.y);
        add(elements, supply, powerSwitch, sourceImpedance, vinInput, ground, supplyReturn);

        PoweredDualChipElm chip = new PoweredDualChipElm(608, 400,
            PoweredDualChipElm.Kind.LM393_COMPARATOR);
        elements.add(chip);
        Point[] u1Nodes = { out1, low, sense, gnd, high, sense, out2, vcc };
        WireElm[] u1Copper = new WireElm[U1_TERMINALS.length], u1Leads = new WireElm[U1_TERMINALS.length];
        for (int i = 0; i < U1_TERMINALS.length; i++) {
            Point post = chip.getPost(i);
            Point pad = new Point(post.x + 3, post.y + 5);
            u1Copper[i] = wire(u1Nodes[i].x, u1Nodes[i].y, pad.x, pad.y);
            u1Leads[i] = wire(pad.x, pad.y, post.x, post.y);
            add(elements, u1Copper[i], u1Leads[i]);
        }
        WireElm out1Copper = u1Copper[0], lowCopper = u1Copper[1], senseCopper = u1Copper[2];
        WireElm highCopper = u1Copper[4], out2Copper = u1Copper[6];

        Faultable r1 = new Faultable(elements, "R1", vcc, sense, PULL_UP, 512, 16);
        Faultable r2 = new Faultable(elements, "R2", vcc, high, DIVIDER, 320, 32);
        Faultable r4 = new Faultable(elements, "R4", low, gnd, DIVIDER, 320, 480);
        // The lamps never light together, so they share one series resistor.
        Faultable r5 = new Faultable(elements, "R5", vcc, lamp, LED_RESISTORS[index], 320, 560);

        ResistorElm r3 = new ResistorElm(400, 240); r3.drag(480, 240);
        r3.setResistance(DIVIDER);
        add(elements, r3, wire(high.x, high.y, 400, 240), wire(480, 240, low.x, low.y));

        LedNameplate led1Nameplate = StandardPhysicalDefinitionProviders.LED.require(specs, "LED1");
        LedNameplate led2Nameplate = StandardPhysicalDefinitionProviders.LED.require(specs, "LED2");
        Lamp lamp1 = new Lamp(elements, led1Nameplate, lamp, out1, 960, 224);
        Lamp lamp2 = new Lamp(elements, led2Nameplate, lamp, out2, 960, 336);

        // J2 carries the sensor input to an off-board sensor, modelled as a resistance.
        WireElm j2Trace = wire(sense.x, sense.y, 560, 304);
        ResistorElm sensor = new ResistorElm(560, 304); sensor.drag(560, 368);
        sensor.setResistance(LevelMonitorFamilyState.Level.NORMAL.sensorOhms);
        WireElm sensorReturn = wire(560, 368, gnd.x, gnd.y);
        add(elements, j2Trace, sensor, sensorReturn);

        GeneratedComponentBindings components = new GeneratedComponentBindings(board);
        components.bindComponent("U1", chip);
        components.bindComponent("R1", r1.resistor);
        components.bindComponent("R2", r2.resistor);
        components.bindComponent("R3", r3);
        components.bindComponent("R4", r4.resistor);
        components.bindComponent("R5", r5.resistor);
        components.bindComponent("LED1", lamp1.led);
        components.bindComponent("LED2", lamp2.led);
        GeneratedComponentOperationalStates operational = new GeneratedComponentOperationalStates();
        operational.bindLed("LED1", lamp1.led);
        operational.bindLed("LED2", lamp2.led);

        Vector<GeneratedFaultCandidate> faults = new Vector<GeneratedFaultCandidate>();
        for (Faultable resistor : new Faultable[] { r1, r2, r4, r5 })
            faults.add(GeneratedFaultEngine.resistorOpen("LEVEL_" + resistor.id + "_OPEN", FAMILY_ID,
                seed, resistor.id, resistor.openSwitch));
        faults.add(GeneratedFaultEngine.ledOpen("LEVEL_LED1_OPEN", FAMILY_ID, seed, "LED1",
            lamp1.isolation));
        faults.add(GeneratedFaultEngine.chipOutputOpen("LEVEL_U1_OUT1_OPEN", FAMILY_ID, seed, "U1",
            chip, 0));
        faults.add(GeneratedFaultEngine.chipOutputOpen("LEVEL_U1_OUT2_OPEN", FAMILY_ID, seed, "U1",
            chip, 1));
        GeneratedFaultEngine.clearAll(faults);
        GeneratedFaultCandidate selected = hypothesisKey != null ?
            GeneratedFaultEngine.selectHypothesis(hypothesisKey, faults) :
            GeneratedFaultEngine.select(seed >> 1, faults);
        for (GeneratedFaultCandidate candidate : faults)
            for (CircuitElm privateElement : candidate.getPrivateSimulationElements())
                if (!elements.contains(privateElement)) elements.add(privateElement);
        GeneratedFault fault = selected.getFault();
        GeneratedFaultBinding faultBinding = selected.getBinding();

        BoardSimulationBindings bindings = board.getSimulationBindings();
        bindings.bindPad("J1.1", new CircuitPostMeasurementEndpoint(vinInput, 1));
        bindings.bindPad("J1.2", new CircuitPostMeasurementEndpoint(ground, 0));
        bindings.bindPad("J2.1", new CircuitPostMeasurementEndpoint(j2Trace, 0));
        bindings.bindPad("J2.2", new CircuitPostMeasurementEndpoint(ground, 0));
        for (int i = 0; i < U1_TERMINALS.length; i++)
            bindings.bindPad("U1." + U1_TERMINALS[i], new CircuitPostMeasurementEndpoint(u1Copper[i], 1));
        bindings.bindPad("R1.1", new CircuitPostMeasurementEndpoint(vinInput, 1));
        bindings.bindPad("R1.2", new CircuitPostMeasurementEndpoint(senseCopper, 0));
        bindings.bindPad("R2.1", new CircuitPostMeasurementEndpoint(vinInput, 1));
        bindings.bindPad("R2.2", new CircuitPostMeasurementEndpoint(highCopper, 0));
        bindings.bindPad("R3.1", new CircuitPostMeasurementEndpoint(r3, 0));
        bindings.bindPad("R3.2", new CircuitPostMeasurementEndpoint(r3, 1));
        bindings.bindPad("R4.1", new CircuitPostMeasurementEndpoint(lowCopper, 0));
        bindings.bindPad("R4.2", new CircuitPostMeasurementEndpoint(ground, 0));
        bindings.bindPad("R5.1", new CircuitPostMeasurementEndpoint(vinInput, 1));
        bindings.bindPad("R5.2", new CircuitPostMeasurementEndpoint(lamp1.anodeTrace, 0));
        bindings.bindPad("LED1.A", new CircuitPostMeasurementEndpoint(lamp1.anodeTrace, 1));
        bindings.bindPad("LED1.K", new CircuitPostMeasurementEndpoint(out1Copper, 0));
        bindings.bindPad("LED2.A", new CircuitPostMeasurementEndpoint(lamp2.anodeTrace, 1));
        bindings.bindPad("LED2.K", new CircuitPostMeasurementEndpoint(out2Copper, 0));

        PhysicalBoardRuntime runtime = new PhysicalBoardRuntime(board);
        PhysicalBoardSlot j1Slot = runtime.createSlot("J1");
        PhysicalBoardSlot j2Slot = runtime.createSlot("J2");
        PhysicalBoardSlot u1Slot = runtime.createSlot("U1");
        GeneratedComponentConnectionBindings connections = new GeneratedComponentConnectionBindings(board);

        for (Faultable resistor : new Faultable[] { r1, r2, r4, r5 }) {
            String id = resistor.id;
            ResistorSecondaryOpenPath openPath = ResistorSecondaryOpenPath.create(
                new CircuitPostMeasurementEndpoint(resistor.openSwitch, 1));
            elements.add(openPath.getSimulationElement());
            ResistorNameplate spec = StandardPhysicalDefinitionProviders.RESISTOR.require(specs, id);
            PhysicalResistorPart original = new PhysicalResistorPart(id + "_ORIGINAL", spec,
                new ResistorNameplate(id + "_ORIGINAL", resistor.ohms, 5), specs.getNameplate(id),
                resistor.resistor, id.equals(fault.getTargetComponentId()) ? faultBinding : null,
                openPath, ResistorPartLocation.INSTALLED,
                new PhysicalPartProvenance(PhysicalPartProvenance.GENERATED_ORIGINAL, id));
            components.bindAuxiliaryComponentElement(id, openPath.getSimulationElement());
            PhysicalPartInventory<PhysicalResistorPart> inventory =
                new PhysicalPartInventory<PhysicalResistorPart>(runtime, id + "_REPLACEMENTS",
                    PhysicalResistorPart.class);
            inventory.add(original);
            runtime.registerCapability(new ReplaceableResistorBoardCapability(
                runtime.getCapability(ReplaceableResistorBoardCapability.ID) == null ?
                    ReplaceableResistorBoardCapability.ID : ReplaceableResistorBoardCapability.ID + "_" + id,
                new ReplaceableComponentSlot(id, spec, original, resistor.lead1, resistor.lead2,
                    runtime.createSlot(id)), inventory, new ResistorReplacementCatalog(), null));
            connections.bind(id, id + ".1", bindings.getEndpoint(id + ".1"),
                new CircuitPostMeasurementEndpoint(resistor.resistor, 0), resistor.lead1);
            connections.bind(id, id + ".2", bindings.getEndpoint(id + ".2"),
                original.getPublicTerminal(1), resistor.lead2);
        }

        Lamp[] lamps = { lamp1, lamp2 };
        for (int i = 0; i < lamps.length; i++) {
            String id = "LED" + (i + 1);
            LedNameplate nameplate = i == 0 ? led1Nameplate : led2Nameplate;
            PhysicalLedPart original = new PhysicalLedPart(id + "_ORIGINAL", nameplate, nameplate,
                specs.getNameplate(id), lamps[i].led, false, LedPartLocation.INSTALLED,
                new PhysicalPartProvenance(PhysicalPartProvenance.GENERATED_ORIGINAL, id),
                id.equals(fault.getTargetComponentId()) ? faultBinding : null);
            PhysicalPartInventory<PhysicalLedPart> inventory = new PhysicalPartInventory<PhysicalLedPart>(
                runtime, id + "_REPLACEMENTS", PhysicalLedPart.class);
            inventory.add(original);
            runtime.registerCapability(new ReplaceableLedBoardCapability(
                new LedComponentSlot(id, nameplate, original, lamps[i].anodeLink, lamps[i].cathodeLink,
                    runtime.createSlot(id)), inventory, new LedReplacementCatalog(),
                i == 0 ? ReplaceableLedBoardCapability.ID : ReplaceableLedBoardCapability.ID + "_" + id));
            connections.bind(id, id + ".A", bindings.getEndpoint(id + ".A"),
                original.getTerminalForBoardPad(id + ".A"), lamps[i].anodeLink);
            connections.bind(id, id + ".K", bindings.getEndpoint(id + ".K"),
                original.getTerminalForBoardPad(id + ".K"), lamps[i].cathodeLink);
        }
        for (int i = 0; i < U1_TERMINALS.length; i++)
            connections.bind("U1", "U1." + U1_TERMINALS[i], bindings.getEndpoint("U1." + U1_TERMINALS[i]),
                new CircuitPostMeasurementEndpoint(chip, i), u1Leads[i]);

        j1Slot.install(fixed("J1", specs, bindings, vinInput));
        j2Slot.install(fixed("J2", specs, bindings, j2Trace));
        Vector<CircuitElm> u1Backing = new Vector<CircuitElm>(); u1Backing.add(chip);
        u1Slot.install(new PhysicalServicePart("U1_ORIGINAL", PoweredChipSpecification.LM393,
            specs.getNameplate("U1"), PhysicalPackages.COMPARATOR_DIP_8, u1Backing,
            new PhysicalPartProvenance(PhysicalPartProvenance.GENERATED_ORIGINAL, "U1"),
            "U1".equals(fault.getTargetComponentId()) ? faultBinding : null));
        runtime.createSlot("R3").install(PhysicalFoundationPartFactory.fromBoardBindings("R3",
            StandardPhysicalDefinitionProviders.RESISTOR.require(specs, "R3"), specs.getNameplate("R3"),
            PhysicalPackages.AXIAL_RESISTOR, bindings, r3,
            new PhysicalPartProvenance(PhysicalPartProvenance.FIXED_GENERATED, "R3")));

        GeneratedExternalPowerBindings power = new GeneratedExternalPowerBindings(board);
        Vector<CircuitElm> powerElements = new Vector<CircuitElm>();
        powerElements.add(supply); powerElements.add(powerSwitch);
        power.bindPowerInput("VIN_INPUT", new ExternalPowerSimulationBinding(powerElements,
            new SwitchExternalPowerControl(powerSwitch)));

        runtime.registerCapability(new StoredEnergyMeasurementReadinessCapability(runtime, bindings));
        GeneratedChallengeBehaviorContract behavior = new GeneratedChallengeBehaviorAdapter(
            new LevelMonitorGeneratedBoardValidator(), new LevelMonitorFaultValidator(),
            new LevelMonitorRepairValidator());
        connections.declareConnectorHarness("J1", vinInput, 1, supply, 0);
        connections.declareConnectorHarness("J2", j2Trace, 0, sensor, 1);
        return new GeneratedBoardInstance(board, elements, seed, FAMILY_ID, VARIANT,
            "Generated level warning board, seed " + seed + ", " + supplyVoltage + " V",
            components, power, connections, behavior,
            ProceduralPcbLayout.generate(board, seed, FAMILY_ID), specs, faultBinding, operational,
            new GeneratedChallengeDefinition("LEVEL_MONITOR_WINDOW", FAMILY_ID, VARIANT, seed,
                GeneratedScenarioLibrary.levelMonitor(),
                "Repair verified. Each warning lamp follows the sensor level.",
                fault, faultBinding, behavior),
            new LevelMonitorFamilyState(sensor), runtime, null, false, faults, null,
            new LevelMonitorDiagnosticProvider(seed));
    }

    /** A resistor the fault engine can open, with its own detachable leads. */
    private static final class Faultable {
        final String id;
        final double ohms;
        final ResistorElm resistor;
        final SwitchElm openSwitch;
        final WireElm lead1, lead2;

        Faultable(Vector<CircuitElm> elements, String id, Point from, Point to, double ohms, int x, int y) {
            this.id = id;
            this.ohms = ohms;
            resistor = new ResistorElm(x, y); resistor.drag(x + 80, y);
            resistor.setResistance(ohms);
            openSwitch = new SwitchElm(x + 80, y); openSwitch.drag(x + 112, y);
            lead1 = wire(from.x, from.y, x, y);
            lead2 = wire(x + 112, y, to.x, to.y);
            add(elements, resistor, openSwitch, lead1, lead2);
        }
    }

    /** One warning LED between its resistor node and a comparator output. */
    private static final class Lamp {
        final WireElm anodeTrace, anodeLink, cathodeLink;
        final SwitchElm isolation;
        final LEDElm led;

        Lamp(Vector<CircuitElm> elements, LedNameplate nameplate, Point anode, Point cathode,
                int x, int y) {
            anodeTrace = wire(anode.x, anode.y, x - 48, y - 48);
            anodeLink = wire(x - 48, y - 48, x, y);
            isolation = new SwitchElm(x, y); isolation.drag(x + 32, y);
            led = new LEDElm(x + 32, y); led.drag(x + 96, y);
            led.modelName = nameplate.getModelName(); led.setup();
            led.colorR = nameplate.getRed(); led.colorG = nameplate.getGreen();
            led.colorB = nameplate.getBlue();
            cathodeLink = wire(x + 96, y, cathode.x, cathode.y);
            add(elements, anodeTrace, anodeLink, isolation, led, cathodeLink);
        }
    }

    private static FixedPhysicalPart<BasicPhysicalSpecification> fixed(String id,
            BoardPhysicalSpecifications specs, BoardSimulationBindings bindings, CircuitElm backing) {
        return PhysicalFoundationPartFactory.fromBoardBindings(id,
            (BasicPhysicalSpecification) specs.getSpecification(id), specs.getNameplate(id),
            PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, bindings, backing,
            new PhysicalPartProvenance(PhysicalPartProvenance.FIXED_GENERATED, id));
    }

    private static WireElm wire(int x1, int y1, int x2, int y2) {
        // Exact endpoints: CircuitJS joins posts by coordinate, so no grid snapping here.
        WireElm wire = new WireElm(x1, y1);
        wire.x2 = x2; wire.y2 = y2;
        wire.setPoints();
        return wire;
    }

    private static void add(Vector<CircuitElm> elements, CircuitElm... values) {
        for (CircuitElm value : values) elements.add(value);
    }

    /** The board's parts and nets, which no seed changes, for routing it ahead of assembly. */
    static TroubleshootBoard routingBoard() { return new LevelMonitorGenerator().createBoard(); }

    private TroubleshootBoard createBoard() {
        TroubleshootBoard board = new TroubleshootBoard(FAMILY_ID);
        board.setSilkscreenTitle("TSJ LEVEL WARNING");
        for (String net : new String[] { "VCC", "GND", "SENSE", "HIGH_REF", "LOW_REF",
                "LOW_OUT", "HIGH_OUT", "LAMP" })
            board.addNet(new BoardNet(net));
        board.addComponent(new BoardComponent("J1", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2));
        board.addComponent(new BoardComponent("J2", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2,
            "J2 SENSOR"));
        board.addComponent(new BoardComponent("U1", "COMPARATOR", PhysicalPackages.COMPARATOR_DIP_8));
        for (int i = 1; i <= 5; i++)
            board.addComponent(new BoardComponent("R" + i, "RESISTOR", PhysicalPackages.AXIAL_RESISTOR));
        board.addComponent(new BoardComponent("LED1", "LED", PhysicalPackages.THROUGH_HOLE_LED, "LED1 LOW"));
        board.addComponent(new BoardComponent("LED2", "LED", PhysicalPackages.THROUGH_HOLE_LED, "LED2 HIGH"));
        String[] pads = { "J1.1", "VCC", "J1.2", "GND", "J2.1", "SENSE", "J2.2", "GND",
            "U1.OUT1", "LOW_OUT", "U1.IN1-", "LOW_REF", "U1.IN1+", "SENSE", "U1.GND", "GND",
            "U1.IN2+", "HIGH_REF", "U1.IN2-", "SENSE", "U1.OUT2", "HIGH_OUT", "U1.VCC", "VCC",
            "R1.1", "VCC", "R1.2", "SENSE", "R2.1", "VCC", "R2.2", "HIGH_REF",
            "R3.1", "HIGH_REF", "R3.2", "LOW_REF", "R4.1", "LOW_REF", "R4.2", "GND",
            "R5.1", "VCC", "R5.2", "LAMP",
            "LED1.A", "LAMP", "LED1.K", "LOW_OUT", "LED2.A", "LAMP", "LED2.K", "HIGH_OUT" };
        for (int i = 0; i < pads.length; i += 2) {
            int dot = pads[i].indexOf('.');
            board.addPad(new BoardPad(pads[i], pads[i].substring(0, dot), pads[i].substring(dot + 1),
                pads[i + 1]));
        }
        board.addPowerInput(new ExternalBoardPowerInput("VIN_INPUT", "J1.1", "J1.2", "VCC", "GND"));
        board.validate();
        board.setPlacementConstraints(placement(board));
        return board;
    }

    /**
     * Keep the comparator with its divider, and the lamps together. Without these
     * groups most placements of the two-row chip cannot be routed on one face.
     */
    private static PcbPlacementConstraints placement(TroubleshootBoard board) {
        Vector<PcbPlacementConstraints.Part> parts = new Vector<PcbPlacementConstraints.Part>();
        Vector<String> ids = board.getComponentIds();
        java.util.Collections.sort(ids);
        for (String id : ids) {
            boolean connector = id.startsWith("J");
            boolean lamp = id.startsWith("LED") || id.equals("R5");
            parts.add(new PcbPlacementConstraints.Part(id,
                connector ? "connectors" : lamp ? "lamps" : "comparator",
                connector ? "Connectors" : lamp ? "Lamps" : "Comparator", "board",
                connector ? PcbPlacementConstraints.Anchor.EDGE : PcbPlacementConstraints.Anchor.NONE, 20));
        }
        return ProceduralPcbLayout.toBottomRoutingConstraints(new PcbPlacementConstraints(parts,
            new Vector<PcbPlacementConstraints.Barrier>()).withConnectedPocketPacking());
    }

    private BoardPhysicalSpecifications createSpecifications(double supplyVoltage, double ledResistor) {
        BoardPhysicalSpecifications specs = new BoardPhysicalSpecifications();
        specs.addPhysicalDefinition("J1", new BasicPhysicalSpecification("J1_CONNECTOR"),
            new PhysicalNameplate("J1", "Power input connector"), PhysicalPackages.THROUGH_HOLE_CONNECTOR_2);
        specs.addPhysicalDefinition("J2", new BasicPhysicalSpecification("J2_CONNECTOR"),
            new PhysicalNameplate("J2", "Sensor connector"), PhysicalPackages.THROUGH_HOLE_CONNECTOR_2);
        specs.addPhysicalDefinition("U1", PoweredChipSpecification.LM393,
            new PhysicalNameplate("U1", "LM393 comparator IC"), PhysicalPackages.COMPARATOR_DIP_8);
        specs.addPowerInputNameplate(new PowerInputNameplate("VIN_INPUT", supplyVoltage));
        double[] ohms = { PULL_UP, DIVIDER, DIVIDER, DIVIDER, ledResistor };
        for (int i = 0; i < ohms.length; i++)
            StandardPhysicalDefinitionProviders.RESISTOR.add(specs,
                new ResistorNameplate("R" + (i + 1), ohms[i], 5));
        // Both lamps are red, the only LED the replacement catalog stocks.
        for (String id : new String[] { "LED1", "LED2" })
            StandardPhysicalDefinitionProviders.LED.add(specs,
                new LedNameplate(id, "Generic red LED", "default-led", 1, 0, 0));
        return specs;
    }
}
