package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * E12 driver family: two off-board switches, on J2 and J3, feed two channels of a
 * ULN2003 through R3 and R4. Each channel sinks one lamp, which R1 or R2 supplies
 * from the rail. The other five inputs are tied to ground, as a real board would, and
 * their outputs are not connected.
 */
final class LampDriverGenerator {
    static final String FAMILY_ID = "LAMP_DRIVER";
    static final String VARIANT = "ULN2003_TWO_LAMPS";
    private static final double[] SUPPLY_VOLTAGES = { 5, 12 };
    private static final double[] LED_RESISTORS = { 330, 1000 };
    private static final double INPUT_RESISTOR = 1000;
    private static final String[] PINS = DarlingtonArrayElm.PINS;

    GeneratedBoardInstance generate(long seed) { return generate(seed, null); }

    GeneratedBoardInstance generateForHypothesis(long seed, String hypothesisKey) {
        if (hypothesisKey == null || hypothesisKey.length() == 0)
            throw new IllegalArgumentException("Missing lamp driver hypothesis");
        return generate(seed, hypothesisKey);
    }

    private GeneratedBoardInstance generate(long seed, String hypothesisKey) {
        int index = (int) (seed & 1L);
        double supplyVoltage = SUPPLY_VOLTAGES[index];
        TroubleshootBoard board = createBoard();
        BoardPhysicalSpecifications specs = createSpecifications(supplyVoltage, LED_RESISTORS[index]);
        Vector<CircuitElm> elements = new Vector<CircuitElm>();

        // Net anchor points, kept clear of every part's posts.
        Point vcc = new Point(288, 160), gnd = new Point(1152, 640);
        Point[] switched = { new Point(480, 96), new Point(560, 240) };
        Point[] input = { new Point(640, 96), new Point(640, 240) };
        Point[] lamp = { new Point(704, 240), new Point(784, 240) };
        Point[] output = { new Point(928, 96), new Point(1008, 96) };

        DCVoltageElm supply = new LimitedDcSupplyElm(160, 320); supply.drag(160, 160);
        supply.maxVoltage = supplyVoltage;
        SwitchElm powerSwitch = new SwitchElm(160, 160); powerSwitch.drag(240, 160);
        ResistorElm sourceImpedance = new ResistorElm(240, 160); sourceImpedance.drag(272, 160);
        sourceImpedance.setResistance(1);
        WireElm vinInput = wire(272, 160, vcc.x, vcc.y);
        GroundElm ground = new GroundElm(gnd.x, gnd.y); ground.drag(gnd.x, gnd.y + 32);
        WireElm supplyReturn = wire(160, 320, gnd.x, gnd.y);
        add(elements, supply, powerSwitch, sourceImpedance, vinInput, ground, supplyReturn);

        Point[] nets = new Point[PINS.length];
        for (int i = 0; i < nets.length; i++) nets[i] = new Point(848 + 16 * i, 752);
        for (int channel = 0; channel < 2; channel++) {
            nets[DarlingtonArrayElm.inputPin(channel)] = input[channel];
            nets[DarlingtonArrayElm.outputPin(channel)] = output[channel];
        }
        for (int channel = 2; channel < DarlingtonArrayElm.CHANNELS; channel++)
            nets[DarlingtonArrayElm.inputPin(channel)] = gnd;
        nets[7] = gnd;
        nets[8] = vcc;
        Array u1 = new Array(elements, 896, 400, nets);

        Faultable r1 = new Faultable(elements, "R1", vcc, lamp[0], LED_RESISTORS[index], 320, 400);
        Faultable r2 = new Faultable(elements, "R2", vcc, lamp[1], LED_RESISTORS[index], 320, 480);
        Faultable r3 = new Faultable(elements, "R3", switched[0], input[0], INPUT_RESISTOR, 320, 560);
        Faultable r4 = new Faultable(elements, "R4", switched[1], input[1], INPUT_RESISTOR, 320, 640);

        // J2 and J3 carry the two off-board maintained switches.
        SwitchElm switchA = new SwitchElm(480, 304); switchA.drag(480, 368);
        SwitchElm switchB = new SwitchElm(544, 304); switchB.drag(544, 368);
        WireElm copperA = wire(switched[0].x, switched[0].y, 480, 368);
        WireElm copperB = wire(switched[1].x, switched[1].y, 544, 368);
        add(elements, wire(vcc.x, vcc.y, 480, 304), copperA, switchA,
            wire(vcc.x, vcc.y, 544, 304), copperB, switchB);

        LedNameplate led1Nameplate = StandardPhysicalDefinitionProviders.LED.require(specs, "LED1");
        LedNameplate led2Nameplate = StandardPhysicalDefinitionProviders.LED.require(specs, "LED2");
        Lamp lamp1 = new Lamp(elements, led1Nameplate, lamp[0], output[0], 1120, 224);
        Lamp lamp2 = new Lamp(elements, led2Nameplate, lamp[1], output[1], 1120, 336);

        GeneratedComponentBindings components = new GeneratedComponentBindings(board);
        components.bindComponent("U1", u1.element);
        for (Faultable resistor : new Faultable[] { r1, r2, r3, r4 })
            components.bindComponent(resistor.id, resistor.resistor);
        components.bindComponent("LED1", lamp1.led);
        components.bindComponent("LED2", lamp2.led);
        GeneratedComponentOperationalStates operational = new GeneratedComponentOperationalStates();
        operational.bindLed("LED1", lamp1.led);
        operational.bindLed("LED2", lamp2.led);

        Vector<GeneratedFaultCandidate> faults = new Vector<GeneratedFaultCandidate>();
        for (Faultable resistor : new Faultable[] { r1, r2, r3, r4 })
            faults.add(GeneratedFaultEngine.resistorOpen("DRIVER_" + resistor.id + "_OPEN", FAMILY_ID,
                seed, resistor.id, resistor.openSwitch));
        faults.add(GeneratedFaultEngine.ledOpen("DRIVER_LED1_OPEN", FAMILY_ID, seed, "LED1",
            lamp1.isolation));
        faults.add(GeneratedFaultEngine.ledOpen("DRIVER_LED2_OPEN", FAMILY_ID, seed, "LED2",
            lamp2.isolation));
        for (int channel = 0; channel < 2; channel++)
            faults.add(GeneratedFaultEngine.arrayChannelOpen("DRIVER_U1_CHANNEL" + (channel + 1) + "_OPEN",
                FAMILY_ID, seed, "U1", u1.element, channel));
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
        bindings.bindPad("J2.1", new CircuitPostMeasurementEndpoint(switchA, 0));
        bindings.bindPad("J2.2", new CircuitPostMeasurementEndpoint(switchA, 1));
        bindings.bindPad("J3.1", new CircuitPostMeasurementEndpoint(switchB, 0));
        bindings.bindPad("J3.2", new CircuitPostMeasurementEndpoint(switchB, 1));
        for (int i = 0; i < PINS.length; i++)
            bindings.bindPad("U1." + PINS[i], new CircuitPostMeasurementEndpoint(u1.copper[i], 1));
        bindings.bindPad("R1.1", new CircuitPostMeasurementEndpoint(vinInput, 1));
        bindings.bindPad("R1.2", new CircuitPostMeasurementEndpoint(lamp1.anodeTrace, 0));
        bindings.bindPad("R2.1", new CircuitPostMeasurementEndpoint(vinInput, 1));
        bindings.bindPad("R2.2", new CircuitPostMeasurementEndpoint(lamp2.anodeTrace, 0));
        bindings.bindPad("R3.1", new CircuitPostMeasurementEndpoint(copperA, 0));
        bindings.bindPad("R3.2", new CircuitPostMeasurementEndpoint(
            u1.copper[DarlingtonArrayElm.inputPin(0)], 0));
        bindings.bindPad("R4.1", new CircuitPostMeasurementEndpoint(copperB, 0));
        bindings.bindPad("R4.2", new CircuitPostMeasurementEndpoint(
            u1.copper[DarlingtonArrayElm.inputPin(1)], 0));
        bindings.bindPad("LED1.A", new CircuitPostMeasurementEndpoint(lamp1.anodeTrace, 1));
        bindings.bindPad("LED1.K", new CircuitPostMeasurementEndpoint(
            u1.copper[DarlingtonArrayElm.outputPin(0)], 0));
        bindings.bindPad("LED2.A", new CircuitPostMeasurementEndpoint(lamp2.anodeTrace, 1));
        bindings.bindPad("LED2.K", new CircuitPostMeasurementEndpoint(
            u1.copper[DarlingtonArrayElm.outputPin(1)], 0));

        PhysicalBoardRuntime runtime = new PhysicalBoardRuntime(board);
        PhysicalBoardSlot j1Slot = runtime.createSlot("J1");
        PhysicalBoardSlot j2Slot = runtime.createSlot("J2");
        PhysicalBoardSlot j3Slot = runtime.createSlot("J3");
        PhysicalBoardSlot u1Slot = runtime.createSlot("U1");
        GeneratedComponentConnectionBindings connections = new GeneratedComponentConnectionBindings(board);
        for (Faultable resistor : new Faultable[] { r1, r2, r3, r4 }) {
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
        for (int i = 0; i < PINS.length; i++)
            connections.bind("U1", "U1." + PINS[i], bindings.getEndpoint("U1." + PINS[i]),
                new CircuitPostMeasurementEndpoint(u1.element, i), u1.leads[i]);

        j1Slot.install(fixed("J1", specs, bindings, vinInput));
        j2Slot.install(fixed("J2", specs, bindings, switchA));
        j3Slot.install(fixed("J3", specs, bindings, switchB));
        Vector<CircuitElm> backing = new Vector<CircuitElm>(); backing.add(u1.element);
        u1Slot.install(new PhysicalServicePart("U1_ORIGINAL", ServiceChipSpecification.ULN2003,
            specs.getNameplate("U1"), PhysicalPackages.DRIVER_DIP_16, backing,
            new PhysicalPartProvenance(PhysicalPartProvenance.GENERATED_ORIGINAL, "U1"),
            "U1".equals(fault.getTargetComponentId()) ? faultBinding : null));

        GeneratedExternalPowerBindings power = new GeneratedExternalPowerBindings(board);
        Vector<CircuitElm> powerElements = new Vector<CircuitElm>();
        powerElements.add(supply); powerElements.add(powerSwitch);
        power.bindPowerInput("VIN_INPUT", new ExternalPowerSimulationBinding(powerElements,
            new SwitchExternalPowerControl(powerSwitch)));

        runtime.registerCapability(new StoredEnergyMeasurementReadinessCapability(runtime, bindings));
        GeneratedChallengeBehaviorContract behavior = new GeneratedChallengeBehaviorAdapter(
            new LampDriverGeneratedBoardValidator(), new LampDriverFaultValidator(),
            new LampDriverRepairValidator());
        connections.declareConnectorHarness("J1", vinInput, 1, supply, 0);
        connections.declareConnectorHarness("J2", switchA, 0, switchA, 1);
        connections.declareConnectorHarness("J3", switchB, 0, switchB, 1);
        return new GeneratedBoardInstance(board, elements, seed, FAMILY_ID, VARIANT,
            "Generated lamp driver board, seed " + seed + ", " + supplyVoltage + " V",
            components, power, connections, behavior,
            ProceduralPcbLayout.generate(board, seed, FAMILY_ID), specs, faultBinding, operational,
            new GeneratedChallengeDefinition("LAMP_DRIVER_ULN2003", FAMILY_ID, VARIANT, seed,
                GeneratedScenarioLibrary.lampDriver(),
                "Repair verified. Each switch works its own lamp.",
                fault, faultBinding, behavior),
            new LampDriverFamilyState(switchA, switchB), runtime, null, false, faults, null,
            new LampDriverDiagnosticProvider(seed));
    }

    /** The driver array with a board trace and a detachable lead on each of its pins. */
    private static final class Array {
        final DarlingtonArrayElm element;
        final WireElm[] copper = new WireElm[PINS.length], leads = new WireElm[PINS.length];

        Array(Vector<CircuitElm> elements, int x, int y, Point[] nets) {
            element = new DarlingtonArrayElm(x, y);
            elements.add(element);
            for (int i = 0; i < PINS.length; i++) {
                Point post = element.getPost(i);
                Point pad = new Point(post.x + 3, post.y + 5);
                copper[i] = wire(nets[i].x, nets[i].y, pad.x, pad.y);
                leads[i] = wire(pad.x, pad.y, post.x, post.y);
                add(elements, copper[i], leads[i]);
            }
        }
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

    /** One status LED between its resistor node and its driver output. */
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
    static TroubleshootBoard routingBoard() { return new LampDriverGenerator().createBoard(); }

    private TroubleshootBoard createBoard() {
        TroubleshootBoard board = new TroubleshootBoard(FAMILY_ID);
        board.setSilkscreenTitle("TSJ DRIVER");
        for (String net : new String[] { "VCC", "GND", "SWITCH_A", "SWITCH_B", "IN_A", "IN_B",
                "LAMP_A", "LAMP_B", "OUT_A", "OUT_B" })
            board.addNet(new BoardNet(net));
        for (String pin : PINS)
            if (netFor(pin).startsWith("NC_")) board.addNet(new BoardNet(netFor(pin)));
        board.addComponent(new BoardComponent("J1", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2));
        board.addComponent(new BoardComponent("J2", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2,
            "J2 SW A"));
        board.addComponent(new BoardComponent("J3", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2,
            "J3 SW B"));
        board.addComponent(new BoardComponent("U1", "DRIVER", PhysicalPackages.DRIVER_DIP_16));
        for (int i = 1; i <= 4; i++)
            board.addComponent(new BoardComponent("R" + i, "RESISTOR", PhysicalPackages.AXIAL_RESISTOR));
        board.addComponent(new BoardComponent("LED1", "LED", PhysicalPackages.THROUGH_HOLE_LED, "LED1 A"));
        board.addComponent(new BoardComponent("LED2", "LED", PhysicalPackages.THROUGH_HOLE_LED, "LED2 B"));
        Vector<String> pads = new Vector<String>();
        for (String value : new String[] { "J1.1", "VCC", "J1.2", "GND", "J2.1", "VCC", "J2.2", "SWITCH_A",
                "J3.1", "VCC", "J3.2", "SWITCH_B",
                "R1.1", "VCC", "R1.2", "LAMP_A", "R2.1", "VCC", "R2.2", "LAMP_B",
                "R3.1", "SWITCH_A", "R3.2", "IN_A", "R4.1", "SWITCH_B", "R4.2", "IN_B",
                "LED1.A", "LAMP_A", "LED1.K", "OUT_A", "LED2.A", "LAMP_B", "LED2.K", "OUT_B" })
            pads.add(value);
        for (String pin : PINS) {
            pads.add("U1." + pin);
            pads.add(netFor(pin));
        }
        for (int i = 0; i < pads.size(); i += 2) {
            String id = pads.get(i);
            int dot = id.indexOf('.');
            board.addPad(new BoardPad(id, id.substring(0, dot), id.substring(dot + 1), pads.get(i + 1)));
        }
        board.addPowerInput(new ExternalBoardPowerInput("VIN_INPUT", "J1.1", "J1.2", "VCC", "GND"));
        board.validate();
        board.setPlacementConstraints(placement(board));
        return board;
    }

    private static String netFor(String pin) {
        if ("1B".equals(pin)) return "IN_A";
        if ("2B".equals(pin)) return "IN_B";
        if ("1C".equals(pin)) return "OUT_A";
        if ("2C".equals(pin)) return "OUT_B";
        if ("E".equals(pin) || pin.endsWith("B")) return "GND";
        if ("COM".equals(pin)) return "VCC";
        return "NC_" + pin;
    }

    /** Connectors at the edge; input resistors, the driver and the lamp side grouped. */
    private static PcbPlacementConstraints placement(TroubleshootBoard board) {
        Vector<PcbPlacementConstraints.Part> parts = new Vector<PcbPlacementConstraints.Part>();
        Vector<String> ids = board.getComponentIds();
        java.util.Collections.sort(ids);
        for (String id : ids) {
            boolean connector = id.startsWith("J");
            boolean input = id.equals("R3") || id.equals("R4");
            boolean chip = id.startsWith("U");
            parts.add(new PcbPlacementConstraints.Part(id,
                connector ? "connectors" : input ? "inputs" : chip ? "driver" : "lamps",
                connector ? "Connectors" : input ? "Inputs" : chip ? "Driver" : "Lamps", "board",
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
            new PhysicalNameplate("J2", "Switch A connector"), PhysicalPackages.THROUGH_HOLE_CONNECTOR_2);
        specs.addPhysicalDefinition("J3", new BasicPhysicalSpecification("J3_CONNECTOR"),
            new PhysicalNameplate("J3", "Switch B connector"), PhysicalPackages.THROUGH_HOLE_CONNECTOR_2);
        specs.addPhysicalDefinition("U1", ServiceChipSpecification.ULN2003,
            new PhysicalNameplate("U1", "ULN2003 driver IC"), PhysicalPackages.DRIVER_DIP_16);
        specs.addPowerInputNameplate(new PowerInputNameplate("VIN_INPUT", supplyVoltage));
        double[] ohms = { ledResistor, ledResistor, INPUT_RESISTOR, INPUT_RESISTOR };
        for (int i = 0; i < ohms.length; i++)
            StandardPhysicalDefinitionProviders.RESISTOR.add(specs,
                new ResistorNameplate("R" + (i + 1), ohms[i], 5));
        for (String id : new String[] { "LED1", "LED2" })
            StandardPhysicalDefinitionProviders.LED.add(specs,
                new LedNameplate(id, "Generic red LED", "default-led", 1, 0, 0));
        return specs;
    }
}
