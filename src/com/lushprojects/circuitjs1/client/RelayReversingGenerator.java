package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * E14 relay reversing: relay K1 or K2 connects its side of the off-board motor to
 * the supply, and the other side stays on ground through the released relay's
 * normally closed contact, so the motor runs one way or the other. The switches on
 * J2 and J3 work the coils and D1 and D2 catch their flyback. There are no direction
 * lamps: with them the board did not route on one copper face, so the player reads the
 * motor terminals and listens for the relays. The seed picks 5 or 12 V, with relays
 * to match.
 */
final class RelayReversingGenerator {
    static final String FAMILY_ID = "MOTOR_REVERSING";
    static final String VARIANT = "TWO_SPDT_REVERSING";
    private static final double[] SUPPLY_VOLTAGES = { 5, 12 };
    private static final double WINDING_OHMS = 100;

    static String relayCatalogId(long seed) {
        return (seed & 1L) == 0 ? ReplaceableRelayCapability.COIL_5V : ReplaceableRelayCapability.COIL_12V;
    }

    GeneratedBoardInstance generate(long seed) { return generate(seed, null); }

    GeneratedBoardInstance generateForHypothesis(long seed, String hypothesisKey) {
        if (hypothesisKey == null || hypothesisKey.length() == 0)
            throw new IllegalArgumentException("Missing relay reversing hypothesis");
        return generate(seed, hypothesisKey);
    }

    private GeneratedBoardInstance generate(long seed, String hypothesisKey) {
        int index = (int) (seed & 1L);
        double volts = SUPPLY_VOLTAGES[index];
        RelaySpecification relaySpec = new RelaySpecification(volts);
        TroubleshootBoard board = createBoard();
        BoardPhysicalSpecifications specs = new BoardPhysicalSpecifications();
        ServiceBoardKit.connectorSpec(specs, "J1", "Power input connector");
        ServiceBoardKit.connectorSpec(specs, "J2", "Forward switch connector");
        ServiceBoardKit.connectorSpec(specs, "J3", "Reverse switch connector");
        ServiceBoardKit.connectorSpec(specs, "J4", "Motor connector: 100 ohm winding");
        for (String id : new String[] { "K1", "K2" })
            specs.addPhysicalDefinition(id, relaySpec,
                new PhysicalNameplate(id, relaySpec.label(), "Markings", relaySpec.label()),
                PhysicalPackages.RELAY_SPDT);
        DiodeNameplate diodeSpec = new DiodeNameplate("D1", "1N4148 flyback diode", "1N4148");
        DiodeNameplate diodeSpec2 = new DiodeNameplate("D2", "1N4148 flyback diode", "1N4148");
        DiodeNameplate[] diodeSpecs = { diodeSpec, diodeSpec2 };
        for (DiodeNameplate spec : diodeSpecs)
            specs.addPhysicalDefinition(spec == diodeSpec ? "D1" : "D2", spec, new PhysicalNameplate(
                spec == diodeSpec ? "D1" : "D2", "1N4148 flyback diode", "Markings", "1N4148"),
                PhysicalPackages.AXIAL_DIODE);
        specs.addPowerInputNameplate(new PowerInputNameplate("VIN_INPUT", volts));

        ServiceBoardKit kit = new ServiceBoardKit();
        kit.powerInput(volts);
        Point coilF = new Point(480, 96), coilR = new Point(560, 240);
        Point motorA = new Point(928, 96), motorB = new Point(1008, 96);
        Relay k1 = new Relay(kit, relaySpec, coilF, motorA, 896, 400);
        Relay k2 = new Relay(kit, relaySpec, coilR, motorB, 896, 560);
        DiodeElm d1 = flyback(kit, coilF, 320, 560);
        DiodeElm d2 = flyback(kit, coilR, 320, 640);
        SwitchElm forward = new SwitchElm(480, 304); forward.drag(480, 368);
        SwitchElm reverse = new SwitchElm(544, 304); reverse.drag(544, 368);
        WireElm forwardCopper = ServiceBoardKit.wire(coilF.x, coilF.y, 480, 368);
        WireElm reverseCopper = ServiceBoardKit.wire(coilR.x, coilR.y, 544, 368);
        kit.add(ServiceBoardKit.wire(kit.vcc.x, kit.vcc.y, 480, 304), forwardCopper, forward,
            ServiceBoardKit.wire(kit.vcc.x, kit.vcc.y, 544, 304), reverseCopper, reverse);
        ResistorElm motor = new ResistorElm(608, 304); motor.drag(608, 368);
        motor.setResistance(WINDING_OHMS);
        kit.add(ServiceBoardKit.wire(motorA.x, motorA.y, 608, 304),
            ServiceBoardKit.wire(motorB.x, motorB.y, 608, 368), motor);

        GeneratedComponentBindings components = new GeneratedComponentBindings(board);
        components.bindComponent("K1", k1.element);
        components.bindComponent("K2", k2.element);
        components.bindComponent("D1", d1);
        components.bindComponent("D2", d2);
        GeneratedComponentOperationalStates operational = new GeneratedComponentOperationalStates();

        Vector<GeneratedFaultCandidate> faults = new Vector<GeneratedFaultCandidate>();
        Relay[] relays = { k1, k2 };
        for (int i = 0; i < relays.length; i++) {
            String id = "K" + (i + 1);
            for (GeneratedFaultType type : new GeneratedFaultType[] {
                    GeneratedFaultType.RELAY_COIL_OPEN, GeneratedFaultType.RELAY_CONTACT_OPEN })
                faults.add(new GeneratedFaultCandidate(new GeneratedFaultBinding(new GeneratedFault(
                    "REVERSING_" + id + "_" + type.name(), type, id, FAMILY_ID, seed),
                    new RelayFaultEffect(relays[i].element, type == GeneratedFaultType.RELAY_COIL_OPEN)),
                    true));
        }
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
        CircuitPostMeasurementEndpoint atCoilF = ServiceBoardKit.post(forwardCopper, 0);
        CircuitPostMeasurementEndpoint atCoilR = ServiceBoardKit.post(reverseCopper, 0);
        bindings.bindPad("J1.1", atVcc);
        bindings.bindPad("J1.2", atGround);
        bindings.bindPad("J2.1", ServiceBoardKit.post(forward, 0));
        bindings.bindPad("J2.2", ServiceBoardKit.post(forward, 1));
        bindings.bindPad("J3.1", ServiceBoardKit.post(reverse, 0));
        bindings.bindPad("J3.2", ServiceBoardKit.post(reverse, 1));
        bindings.bindPad("J4.1", ServiceBoardKit.post(motor, 0));
        bindings.bindPad("J4.2", ServiceBoardKit.post(motor, 1));
        for (int i = 0; i < relays.length; i++)
            for (int pin = 0; pin < RelaySpecification.TERMINALS.length; pin++)
                bindings.bindPad("K" + (i + 1) + "." + RelaySpecification.TERMINALS[pin],
                    ServiceBoardKit.post(relays[i].copper[pin], 1));
        bindings.bindPad("D1.K", atCoilF);
        bindings.bindPad("D1.A", atGround);
        bindings.bindPad("D2.K", atCoilR);
        bindings.bindPad("D2.A", atGround);

        PhysicalBoardRuntime runtime = new PhysicalBoardRuntime(board);
        PhysicalBoardSlot j1Slot = runtime.createSlot("J1");
        PhysicalBoardSlot j2Slot = runtime.createSlot("J2");
        PhysicalBoardSlot j3Slot = runtime.createSlot("J3");
        PhysicalBoardSlot j4Slot = runtime.createSlot("J4");
        GeneratedComponentConnectionBindings connections = new GeneratedComponentConnectionBindings(board);
        for (int i = 0; i < relays.length; i++) {
            String id = "K" + (i + 1);
            for (int pin = 0; pin < RelaySpecification.TERMINALS.length; pin++) {
                String pad = id + "." + RelaySpecification.TERMINALS[pin];
                connections.bind(id, pad, bindings.getEndpoint(pad),
                    ServiceBoardKit.post(relays[i].element, RelaySpecification.POSTS[pin]),
                    relays[i].leads[pin]);
            }
            PhysicalRelayPart part = new PhysicalRelayPart(id + "_ORIGINAL", relaySpec, relays[i].element,
                id.equals(fault.getTargetComponentId()) ? faultBinding : null,
                new PhysicalPartProvenance(PhysicalPartProvenance.GENERATED_ORIGINAL, id));
            runtime.registerCapability(new ReplaceableRelayCapability(
                ReplaceableRelayCapability.ID + "_" + id, runtime.createSlot(id), part, relays[i].leads,
                new ReplaceableRelayCapability.DischargeGuard() {
                    public boolean isDischarged(GeneratedBoardInstance owner, String componentId) {
                        return MotorRelayReadiness.isDischarged(owner);
                    }
                }));
        }
        DiodeElm[] diodes = { d1, d2 };
        for (int i = 0; i < diodes.length; i++) {
            String id = "D" + (i + 1);
            runtime.createSlot(id).install(new PhysicalDiodePart(id + "_ORIGINAL", diodeSpecs[i],
                diodeSpecs[i], diodes[i], null, false, DiodePartLocation.INSTALLED,
                new PhysicalPartProvenance(PhysicalPartProvenance.FIXED_GENERATED, id)));
        }
        j1Slot.install(ServiceBoardKit.connector("J1", specs, bindings, kit.vinInput));
        j2Slot.install(ServiceBoardKit.connector("J2", specs, bindings, forward));
        j3Slot.install(ServiceBoardKit.connector("J3", specs, bindings, reverse));
        j4Slot.install(ServiceBoardKit.connector("J4", specs, bindings, motor));

        GeneratedExternalPowerBindings power = new GeneratedExternalPowerBindings(board);
        Vector<CircuitElm> powerElements = new Vector<CircuitElm>();
        powerElements.add(kit.supply); powerElements.add(kit.powerSwitch);
        power.bindPowerInput("VIN_INPUT", new ExternalPowerSimulationBinding(powerElements,
            new SwitchExternalPowerControl(kit.powerSwitch)));

        runtime.registerCapability(new MotorRelayReadiness(k1.element, k2.element));
        GeneratedChallengeBehaviorContract behavior = new GeneratedChallengeBehaviorAdapter(
            new SweptBoardValidator("K1.A1", "COIL_F", "K2.A1", "COIL_R", "K1.COM", "MOTOR_A",
                "K2.COM", "MOTOR_B", "K1.NO", "VCC", "K1.NC", "GND"),
            new SweptFaultValidator(), new SweptRepairValidator());
        connections.declareConnectorHarness("J1", kit.vinInput, 1, kit.supply, 0);
        connections.declareConnectorHarness("J2", forward, 0, forward, 1);
        connections.declareConnectorHarness("J3", reverse, 0, reverse, 1);
        connections.declareConnectorHarness("J4", motor, 0, motor, 1);
        return new GeneratedBoardInstance(board, kit.elements, seed, FAMILY_ID, VARIANT,
            "Generated relay reversing board, seed " + seed + ", " + volts + " V",
            components, power, connections, behavior,
            ProceduralPcbLayout.generate(board, seed, FAMILY_ID), specs, faultBinding, operational,
            new GeneratedChallengeDefinition("MOTOR_REVERSING_SPDT", FAMILY_ID, VARIANT, seed,
                GeneratedScenarioLibrary.motorDrive(),
                "Repair verified. The motor follows stop, forward and reverse.",
                fault, faultBinding, behavior),
            new MotorDriveFamilyState(forward, reverse, motor), runtime, null, false, faults, null,
            new ServiceBoardDiagnosticProvider(seed, "relay-reversing-diagnostic@1",
                "RELAY_REVERSING_SWEEP", GeneratedBoardOperationIds.MOTOR_FORWARD,
                GeneratedBoardOperationIds.MOTOR_REVERSE,
                new String[] { "J1.1", "K1.A1", "K1.A2", "K2.A1", "K2.A2", "K1.COM", "K2.COM" },
                new String[] { "VCC", "COIL_F", "GND" },
                new String[] { "K1.A1:K1.A2", "K2.A1:K2.A2" }, relayCatalogId(seed),
                new ServiceBoardDiagnosticProvider.Builder() {
                    public GeneratedBoardInstance build(long s, String key) {
                        return new RelayReversingGenerator().generateForHypothesis(s, key);
                    }
                }));
    }

    /** A relay with a board trace and a detachable lead on each of its five pins. */
    private static final class Relay {
        final ServiceRelayElm element;
        final WireElm[] copper = new WireElm[RelaySpecification.TERMINALS.length];
        final WireElm[] leads = new WireElm[RelaySpecification.TERMINALS.length];

        Relay(ServiceBoardKit kit, RelaySpecification spec, Point coil, Point common, int x, int y) {
            element = spec.create(x, y);
            kit.elements.add(element);
            // In terminal order: A1, A2, COM, NC, NO.
            Point[] nets = { coil, kit.gnd, common, kit.gnd, kit.vcc };
            for (int i = 0; i < nets.length; i++) {
                Point post = element.getPost(RelaySpecification.POSTS[i]);
                Point pad = new Point(post.x + 3, post.y + 5);
                copper[i] = ServiceBoardKit.wire(nets[i].x, nets[i].y, pad.x, pad.y);
                leads[i] = ServiceBoardKit.wire(pad.x, pad.y, post.x, post.y);
                kit.add(copper[i], leads[i]);
            }
        }
    }

    /** The coil's flyback diode, cathode on the driven side. */
    private static DiodeElm flyback(ServiceBoardKit kit, Point coil, int x, int y) {
        DiodeElm diode = new DiodeElm(x, y); diode.drag(x + 80, y);
        diode.modelName = "1N4148";
        diode.setup();
        kit.add(diode, ServiceBoardKit.wire(kit.gnd.x, kit.gnd.y, x, y),
            ServiceBoardKit.wire(x + 80, y, coil.x, coil.y));
        return diode;
    }

    /** The board's parts and nets, which no seed changes, for routing it ahead of assembly. */
    static TroubleshootBoard routingBoard() { return new RelayReversingGenerator().createBoard(); }

    private TroubleshootBoard createBoard() {
        return ServiceBoardKit.board(FAMILY_ID, "TSJ REVERSE",
            new String[] { "VCC", "GND", "COIL_F", "COIL_R", "MOTOR_A", "MOTOR_B" },
            new Object[][] {
                { "J1", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2 },
                { "J2", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, "J2 FWD" },
                { "J3", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, "J3 REV" },
                { "J4", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, "J4 MOTOR" },
                { "K1", "RELAY", PhysicalPackages.RELAY_SPDT },
                { "K2", "RELAY", PhysicalPackages.RELAY_SPDT },
                { "D1", "DIODE", PhysicalPackages.AXIAL_DIODE },
                { "D2", "DIODE", PhysicalPackages.AXIAL_DIODE } },
            new String[] { "J1.1", "VCC", "J1.2", "GND", "J2.1", "VCC", "J2.2", "COIL_F",
                "J3.1", "VCC", "J3.2", "COIL_R", "J4.1", "MOTOR_A", "J4.2", "MOTOR_B",
                "K1.A1", "COIL_F", "K1.A2", "GND", "K1.COM", "MOTOR_A", "K1.NC", "GND", "K1.NO", "VCC",
                "K2.A1", "COIL_R", "K2.A2", "GND", "K2.COM", "MOTOR_B", "K2.NC", "GND", "K2.NO", "VCC",
                "D1.A", "GND", "D1.K", "COIL_F", "D2.A", "GND", "D2.K", "COIL_R" });
    }
}
