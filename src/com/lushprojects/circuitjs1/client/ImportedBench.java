package com.lushprojects.circuitjs1.client;

import java.util.HashMap;
import java.util.Vector;

/**
 * The CircuitJS elements of an imported design, wired from the design's nets. The board is
 * built from these, and the same elements are solved on their own to check the design.
 */
final class ImportedBench {
    /**
     * A circuit with a capacitor is stepped this finely, read this soon after switch-on and again
     * once it must have settled, and given this long to lose its charge with the power off.
     */
    static final double STEP_SECONDS = .0001, EARLY_SECONDS = .05, LATE_SECONDS = .5,
        DISCHARGE_SECONDS = 1;
    /** Long enough for a relay to pull in or drop out. */
    static final double SETTLE_SECONDS = .05;
    private static final double DISCHARGE_SLICE_SECONDS = .05, DRAINED_VOLTS = .05;

    final ImportedDesign design;
    final ServiceBoardKit kit = new ServiceBoardKit();
    final HashMap<String, ServiceBoardKit.Resistor> resistors =
        new HashMap<String, ServiceBoardKit.Resistor>();
    final HashMap<String, ServiceBoardKit.Lamp> lamps = new HashMap<String, ServiceBoardKit.Lamp>();
    final HashMap<String, ServiceBoardKit.Diode> diodes = new HashMap<String, ServiceBoardKit.Diode>();
    final HashMap<String, ServiceBoardKit.Npn> transistors =
        new HashMap<String, ServiceBoardKit.Npn>();
    final HashMap<String, ServiceBoardKit.Capacitor> capacitors =
        new HashMap<String, ServiceBoardKit.Capacitor>();
    /** The resistance across each diode and capacitor that drops to nearly nothing if it shorts. */
    final HashMap<String, ResistorElm> bridges = new HashMap<String, ResistorElm>();
    /** The one chip, or null, with the copper and the detachable lead on each of its pins. */
    PoweredDualChipElm chip;
    WireElm[] chipCopper, chipLeads;
    /** Each relay, with the copper and the detachable lead on each terminal, in package order. */
    final HashMap<String, ServiceRelayElm> relays = new HashMap<String, ServiceRelayElm>();
    final HashMap<String, WireElm[]> relayCopper = new HashMap<String, WireElm[]>(),
        relayLeads = new HashMap<String, WireElm[]>();
    /** The second source, its switch and the wire it arrives on; null without one. */
    LimitedDcSupplyElm secondSupply;
    SwitchElm secondSwitch;
    WireElm secondInput;
    /** Off-board parts, in the design's order. */
    final Vector<SwitchElm> switches = new Vector<SwitchElm>();
    final Vector<ResistorElm> loads = new Vector<ResistorElm>();
    private final HashMap<String, Point> anchors = new HashMap<String, Point>();
    /** A piece of copper on each signal net, where its pads are read. */
    final HashMap<String, WireElm> copper = new HashMap<String, WireElm>();

    static BoardPhysicalSpecifications specifications(ImportedDesign design) {
        BoardPhysicalSpecifications specs = new BoardPhysicalSpecifications();
        ServiceBoardKit.connectorSpec(specs, "J1", "Power input connector");
        for (ImportedCircuit.Element part : design.switches)
            ServiceBoardKit.connectorSpec(specs, design.connector(part), "Switch " + part.id + " connector");
        for (ImportedCircuit.Element part : design.loads)
            ServiceBoardKit.connectorSpec(specs, design.connector(part),
                "Outside load connector: " + (long) part.value + " ohm");
        if (design.secondSupply != null) {
            ServiceBoardKit.connectorSpec(specs, design.secondConnector(), "Second power connector");
            specs.addPowerInputNameplate(new PowerInputNameplate("VIN2_INPUT", design.secondVolts));
        }
        for (ImportedCircuit.Element part : design.relays) {
            RelaySpecification relay = new RelaySpecification(part.value);
            specs.addPhysicalDefinition(part.id, relay, new PhysicalNameplate(part.id, relay.label()),
                PhysicalPackages.RELAY_SPDT);
        }
        for (ImportedCircuit.Element part : design.resistors)
            ServiceBoardKit.resistorSpec(specs, part.id, part.value);
        for (ImportedCircuit.Element part : design.leds) ServiceBoardKit.ledSpec(specs, part.id);
        for (ImportedCircuit.Element part : design.diodes)
            StandardPhysicalDefinitionProviders.DIODE.add(specs,
                new DiodeNameplate(part.id, "Generic silicon diode", "default"));
        for (ImportedCircuit.Element part : design.transistors)
            StandardPhysicalDefinitionProviders.NPN.add(specs, new NpnSpecification(part.id, 100));
        for (ImportedCircuit.Element part : design.capacitors)
            StandardPhysicalDefinitionProviders.CAPACITOR.add(specs, new CapacitorSpecification(part.id,
                part.value, 20, capacitorVolts(design, part), part.polarized ?
                    PhysicalPackages.RADIAL_ELECTROLYTIC_CAPACITOR :
                    PhysicalPackages.RADIAL_CERAMIC_CAPACITOR,
                new CapacitorNameplate(part.polarized ? "Electrolytic capacitor" : "Ceramic capacitor",
                    marking(design, part))));
        if (design.hasChip())
            specs.addPhysicalDefinition("U1", design.chipSpecification(),
                new PhysicalNameplate("U1", design.chipSpecification().partName()),
                design.chipSpecification().physicalPackage());
        specs.addPowerInputNameplate(new PowerInputNameplate("VIN_INPUT", design.volts));
        return specs;
    }

    /** The smallest standard rating that covers the supplies, at least the usual one for its kind. */
    private static int capacitorVolts(ImportedDesign design, ImportedCircuit.Element part) {
        double supply = design.volts + design.secondVolts;
        int usual = part.polarized ? 16 : 25;
        for (int volts : new int[] { 16, 25, 35, 50 })
            if (volts >= usual && volts >= supply) return volts;
        return 63;
    }

    private static String marking(ImportedDesign design, ImportedCircuit.Element part) {
        long nanofarads = Math.round(part.value * 1e9);
        String size = nanofarads >= 1000 ? (nanofarads / 1000) + " uF" : nanofarads + " nF";
        return size + " " + capacitorVolts(design, part) + " V";
    }

    ImportedBench(ImportedDesign design, BoardPhysicalSpecifications specs) {
        this.design = design;
        kit.powerInput(design.volts);
        anchors.put("VCC", kit.vcc);
        anchors.put("GND", kit.gnd);
        Vector<String> inner = design.innerNets();
        for (int i = 0; i < inner.size(); i++) {
            Point anchor = new Point(400 + 80 * i, 96);
            anchors.put(inner.get(i), anchor);
            copper.put(inner.get(i), kit.copper(anchor, anchor.x, anchor.y - 32));
        }
        for (int i = 0; i < design.resistors.size(); i++) {
            ImportedCircuit.Element part = design.resistors.get(i);
            resistors.put(part.id, kit.resistor(part.id, anchor(part, 0), anchor(part, 1), part.value,
                320, 400 + 80 * i));
        }
        // An LED conducts from its first post to its second.
        for (int i = 0; i < design.leds.size(); i++) {
            ImportedCircuit.Element part = design.leds.get(i);
            lamps.put(part.id, kit.lamp(specs, part.id, anchor(part, 0), anchor(part, 1), 1200,
                224 + 128 * i));
        }
        for (int i = 0; i < design.diodes.size(); i++) {
            ImportedCircuit.Element part = design.diodes.get(i);
            ServiceBoardKit.Diode diode = kit.diode(part.id, anchor(part, 0), anchor(part, 1),
                640, 400 + 80 * i);
            diodes.put(part.id, diode);
            across(part.id, diode.element);
        }
        for (int i = 0; i < design.capacitors.size(); i++) {
            ImportedCircuit.Element part = design.capacitors.get(i);
            ServiceBoardKit.Capacitor capacitor = kit.capacitor(part.id, anchor(part, 0),
                anchor(part, 1), part.value, 800, 400 + 80 * i);
            // The board starts with no charge, whatever was saved in the pasted text.
            capacitor.element.initialVoltage = 0;
            capacitor.element.reset();
            capacitors.put(part.id, capacitor);
            across(part.id, capacitor.element);
        }
        for (int i = 0; i < design.transistors.size(); i++) {
            ImportedCircuit.Element part = design.transistors.get(i);
            ServiceBoardKit.Npn npn = kit.npn(part.id, anchor(part, 0), anchor(part, 1),
                anchor(part, 2), 100, 976, 448 + 96 * i);
            transistors.put(part.id, npn);
            // The collector's break sits in series from the start, so the checker can open it.
            Point beyond = npn.collectorSwitch.getPost(1);
            npn.leads[1].x2 = beyond.x;
            npn.leads[1].y2 = beyond.y;
            npn.leads[1].setPoints();
            kit.add(npn.collectorSwitch);
        }
        if (design.hasChip()) chip();
        for (ImportedCircuit.Element part : design.relays) relay(part);
        if (design.secondSupply != null) secondInput();
        int column = 480;
        for (ImportedCircuit.Element part : design.switches) {
            SwitchElm element = new ContactSwitchElm(column, 304); element.drag(column, 368);
            element.position = part.closed ? 0 : 1;
            switches.add(element);
            connect(part, element, column);
            column += 96;
        }
        for (ImportedCircuit.Element part : design.loads) {
            ResistorElm element = new ResistorElm(column, 304); element.drag(column, 368);
            element.setResistance(part.value);
            loads.add(element);
            connect(part, element, column);
            column += 96;
        }
    }

    private void chip() {
        chip = new PoweredDualChipElm(1376, 400, design.chipKind());
        kit.add(chip);
        String[] nets = design.chipNets();
        chipCopper = new WireElm[nets.length];
        chipLeads = new WireElm[nets.length];
        for (int i = 0; i < nets.length; i++) {
            Point anchor = ImportedDesign.UNUSED_NET.equals(nets[i]) ? new Point(1376, 752) :
                anchors.get(nets[i]);
            Point post = chip.getPost(i);
            Point pad = new Point(post.x + 3, post.y + 5);
            chipCopper[i] = ServiceBoardKit.wire(anchor.x, anchor.y, pad.x, pad.y);
            chipLeads[i] = ServiceBoardKit.wire(pad.x, pad.y, post.x, post.y);
            kit.add(chipCopper[i], chipLeads[i]);
        }
    }

    private void relay(ImportedCircuit.Element part) {
        ServiceRelayElm element = new RelaySpecification(part.value).create(1536, 560);
        kit.add(element);
        relays.put(part.id, element);
        WireElm[] copper = new WireElm[RelaySpecification.POSTS.length];
        WireElm[] leads = new WireElm[RelaySpecification.POSTS.length];
        for (int i = 0; i < copper.length; i++) {
            Point anchor = anchor(part, RelaySpecification.POSTS[i]);
            Point post = element.getPost(RelaySpecification.POSTS[i]);
            Point pad = new Point(post.x + 3, post.y + 5);
            copper[i] = ServiceBoardKit.wire(anchor.x, anchor.y, pad.x, pad.y);
            leads[i] = ServiceBoardKit.wire(pad.x, pad.y, post.x, post.y);
            kit.add(copper[i], leads[i]);
        }
        relayCopper.put(part.id, copper);
        relayLeads.put(part.id, leads);
    }

    /** A second source with its own switch; it returns to ground or to a return of its own. */
    private void secondInput() {
        secondSupply = new LimitedDcSupplyElm(1760, 320);
        secondSupply.drag(1760, 160);
        secondSupply.maxVoltage = design.secondVolts;
        secondSwitch = new SwitchElm(1760, 160);
        secondSwitch.drag(1840, 160);
        ResistorElm impedance = new ResistorElm(1840, 160);
        impedance.drag(1872, 160);
        impedance.setResistance(1);
        Point positive = anchors.get("VCC2"), negative = anchors.get(design.isolated ? "GND2" : "GND");
        secondInput = ServiceBoardKit.wire(1872, 160, positive.x, positive.y);
        kit.add(secondSupply, secondSwitch, impedance, secondInput,
            ServiceBoardKit.wire(1760, 320, negative.x, negative.y));
    }

    /** The switch of every source, the board's own first. */
    SwitchElm[] powers() {
        return secondSwitch == null ? new SwitchElm[] { kit.powerSwitch } :
            new SwitchElm[] { kit.powerSwitch, secondSwitch };
    }

    Point anchor(String net) { return anchors.get(net); }

    /** Volts on a signal net, or on the supply or ground. */
    double netVolts(String net) {
        if ("GND".equals(net)) return 0;
        return "VCC".equals(net) ? kit.vinInput.volts[0] : copper.get(net).volts[0];
    }

    private void across(String id, CircuitElm element) {
        Point first = element.getPost(0), second = element.getPost(1);
        ResistorElm bridge = new ResistorElm(first.x, first.y);
        bridge.drag(second.x, second.y);
        bridge.setResistance(ResistiveShortFaultEffect.SOUND_OHMS);
        bridges.put(id, bridge);
        kit.add(bridge);
    }

    private void connect(ImportedCircuit.Element part, CircuitElm element, int column) {
        Point first = anchor(part, 0), second = anchor(part, 1);
        kit.add(ServiceBoardKit.wire(first.x, first.y, column, 304),
            ServiceBoardKit.wire(second.x, second.y, column, 368), element);
    }

    private Point anchor(ImportedCircuit.Element part, int post) {
        return anchors.get(design.net(part, post));
    }

    void setState(int state) {
        for (int i = 0; i < switches.size(); i++)
            // A CircuitJS switch conducts in position 0.
            switches.get(i).position = design.closed(state, i) ? 0 : 1;
    }

    /** Volts across an outside load. */
    double loadVolts(int index) {
        ResistorElm load = loads.get(index);
        return Math.abs(load.volts[0] - load.volts[1]);
    }

    /** Re-reads the graph after a switch has moved. */
    static void analyze(CirSim sim) {
        if (sim.cv == null) {
            // A simulator without a canvas has nothing to schedule a repaint on.
            sim.solverExecutor.invalidate();
            sim.analyzeFlag = true;
        } else sim.needAnalyze();
        sim.analyzeCircuit();
    }

    /** Runs with the board's sources switched off until every capacitor is empty, or time is up. */
    static void discharge(CirSim sim, SwitchElm[] powers, Vector<CircuitElm> elements) {
        for (SwitchElm power : powers) power.position = 1;
        analyze(sim);
        for (int i = 0; i < Math.round(DISCHARGE_SECONDS / DISCHARGE_SLICE_SECONDS); i++) {
            sim.solverExecutor.advanceFor(DISCHARGE_SLICE_SECONDS);
            boolean drained = true;
            for (CircuitElm element : elements)
                if (element instanceof CapacitorElm)
                    drained &= Math.abs(element.getVoltageDiff()) <= DRAINED_VOLTS;
            if (drained) return;
        }
    }

    static void useFineSteps(CirSim sim) { sim.timeStep = sim.maxTimeStep = STEP_SECONDS; }

    /** Takes the power away and gives it back, so that anything holding itself in lets go. */
    static void powerUp(CirSim sim, ImportedDesign design, SwitchElm[] powers) {
        for (SwitchElm power : powers) power.position = 1;
        settle(sim, design);
        for (SwitchElm power : powers) power.position = 0;
    }

    /** Solves the board as it stands now, running time if anything on it takes time. */
    static void settle(CirSim sim, ImportedDesign design) {
        if (design.dynamic()) useFineSteps(sim);
        analyze(sim);
        if (design.dynamic()) sim.solverExecutor.advanceFor(SETTLE_SECONDS);
        else sim.solverExecutor.advanceSteps(20);
    }

    /** One value for each output, read from the solved circuit as it stands. */
    interface Reading { double[] outputs(); }

    /**
     * The outputs with the switches where they are: just after switch-on, then settled. Without a
     * capacitor the two are the same. With one, the board is emptied and switched on again, and is
     * left powered; the caller puts the source switches back.
     */
    static double[][] observe(CirSim sim, ImportedDesign design, boolean fromPowerUp,
            SwitchElm[] powers, Vector<CircuitElm> elements, Reading reading) {
        if (!fromPowerUp) {
            settle(sim, design);
            double[] settled = reading.outputs();
            return new double[][] { settled, settled };
        }
        useFineSteps(sim);
        discharge(sim, powers, elements);
        for (SwitchElm power : powers) power.position = 0;
        analyze(sim);
        sim.solverExecutor.advanceFor(EARLY_SECONDS);
        double[] early = reading.outputs();
        sim.solverExecutor.advanceFor(LATE_SECONDS - EARLY_SECONDS);
        return new double[][] { early, reading.outputs() };
    }
}
