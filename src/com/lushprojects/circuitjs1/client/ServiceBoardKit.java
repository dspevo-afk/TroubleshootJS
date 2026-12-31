package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * Shared assembly for the small E12 boards: the supply, resistors and lamps a
 * fault can open, a chip with a trace and a detachable lead on every pin, and the
 * physical parts and connections for each of them.
 */
final class ServiceBoardKit {
    final Vector<CircuitElm> elements = new Vector<CircuitElm>();
    final Point vcc = new Point(288, 160), gnd = new Point(1152, 640);
    DCVoltageElm supply;
    SwitchElm powerSwitch;
    WireElm vinInput;
    GroundElm ground;

    /** The board's supply, through its power switch and a small source resistance. */
    void powerInput(double volts) {
        supply = new LimitedDcSupplyElm(160, 320); supply.drag(160, 160);
        supply.maxVoltage = volts;
        powerSwitch = new SwitchElm(160, 160); powerSwitch.drag(240, 160);
        ResistorElm impedance = new ResistorElm(240, 160); impedance.drag(272, 160);
        impedance.setResistance(1);
        vinInput = wire(272, 160, vcc.x, vcc.y);
        ground = new GroundElm(gnd.x, gnd.y); ground.drag(gnd.x, gnd.y + 32);
        add(supply, powerSwitch, impedance, vinInput, ground, wire(160, 320, gnd.x, gnd.y));
    }

    void add(CircuitElm... values) {
        for (CircuitElm value : values) elements.add(value);
    }

    /** Exact endpoints: CircuitJS joins posts by coordinate, so no grid snapping here. */
    static WireElm wire(int x1, int y1, int x2, int y2) {
        WireElm wire = new WireElm(x1, y1);
        wire.x2 = x2; wire.y2 = y2;
        wire.setPoints();
        return wire;
    }

    /** A copper run from a net's anchor point, readable and probeable at that anchor. */
    WireElm copper(Point net, int x, int y) {
        WireElm wire = wire(net.x, net.y, x, y);
        add(wire);
        return wire;
    }

    /** A resistor the fault engine can open, with its own detachable leads. */
    static final class Resistor {
        final String id;
        final double ohms;
        /** Power rating; a position that runs warm needs more than the usual quarter watt. */
        double ratedWatts = ResistorNameplate.DEFAULT_RATED_WATTAGE;
        final ResistorElm element;
        final SwitchElm openSwitch;
        final WireElm lead1, lead2;

        private Resistor(String id, Point from, Point to, double ohms, int x, int y) {
            this.id = id;
            this.ohms = ohms;
            element = new ResistorElm(x, y); element.drag(x + 80, y);
            element.setResistance(ohms);
            openSwitch = new SwitchElm(x + 80, y); openSwitch.drag(x + 112, y);
            lead1 = wire(from.x, from.y, x, y);
            lead2 = wire(x + 112, y, to.x, to.y);
        }
    }

    Resistor resistor(String id, Point from, Point to, double ohms, int x, int y) {
        Resistor result = new Resistor(id, from, to, ohms, x, y);
        add(result.element, result.openSwitch, result.lead1, result.lead2);
        return result;
    }

    /** A silicon diode the fault engine can open, with its own detachable leads. */
    static final class Diode {
        final String id;
        final DiodeElm element;
        final SwitchElm openSwitch;
        /** Anode, then cathode. */
        final WireElm lead1, lead2;

        private Diode(String id, Point anode, Point cathode, int x, int y) {
            this.id = id;
            element = new DiodeElm(x, y); element.drag(x + 80, y);
            element.modelName = "default"; element.setup();
            openSwitch = new SwitchElm(x + 80, y); openSwitch.drag(x + 112, y);
            lead1 = wire(anode.x, anode.y, x, y);
            lead2 = wire(x + 112, y, cathode.x, cathode.y);
        }
    }

    Diode diode(String id, Point anode, Point cathode, int x, int y) {
        Diode result = new Diode(id, anode, cathode, x, y);
        add(result.element, result.openSwitch, result.lead1, result.lead2);
        return result;
    }

    /** Fit a silicon diode as a serviceable part. */
    void install(PhysicalBoardRuntime runtime, BoardPhysicalSpecifications specs,
            GeneratedComponentConnectionBindings connections, BoardSimulationBindings bindings,
            Diode diode, GeneratedFaultBinding fault) {
        String id = diode.id;
        DiodeNameplate spec = StandardPhysicalDefinitionProviders.DIODE.require(specs, id);
        PhysicalDiodePart original = new PhysicalDiodePart(id + "_ORIGINAL", spec,
            new DiodeNameplate(id + "_ORIGINAL", spec.getDisplayName(), spec.getModelName()),
            specs.getNameplate(id), diode.element, fault, false, DiodePartLocation.INSTALLED,
            new PhysicalPartProvenance(PhysicalPartProvenance.GENERATED_ORIGINAL, id));
        PhysicalPartInventory<PhysicalDiodePart> inventory = new PhysicalPartInventory<PhysicalDiodePart>(
            runtime, id + "_REPLACEMENTS", PhysicalDiodePart.class);
        inventory.add(original);
        runtime.registerCapability(new ReplaceableDiodeBoardCapability(
            new DiodeComponentSlot(id, spec, original, diode.lead1, diode.lead2, runtime.createSlot(id)),
            inventory, new DiodeReplacementCatalog(),
            runtime.getCapability(ReplaceableDiodeBoardCapability.ID) == null ?
                ReplaceableDiodeBoardCapability.ID : ReplaceableDiodeBoardCapability.ID + "_" + id));
        for (String pin : new String[] { "A", "K" })
            connections.bind(id, id + "." + pin, bindings.getEndpoint(id + "." + pin),
                original.getTerminalForBoardPad(id + "." + pin), "A".equals(pin) ? diode.lead1 : diode.lead2);
    }

    /** A ceramic capacitor the fault engine can open, with its own detachable leads. */
    static final class Capacitor {
        final String id;
        final CapacitorElm element;
        final SwitchElm openSwitch;
        final WireElm lead1, lead2;

        private Capacitor(String id, Point from, Point to, double farads, int x, int y) {
            this.id = id;
            openSwitch = new SwitchElm(x, y); openSwitch.drag(x + 48, y);
            element = new CapacitorElm(x + 48, y); element.drag(x + 112, y);
            element.setCapacitance(farads);
            lead1 = wire(from.x, from.y, x, y);
            lead2 = wire(x + 112, y, to.x, to.y);
        }
    }

    Capacitor capacitor(String id, Point from, Point to, double farads, int x, int y) {
        Capacitor result = new Capacitor(id, from, to, farads, x, y);
        add(result.openSwitch, result.element, result.lead1, result.lead2);
        return result;
    }

    /** An NPN transistor with a board trace and a detachable lead on each leg. */
    static final class Npn {
        final String id;
        final NTransistorElm element;
        final SwitchElm collectorSwitch;
        /** Base, collector, emitter. */
        final WireElm[] copper = new WireElm[3], leads = new WireElm[3];

        private Npn(String id, Point[] nets, double beta, int x, int y) {
            this.id = id;
            element = new NTransistorElm(x, y); element.drag(x + 80, y);
            element.setBeta(beta);
            Point collector = element.getPost(1);
            collectorSwitch = new SwitchElm(collector.x, collector.y);
            collectorSwitch.drag(collector.x + 32, collector.y);
            for (int pin = 0; pin < 3; pin++) {
                Point post = element.getPost(pin);
                Point pad = new Point(post.x - 48, post.y);
                copper[pin] = wire(nets[pin].x, nets[pin].y, pad.x, pad.y);
                leads[pin] = wire(pad.x, pad.y, post.x, post.y);
            }
        }
    }

    Npn npn(String id, Point base, Point collector, Point emitter, double beta, int x, int y) {
        Npn result = new Npn(id, new Point[] { base, collector, emitter }, beta, x, y);
        add(result.element);
        for (int pin = 0; pin < 3; pin++) add(result.copper[pin], result.leads[pin]);
        return result;
    }

    /** A status LED between two nets, with the isolation switch its open fault uses. */
    static final class Lamp {
        final String id;
        final LedNameplate nameplate;
        final WireElm anodeTrace, anodeLink, cathodeLink;
        final SwitchElm isolation;
        final LEDElm led;

        private Lamp(String id, LedNameplate nameplate, Point anode, Point cathode, int x, int y) {
            this.id = id;
            this.nameplate = nameplate;
            anodeTrace = wire(anode.x, anode.y, x - 48, y - 48);
            anodeLink = wire(x - 48, y - 48, x, y);
            isolation = new SwitchElm(x, y); isolation.drag(x + 32, y);
            led = new LEDElm(x + 32, y); led.drag(x + 96, y);
            led.modelName = nameplate.getModelName(); led.setup();
            led.colorR = nameplate.getRed(); led.colorG = nameplate.getGreen();
            led.colorB = nameplate.getBlue();
            cathodeLink = wire(x + 96, y, cathode.x, cathode.y);
        }
    }

    Lamp lamp(BoardPhysicalSpecifications specs, String id, Point anode, Point cathode, int x, int y) {
        Lamp result = new Lamp(id, StandardPhysicalDefinitionProviders.LED.require(specs, id), anode,
            cathode, x, y);
        add(result.anodeTrace, result.anodeLink, result.isolation, result.led, result.cathodeLink);
        return result;
    }

    /** A chip with a board trace and a detachable lead on each of its pins. */
    static final class Chip {
        final String id;
        final ServiceChipSpecification specification;
        final ServiceChipElm element;
        final String[] pins;
        final Point[] nets;
        final WireElm[] copper, leads;

        private Chip(String id, ServiceChipSpecification specification, ServiceChipElm element,
                String[] pins, Point[] nets) {
            this.id = id;
            this.specification = specification;
            this.element = element;
            this.pins = pins;
            this.nets = nets;
            copper = new WireElm[pins.length];
            leads = new WireElm[pins.length];
        }
    }

    Chip chip(String id, ServiceChipSpecification specification, String[] pins, Point[] nets, int x, int y) {
        ServiceChipElm element = (ServiceChipElm) specification.createBacking(x, y).firstElement();
        Chip chip = new Chip(id, specification, element, pins, nets);
        elements.add(element);
        for (int i = 0; i < pins.length; i++) {
            Point net = nets[i] != null ? nets[i] : new Point(848 + 16 * i, 752);
            Point post = element.getPost(i);
            Point pad = new Point(post.x + 3, post.y + 5);
            chip.copper[i] = wire(net.x, net.y, pad.x, pad.y);
            chip.leads[i] = wire(pad.x, pad.y, post.x, post.y);
            add(chip.copper[i], chip.leads[i]);
        }
        return chip;
    }

    static CircuitPostMeasurementEndpoint post(CircuitElm element, int post) {
        return new CircuitPostMeasurementEndpoint(element, post);
    }

    /** Fit a resistor as a serviceable part, with its pads on the two nets' copper. */
    void install(PhysicalBoardRuntime runtime, BoardPhysicalSpecifications specs,
            GeneratedComponentBindings components, GeneratedComponentConnectionBindings connections,
            BoardSimulationBindings bindings, Resistor resistor, GeneratedFaultBinding fault) {
        String id = resistor.id;
        ResistorSecondaryOpenPath openPath = ResistorSecondaryOpenPath.create(post(resistor.openSwitch, 1));
        elements.add(openPath.getSimulationElement());
        ResistorNameplate spec = StandardPhysicalDefinitionProviders.RESISTOR.require(specs, id);
        PhysicalResistorPart original = new PhysicalResistorPart(id + "_ORIGINAL", spec,
            new ResistorNameplate(id + "_ORIGINAL", resistor.ohms, 5, resistor.ratedWatts),
            specs.getNameplate(id),
            resistor.element, fault, openPath, ResistorPartLocation.INSTALLED,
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
                runtime.createSlot(id)), inventory, ResistorReplacementCatalog.forSpecification(spec), null));
        connections.bind(id, id + ".1", bindings.getEndpoint(id + ".1"), post(resistor.element, 0),
            resistor.lead1);
        connections.bind(id, id + ".2", bindings.getEndpoint(id + ".2"), original.getPublicTerminal(1),
            resistor.lead2);
    }

    /** Fit a capacitor as a serviceable part; its specification says which kind it is. */
    void install(PhysicalBoardRuntime runtime, BoardPhysicalSpecifications specs,
            GeneratedComponentConnectionBindings connections, BoardSimulationBindings bindings,
            Capacitor capacitor, GeneratedFaultBinding fault) {
        String id = capacitor.id;
        CapacitorSpecification spec = StandardPhysicalDefinitionProviders.CAPACITOR.require(specs, id);
        PhysicalCapacitorPart original = new PhysicalCapacitorPart(id + "_ORIGINAL", spec,
            spec.getNameplate().forPhysicalPartId(id + "_ORIGINAL"), capacitor.element, fault,
            CapacitorPartLocation.INSTALLED,
            new PhysicalPartProvenance(PhysicalPartProvenance.GENERATED_ORIGINAL, id));
        PhysicalPartInventory<PhysicalCapacitorPart> inventory =
            new PhysicalPartInventory<PhysicalCapacitorPart>(runtime, id + "_REPLACEMENTS",
                PhysicalCapacitorPart.class);
        inventory.add(original);
        runtime.registerCapability(new ReplaceableCapacitorBoardCapability(
            new CapacitorComponentSlot(id, spec, original, capacitor.lead1, capacitor.lead2,
                runtime.createSlot(id)), inventory,
            new CapacitorReplacementCatalog(spec.getPhysicalPackage()),
            runtime.getCapability(ReplaceableCapacitorBoardCapability.ID) == null ?
                ReplaceableCapacitorBoardCapability.ID :
                ReplaceableCapacitorBoardCapability.ID + "_" + id));
        Vector<String> pins = spec.getPhysicalPackage().getTerminalIds();
        for (int i = 0; i < 2; i++)
            connections.bind(id, id + "." + pins.get(i), bindings.getEndpoint(id + "." + pins.get(i)),
                original.getTerminalForBoardPad(id + "." + pins.get(i)),
                i == 0 ? capacitor.lead1 : capacitor.lead2);
    }

    /** Fit an NPN transistor as a serviceable part. */
    void install(PhysicalBoardRuntime runtime, BoardPhysicalSpecifications specs,
            GeneratedComponentConnectionBindings connections, BoardSimulationBindings bindings, Npn npn,
            GeneratedFaultBinding fault) {
        String id = npn.id;
        NpnSpecification spec = StandardPhysicalDefinitionProviders.NPN.require(specs, id);
        PhysicalNpnPart original = new PhysicalNpnPart(id + "_ORIGINAL", spec,
            new PhysicalNameplate(id + "_ORIGINAL", "Generic NPN transistor", "Part",
                "Generic NPN transistor"), npn.element, fault, NpnPartLocation.INSTALLED,
            new PhysicalPartProvenance(PhysicalPartProvenance.GENERATED_ORIGINAL, id));
        PhysicalPartInventory<PhysicalNpnPart> inventory = new PhysicalPartInventory<PhysicalNpnPart>(
            runtime, id + "_REPLACEMENTS", PhysicalNpnPart.class);
        inventory.add(original);
        runtime.registerCapability(new ReplaceableNpnBoardCapability(
            new NpnComponentSlot(id, spec, original, npn.leads[0], npn.leads[1], npn.leads[2],
                runtime.createSlot(id)), inventory, new NpnReplacementCatalog(),
            runtime.getCapability(ReplaceableNpnBoardCapability.ID) == null ?
                ReplaceableNpnBoardCapability.ID : ReplaceableNpnBoardCapability.ID + "_" + id));
        String[] pins = { "B", "C", "E" };
        for (int pin = 0; pin < pins.length; pin++)
            connections.bind(id, id + "." + pins[pin], bindings.getEndpoint(id + "." + pins[pin]),
                fault == null ? post(npn.element, pin) : fault.getPublicTerminal(npn.element, pin),
                npn.leads[pin]);
    }

    /** Fit an LED as a serviceable part. */
    void install(PhysicalBoardRuntime runtime, BoardPhysicalSpecifications specs,
            GeneratedComponentConnectionBindings connections, BoardSimulationBindings bindings, Lamp lamp,
            GeneratedFaultBinding fault) {
        String id = lamp.id;
        PhysicalLedPart original = new PhysicalLedPart(id + "_ORIGINAL", lamp.nameplate, lamp.nameplate,
            specs.getNameplate(id), lamp.led, false, LedPartLocation.INSTALLED,
            new PhysicalPartProvenance(PhysicalPartProvenance.GENERATED_ORIGINAL, id), fault);
        PhysicalPartInventory<PhysicalLedPart> inventory = new PhysicalPartInventory<PhysicalLedPart>(
            runtime, id + "_REPLACEMENTS", PhysicalLedPart.class);
        inventory.add(original);
        runtime.registerCapability(new ReplaceableLedBoardCapability(
            new LedComponentSlot(id, lamp.nameplate, original, lamp.anodeLink, lamp.cathodeLink,
                runtime.createSlot(id)), inventory, new LedReplacementCatalog(),
            runtime.getCapability(ReplaceableLedBoardCapability.ID) == null ?
                ReplaceableLedBoardCapability.ID : ReplaceableLedBoardCapability.ID + "_" + id));
        connections.bind(id, id + ".A", bindings.getEndpoint(id + ".A"),
            original.getTerminalForBoardPad(id + ".A"), lamp.anodeLink);
        connections.bind(id, id + ".K", bindings.getEndpoint(id + ".K"),
            original.getTerminalForBoardPad(id + ".K"), lamp.cathodeLink);
    }

    /** Fit the chip as one package that owns any fault inside it. */
    void install(PhysicalBoardSlot slot, BoardPhysicalSpecifications specs,
            GeneratedComponentConnectionBindings connections, BoardSimulationBindings bindings, Chip chip,
            GeneratedFaultBinding fault) {
        for (int i = 0; i < chip.pins.length; i++)
            connections.bind(chip.id, chip.id + "." + chip.pins[i],
                bindings.getEndpoint(chip.id + "." + chip.pins[i]), post(chip.element, i), chip.leads[i]);
        Vector<CircuitElm> backing = new Vector<CircuitElm>(); backing.add(chip.element);
        slot.install(new PhysicalServicePart(chip.id + "_ORIGINAL", chip.specification,
            specs.getNameplate(chip.id), chip.specification.physicalPackage(), backing,
            new PhysicalPartProvenance(PhysicalPartProvenance.GENERATED_ORIGINAL, chip.id), fault));
    }

    static FixedPhysicalPart<BasicPhysicalSpecification> connector(String id,
            BoardPhysicalSpecifications specs, BoardSimulationBindings bindings, CircuitElm backing) {
        return PhysicalFoundationPartFactory.fromBoardBindings(id,
            (BasicPhysicalSpecification) specs.getSpecification(id), specs.getNameplate(id),
            PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, bindings, backing,
            new PhysicalPartProvenance(PhysicalPartProvenance.FIXED_GENERATED, id));
    }

    static void connectorSpec(BoardPhysicalSpecifications specs, String id, String label) {
        specs.addPhysicalDefinition(id, new BasicPhysicalSpecification(id + "_CONNECTOR"),
            new PhysicalNameplate(id, label), PhysicalPackages.THROUGH_HOLE_CONNECTOR_2);
    }

    static void chipSpec(BoardPhysicalSpecifications specs, String id, ServiceChipSpecification chip) {
        specs.addPhysicalDefinition(id, chip, new PhysicalNameplate(id, chip.partName()),
            chip.physicalPackage());
    }

    static void ledSpec(BoardPhysicalSpecifications specs, String id) {
        // Red is the only LED the replacement catalog stocks.
        StandardPhysicalDefinitionProviders.LED.add(specs,
            new LedNameplate(id, "Generic red LED", "default-led", 1, 0, 0));
    }

    static void resistorSpec(BoardPhysicalSpecifications specs, String id, double ohms) {
        StandardPhysicalDefinitionProviders.RESISTOR.add(specs, new ResistorNameplate(id, ohms, 5));
    }

    /**
     * The board's parts and nets. Connectors sit at the edge and every other part
     * may go anywhere. Pads are pad id and net id in turn.
     */
    static TroubleshootBoard board(String family, String title, String[] nets, Object[][] parts,
            String[] pads) {
        return board(family, title, nets, parts, pads, null);
    }

    /** As above, with the placement group of any part that should not take the usual one. */
    static TroubleshootBoard board(String family, String title, String[] nets, Object[][] parts,
            String[] pads, java.util.Map<String, String> groups) {
        return board(family, title, nets, parts, pads, groups, new Vector<ExternalBoardPowerInput>());
    }

    /** As above, for a board that takes power at more than one connector. */
    static TroubleshootBoard board(String family, String title, String[] nets, Object[][] parts,
            String[] pads, java.util.Map<String, String> groups,
            Vector<ExternalBoardPowerInput> morePower) {
        TroubleshootBoard board = new TroubleshootBoard(family);
        board.setSilkscreenTitle(title);
        for (String net : nets) board.addNet(new BoardNet(net));
        for (Object[] part : parts) {
            String id = (String) part[0], type = (String) part[1];
            PhysicalPackage physical = (PhysicalPackage) part[2];
            board.addComponent(part.length > 3 ? new BoardComponent(id, type, physical, (String) part[3]) :
                new BoardComponent(id, type, physical));
        }
        for (int i = 0; i < pads.length; i += 2) {
            int dot = pads[i].indexOf('.');
            board.addPad(new BoardPad(pads[i], pads[i].substring(0, dot), pads[i].substring(dot + 1),
                pads[i + 1]));
        }
        board.addPowerInput(new ExternalBoardPowerInput("VIN_INPUT", "J1.1", "J1.2", "VCC", "GND"));
        for (ExternalBoardPowerInput input : morePower) board.addPowerInput(input);
        board.validate();
        Vector<PcbPlacementConstraints.Part> placed = new Vector<PcbPlacementConstraints.Part>();
        Vector<String> ids = board.getComponentIds();
        java.util.Collections.sort(ids);
        for (String id : ids) {
            // The group's name is what the player reads beside a part, as in "Chip / U1".
            boolean connector = id.startsWith("J"), chip = id.startsWith("U"), lamp = id.startsWith("LED");
            String group = connector ? "Connectors" : chip ? "Chip" : lamp ? "Lamps" :
                id.startsWith("K") ? "Relays" : id.startsWith("D") ? "Diodes" :
                "NPN".equals(board.getComponent(id).getType()) ? "Transistors" :
                id.startsWith("Q") ? "Switches" : "Passives";
            if (groups != null && groups.containsKey(id)) group = groups.get(id);
            placed.add(new PcbPlacementConstraints.Part(id, group.toLowerCase(), group, "board",
                connector ? PcbPlacementConstraints.Anchor.EDGE : PcbPlacementConstraints.Anchor.NONE, 20));
        }
        board.setPlacementConstraints(ProceduralPcbLayout.toBottomRoutingConstraints(
            new PcbPlacementConstraints(placed, new Vector<PcbPlacementConstraints.Barrier>())
                .withConnectedPocketPacking()));
        return board;
    }
}
