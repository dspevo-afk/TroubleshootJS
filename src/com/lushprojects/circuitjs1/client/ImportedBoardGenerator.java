package com.lushprojects.circuitjs1.client;

import java.util.HashMap;
import java.util.Vector;

/**
 * Turns one checked design into a board on the same parts, faults, layout and diagnosis
 * path the built-in families use. The seed picks the layout and which part has failed.
 */
final class ImportedBoardGenerator {
    static final String FAMILY_ID = "IMPORTED_CIRCUIT";
    static final String VARIANT = "PASSIVE_DC_V1";
    private static final String PROVIDER = "imported-circuit-diagnostic@1", TEMPLATE = "IMPORTED_SWEEP";

    private final ImportedAnalysis analysis;
    private final ImportedDesign design;

    ImportedBoardGenerator(ImportedAnalysis analysis) {
        this.analysis = analysis;
        design = analysis.design;
    }

    /**
     * A chip's two halves fail separately, so a chip fault also names its half; a relay's coil
     * and contacts fail separately too.
     */
    static String faultId(ImportedAnalysis.Failure failure) {
        return "IMPORT_" + failure.componentId + (failure.unit < 0 ? "" : "_UNIT" + (failure.unit + 1)) +
            (failure.contact ? "_CONTACT" : "") + (failure.shorted ? "_SHORT" : "_OPEN");
    }

    GeneratedBoardInstance generate(long seed) { return generate(seed, null); }

    GeneratedBoardInstance generate(long seed, String hypothesisKey) {
        TroubleshootBoard board = createBoard();
        BoardPhysicalSpecifications specs = ImportedBench.specifications(design);
        ImportedBench bench = new ImportedBench(design, specs);
        ServiceBoardKit kit = bench.kit;

        GeneratedComponentBindings components = new GeneratedComponentBindings(board);
        for (ImportedCircuit.Element part : design.resistors)
            components.bindComponent(part.id, bench.resistors.get(part.id).element);
        GeneratedComponentOperationalStates operational = new GeneratedComponentOperationalStates();
        for (ImportedCircuit.Element part : design.leds) {
            components.bindComponent(part.id, bench.lamps.get(part.id).led);
            operational.bindLed(part.id, bench.lamps.get(part.id).led);
        }
        for (ImportedCircuit.Element part : design.diodes)
            components.bindComponent(part.id, bench.diodes.get(part.id).element);
        for (ImportedCircuit.Element part : design.transistors)
            components.bindComponent(part.id, bench.transistors.get(part.id).element);
        for (ImportedCircuit.Element part : design.capacitors)
            components.bindComponent(part.id, bench.capacitors.get(part.id).element);
        if (design.hasChip()) components.bindComponent("U1", bench.chip);
        for (ImportedCircuit.Element part : design.relays)
            components.bindComponent(part.id, bench.relays.get(part.id));

        Vector<GeneratedFaultCandidate> faults = new Vector<GeneratedFaultCandidate>();
        for (ImportedAnalysis.Failure failure : analysis.faults)
            faults.add(candidate(bench, seed, failure));
        GeneratedFaultEngine.clearAll(faults);
        GeneratedFaultCandidate selected = hypothesisKey != null ?
            GeneratedFaultEngine.selectHypothesis(hypothesisKey, faults) :
            GeneratedFaultEngine.select(seed, faults);
        for (GeneratedFaultCandidate candidate : faults)
            for (CircuitElm privateElement : candidate.getPrivateSimulationElements())
                if (!kit.elements.contains(privateElement)) kit.elements.add(privateElement);
        GeneratedFault fault = selected.getFault();
        GeneratedFaultBinding faultBinding = selected.getBinding();

        BoardSimulationBindings bindings = board.getSimulationBindings();
        bindings.bindPad("J1.1", ServiceBoardKit.post(kit.vinInput, 1));
        bindings.bindPad("J1.2", ServiceBoardKit.post(kit.ground, 0));
        bindPads(bindings, bench, design.switches, bench.switches);
        bindPads(bindings, bench, design.loads, bench.loads);
        if (design.secondSupply != null) {
            bindings.bindPad(design.secondConnector() + ".1", ServiceBoardKit.post(bench.secondInput, 1));
            bindings.bindPad(design.secondConnector() + ".2",
                netEndpoint(bench, design.isolated ? "GND2" : "GND"));
        }
        for (ImportedCircuit.Element part : design.relays)
            for (int i = 0; i < RelaySpecification.TERMINALS.length; i++)
                bindings.bindPad(part.id + "." + RelaySpecification.TERMINALS[i],
                    ServiceBoardKit.post(bench.relayCopper.get(part.id)[i], 1));
        for (ImportedCircuit.Element part : design.resistors)
            for (int post = 0; post < 2; post++)
                bindings.bindPad(part.id + "." + (post + 1), netEndpoint(bench, design.net(part, post)));
        for (ImportedCircuit.Element part : design.leds) {
            // The anode pad is read on its own lead copper, the cathode on its net.
            bindings.bindPad(part.id + ".A",
                ServiceBoardKit.post(bench.lamps.get(part.id).anodeTrace, 1));
            bindings.bindPad(part.id + ".K", netEndpoint(bench, design.net(part, 1)));
        }
        for (ImportedCircuit.Element part : design.diodes) {
            bindings.bindPad(part.id + ".A", netEndpoint(bench, design.net(part, 0)));
            bindings.bindPad(part.id + ".K", netEndpoint(bench, design.net(part, 1)));
        }
        for (ImportedCircuit.Element part : design.transistors)
            for (int pin = 0; pin < 3; pin++)
                bindings.bindPad(part.id + "." + LEGS[pin],
                    ServiceBoardKit.post(bench.transistors.get(part.id).copper[pin], 1));
        for (ImportedCircuit.Element part : design.capacitors) {
            Vector<String> pins = capacitorPackage(part).getTerminalIds();
            for (int post = 0; post < 2; post++)
                bindings.bindPad(part.id + "." + pins.get(post), netEndpoint(bench, design.net(part, post)));
        }

        for (int i = 0; design.hasChip() && i < bench.chip.getPostCount(); i++)
            bindings.bindPad("U1." + chipPin(i), ServiceBoardKit.post(bench.chipCopper[i], 1));

        PhysicalBoardRuntime runtime = new PhysicalBoardRuntime(board);
        PhysicalBoardSlot inputSlot = runtime.createSlot("J1");
        Vector<PhysicalBoardSlot> connectorSlots = new Vector<PhysicalBoardSlot>();
        Vector<ImportedCircuit.Element> offBoard = new Vector<ImportedCircuit.Element>(design.switches);
        offBoard.addAll(design.loads);
        Vector<CircuitElm> backing = new Vector<CircuitElm>();
        backing.addAll(bench.switches);
        backing.addAll(bench.loads);
        for (ImportedCircuit.Element part : offBoard)
            connectorSlots.add(runtime.createSlot(design.connector(part)));
        PhysicalBoardSlot secondSlot = design.secondSupply == null ? null :
            runtime.createSlot(design.secondConnector());

        GeneratedComponentConnectionBindings connections = new GeneratedComponentConnectionBindings(board);
        for (ImportedCircuit.Element part : design.resistors)
            kit.install(runtime, specs, components, connections, bindings, bench.resistors.get(part.id),
                part.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        for (ImportedCircuit.Element part : design.leds)
            kit.install(runtime, specs, connections, bindings, bench.lamps.get(part.id),
                part.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        for (ImportedCircuit.Element part : design.diodes)
            kit.install(runtime, specs, connections, bindings, bench.diodes.get(part.id),
                part.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        for (ImportedCircuit.Element part : design.transistors)
            kit.install(runtime, specs, connections, bindings, bench.transistors.get(part.id),
                part.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        for (ImportedCircuit.Element part : design.capacitors)
            kit.install(runtime, specs, connections, bindings, bench.capacitors.get(part.id),
                part.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        if (design.hasChip())
            installChip(runtime, specs, connections, bindings, bench,
                "U1".equals(fault.getTargetComponentId()) ? faultBinding : null);
        for (ImportedCircuit.Element part : design.relays)
            installRelay(runtime, connections, bindings, bench, part,
                part.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        inputSlot.install(ServiceBoardKit.connector("J1", specs, bindings, kit.vinInput));
        for (int i = 0; i < offBoard.size(); i++)
            connectorSlots.get(i).install(ServiceBoardKit.connector(design.connector(offBoard.get(i)),
                specs, bindings, backing.get(i)));

        GeneratedExternalPowerBindings power = new GeneratedExternalPowerBindings(board);
        Vector<CircuitElm> powerElements = new Vector<CircuitElm>();
        powerElements.add(kit.supply); powerElements.add(kit.powerSwitch);
        power.bindPowerInput("VIN_INPUT", new ExternalPowerSimulationBinding(powerElements,
            new SwitchExternalPowerControl(kit.powerSwitch)));
        if (design.secondSupply != null) {
            secondSlot.install(ServiceBoardKit.connector(design.secondConnector(), specs, bindings,
                bench.secondInput));
            Vector<CircuitElm> second = new Vector<CircuitElm>();
            second.add(bench.secondSupply); second.add(bench.secondSwitch);
            power.bindPowerInput("VIN2_INPUT", new ExternalPowerSimulationBinding(second,
                new SwitchExternalPowerControl(bench.secondSwitch)));
        }

        runtime.registerCapability(new StoredEnergyMeasurementReadinessCapability(runtime, bindings));
        if (!design.relays.isEmpty())
            runtime.registerCapability(new MotorRelayReadiness(bench.relays.values()
                .toArray(new ServiceRelayElm[design.relays.size()])));
        if (design.isolated) runtime.registerCapability(new SeparateReturns(design, bindings));
        Vector<String> wiring = new Vector<String>();
        for (String[] pad : pads()) { wiring.add(pad[0]); wiring.add(pad[1]); }
        GeneratedChallengeBehaviorContract behavior = new GeneratedChallengeBehaviorAdapter(
            new SweptBoardValidator(wiring.toArray(new String[wiring.size()])), new SweptFaultValidator(),
            new SweptRepairValidator());
        connections.declareConnectorHarness("J1", kit.vinInput, 1, kit.supply, 0);
        if (design.secondSupply != null)
            connections.declareConnectorHarness(design.secondConnector(), bench.secondInput, 1,
                bench.secondSupply, 0);
        for (int i = 0; i < offBoard.size(); i++)
            connections.declareConnectorHarness(design.connector(offBoard.get(i)), backing.get(i), 0,
                backing.get(i), 1);
        ImportedFamilyState state = ImportedFamilyState.of(analysis, bench);
        return new GeneratedBoardInstance(board, kit.elements, seed, FAMILY_ID, VARIANT,
            "Imported circuit board, seed " + seed,
            components, power, connections, behavior,
            ProceduralPcbLayout.generate(board, seed, FAMILY_ID), specs, faultBinding, operational,
            new GeneratedChallengeDefinition("IMPORTED_CIRCUIT_V1", FAMILY_ID, VARIANT, seed,
                scenarios(state), "Repair verified. The circuit does what was described again.",
                fault, faultBinding, behavior),
            state, runtime, null, false, faults, null, new Provider(seed, analysis, state));
    }

    private static final String[] LEGS = { "B", "C", "E" };

    private String chipPin(int pin) {
        return design.chipSpecification().physicalPackage().getTerminalIds().get(pin);
    }

    /** The chip is one package that owns any fault inside it. */
    private void installChip(PhysicalBoardRuntime runtime, BoardPhysicalSpecifications specs,
            GeneratedComponentConnectionBindings connections, BoardSimulationBindings bindings,
            ImportedBench bench, GeneratedFaultBinding fault) {
        PoweredChipSpecification spec = design.chipSpecification();
        for (int i = 0; i < bench.chip.getPostCount(); i++)
            connections.bind("U1", "U1." + chipPin(i), bindings.getEndpoint("U1." + chipPin(i)),
                ServiceBoardKit.post(bench.chip, i), bench.chipLeads[i]);
        Vector<CircuitElm> backing = new Vector<CircuitElm>();
        backing.add(bench.chip);
        runtime.createSlot("U1").install(new PhysicalServicePart("U1_ORIGINAL", spec,
            specs.getNameplate("U1"), spec.physicalPackage(), backing,
            new PhysicalPartProvenance(PhysicalPartProvenance.GENERATED_ORIGINAL, "U1"), fault));
    }

    private static GeneratedFaultCandidate candidate(ImportedBench bench, long seed,
            ImportedAnalysis.Failure failure) {
        String id = failure.componentId, fault = faultId(failure);
        if (bench.relays.containsKey(id))
            return new GeneratedFaultCandidate(new GeneratedFaultBinding(new GeneratedFault(fault,
                failure.contact ? GeneratedFaultType.RELAY_CONTACT_OPEN :
                    GeneratedFaultType.RELAY_COIL_OPEN, id, FAMILY_ID, seed),
                new RelayFaultEffect(bench.relays.get(id), !failure.contact)), true);
        if (failure.unit >= 0)
            return GeneratedFaultEngine.chipOutputOpen(fault, FAMILY_ID, seed, id, bench.chip,
                failure.unit);
        if (failure.shorted)
            return GeneratedFaultEngine.resistiveShort(fault, bench.diodes.containsKey(id) ?
                GeneratedFaultType.DIODE_SHORT : GeneratedFaultType.CAPACITOR_SHORT, FAMILY_ID, seed, id,
                bench.bridges.get(id));
        if (bench.resistors.containsKey(id))
            return GeneratedFaultEngine.resistorOpen(fault, FAMILY_ID, seed, id,
                bench.resistors.get(id).openSwitch);
        if (bench.lamps.containsKey(id))
            return GeneratedFaultEngine.ledOpen(fault, FAMILY_ID, seed, id, bench.lamps.get(id).isolation);
        if (bench.diodes.containsKey(id))
            return GeneratedFaultEngine.diodeOpen(fault, FAMILY_ID, seed, id,
                bench.diodes.get(id).openSwitch);
        if (bench.transistors.containsKey(id))
            return GeneratedFaultEngine.transistorCollectorOpen(fault, FAMILY_ID, seed, id,
                bench.transistors.get(id).collectorSwitch);
        SwitchElm open = bench.capacitors.get(id).openSwitch;
        return bench.design.circuit.element(id).polarized ?
            GeneratedFaultEngine.capacitorPositiveLeadOpen(fault, FAMILY_ID, seed, id, open) :
            GeneratedFaultEngine.ceramicCapacitorOpen(fault, FAMILY_ID, seed, id, open);
    }

    /** A relay is one part with five legs that owns a fault in its coil or its contacts. */
    private static void installRelay(PhysicalBoardRuntime runtime,
            GeneratedComponentConnectionBindings connections, BoardSimulationBindings bindings,
            ImportedBench bench, ImportedCircuit.Element part, GeneratedFaultBinding fault) {
        String id = part.id;
        ServiceRelayElm relay = bench.relays.get(id);
        for (int i = 0; i < RelaySpecification.TERMINALS.length; i++) {
            String pad = id + "." + RelaySpecification.TERMINALS[i];
            connections.bind(id, pad, bindings.getEndpoint(pad),
                ServiceBoardKit.post(relay, RelaySpecification.POSTS[i]), bench.relayLeads.get(id)[i]);
        }
        PhysicalRelayPart original = new PhysicalRelayPart(id + "_ORIGINAL",
            new RelaySpecification(part.value), relay, fault,
            new PhysicalPartProvenance(PhysicalPartProvenance.GENERATED_ORIGINAL, id));
        runtime.registerCapability(new ReplaceableRelayCapability(ReplaceableRelayCapability.ID,
            runtime.createSlot(id), original, bench.relayLeads.get(id),
            new ReplaceableRelayCapability.DischargeGuard() {
                public boolean isDischarged(GeneratedBoardInstance owner, String componentId) {
                    return MotorRelayReadiness.isDischarged(owner);
                }
            }));
    }

    /** A meter has no common point between two sources that share nothing. */
    private static final class SeparateReturns implements MeasurementReferenceCapability {
        private final ImportedDesign design;
        private final BoardSimulationBindings bindings;
        SeparateReturns(ImportedDesign design, BoardSimulationBindings bindings) {
            this.design = design; this.bindings = bindings;
        }
        public String getCapabilityId() { return "IMPORTED_SEPARATE_RETURNS"; }
        public MeasurementReferencePolicy.Result assessReference(MeasurementReferencePolicy.Mode mode,
                CircuitPostMeasurementEndpoint red, CircuitPostMeasurementEndpoint black) {
            String first = bindings.getNetIdForEndpoint(red), second = bindings.getNetIdForEndpoint(black);
            // A part lifted off the board is measured on its own.
            if (first == null || second == null) return MeasurementReferencePolicy.notApplicable();
            return design.onSecondSide(first) == design.onSecondSide(second) ?
                new MeasurementReferencePolicy.Result(MeasurementReferencePolicy.Decision.ADMITTED,
                    "SAME_RESOLVED_REFERENCE") :
                new MeasurementReferencePolicy.Result(MeasurementReferencePolicy.Decision.REJECTED,
                    "ISOLATION_BOUNDARY");
        }
    }

    private static PhysicalPackage capacitorPackage(ImportedCircuit.Element part) {
        return part.polarized ? PhysicalPackages.RADIAL_ELECTROLYTIC_CAPACITOR :
            PhysicalPackages.RADIAL_CERAMIC_CAPACITOR;
    }

    private void bindPads(BoardSimulationBindings bindings, ImportedBench bench,
            Vector<ImportedCircuit.Element> parts, Vector<? extends CircuitElm> elements) {
        for (int i = 0; i < parts.size(); i++)
            for (int post = 0; post < 2; post++)
                bindings.bindPad(design.connector(parts.get(i)) + "." + (post + 1),
                    ServiceBoardKit.post(elements.get(i), post));
    }

    private static CircuitMeasurementEndpoint netEndpoint(ImportedBench bench, String net) {
        if ("VCC".equals(net)) return ServiceBoardKit.post(bench.kit.vinInput, 1);
        if ("GND".equals(net)) return ServiceBoardKit.post(bench.kit.ground, 0);
        return ServiceBoardKit.post(bench.copper.get(net), 0);
    }

    /** One complaint per output, position and way of being wrong that some fault produces. */
    private GeneratedScenarioCatalog<GeneratedObservedBehavior> scenarios(
            final ImportedFamilyState state) {
        Vector<GeneratedScenario<GeneratedObservedBehavior>> result =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        for (ImportedAnalysis.Complaint complaint : analysis.complaints) {
            ImportedCircuit.Element output = design.outputs().get(complaint.output);
            String id = "IMPORT_" + complaint.wrong.name() + "_" + output.id + "_S" + complaint.state;
            Symptom symptom = new Symptom(state, complaint);
            result.add(new GeneratedScenario<GeneratedObservedBehavior>(id, id, text(complaint, output),
                GeneratedObservedBehavior.IMPORTED_OUTPUT_WRONG, symptom, symptom));
        }
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(result);
    }

    private String text(ImportedAnalysis.Complaint complaint, ImportedCircuit.Element output) {
        String name = design.outputName(output);
        boolean led = output.kind == ImportedCircuit.Kind.LED;
        String what;
        switch (complaint.wrong) {
        case DARK: what = led ? " stays dark." : " gets no power."; break;
        case LIT: what = led ? " is lit when it should be off." :
            " stays powered when it should be off."; break;
        case LEVEL: what = led ? " is not at its usual brightness." :
            " does not get its usual voltage."; break;
        case EARLY: what = " comes on at once instead of after a moment."; break;
        case SLOW: what = " now takes a moment to come on; it used to come on at once."; break;
        default: what = " stays on instead of going off after a moment.";
        }
        String result = design.switches.isEmpty() ? name + what :
            design.when(complaint.state) + ", " + name + what;
        return Character.toUpperCase(result.charAt(0)) + result.substring(1);
    }

    private static final class Symptom implements GeneratedScenarioCompatibility<GeneratedObservedBehavior>,
            GeneratedScenarioPresentation<GeneratedObservedBehavior> {
        private final ImportedFamilyState state;
        private final ImportedAnalysis.Complaint complaint;
        Symptom(ImportedFamilyState state, ImportedAnalysis.Complaint complaint) {
            this.state = state; this.complaint = complaint;
        }
        public boolean matches(GeneratedBoardInstance instance, BoardModificationController modifications,
                BoardPowerState powerState, GeneratedObservedBehavior observed) {
            return powerState == BoardPowerState.POWERED && instance.getFamilyState() == state &&
                state.shows(CircuitElm.sim, instance, complaint);
        }
        public void present(CirSim sim, GeneratedBoardInstance instance,
                GeneratedObservedBehavior observed) {
            state.present(sim, instance, complaint.state);
        }
    }

    /** Pad id and net id of every pad: connectors, then the board parts in their listed order. */
    private Vector<String[]> pads() {
        Vector<String[]> result = new Vector<String[]>();
        result.add(new String[] { "J1.1", "VCC" });
        result.add(new String[] { "J1.2", "GND" });
        Vector<ImportedCircuit.Element> offBoard = new Vector<ImportedCircuit.Element>(design.switches);
        offBoard.addAll(design.loads);
        for (ImportedCircuit.Element part : offBoard)
            for (int post = 0; post < 2; post++)
                result.add(new String[] { design.connector(part) + "." + (post + 1), design.net(part, post) });
        for (ImportedCircuit.Element part : design.resistors)
            for (int post = 0; post < 2; post++)
                result.add(new String[] { part.id + "." + (post + 1), design.net(part, post) });
        for (ImportedCircuit.Element part : design.leds) {
            result.add(new String[] { part.id + ".A", design.net(part, 0) });
            result.add(new String[] { part.id + ".K", design.net(part, 1) });
        }
        for (ImportedCircuit.Element part : design.diodes) {
            result.add(new String[] { part.id + ".A", design.net(part, 0) });
            result.add(new String[] { part.id + ".K", design.net(part, 1) });
        }
        for (ImportedCircuit.Element part : design.transistors)
            for (int pin = 0; pin < 3; pin++)
                result.add(new String[] { part.id + "." + LEGS[pin], design.net(part, pin) });
        for (ImportedCircuit.Element part : design.capacitors) {
            Vector<String> pins = capacitorPackage(part).getTerminalIds();
            for (int post = 0; post < 2; post++)
                result.add(new String[] { part.id + "." + pins.get(post), design.net(part, post) });
        }
        for (int i = 0; design.hasChip() && i < design.chipKind().pinCount; i++)
            result.add(new String[] { "U1." + chipPin(i), design.chipNets()[i] });
        if (design.secondSupply != null) {
            result.add(new String[] { design.secondConnector() + ".1", "VCC2" });
            result.add(new String[] { design.secondConnector() + ".2", design.isolated ? "GND2" : "GND" });
        }
        for (ImportedCircuit.Element part : design.relays)
            for (int i = 0; i < RelaySpecification.TERMINALS.length; i++)
                result.add(new String[] { part.id + "." + RelaySpecification.TERMINALS[i],
                    design.net(part, RelaySpecification.POSTS[i]) });
        return result;
    }

    /** The board's parts and nets, which no seed changes. */
    TroubleshootBoard createBoard() {
        Vector<String> nets = new Vector<String>();
        nets.add("VCC"); nets.add("GND");
        nets.addAll(design.innerNets());
        for (String net : design.hasChip() ? design.chipNets() : new String[0])
            if (ImportedDesign.UNUSED_NET.equals(net)) nets.add(net);
        Vector<Object[]> parts = new Vector<Object[]>();
        parts.add(new Object[] { "J1", "CONNECTOR", PhysicalPackages.THROUGH_HOLE_CONNECTOR_2 });
        for (ImportedCircuit.Element part : design.switches)
            parts.add(new Object[] { design.connector(part), "CONNECTOR",
                PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, design.connector(part) + " " + part.id });
        for (ImportedCircuit.Element part : design.loads)
            parts.add(new Object[] { design.connector(part), "CONNECTOR",
                PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, design.connector(part) + " LOAD" });
        for (ImportedCircuit.Element part : design.resistors)
            parts.add(new Object[] { part.id, "RESISTOR", PhysicalPackages.AXIAL_RESISTOR });
        for (ImportedCircuit.Element part : design.leds)
            parts.add(new Object[] { part.id, "LED", PhysicalPackages.THROUGH_HOLE_LED });
        for (ImportedCircuit.Element part : design.diodes)
            parts.add(new Object[] { part.id, "DIODE", PhysicalPackages.AXIAL_DIODE });
        for (ImportedCircuit.Element part : design.transistors)
            parts.add(new Object[] { part.id, "NPN", PhysicalPackages.TO92_NPN });
        for (ImportedCircuit.Element part : design.capacitors)
            parts.add(new Object[] { part.id, "CAPACITOR", capacitorPackage(part) });
        if (design.hasChip())
            parts.add(new Object[] { "U1", "IC", design.chipSpecification().physicalPackage() });
        for (ImportedCircuit.Element part : design.relays)
            parts.add(new Object[] { part.id, "RELAY", PhysicalPackages.RELAY_SPDT });
        if (design.secondSupply != null)
            parts.add(new Object[] { design.secondConnector(), "CONNECTOR",
                PhysicalPackages.THROUGH_HOLE_CONNECTOR_2, design.secondConnector() + " SUPPLY 2" });
        Vector<ExternalBoardPowerInput> more = new Vector<ExternalBoardPowerInput>();
        if (design.secondSupply != null)
            more.add(new ExternalBoardPowerInput("VIN2_INPUT", design.secondConnector() + ".1",
                design.secondConnector() + ".2", "VCC2", design.isolated ? "GND2" : "GND"));
        Vector<String> flat = new Vector<String>();
        for (String[] pad : pads()) { flat.add(pad[0]); flat.add(pad[1]); }
        return ServiceBoardKit.board(FAMILY_ID, "TSJ IMPORT", nets.toArray(new String[nets.size()]),
            parts.toArray(new Object[parts.size()][]), flat.toArray(new String[flat.size()]),
            design.hasChip() ? chipGroups() : null, more);
    }

    /**
     * Keep the chip with what feeds its inputs, and each lamp with its parts. A two-row chip on
     * one copper face rarely routes when its neighbours are placed anywhere.
     */
    private HashMap<String, String> chipGroups() {
        Vector<String> inputs = new Vector<String>(), lamps = new Vector<String>();
        for (ImportedCircuit.Element unit : design.chipUnits())
            for (int post = 0; post < 2; post++) inputs.add(design.net(unit, post));
        for (ImportedCircuit.Element led : design.leds)
            for (int post = 0; post < 2; post++) lamps.add(design.net(led, post));
        for (String supply : new String[] { "VCC", "GND" }) {
            while (inputs.remove(supply)) { }
            while (lamps.remove(supply)) { }
        }
        HashMap<String, String> result = new HashMap<String, String>();
        for (String[] pad : pads()) {
            String id = pad[0].substring(0, pad[0].indexOf('.'));
            if (id.startsWith("J")) continue;
            if ("U1".equals(id) || !id.startsWith("LED") && inputs.contains(pad[1]))
                result.put(id, "Chip");
            else if (!result.containsKey(id))
                result.put(id, id.startsWith("LED") || lamps.contains(pad[1]) ? "Lamps" : "Passives");
            else if ("Passives".equals(result.get(id)) && lamps.contains(pad[1])) result.put(id, "Lamps");
        }
        return result;
    }

    /**
     * DC volts at every pad in every switch position, then each part with power off. With a
     * capacitor, every position is also emptied, switched on and read early.
     */
    private static final class Provider extends LeafDiagnosticProvider {
        private final ImportedAnalysis analysis;
        private final ImportedDesign design;
        private final ImportedFamilyState state;

        Provider(long seed, ImportedAnalysis analysis, ImportedFamilyState state) {
            super(seed);
            this.analysis = analysis;
            design = analysis.design;
            this.state = state;
        }

        public String getProviderId() { return PROVIDER; }

        public GeneratedDiagnosticPlan getDiagnosticPlan() {
            // Pads that share copper read the same, so each net is read once. That keeps the proof
            // of a board with several switch positions inside the generation budget.
            Vector<String> probes = poweredPads();
            // A circuit with a return of its own is read against that return.
            if (design.isolated) probes.add(design.secondConnector() + ".2");
            // The early readings are taken at the outputs' own pads.
            for (ImportedCircuit.Element led : design.timed() ? design.leds :
                    new Vector<ImportedCircuit.Element>())
                if (!probes.contains(led.id + ".A")) probes.add(led.id + ".A");
            for (ImportedCircuit.Element load : design.timed() ? design.loads :
                    new Vector<ImportedCircuit.Element>())
                for (String pin : new String[] { ".1", ".2" })
                    if (!probes.contains(design.connector(load) + pin) &&
                            !"J1.2".equals(design.connector(load) + pin))
                        probes.add(design.connector(load) + pin);
            // Both ends of every part are still needed with the power off.
            for (String[] reading : unpowered())
                for (int end = 1; end < 3; end++)
                    if (!probes.contains(reading[end]) && !"J1.2".equals(reading[end]))
                        probes.add(reading[end]);
            Vector<String> inputs = new Vector<String>();
            for (int i = 0; i < design.switches.size(); i++) {
                inputs.add(state.operation(i, true));
                inputs.add(state.operation(i, false));
            }
            Vector<String> operations = new Vector<String>(inputs);
            operations.add(GeneratedBoardOperationIds.CUSTOMER_RETEST);
            inputs.add("BOARD_POWER_OFF");
            inputs.add("BOARD_POWER_ON");
            Vector<String> modes = new Vector<String>();
            modes.add("DC_VOLTAGE"); modes.add("RESISTANCE");
            if (!design.diodes.isEmpty() || !design.transistors.isEmpty()) modes.add("DIODE");
            Vector<String> isolations = new Vector<String>();
            isolations.add(WorkbenchOperation.REMOVE);
            if (design.timed()) isolations.add(WorkbenchOperation.LIFT_LEAD);
            Vector<String> waits = new Vector<String>();
            if (design.timed()) {
                for (int position = 0; position < design.stateCount(); position++) {
                    waits.add("DRAIN_" + position);
                    waits.add("EARLY_" + position);
                    waits.add("LATE_" + position);
                    waits.add("SETTLE_" + position);
                }
                waits.add("DRAIN_END");
                for (int i = 0; i < unpowered().size(); i++) waits.add("DRAIN_PART_" + i);
            } else waits.add(TEMPLATE + "_SAMPLE");
            return new GeneratedDiagnosticPlan(TEMPLATE, "J1.2", array(probes), array(modes),
                array(inputs), array(isolations),
                new String[] { WorkbenchOperation.CATALOG_INSTALL },
                new String[] { WorkbenchOperation.RECONNECT_LEAD }, array(operations), array(waits),
                new String[] { "VCC", "GND" }, 8, false, true, "NONE");
        }

        private static String[] array(Vector<String> values) {
            return values.toArray(new String[values.size()]);
        }

        public GeneratedBoardInstance generateHypothesis(GeneratedFaultCandidate hypothesis) {
            return new ImportedBoardGenerator(analysis).generate(seed, hypothesis.getHypothesisKey());
        }

        public String getCorrectCatalogId(GeneratedBoardInstance instance, String componentId) {
            if (componentId.startsWith("K"))
                return design.circuit.element(componentId).value == 5 ?
                    ReplaceableRelayCapability.COIL_5V : ReplaceableRelayCapability.COIL_12V;
            if ("U1".equals(componentId))
                return design.chipSpecification().getSpecificationId() + "_STANDARD";
            if (componentId.startsWith("LED")) return LedReplacementCatalog.CORRECT;
            if (componentId.startsWith("D")) return DiodeReplacementCatalog.CORRECT;
            if (componentId.startsWith("Q")) return NpnReplacementCatalog.CORRECT;
            if (componentId.startsWith("C")) {
                ImportedCircuit.Element part = design.circuit.element(componentId);
                long nanofarads = Math.round(part.value * 1e9);
                if (part.polarized)
                    return nanofarads == 1000 ? CapacitorReplacementCatalog.WRONG_LOW :
                        nanofarads == 33000 ? CapacitorReplacementCatalog.CORRECT :
                        CapacitorReplacementCatalog.WRONG_HIGH;
                return nanofarads == 10 ? "C_CERAMIC_10NF_25V" :
                    nanofarads == 100 ? "C_CERAMIC_100NF_25V" : "C_CERAMIC_1UF_25V";
            }
            return super.getCorrectCatalogId(instance, componentId);
        }

        public GeneratedDiagnosticProgram getObservationProgram() {
            GeneratedDiagnosticPlan plan = getDiagnosticPlan();
            GeneratedDiagnosticProgram.Builder program = GeneratedDiagnosticProgram.builder(plan);
            // A button sequence starts from switch-on, so nothing is still holding itself in.
            if (design.sequenced()) {
                for (int i = 0; i < design.switches.size(); i++)
                    program.input(state.operation(i, design.closed(0, i)));
                program.power("BOARD_POWER_OFF", BoardPowerState.UNPOWERED).settle();
                program.power("BOARD_POWER_ON", BoardPowerState.POWERED).settle();
            }
            // Each switch position differs from the one before by a single switch; a button
            // sequence is walked in its own order.
            int previous = 0;
            for (int step = 0; step < design.stateCount(); step++) {
                int position = design.sequenced() ? step : step ^ (step >> 1);
                if (design.timed() && step > 0) program.settle();
                for (int i = 0; i < design.switches.size(); i++)
                    if (step == 0 || design.closed(position, i) != design.closed(previous, i))
                        program.input(state.operation(i, design.closed(position, i)));
                previous = position;
                if (design.timed()) {
                    if (timingMatters(position)) switchOn(program, plan, position);
                    else program.waitSample("SETTLE_" + position, ImportedBench.LATE_SECONDS);
                }
                for (String pad : poweredPads())
                    program.measure(GeneratedDiagnosticProgram.Kind.DC_VOLTAGE,
                        "STATE" + position + "_DC_" + pad, pad, referenceFor(pad));
            }
            if (design.timed()) {
                program.profilePower("BOARD_POWER_OFF", BoardPowerState.UNPOWERED);
                drain(program, "DRAIN_END", ImportedBench.DISCHARGE_SECONDS);
            } else program.power("BOARD_POWER_OFF", BoardPowerState.UNPOWERED).settle();
            Vector<String[]> parts = unpowered();
            for (int i = 0; i < parts.size(); i++) {
                // The meter's own current charges a capacitor, so it is emptied before each reading.
                if (design.timed()) drain(program, "DRAIN_PART_" + i, partDrainSeconds(parts.size()));
                String kind = parts.get(i)[0], red = parts.get(i)[1], black = parts.get(i)[2];
                program.measure(GeneratedDiagnosticProgram.Kind.valueOf(kind),
                    kind + "_" + red + "_" + black, red, black);
            }
            return program.build();
        }

        /** The black pad for a voltage reading at this one: its own source's return. */
        private String referenceFor(String id) {
            for (String[] pad : new ImportedBoardGenerator(analysis).pads())
                if (pad[0].equals(id)) return design.referencePad(pad[1]);
            throw new IllegalStateException("Unknown imported pad: " + id);
        }

        /** The first pad on each net but the returns. */
        private Vector<String> poweredPads() {
            Vector<String> result = new Vector<String>(), read = new Vector<String>();
            read.add("GND");
            read.add("GND2");
            for (String[] pad : new ImportedBoardGenerator(analysis).pads())
                if (!read.contains(pad[1])) {
                    result.add(pad[0]);
                    read.add(pad[1]);
                }
            return result;
        }

        /** Every reading taken with the power off: meter setting, red pad, black pad. */
        private Vector<String[]> unpowered() {
            Vector<String[]> result = new Vector<String[]>();
            for (ImportedCircuit.Element part : design.resistors)
                passive(result, part.id + ".1", part.id + ".2");
            for (ImportedCircuit.Element part : design.capacitors) {
                Vector<String> pins = capacitorPackage(part).getTerminalIds();
                passive(result, part.id + "." + pins.get(0), part.id + "." + pins.get(1));
            }
            for (ImportedCircuit.Element part : design.diodes)
                junction(result, part.id + ".A", part.id + ".K");
            for (ImportedCircuit.Element part : design.transistors) {
                junction(result, part.id + ".B", part.id + ".E");
                junction(result, part.id + ".B", part.id + ".C");
            }
            for (ImportedCircuit.Element part : design.relays) {
                passive(result, part.id + ".A1", part.id + ".A2");
                passive(result, part.id + ".COM", part.id + ".NC");
                passive(result, part.id + ".COM", part.id + ".NO");
            }
            return result;
        }

        /** The beeper tells nothing that resistance does not, so only resistance is read. */
        private static void passive(Vector<String[]> result, String red, String black) {
            result.add(new String[] { "RESISTANCE", red, black });
        }

        private static void junction(Vector<String[]> result, String first, String second) {
            result.add(new String[] { "DIODE", first, second });
            result.add(new String[] { "DIODE", second, first });
        }

        /** Whether this position has to be watched from switch-on, not just once settled. */
        private boolean timingMatters(int position) {
            for (int output = 0; output < design.outputs().size(); output++) {
                ImportedDesign.Expect expected = design.expected(position, output);
                if (expected == ImportedDesign.Expect.DELAYED || expected == ImportedDesign.Expect.BRIEF)
                    return true;
            }
            for (ImportedAnalysis.Complaint complaint : analysis.complaints)
                if (complaint.state == position && complaint.wrong == ImportedAnalysis.Wrong.SLOW)
                    return true;
            return false;
        }

        /** Shares what is left of the program's waiting time between the readings. */
        private double partDrainSeconds(int readings) {
            double used = ImportedBench.DISCHARGE_SECONDS;
            for (int position = 0; position < design.stateCount(); position++)
                used += ImportedBench.LATE_SECONDS +
                    (timingMatters(position) ? ImportedBench.DISCHARGE_SECONDS : 0);
            double share = (GeneratedDiagnosticProgram.MAX_TOTAL_WAIT_SECONDS - used) / readings;
            return Math.min(1, Math.floor(share * 100) / 100);
        }

        /** Empties the board, switches it on and reads the outputs before they have settled. */
        private void switchOn(GeneratedDiagnosticProgram.Builder program, GeneratedDiagnosticPlan plan,
                int position) {
            program.profilePower("BOARD_POWER_OFF", BoardPowerState.UNPOWERED);
            drain(program, "DRAIN_" + position, ImportedBench.DISCHARGE_SECONDS);
            program.profilePower("BOARD_POWER_ON", BoardPowerState.POWERED)
                .waitSample("EARLY_" + position, ImportedBench.EARLY_SECONDS);
            for (ImportedCircuit.Element part : design.leds)
                program.measure(GeneratedDiagnosticProgram.Kind.DC_VOLTAGE,
                    "EARLY" + position + "_DC_" + part.id, part.id + ".A", referenceFor(part.id + ".A"));
            for (ImportedCircuit.Element part : design.loads)
                program.measure(GeneratedDiagnosticProgram.Kind.DC_VOLTAGE,
                    "EARLY" + position + "_DC_" + design.connector(part), design.connector(part) + ".1",
                    design.connector(part) + ".2");
            program.waitSample("LATE_" + position, ImportedBench.LATE_SECONDS - ImportedBench.EARLY_SECONDS);
        }

        /** Waits, with the power off, until the meter will read resistance again. */
        private void drain(GeneratedDiagnosticProgram.Builder program, String id, double seconds) {
            ImportedCircuit.Element part = design.capacitors.get(0);
            Vector<String> pins = capacitorPackage(part).getTerminalIds();
            program.waitForReadinessSample(id, GeneratedDiagnosticProgram.Kind.RESISTANCE,
                part.id + "." + pins.get(0), part.id + "." + pins.get(1), seconds).settle();
        }
    }
}
