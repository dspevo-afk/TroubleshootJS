package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * The common shape of the three E10 boards: inputs from off-board switches and
 * buttons through series resistors into one memory chip, whose outputs light
 * lamps through resistors. A board declares its inputs, chip pins and lamps.
 */
final class SequentialBoard {
    /** An off-board switch or button, its series resistor and the chip pin it drives. */
    static final class Input {
        final String connector, label, resistor, pin, onId, onLabel, offId, offLabel;
        final double ohms;

        private Input(String connector, String label, String resistor, double ohms, String pin,
                String onId, String onLabel, String offId, String offLabel) {
            this.connector = connector;
            this.label = label;
            this.resistor = resistor;
            this.ohms = ohms;
            this.pin = pin;
            this.onId = onId;
            this.onLabel = onLabel;
            this.offId = offId;
            this.offLabel = offLabel;
        }

        static Input button(String connector, String label, String resistor, String pin, String id,
                String action) {
            return new Input(connector, label, resistor, 1000, pin, id, action, null, null);
        }

        static Input toggle(String connector, String label, String resistor, String pin, String onId,
                String onLabel, String offId, String offLabel) {
            return new Input(connector, label, resistor, 1000, pin, onId, onLabel, offId, offLabel);
        }

        boolean isButton() { return offId == null; }
    }

    /** A lamp on a chip output. */
    static final class Output {
        final String led, label, resistor, pin;

        Output(String led, String label, String resistor, String pin) {
            this.led = led;
            this.label = label;
            this.resistor = resistor;
            this.pin = pin;
        }
    }

    String family, variant, title, chipType, description, challengeId, repaired;
    String retestProfileId, retestText, providerId, templateId;
    ServiceChipSpecification chip;
    PhysicalPackage chipPackage;
    String[] pins;
    /** Chip pins tied to the supply rail, and input pins that repeat another pin's net. */
    String[] tiedHigh = new String[0], mirrors = new String[0];
    Input[] inputs;
    Output[] outputs;
    String[] script;
    int[] expected;
    ScriptedLampFamilyState.Judgement judgement;
    GeneratedScenarioCatalog<GeneratedObservedBehavior> scenarios;
    /** The two actions whose readings the diagnosis compares. */
    String firstProbe, secondProbe;
    ServiceBoardDiagnosticProvider.Builder rebuild;

    private static final double[] SUPPLY_VOLTAGES = { 3.3, 5 };
    private static final double[] LED_RESISTORS = { 150, 330 };

    private String netFor(String pin) {
        if ("VCC".equals(pin)) return "VCC";
        if ("GND".equals(pin)) return "GND";
        for (String tied : tiedHigh) if (tied.equals(pin)) return "VCC";
        for (int i = 0; i < mirrors.length; i += 2)
            if (mirrors[i].equals(pin)) return netFor(mirrors[i + 1]);
        for (Input input : inputs) if (input.pin.equals(pin)) return "IN_" + input.connector;
        for (Output output : outputs) if (output.pin.equals(pin)) return "OUT_" + output.led;
        return "NC_" + pin;
    }

    TroubleshootBoard board() {
        Vector<String> nets = new Vector<String>(), pads = new Vector<String>();
        Vector<Object[]> parts = new Vector<Object[]>();
        nets.add("VCC"); nets.add("GND");
        parts.add(new Object[] { "J1", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2 });
        addPads(pads, "J1.1", "VCC", "J1.2", "GND");
        parts.add(new Object[] { "U1", chipType, chipPackage });
        for (Input input : inputs) {
            String switched = "SW_" + input.connector, driven = "IN_" + input.connector;
            nets.add(switched); nets.add(driven);
            parts.add(new Object[] { input.connector, "CONNECTOR",
                PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, input.connector + " " + input.label });
            parts.add(new Object[] { input.resistor, "RESISTOR", PhysicalPackages.AXIAL_RESISTOR });
            addPads(pads, input.connector + ".1", "VCC", input.connector + ".2", switched,
                input.resistor + ".1", switched, input.resistor + ".2", driven);
        }
        for (Output output : outputs) {
            String driven = "OUT_" + output.led, lamp = "LAMP_" + output.led;
            nets.add(driven); nets.add(lamp);
            parts.add(new Object[] { output.resistor, "RESISTOR", PhysicalPackages.AXIAL_RESISTOR });
            parts.add(new Object[] { output.led, "LED", PhysicalPackages.THROUGH_HOLE_LED,
                output.led + " " + output.label });
            addPads(pads, output.resistor + ".1", driven, output.resistor + ".2", lamp,
                output.led + ".A", lamp, output.led + ".K", "GND");
        }
        for (String pin : pins) {
            String net = netFor(pin);
            if (net.startsWith("NC_")) nets.add(net);
            addPads(pads, "U1." + pin, net);
        }
        return ServiceBoardKit.board(family, title, nets.toArray(new String[nets.size()]),
            parts.toArray(new Object[parts.size()][]), pads.toArray(new String[pads.size()]));
    }

    private static void addPads(Vector<String> pads, String... values) {
        for (String value : values) pads.add(value);
    }

    GeneratedBoardInstance generate(long seed, String hypothesisKey) {
        int index = (int) (seed & 1L);
        double volts = SUPPLY_VOLTAGES[index];
        TroubleshootBoard board = board();
        BoardPhysicalSpecifications specs = new BoardPhysicalSpecifications();
        ServiceBoardKit.connectorSpec(specs, "J1", "Power input connector");
        ServiceBoardKit.chipSpec(specs, "U1", chip);
        specs.addPowerInputNameplate(new PowerInputNameplate("VIN_INPUT", volts));
        for (Input input : inputs) {
            ServiceBoardKit.connectorSpec(specs, input.connector, input.label +
                (input.isButton() ? " button connector" : " switch connector"));
            ServiceBoardKit.resistorSpec(specs, input.resistor, input.ohms);
        }
        for (Output output : outputs) {
            ServiceBoardKit.resistorSpec(specs, output.resistor, LED_RESISTORS[index]);
            ServiceBoardKit.ledSpec(specs, output.led);
        }

        ServiceBoardKit kit = new ServiceBoardKit();
        kit.powerInput(volts);
        Point[] driven = new Point[inputs.length], switched = new Point[inputs.length];
        for (int i = 0; i < inputs.length; i++) {
            switched[i] = new Point(480 + 80 * i, 96);
            driven[i] = new Point(480 + 80 * i, 240);
        }
        Point[] out = new Point[outputs.length], lampNet = new Point[outputs.length];
        for (int i = 0; i < outputs.length; i++) {
            out[i] = new Point(928 + 80 * i, 96);
            lampNet[i] = new Point(704 + 80 * i, 240);
        }
        Point[] nets = new Point[pins.length];
        for (int p = 0; p < pins.length; p++) {
            String net = netFor(pins[p]);
            if ("VCC".equals(net)) nets[p] = kit.vcc;
            else if ("GND".equals(net)) nets[p] = kit.gnd;
            for (int i = 0; i < inputs.length; i++)
                if (net.equals("IN_" + inputs[i].connector)) nets[p] = driven[i];
            for (int i = 0; i < outputs.length; i++)
                if (net.equals("OUT_" + outputs[i].led)) nets[p] = out[i];
        }
        ServiceBoardKit.Chip u1 = kit.chip("U1", chip, pins, nets, 896, 400);

        ServiceBoardKit.Resistor[] series = new ServiceBoardKit.Resistor[inputs.length];
        ServiceBoardKit.Resistor[] ballast = new ServiceBoardKit.Resistor[outputs.length];
        ServiceBoardKit.Lamp[] lamps = new ServiceBoardKit.Lamp[outputs.length];
        CircuitElm[] contacts = new CircuitElm[inputs.length];
        WireElm[] switchedCopper = new WireElm[inputs.length];
        Vector<ScriptedLampFamilyState.Action> actions = new Vector<ScriptedLampFamilyState.Action>();
        for (int i = 0; i < inputs.length; i++) {
            Input input = inputs[i];
            series[i] = kit.resistor(input.resistor, switched[i], driven[i], input.ohms, 320, 400 + 80 * i);
            int x = 480 + 64 * i;
            WireElm toContact = ServiceBoardKit.wire(kit.vcc.x, kit.vcc.y, x, 304);
            switchedCopper[i] = ServiceBoardKit.wire(switched[i].x, switched[i].y, x, 368);
            if (input.isButton()) {
                ResistorElm button = new ResistorElm(x, 304); button.drag(x, 368);
                button.setResistance(ScriptedLampFamilyState.OPEN_OHMS);
                contacts[i] = button;
                actions.add(ScriptedLampFamilyState.Action.press(input.onId, input.onLabel, button));
            } else {
                SwitchElm toggle = new SwitchElm(x, 304); toggle.drag(x, 368);
                toggle.position = 1;
                contacts[i] = toggle;
                actions.add(ScriptedLampFamilyState.Action.toggle(input.onId, input.onLabel, toggle, true));
                actions.add(ScriptedLampFamilyState.Action.toggle(input.offId, input.offLabel, toggle, false));
            }
            kit.add(toContact, switchedCopper[i], contacts[i]);
        }
        for (int i = 0; i < outputs.length; i++) {
            ballast[i] = kit.resistor(outputs[i].resistor, out[i], lampNet[i], LED_RESISTORS[index], 320,
                720 + 80 * i);
            lamps[i] = kit.lamp(specs, outputs[i].led, lampNet[i], kit.gnd, 1120, 224 + 112 * i);
        }

        GeneratedComponentBindings components = new GeneratedComponentBindings(board);
        components.bindComponent("U1", u1.element);
        for (ServiceBoardKit.Resistor resistor : series) components.bindComponent(resistor.id, resistor.element);
        for (ServiceBoardKit.Resistor resistor : ballast) components.bindComponent(resistor.id, resistor.element);
        GeneratedComponentOperationalStates operational = new GeneratedComponentOperationalStates();
        for (ServiceBoardKit.Lamp lamp : lamps) {
            components.bindComponent(lamp.id, lamp.led);
            operational.bindLed(lamp.id, lamp.led);
        }

        Vector<GeneratedFaultCandidate> faults = new Vector<GeneratedFaultCandidate>();
        for (ServiceBoardKit.Resistor resistor : series)
            faults.add(GeneratedFaultEngine.resistorOpen(family + "_" + resistor.id + "_OPEN", family, seed,
                resistor.id, resistor.openSwitch));
        for (ServiceBoardKit.Resistor resistor : ballast)
            faults.add(GeneratedFaultEngine.resistorOpen(family + "_" + resistor.id + "_OPEN", family, seed,
                resistor.id, resistor.openSwitch));
        for (ServiceBoardKit.Lamp lamp : lamps)
            faults.add(GeneratedFaultEngine.ledOpen(family + "_" + lamp.id + "_OPEN", family, seed, lamp.id,
                lamp.isolation));
        // The chip's first outputs are the ones the lamps use, in the chip's own order.
        for (int i = 0; i < outputs.length; i++)
            faults.add(GeneratedFaultEngine.chipFailed(family + "_U1_" + outputs[i].pin + "_DEAD", family,
                seed, "U1", u1.element, i));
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
        bindings.bindPad("J1.1", atVcc);
        bindings.bindPad("J1.2", atGround);
        for (int p = 0; p < pins.length; p++)
            bindings.bindPad("U1." + pins[p], ServiceBoardKit.post(u1.copper[p], 1));
        for (int i = 0; i < inputs.length; i++) {
            Input input = inputs[i];
            bindings.bindPad(input.connector + ".1", ServiceBoardKit.post(contacts[i], 0));
            bindings.bindPad(input.connector + ".2", ServiceBoardKit.post(contacts[i], 1));
            bindings.bindPad(input.resistor + ".1", ServiceBoardKit.post(switchedCopper[i], 0));
            bindings.bindPad(input.resistor + ".2", ServiceBoardKit.post(u1.copper[pin(input.pin)], 0));
        }
        for (int i = 0; i < outputs.length; i++) {
            Output output = outputs[i];
            bindings.bindPad(output.resistor + ".1", ServiceBoardKit.post(u1.copper[pin(output.pin)], 0));
            bindings.bindPad(output.resistor + ".2", ServiceBoardKit.post(lamps[i].anodeTrace, 0));
            bindings.bindPad(output.led + ".A", ServiceBoardKit.post(lamps[i].anodeTrace, 1));
            bindings.bindPad(output.led + ".K", atGround);
        }

        PhysicalBoardRuntime runtime = new PhysicalBoardRuntime(board);
        PhysicalBoardSlot j1Slot = runtime.createSlot("J1");
        PhysicalBoardSlot[] inputSlots = new PhysicalBoardSlot[inputs.length];
        for (int i = 0; i < inputs.length; i++) inputSlots[i] = runtime.createSlot(inputs[i].connector);
        PhysicalBoardSlot u1Slot = runtime.createSlot("U1");
        GeneratedComponentConnectionBindings connections = new GeneratedComponentConnectionBindings(board);
        for (ServiceBoardKit.Resistor resistor : series)
            kit.install(runtime, specs, components, connections, bindings, resistor,
                resistor.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        for (ServiceBoardKit.Resistor resistor : ballast)
            kit.install(runtime, specs, components, connections, bindings, resistor,
                resistor.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        for (ServiceBoardKit.Lamp lamp : lamps)
            kit.install(runtime, specs, connections, bindings, lamp,
                lamp.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        j1Slot.install(ServiceBoardKit.connector("J1", specs, bindings, kit.vinInput));
        for (int i = 0; i < inputs.length; i++)
            inputSlots[i].install(ServiceBoardKit.connector(inputs[i].connector, specs, bindings, contacts[i]));
        kit.install(u1Slot, specs, connections, bindings, u1,
            "U1".equals(fault.getTargetComponentId()) ? faultBinding : null);

        GeneratedExternalPowerBindings power = new GeneratedExternalPowerBindings(board);
        Vector<CircuitElm> powerElements = new Vector<CircuitElm>();
        powerElements.add(kit.supply); powerElements.add(kit.powerSwitch);
        power.bindPowerInput("VIN_INPUT", new ExternalPowerSimulationBinding(powerElements,
            new SwitchExternalPowerControl(kit.powerSwitch)));

        runtime.registerCapability(new StoredEnergyMeasurementReadinessCapability(runtime, bindings));
        Vector<String> wiring = new Vector<String>();
        for (String chipPin : pins) { wiring.add("U1." + chipPin); wiring.add(netFor(chipPin)); }
        GeneratedChallengeBehaviorContract behavior = new GeneratedChallengeBehaviorAdapter(
            new SweptBoardValidator(wiring.toArray(new String[wiring.size()])), new SweptFaultValidator(),
            new SweptRepairValidator());
        connections.declareConnectorHarness("J1", kit.vinInput, 1, kit.supply, 0);
        for (int i = 0; i < inputs.length; i++)
            connections.declareConnectorHarness(inputs[i].connector, contacts[i], 0, contacts[i], 1);
        ScriptedLampFamilyState state = new ScriptedLampFamilyState(retestProfileId, retestText, actions,
            script, expected, judgement);

        Vector<String> probes = new Vector<String>(), resistors = new Vector<String>();
        probes.add("J1.1");
        for (Input input : inputs) { probes.add("U1." + input.pin); probes.add(input.connector + ".2"); }
        for (Output output : outputs) { probes.add("U1." + output.pin); probes.add(output.led + ".A"); }
        // Each resistor is measured between the other pads on its two nets, so the recipe
        // stays inside the generation budget with one reading per net.
        for (Input input : inputs) resistors.add(input.connector + ".2:U1." + input.pin);
        for (Output output : outputs) resistors.add("U1." + output.pin + ":" + output.led + ".A");
        return new GeneratedBoardInstance(board, kit.elements, seed, family, variant,
            "Generated " + description + ", seed " + seed + ", " + volts + " V",
            components, power, connections, behavior,
            ProceduralPcbLayout.generate(board, seed, family), specs, faultBinding, operational,
            new GeneratedChallengeDefinition(challengeId, family, variant, seed, scenarios, repaired,
                fault, faultBinding, behavior),
            state, runtime, null, false, faults, null,
            new ServiceBoardDiagnosticProvider(seed, providerId, templateId, firstProbe, secondProbe,
                probes.toArray(new String[probes.size()]), new String[] { "VCC", "GND" },
                resistors.toArray(new String[resistors.size()]), chip.catalogId(), rebuild));
    }

    private int pin(String name) {
        for (int i = 0; i < pins.length; i++) if (pins[i].equals(name)) return i;
        throw new IllegalArgumentException("Unknown chip pin: " + name);
    }
}
