package com.lushprojects.circuitjs1.client;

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

    static String faultId(String componentId) { return "IMPORT_" + componentId + "_OPEN"; }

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

        Vector<GeneratedFaultCandidate> faults = new Vector<GeneratedFaultCandidate>();
        for (String id : analysis.faults)
            faults.add(bench.resistors.containsKey(id) ?
                GeneratedFaultEngine.resistorOpen(faultId(id), FAMILY_ID, seed, id,
                    bench.resistors.get(id).openSwitch) :
                GeneratedFaultEngine.ledOpen(faultId(id), FAMILY_ID, seed, id,
                    bench.lamps.get(id).isolation));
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
        for (ImportedCircuit.Element part : design.resistors)
            for (int post = 0; post < 2; post++)
                bindings.bindPad(part.id + "." + (post + 1), netEndpoint(bench, design.net(part, post)));
        for (ImportedCircuit.Element part : design.leds) {
            // The anode pad is read on its own lead copper, the cathode on its net.
            bindings.bindPad(part.id + ".A",
                ServiceBoardKit.post(bench.lamps.get(part.id).anodeTrace, 1));
            bindings.bindPad(part.id + ".K", netEndpoint(bench, design.net(part, 1)));
        }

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

        GeneratedComponentConnectionBindings connections = new GeneratedComponentConnectionBindings(board);
        for (ImportedCircuit.Element part : design.resistors)
            kit.install(runtime, specs, components, connections, bindings, bench.resistors.get(part.id),
                part.id.equals(fault.getTargetComponentId()) ? faultBinding : null);
        for (ImportedCircuit.Element part : design.leds)
            kit.install(runtime, specs, connections, bindings, bench.lamps.get(part.id),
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

        runtime.registerCapability(new StoredEnergyMeasurementReadinessCapability(runtime, bindings));
        Vector<String> wiring = new Vector<String>();
        for (String[] pad : pads()) { wiring.add(pad[0]); wiring.add(pad[1]); }
        GeneratedChallengeBehaviorContract behavior = new GeneratedChallengeBehaviorAdapter(
            new SweptBoardValidator(wiring.toArray(new String[wiring.size()])), new SweptFaultValidator(),
            new SweptRepairValidator());
        connections.declareConnectorHarness("J1", kit.vinInput, 1, kit.supply, 0);
        for (int i = 0; i < offBoard.size(); i++)
            connections.declareConnectorHarness(design.connector(offBoard.get(i)), backing.get(i), 0,
                backing.get(i), 1);
        ImportedFamilyState state = new ImportedFamilyState(analysis, bench);
        return new GeneratedBoardInstance(board, kit.elements, seed, FAMILY_ID, VARIANT,
            "Imported circuit board, seed " + seed,
            components, power, connections, behavior,
            ProceduralPcbLayout.generate(board, seed, FAMILY_ID), specs, faultBinding, operational,
            new GeneratedChallengeDefinition("IMPORTED_CIRCUIT_V1", FAMILY_ID, VARIANT, seed,
                scenarios(state), "Repair verified. The circuit does what was described again.",
                fault, faultBinding, behavior),
            state, runtime, null, false, faults, null, new Provider(seed, analysis, state));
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
        String what = complaint.wrong == ImportedAnalysis.Wrong.DARK ?
                (led ? " stays dark." : " gets no power.") :
            complaint.wrong == ImportedAnalysis.Wrong.LIT ?
                (led ? " is lit when it should be off." : " stays powered when it should be off.") :
                (led ? " is not at its usual brightness." : " does not get its usual voltage.");
        String result = design.switches.isEmpty() ? name + what :
            "With " + design.stateLabel(complaint.state) + ", " + name + what;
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

    /** Pad id and net id of every pad, in connector, resistor, LED order. */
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
        return result;
    }

    /** The board's parts and nets, which no seed changes. */
    TroubleshootBoard createBoard() {
        Vector<String> nets = new Vector<String>();
        nets.add("VCC"); nets.add("GND");
        nets.addAll(design.innerNets());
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
        Vector<String> flat = new Vector<String>();
        for (String[] pad : pads()) { flat.add(pad[0]); flat.add(pad[1]); }
        return ServiceBoardKit.board(FAMILY_ID, "TSJ IMPORT", nets.toArray(new String[nets.size()]),
            parts.toArray(new Object[parts.size()][]), flat.toArray(new String[flat.size()]));
    }

    /** DC volts at every pad in every switch position, then each resistor with power off. */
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
            Vector<String> probes = new Vector<String>();
            for (String[] pad : new ImportedBoardGenerator(analysis).pads())
                if (!"J1.2".equals(pad[0])) probes.add(pad[0]);
            Vector<String> inputs = new Vector<String>();
            for (int i = 0; i < design.switches.size(); i++) {
                inputs.add(state.operation(i, true));
                inputs.add(state.operation(i, false));
            }
            Vector<String> operations = new Vector<String>(inputs);
            operations.add(GeneratedBoardOperationIds.CUSTOMER_RETEST);
            inputs.add("BOARD_POWER_OFF");
            inputs.add("BOARD_POWER_ON");
            return new GeneratedDiagnosticPlan(TEMPLATE, "J1.2", array(probes),
                new String[] { "DC_VOLTAGE", "RESISTANCE", "CONTINUITY" }, array(inputs),
                new String[] { WorkbenchOperation.REMOVE },
                new String[] { WorkbenchOperation.CATALOG_INSTALL },
                new String[] { WorkbenchOperation.RECONNECT_LEAD }, array(operations),
                new String[] { TEMPLATE + "_SAMPLE" }, new String[] { "VCC", "GND" }, 8, false, true,
                "NONE");
        }

        private static String[] array(Vector<String> values) {
            return values.toArray(new String[values.size()]);
        }

        public GeneratedBoardInstance generateHypothesis(GeneratedFaultCandidate hypothesis) {
            return new ImportedBoardGenerator(analysis).generate(seed, hypothesis.getHypothesisKey());
        }

        public String getCorrectCatalogId(GeneratedBoardInstance instance, String componentId) {
            if (componentId.startsWith("LED")) return LedReplacementCatalog.CORRECT;
            return super.getCorrectCatalogId(instance, componentId);
        }

        public GeneratedDiagnosticProgram getObservationProgram() {
            GeneratedDiagnosticPlan plan = getDiagnosticPlan();
            GeneratedDiagnosticProgram.Builder program = GeneratedDiagnosticProgram.builder(plan);
            // Each position differs from the one before by a single switch.
            for (int step = 0; step < design.stateCount(); step++) {
                int position = step ^ (step >> 1);
                for (int i = 0; i < design.switches.size(); i++)
                    if (step == 0 || ((position ^ ((step - 1) ^ ((step - 1) >> 1))) & (1 << i)) != 0)
                        program.input(state.operation(i, design.closed(position, i)));
                dcSweep(program, plan, "STATE" + position);
            }
            program.power("BOARD_POWER_OFF", BoardPowerState.UNPOWERED).settle();
            for (ImportedCircuit.Element part : design.resistors)
                passivePair(program, part.id + ".1", part.id + ".2");
            return program.build();
        }
    }
}
