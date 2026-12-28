package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * E10 counter family: one half of a 74HC393 counts presses of the button on J2,
 * which drives its clock against pull-down R1, and lamps on its two lowest bits
 * show the count from zero to three. C1 holds the reset pin high while power
 * comes up, R2 then pulls it low, and the button on J3 raises it to clear the
 * count. The other counter's clock and reset are tied to ground.
 */
final class ButtonCounterGenerator {
    static final String FAMILY_ID = "PUSH_COUNTER";
    static final String VARIANT = "HC393_PRESS_COUNT";
    static final double OPEN_OHMS = 1e9, BUTTON_OHMS = 10, RESET_OHMS = 50;
    static final double RESET_FARADS = 100e-9;
    private static final double[] SUPPLY_VOLTAGES = { 3.3, 5 };
    private static final double[] LED_RESISTORS = { 330, 680 };
    private static final double PULL = 10000;
    private static final String[] TERMINALS = { "1CP", "1MR", "1Q0", "1Q1", "1Q2", "1Q3", "GND",
        "2Q3", "2Q2", "2Q1", "2Q0", "2MR", "2CP", "VCC" };
    /** Outputs nothing on this board uses; each has its own unconnected pad. */
    private static final String[] UNUSED = { "1Q2", "1Q3", "2Q3", "2Q2", "2Q1", "2Q0" };

    GeneratedBoardInstance generate(long seed) { return generate(seed, null); }

    GeneratedBoardInstance generateForHypothesis(long seed, String hypothesisKey) {
        if (hypothesisKey == null || hypothesisKey.length() == 0)
            throw new IllegalArgumentException("Missing button counter hypothesis");
        return generate(seed, hypothesisKey);
    }

    private GeneratedBoardInstance generate(long seed, String hypothesisKey) {
        int index = (int) (seed & 1L);
        double supplyVoltage = SUPPLY_VOLTAGES[index];
        TroubleshootBoard board = createBoard();
        BoardPhysicalSpecifications specs = createSpecifications(supplyVoltage, LED_RESISTORS[index]);
        Vector<CircuitElm> elements = new Vector<CircuitElm>();

        // Net anchor points, kept clear of every chip post.
        Point vcc = new Point(288, 160), gnd = new Point(1152, 640);
        Point clock = new Point(480, 96), reset = new Point(560, 240);
        Point q0 = new Point(928, 96), q1 = new Point(1008, 96);
        Point lamp1Net = new Point(704, 240), lamp2Net = new Point(784, 240);

        DCVoltageElm supply = new LimitedDcSupplyElm(160, 320); supply.drag(160, 160);
        supply.maxVoltage = supplyVoltage;
        SwitchElm powerSwitch = new SwitchElm(160, 160); powerSwitch.drag(240, 160);
        ResistorElm sourceImpedance = new ResistorElm(240, 160); sourceImpedance.drag(272, 160);
        sourceImpedance.setResistance(1);
        WireElm vinInput = wire(272, 160, vcc.x, vcc.y);
        GroundElm ground = new GroundElm(gnd.x, gnd.y); ground.drag(gnd.x, gnd.y + 32);
        WireElm supplyReturn = wire(160, 320, gnd.x, gnd.y);
        add(elements, supply, powerSwitch, sourceImpedance, vinInput, ground, supplyReturn);

        Point[] nets = new Point[TERMINALS.length];
        nets[0] = clock; nets[1] = reset; nets[2] = q0; nets[3] = q1;
        nets[6] = gnd; nets[11] = gnd; nets[12] = gnd; nets[13] = vcc;
        for (int i = 0; i < nets.length; i++)
            if (nets[i] == null) nets[i] = new Point(848 + 16 * i, 752);
        Chip u1 = new Chip(elements, "U1", 896, 400, nets);

        Faultable r2 = new Faultable(elements, "R2", reset, gnd, PULL, 320, 400);
        Faultable r3 = new Faultable(elements, "R3", q0, lamp1Net, LED_RESISTORS[index], 320, 480);
        Faultable r4 = new Faultable(elements, "R4", q1, lamp2Net, LED_RESISTORS[index], 320, 560);
        ResistorElm r1 = new ResistorElm(320, 32); r1.drag(400, 32);
        r1.setResistance(PULL);
        add(elements, r1, wire(clock.x, clock.y, 320, 32), wire(400, 32, gnd.x, gnd.y));

        // C1 from supply to reset, with private open and short elements.
        WireElm c1Positive = wire(vcc.x, vcc.y, 672, 160);
        SwitchElm c1OpenSwitch = new SwitchElm(672, 160); c1OpenSwitch.drag(720, 160);
        CapacitorElm c1 = new CapacitorElm(720, 160); c1.drag(720, 224);
        c1.setCapacitance(RESET_FARADS);
        WireElm c1Negative = wire(720, 224, reset.x, reset.y);
        ResistorElm c1ShortResistor = new ResistorElm(720, 160); c1ShortResistor.drag(720, 224);
        add(elements, c1Positive, c1OpenSwitch, c1, c1Negative, c1ShortResistor);

        LedNameplate led1Nameplate = StandardPhysicalDefinitionProviders.LED.require(specs, "LED1");
        LedNameplate led2Nameplate = StandardPhysicalDefinitionProviders.LED.require(specs, "LED2");
        Lamp lamp1 = new Lamp(elements, led1Nameplate, lamp1Net, gnd, 1120, 224);
        Lamp lamp2 = new Lamp(elements, led2Nameplate, lamp2Net, gnd, 1120, 336);

        // J2 and J3 carry the two off-board push buttons, modelled as contact resistances.
        ResistorElm button = new ResistorElm(480, 304); button.drag(480, 368);
        ResistorElm resetButton = new ResistorElm(544, 304); resetButton.drag(544, 368);
        button.setResistance(OPEN_OHMS);
        resetButton.setResistance(OPEN_OHMS);
        add(elements, wire(vcc.x, vcc.y, 480, 304), wire(clock.x, clock.y, 480, 368), button,
            wire(vcc.x, vcc.y, 544, 304), wire(reset.x, reset.y, 544, 368), resetButton);

        GeneratedComponentBindings components = new GeneratedComponentBindings(board);
        components.bindComponent("U1", u1.element);
        components.bindComponent("R1", r1);
        components.bindComponent("R2", r2.resistor);
        components.bindComponent("R3", r3.resistor);
        components.bindComponent("R4", r4.resistor);
        components.bindComponent("C1", c1);
        components.bindComponent("LED1", lamp1.led);
        components.bindComponent("LED2", lamp2.led);
        GeneratedComponentOperationalStates operational = new GeneratedComponentOperationalStates();
        operational.bindLed("LED1", lamp1.led);
        operational.bindLed("LED2", lamp2.led);

        Vector<GeneratedFaultCandidate> faults = new Vector<GeneratedFaultCandidate>();
        for (Faultable resistor : new Faultable[] { r2, r3, r4 })
            faults.add(GeneratedFaultEngine.resistorOpen("COUNTER_" + resistor.id + "_OPEN", FAMILY_ID,
                seed, resistor.id, resistor.openSwitch));
        faults.add(GeneratedFaultEngine.capacitorShuntShort("COUNTER_C1_SHORT", FAMILY_ID, seed, "C1",
            c1ShortResistor, c1OpenSwitch));
        faults.add(GeneratedFaultEngine.ledOpen("COUNTER_LED1_OPEN", FAMILY_ID, seed, "LED1",
            lamp1.isolation));
        faults.add(GeneratedFaultEngine.ledOpen("COUNTER_LED2_OPEN", FAMILY_ID, seed, "LED2",
            lamp2.isolation));
        // Outputs 0 and 1 are 1Q0 and 1Q1, the two this board uses.
        for (int bit = 0; bit < 2; bit++)
            faults.add(GeneratedFaultEngine.chipOutputOpen("COUNTER_U1_1Q" + bit + "_OPEN", FAMILY_ID,
                seed, "U1", u1.element, bit));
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
        bindings.bindPad("J2.1", new CircuitPostMeasurementEndpoint(button, 0));
        bindings.bindPad("J2.2", new CircuitPostMeasurementEndpoint(button, 1));
        bindings.bindPad("J3.1", new CircuitPostMeasurementEndpoint(resetButton, 0));
        bindings.bindPad("J3.2", new CircuitPostMeasurementEndpoint(resetButton, 1));
        for (int i = 0; i < TERMINALS.length; i++)
            bindings.bindPad("U1." + TERMINALS[i], new CircuitPostMeasurementEndpoint(u1.copper[i], 1));
        bindings.bindPad("R1.1", new CircuitPostMeasurementEndpoint(r1, 0));
        bindings.bindPad("R1.2", new CircuitPostMeasurementEndpoint(r1, 1));
        bindings.bindPad("R2.1", new CircuitPostMeasurementEndpoint(u1.copper[1], 0));
        bindings.bindPad("R2.2", new CircuitPostMeasurementEndpoint(ground, 0));
        bindings.bindPad("R3.1", new CircuitPostMeasurementEndpoint(u1.copper[2], 0));
        bindings.bindPad("R3.2", new CircuitPostMeasurementEndpoint(lamp1.anodeTrace, 0));
        bindings.bindPad("R4.1", new CircuitPostMeasurementEndpoint(u1.copper[3], 0));
        bindings.bindPad("R4.2", new CircuitPostMeasurementEndpoint(lamp2.anodeTrace, 0));
        bindings.bindPad("C1.1", new CircuitPostMeasurementEndpoint(vinInput, 1));
        bindings.bindPad("C1.2", new CircuitPostMeasurementEndpoint(u1.copper[1], 0));
        bindings.bindPad("LED1.A", new CircuitPostMeasurementEndpoint(lamp1.anodeTrace, 1));
        bindings.bindPad("LED1.K", new CircuitPostMeasurementEndpoint(ground, 0));
        bindings.bindPad("LED2.A", new CircuitPostMeasurementEndpoint(lamp2.anodeTrace, 1));
        bindings.bindPad("LED2.K", new CircuitPostMeasurementEndpoint(ground, 0));

        PhysicalBoardRuntime runtime = new PhysicalBoardRuntime(board);
        PhysicalBoardSlot j1Slot = runtime.createSlot("J1");
        PhysicalBoardSlot j2Slot = runtime.createSlot("J2");
        PhysicalBoardSlot j3Slot = runtime.createSlot("J3");
        PhysicalBoardSlot u1Slot = runtime.createSlot("U1");
        PhysicalBoardSlot c1Slot = runtime.createSlot("C1");
        GeneratedComponentConnectionBindings connections = new GeneratedComponentConnectionBindings(board);
        for (Faultable resistor : new Faultable[] { r2, r3, r4 }) {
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

        CapacitorSpecification c1Spec = StandardPhysicalDefinitionProviders.CAPACITOR.require(specs, "C1");
        PhysicalCapacitorPart originalC1 = new PhysicalCapacitorPart("C1_ORIGINAL", c1Spec,
            c1Spec.getNameplate().forPhysicalPartId("C1_ORIGINAL"), c1,
            "C1".equals(fault.getTargetComponentId()) ? faultBinding : null,
            CapacitorPartLocation.INSTALLED,
            new PhysicalPartProvenance(PhysicalPartProvenance.GENERATED_ORIGINAL, "C1"));
        PhysicalPartInventory<PhysicalCapacitorPart> c1Inventory =
            new PhysicalPartInventory<PhysicalCapacitorPart>(runtime, "C1_REPLACEMENTS",
                PhysicalCapacitorPart.class);
        c1Inventory.add(originalC1);
        runtime.registerCapability(new ReplaceableCapacitorBoardCapability(
            new CapacitorComponentSlot("C1", c1Spec, originalC1, c1Positive, c1Negative, c1Slot),
            c1Inventory, new CapacitorReplacementCatalog(PhysicalPackages.RADIAL_CERAMIC_CAPACITOR)));
        for (String pad : new String[] { "C1.1", "C1.2" })
            connections.bind("C1", pad, bindings.getEndpoint(pad), originalC1.getTerminalForBoardPad(pad),
                "C1.1".equals(pad) ? c1Positive : c1Negative);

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
        for (int i = 0; i < TERMINALS.length; i++)
            connections.bind("U1", "U1." + TERMINALS[i], bindings.getEndpoint("U1." + TERMINALS[i]),
                new CircuitPostMeasurementEndpoint(u1.element, i), u1.leads[i]);

        j1Slot.install(fixed("J1", specs, bindings, vinInput));
        j2Slot.install(fixed("J2", specs, bindings, button));
        j3Slot.install(fixed("J3", specs, bindings, resetButton));
        Vector<CircuitElm> u1Backing = new Vector<CircuitElm>(); u1Backing.add(u1.element);
        u1Slot.install(new PhysicalServicePart("U1_ORIGINAL", PoweredChipSpecification.HC393,
            specs.getNameplate("U1"), PhysicalPackages.COUNTER_DIP_14, u1Backing,
            new PhysicalPartProvenance(PhysicalPartProvenance.GENERATED_ORIGINAL, "U1"),
            "U1".equals(fault.getTargetComponentId()) ? faultBinding : null));
        runtime.createSlot("R1").install(PhysicalFoundationPartFactory.fromBoardBindings("R1",
            StandardPhysicalDefinitionProviders.RESISTOR.require(specs, "R1"), specs.getNameplate("R1"),
            PhysicalPackages.AXIAL_RESISTOR, bindings, r1,
            new PhysicalPartProvenance(PhysicalPartProvenance.FIXED_GENERATED, "R1")));

        GeneratedExternalPowerBindings power = new GeneratedExternalPowerBindings(board);
        Vector<CircuitElm> powerElements = new Vector<CircuitElm>();
        powerElements.add(supply); powerElements.add(powerSwitch);
        power.bindPowerInput("VIN_INPUT", new ExternalPowerSimulationBinding(powerElements,
            new SwitchExternalPowerControl(powerSwitch)));

        runtime.registerCapability(new StoredEnergyMeasurementReadinessCapability(runtime, bindings));
        GeneratedChallengeBehaviorContract behavior = new GeneratedChallengeBehaviorAdapter(
            new ButtonCounterGeneratedBoardValidator(), new ButtonCounterFaultValidator(),
            new ButtonCounterRepairValidator());
        connections.declareConnectorHarness("J1", vinInput, 1, supply, 0);
        connections.declareConnectorHarness("J2", button, 0, button, 1);
        connections.declareConnectorHarness("J3", resetButton, 0, resetButton, 1);
        return new GeneratedBoardInstance(board, elements, seed, FAMILY_ID, VARIANT,
            "Generated button counter board, seed " + seed + ", " + supplyVoltage + " V",
            components, power, connections, behavior,
            ProceduralPcbLayout.generate(board, seed, FAMILY_ID), specs, faultBinding, operational,
            new GeneratedChallengeDefinition("PUSH_COUNTER_HC393", FAMILY_ID, VARIANT, seed,
                GeneratedScenarioLibrary.buttonCounter(),
                "Repair verified. The lamps count the presses and reset clears them.",
                fault, faultBinding, behavior),
            new ButtonCounterFamilyState(button, resetButton), runtime, null, false, faults, null,
            new ButtonCounterDiagnosticProvider(seed));
    }

    /** The counter with a board trace and a detachable lead on each of its pins. */
    private static final class Chip {
        final String id;
        final PoweredDualChipElm element;
        final WireElm[] copper = new WireElm[TERMINALS.length], leads = new WireElm[TERMINALS.length];

        Chip(Vector<CircuitElm> elements, String id, int x, int y, Point[] nets) {
            this.id = id;
            element = new PoweredDualChipElm(x, y, PoweredDualChipElm.Kind.HC393_COUNTER);
            elements.add(element);
            for (int i = 0; i < TERMINALS.length; i++) {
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

    /** One status LED between its resistor node and ground. */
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
    static TroubleshootBoard routingBoard() { return new ButtonCounterGenerator().createBoard(); }

    private TroubleshootBoard createBoard() {
        TroubleshootBoard board = new TroubleshootBoard(FAMILY_ID);
        board.setSilkscreenTitle("TSJ COUNTER");
        for (String net : new String[] { "VCC", "GND", "CLOCK", "RESET", "Q0", "Q1", "LAMP1", "LAMP2" })
            board.addNet(new BoardNet(net));
        for (String pin : UNUSED) board.addNet(new BoardNet("NC_" + pin));
        board.addComponent(new BoardComponent("J1", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2));
        board.addComponent(new BoardComponent("J2", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2,
            "J2 COUNT"));
        board.addComponent(new BoardComponent("J3", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2,
            "J3 RESET"));
        board.addComponent(new BoardComponent("U1", "LOGIC", PhysicalPackages.COUNTER_DIP_14));
        for (int i = 1; i <= 4; i++)
            board.addComponent(new BoardComponent("R" + i, "RESISTOR", PhysicalPackages.AXIAL_RESISTOR));
        board.addComponent(new BoardComponent("C1", "CAPACITOR",
            PhysicalPackages.RADIAL_CERAMIC_CAPACITOR));
        board.addComponent(new BoardComponent("LED1", "LED", PhysicalPackages.THROUGH_HOLE_LED,
            "LED1 ONES"));
        board.addComponent(new BoardComponent("LED2", "LED", PhysicalPackages.THROUGH_HOLE_LED,
            "LED2 TWOS"));
        String[] pads = { "J1.1", "VCC", "J1.2", "GND", "J2.1", "VCC", "J2.2", "CLOCK",
            "J3.1", "VCC", "J3.2", "RESET",
            "U1.1CP", "CLOCK", "U1.1MR", "RESET", "U1.1Q0", "Q0", "U1.1Q1", "Q1",
            "U1.1Q2", "NC_1Q2", "U1.1Q3", "NC_1Q3", "U1.GND", "GND", "U1.2Q3", "NC_2Q3",
            "U1.2Q2", "NC_2Q2", "U1.2Q1", "NC_2Q1", "U1.2Q0", "NC_2Q0", "U1.2MR", "GND",
            "U1.2CP", "GND", "U1.VCC", "VCC",
            "R1.1", "CLOCK", "R1.2", "GND", "R2.1", "RESET", "R2.2", "GND",
            "R3.1", "Q0", "R3.2", "LAMP1", "R4.1", "Q1", "R4.2", "LAMP2",
            "C1.1", "VCC", "C1.2", "RESET",
            "LED1.A", "LAMP1", "LED1.K", "GND", "LED2.A", "LAMP2", "LED2.K", "GND" };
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

    /** Keep the button and reset networks apart from the chip and the lamps. */
    private static PcbPlacementConstraints placement(TroubleshootBoard board) {
        Vector<PcbPlacementConstraints.Part> parts = new Vector<PcbPlacementConstraints.Part>();
        Vector<String> ids = board.getComponentIds();
        java.util.Collections.sort(ids);
        for (String id : ids) {
            boolean connector = id.startsWith("J");
            boolean input = id.equals("R1") || id.equals("R2") || id.equals("C1");
            boolean chip = id.startsWith("U");
            parts.add(new PcbPlacementConstraints.Part(id,
                connector ? "connectors" : input ? "inputs" : chip ? "logic" : "lamps",
                connector ? "Connectors" : input ? "Inputs" : chip ? "Logic" : "Lamps", "board",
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
            new PhysicalNameplate("J2", "Count button connector"), PhysicalPackages.THROUGH_HOLE_CONNECTOR_2);
        specs.addPhysicalDefinition("J3", new BasicPhysicalSpecification("J3_CONNECTOR"),
            new PhysicalNameplate("J3", "Reset button connector"), PhysicalPackages.THROUGH_HOLE_CONNECTOR_2);
        specs.addPhysicalDefinition("U1", PoweredChipSpecification.HC393,
            new PhysicalNameplate("U1", "74HC393 counter IC"), PhysicalPackages.COUNTER_DIP_14);
        specs.addPowerInputNameplate(new PowerInputNameplate("VIN_INPUT", supplyVoltage));
        double[] ohms = { PULL, PULL, ledResistor, ledResistor };
        for (int i = 0; i < ohms.length; i++)
            StandardPhysicalDefinitionProviders.RESISTOR.add(specs,
                new ResistorNameplate("R" + (i + 1), ohms[i], 5));
        StandardPhysicalDefinitionProviders.CAPACITOR.add(specs, new CapacitorSpecification("C1",
            RESET_FARADS, 20, 25, PhysicalPackages.RADIAL_CERAMIC_CAPACITOR,
            new CapacitorNameplate("Ceramic capacitor", "104")));
        // Both lamps are red, the only LED the replacement catalog stocks.
        for (String id : new String[] { "LED1", "LED2" })
            StandardPhysicalDefinitionProviders.LED.add(specs,
                new LedNameplate(id, "Generic red LED", "default-led", 1, 0, 0));
        return specs;
    }
}
