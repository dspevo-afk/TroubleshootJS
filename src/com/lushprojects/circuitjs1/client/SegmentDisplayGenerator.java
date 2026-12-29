package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * E11 display family: a single seven-segment digit that shows 1, and shows 7 when
 * the switch on J2 adds the top bar. R1 to R3 limit segments a, b and c; the other
 * segments and the decimal point are not connected. The seed picks a common-cathode
 * or common-anode display, which turns the whole drive circuit around, and a 3.3 V
 * or 5 V supply.
 */
final class SegmentDisplayGenerator {
    static final String FAMILY_ID = "SEGMENT_DISPLAY";
    static final String VARIANT = "DIGIT_ONE_OR_SEVEN";
    private static final double[] SUPPLY_VOLTAGES = { 3.3, 5 };
    private static final double[] SEGMENT_RESISTORS = { 150, 330 };
    private static final String[] PINS = SevenSegmentElm.PINS;

    GeneratedBoardInstance generate(long seed) { return generate(seed, null); }

    GeneratedBoardInstance generateForHypothesis(long seed, String hypothesisKey) {
        if (hypothesisKey == null || hypothesisKey.length() == 0)
            throw new IllegalArgumentException("Missing display hypothesis");
        return generate(seed, hypothesisKey);
    }

    static boolean isCommonAnode(long seed) { return (seed & 2L) != 0; }

    private GeneratedBoardInstance generate(long seed, String hypothesisKey) {
        int index = (int) (seed & 1L);
        double supplyVoltage = SUPPLY_VOLTAGES[index];
        boolean anode = isCommonAnode(seed);
        SevenSegmentSpecification displaySpec = anode ?
            SevenSegmentSpecification.COMMON_ANODE : SevenSegmentSpecification.COMMON_CATHODE;
        TroubleshootBoard board = createBoard(anode);
        BoardPhysicalSpecifications specs =
            createSpecifications(displaySpec, supplyVoltage, SEGMENT_RESISTORS[index]);
        Vector<CircuitElm> elements = new Vector<CircuitElm>();

        // Net anchor points, kept clear of every part's posts.
        Point vcc = new Point(288, 160), gnd = new Point(1152, 640);
        Point switched = new Point(560, 240);
        Point segmentA = new Point(928, 96), segmentB = new Point(1008, 96), segmentC = new Point(1088, 96);

        DCVoltageElm supply = new LimitedDcSupplyElm(160, 320); supply.drag(160, 160);
        supply.maxVoltage = supplyVoltage;
        SwitchElm powerSwitch = new SwitchElm(160, 160); powerSwitch.drag(240, 160);
        ResistorElm sourceImpedance = new ResistorElm(240, 160); sourceImpedance.drag(272, 160);
        sourceImpedance.setResistance(1);
        WireElm vinInput = wire(272, 160, vcc.x, vcc.y);
        GroundElm ground = new GroundElm(gnd.x, gnd.y); ground.drag(gnd.x, gnd.y + 32);
        WireElm supplyReturn = wire(160, 320, gnd.x, gnd.y);
        add(elements, supply, powerSwitch, sourceImpedance, vinInput, ground, supplyReturn);

        Point common = anode ? vcc : gnd;
        Point[] nets = new Point[PINS.length];
        for (int i = 0; i < nets.length; i++) nets[i] = new Point(848 + 16 * i, 752);
        nets[SevenSegmentElm.pinOf(SevenSegmentElm.SEGMENT_A)] = segmentA;
        nets[SevenSegmentElm.pinOf(SevenSegmentElm.SEGMENT_B)] = segmentB;
        nets[SevenSegmentElm.pinOf(SevenSegmentElm.SEGMENT_C)] = segmentC;
        nets[2] = common; nets[7] = common;
        Display ds1 = new Display(elements, anode, 896, 400, nets);

        // The mode switch adds segment a, on the drive side of its resistor.
        SwitchElm mode = new SwitchElm(480, 304); mode.drag(480, 368);
        Point from = anode ? switched : vcc, to = anode ? gnd : switched;
        WireElm modeFrom = wire(from.x, from.y, 480, 304), modeTo = wire(to.x, to.y, 480, 368);
        add(elements, mode, modeFrom, modeTo);

        double ohms = SEGMENT_RESISTORS[index];
        Faultable r1 = anode ? new Faultable(elements, "R1", segmentA, switched, ohms, 320, 400) :
            new Faultable(elements, "R1", switched, segmentA, ohms, 320, 400);
        Faultable r2 = anode ? new Faultable(elements, "R2", segmentB, gnd, ohms, 320, 480) :
            new Faultable(elements, "R2", vcc, segmentB, ohms, 320, 480);
        Faultable r3 = anode ? new Faultable(elements, "R3", segmentC, gnd, ohms, 320, 560) :
            new Faultable(elements, "R3", vcc, segmentC, ohms, 320, 560);

        GeneratedComponentBindings components = new GeneratedComponentBindings(board);
        components.bindComponent("DS1", ds1.element);
        for (Faultable resistor : new Faultable[] { r1, r2, r3 })
            components.bindComponent(resistor.id, resistor.resistor);
        GeneratedComponentOperationalStates operational = new GeneratedComponentOperationalStates();

        Vector<GeneratedFaultCandidate> faults = new Vector<GeneratedFaultCandidate>();
        for (Faultable resistor : new Faultable[] { r1, r2, r3 })
            faults.add(GeneratedFaultEngine.resistorOpen("DISPLAY_" + resistor.id + "_OPEN", FAMILY_ID,
                seed, resistor.id, resistor.openSwitch));
        String[] bonds = { "SEGMENT_A", "SEGMENT_B", "SEGMENT_C", "COMMON" };
        int[] bondIds = { SevenSegmentElm.SEGMENT_A, SevenSegmentElm.SEGMENT_B,
            SevenSegmentElm.SEGMENT_C, SevenSegmentElm.COMMON };
        for (int i = 0; i < bonds.length; i++)
            faults.add(GeneratedFaultEngine.displayBondOpen("DISPLAY_DS1_" + bonds[i] + "_OPEN",
                FAMILY_ID, seed, "DS1", ds1.element, bondIds[i]));
        GeneratedFaultEngine.clearAll(faults);
        GeneratedFaultCandidate selected = hypothesisKey != null ?
            GeneratedFaultEngine.selectHypothesis(hypothesisKey, faults) :
            GeneratedFaultEngine.select(seed >> 2, faults);
        for (GeneratedFaultCandidate candidate : faults)
            for (CircuitElm privateElement : candidate.getPrivateSimulationElements())
                if (!elements.contains(privateElement)) elements.add(privateElement);
        GeneratedFault fault = selected.getFault();
        GeneratedFaultBinding faultBinding = selected.getBinding();

        BoardSimulationBindings bindings = board.getSimulationBindings();
        bindings.bindPad("J1.1", new CircuitPostMeasurementEndpoint(vinInput, 1));
        bindings.bindPad("J1.2", new CircuitPostMeasurementEndpoint(ground, 0));
        bindings.bindPad("J2.1", new CircuitPostMeasurementEndpoint(mode, 0));
        bindings.bindPad("J2.2", new CircuitPostMeasurementEndpoint(mode, 1));
        for (int i = 0; i < PINS.length; i++)
            bindings.bindPad("DS1." + PINS[i], new CircuitPostMeasurementEndpoint(ds1.copper[i], 1));
        // A resistor pad is read on its net's own copper, which stays when the part is removed.
        CircuitPostMeasurementEndpoint atVcc = new CircuitPostMeasurementEndpoint(vinInput, 1);
        CircuitPostMeasurementEndpoint atGround = new CircuitPostMeasurementEndpoint(ground, 0);
        CircuitPostMeasurementEndpoint atSwitched =
            new CircuitPostMeasurementEndpoint(anode ? modeFrom : modeTo, 0);
        for (Faultable resistor : new Faultable[] { r1, r2, r3 }) {
            Point[] ends = { resistor.from, resistor.to };
            for (int end = 0; end < ends.length; end++) {
                CircuitPostMeasurementEndpoint at = ends[end] == vcc ? atVcc :
                    ends[end] == gnd ? atGround : ends[end] == switched ? atSwitched : null;
                for (int pin = 0; at == null && pin < PINS.length; pin++)
                    if (ends[end] == nets[pin])
                        at = new CircuitPostMeasurementEndpoint(ds1.copper[pin], 0);
                bindings.bindPad(resistor.id + "." + (end + 1), at);
            }
        }

        PhysicalBoardRuntime runtime = new PhysicalBoardRuntime(board);
        PhysicalBoardSlot j1Slot = runtime.createSlot("J1");
        PhysicalBoardSlot j2Slot = runtime.createSlot("J2");
        PhysicalBoardSlot ds1Slot = runtime.createSlot("DS1");
        GeneratedComponentConnectionBindings connections = new GeneratedComponentConnectionBindings(board);
        for (Faultable resistor : new Faultable[] { r1, r2, r3 }) {
            String id = resistor.id;
            ResistorSecondaryOpenPath openPath = ResistorSecondaryOpenPath.create(
                new CircuitPostMeasurementEndpoint(resistor.openSwitch, 1));
            elements.add(openPath.getSimulationElement());
            ResistorNameplate spec = StandardPhysicalDefinitionProviders.RESISTOR.require(specs, id);
            PhysicalResistorPart original = new PhysicalResistorPart(id + "_ORIGINAL", spec,
                new ResistorNameplate(id + "_ORIGINAL", ohms, 5), specs.getNameplate(id),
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
        for (int i = 0; i < PINS.length; i++)
            connections.bind("DS1", "DS1." + PINS[i], bindings.getEndpoint("DS1." + PINS[i]),
                new CircuitPostMeasurementEndpoint(ds1.element, i), ds1.leads[i]);

        j1Slot.install(fixed("J1", specs, bindings, vinInput));
        j2Slot.install(fixed("J2", specs, bindings, mode));
        Vector<CircuitElm> backing = new Vector<CircuitElm>(); backing.add(ds1.element);
        ds1Slot.install(new PhysicalServicePart("DS1_ORIGINAL", displaySpec, specs.getNameplate("DS1"),
            PhysicalPackages.SEVEN_SEGMENT_10, backing,
            new PhysicalPartProvenance(PhysicalPartProvenance.GENERATED_ORIGINAL, "DS1"),
            "DS1".equals(fault.getTargetComponentId()) ? faultBinding : null));

        GeneratedExternalPowerBindings power = new GeneratedExternalPowerBindings(board);
        Vector<CircuitElm> powerElements = new Vector<CircuitElm>();
        powerElements.add(supply); powerElements.add(powerSwitch);
        power.bindPowerInput("VIN_INPUT", new ExternalPowerSimulationBinding(powerElements,
            new SwitchExternalPowerControl(powerSwitch)));

        runtime.registerCapability(new StoredEnergyMeasurementReadinessCapability(runtime, bindings));
        GeneratedChallengeBehaviorContract behavior = new GeneratedChallengeBehaviorAdapter(
            new SegmentDisplayGeneratedBoardValidator(), new SegmentDisplayFaultValidator(),
            new SegmentDisplayRepairValidator());
        connections.declareConnectorHarness("J1", vinInput, 1, supply, 0);
        connections.declareConnectorHarness("J2", mode, 0, mode, 1);
        return new GeneratedBoardInstance(board, elements, seed, FAMILY_ID, VARIANT,
            "Generated display board, seed " + seed + ", " + supplyVoltage + " V",
            components, power, connections, behavior,
            ProceduralPcbLayout.generate(board, seed, FAMILY_ID), specs, faultBinding, operational,
            new GeneratedChallengeDefinition("SEGMENT_DISPLAY_DIGIT", FAMILY_ID, VARIANT, seed,
                GeneratedScenarioLibrary.segmentDisplay(),
                "Repair verified. The display shows 1, and 7 with the switch.",
                fault, faultBinding, behavior),
            new SegmentDisplayFamilyState(mode), runtime, null, false, faults, null,
            new SegmentDisplayDiagnosticProvider(seed));
    }

    /** The display with a board trace and a detachable lead on each of its pins. */
    private static final class Display {
        final SevenSegmentElm element;
        final WireElm[] copper = new WireElm[PINS.length], leads = new WireElm[PINS.length];

        Display(Vector<CircuitElm> elements, boolean anode, int x, int y, Point[] nets) {
            element = new SevenSegmentElm(x, y, anode);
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
        final Point from, to;
        final ResistorElm resistor;
        final SwitchElm openSwitch;
        final WireElm lead1, lead2;

        Faultable(Vector<CircuitElm> elements, String id, Point from, Point to, double ohms, int x, int y) {
            this.id = id;
            this.from = from;
            this.to = to;
            resistor = new ResistorElm(x, y); resistor.drag(x + 80, y);
            resistor.setResistance(ohms);
            openSwitch = new SwitchElm(x + 80, y); openSwitch.drag(x + 112, y);
            lead1 = wire(from.x, from.y, x, y);
            lead2 = wire(x + 112, y, to.x, to.y);
            add(elements, resistor, openSwitch, lead1, lead2);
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

    /** The board's parts and nets, for routing it ahead of assembly. */
    static TroubleshootBoard routingBoard(long seed) {
        return new SegmentDisplayGenerator().createBoard(isCommonAnode(seed));
    }

    private TroubleshootBoard createBoard(boolean anode) {
        TroubleshootBoard board = new TroubleshootBoard(FAMILY_ID);
        board.setSilkscreenTitle("TSJ DIGIT");
        for (String net : new String[] { "VCC", "GND", "SWITCHED", "SEG_A", "SEG_B", "SEG_C",
                "NC_D", "NC_E", "NC_F", "NC_G", "NC_DP" })
            board.addNet(new BoardNet(net));
        board.addComponent(new BoardComponent("J1", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2));
        board.addComponent(new BoardComponent("J2", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2,
            "J2 1/7"));
        board.addComponent(new BoardComponent("DS1", "DISPLAY", PhysicalPackages.SEVEN_SEGMENT_10));
        for (int i = 1; i <= 3; i++)
            board.addComponent(new BoardComponent("R" + i, "RESISTOR", PhysicalPackages.AXIAL_RESISTOR));
        String common = anode ? "VCC" : "GND", drive = anode ? "GND" : "VCC";
        String[] pads = { "J1.1", "VCC", "J1.2", "GND",
            "J2.1", anode ? "SWITCHED" : "VCC", "J2.2", anode ? "GND" : "SWITCHED",
            "DS1.E", "NC_E", "DS1.D", "NC_D", "DS1.COM1", common, "DS1.C", "SEG_C",
            "DS1.DP", "NC_DP", "DS1.B", "SEG_B", "DS1.A", "SEG_A", "DS1.COM2", common,
            "DS1.F", "NC_F", "DS1.G", "NC_G",
            "R1.1", anode ? "SEG_A" : "SWITCHED", "R1.2", anode ? "SWITCHED" : "SEG_A",
            "R2.1", anode ? "SEG_B" : drive, "R2.2", anode ? drive : "SEG_B",
            "R3.1", anode ? "SEG_C" : drive, "R3.2", anode ? drive : "SEG_C" };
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

    /** Connectors at the edge, the resistors grouped, and the display on its own. */
    private static PcbPlacementConstraints placement(TroubleshootBoard board) {
        Vector<PcbPlacementConstraints.Part> parts = new Vector<PcbPlacementConstraints.Part>();
        Vector<String> ids = board.getComponentIds();
        java.util.Collections.sort(ids);
        for (String id : ids) {
            boolean connector = id.startsWith("J");
            boolean display = id.equals("DS1");
            parts.add(new PcbPlacementConstraints.Part(id,
                connector ? "connectors" : display ? "display" : "resistors",
                connector ? "Connectors" : display ? "Display" : "Resistors", "board",
                connector ? PcbPlacementConstraints.Anchor.EDGE : PcbPlacementConstraints.Anchor.NONE, 20));
        }
        return ProceduralPcbLayout.toBottomRoutingConstraints(new PcbPlacementConstraints(parts,
            new Vector<PcbPlacementConstraints.Barrier>()).withConnectedPocketPacking());
    }

    private BoardPhysicalSpecifications createSpecifications(SevenSegmentSpecification display,
            double supplyVoltage, double ohms) {
        BoardPhysicalSpecifications specs = new BoardPhysicalSpecifications();
        specs.addPhysicalDefinition("J1", new BasicPhysicalSpecification("J1_CONNECTOR"),
            new PhysicalNameplate("J1", "Power input connector"), PhysicalPackages.THROUGH_HOLE_CONNECTOR_2);
        specs.addPhysicalDefinition("J2", new BasicPhysicalSpecification("J2_CONNECTOR"),
            new PhysicalNameplate("J2", "1/7 switch connector"), PhysicalPackages.THROUGH_HOLE_CONNECTOR_2);
        specs.addPhysicalDefinition("DS1", display, new PhysicalNameplate("DS1", display.catalogLabel()),
            PhysicalPackages.SEVEN_SEGMENT_10);
        specs.addPowerInputNameplate(new PowerInputNameplate("VIN_INPUT", supplyVoltage));
        for (int i = 1; i <= 3; i++)
            StandardPhysicalDefinitionProviders.RESISTOR.add(specs, new ResistorNameplate("R" + i, ohms, 5));
        return specs;
    }
}
