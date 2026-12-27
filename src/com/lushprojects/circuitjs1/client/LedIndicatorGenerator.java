package com.lushprojects.circuitjs1.client;

import java.util.Random;
import java.util.Vector;

class LedIndicatorGenerator {
    static final String DIRECT_SERIES_VARIANT = "DIRECT_SERIES";
    /**
     * E08: the LED indicator with a hairline-cracked trace, repaired with a player jumper.
     * The id appears in the replay code and menu, so it must not name the fault.
     */
    static final String TRACE_REPAIR_FAMILY_ID = "LED_INDICATOR_B";
    /** Unchanged placement/routing stream name, so each seed keeps its board layout. */
    private static final String TRACE_REPAIR_LAYOUT_STREAM = "LED_TRACE_REPAIR";
    static final String TRACE_REPAIR_VARIANT = "DIRECT_SERIES_TRACE";
    private static final double LED_FORWARD_VOLTAGE = 2.1;
    private static final double TARGET_CURRENT = .010;
    private static final double[] SUPPLY_VOLTAGES = { 5, 9, 12 };
    private static final double[] RESISTOR_VALUES = { 330, 680, 1000 };

    GeneratedBoardInstance generate(long seed) {
        return generate(seed, null);
    }

    GeneratedBoardInstance generateForFaultVerification(long seed, GeneratedFaultType type) {
        if (type != GeneratedFaultType.RESISTOR_OPEN &&
                type != GeneratedFaultType.RESISTOR_INCORRECT_VALUE &&
                type != GeneratedFaultType.LED_OPEN)
            throw new IllegalArgumentException("Unsupported LED diagnostic fault: " + type);
        return generate(seed, type);
    }

    GeneratedBoardInstance generateTraceRepair(long seed) {
        return generate(seed, null, true, null);
    }

    /** Builds the board for one exact hypothesis of the trace-repair population. */
    GeneratedBoardInstance generateTraceRepairHypothesis(long seed, String hypothesisKey) {
        return generate(seed, null, true, hypothesisKey);
    }

    private GeneratedBoardInstance generate(long seed, GeneratedFaultType forcedType) {
        return generate(seed, forcedType, false, null);
    }

    private GeneratedBoardInstance generate(long seed, GeneratedFaultType forcedType,
            boolean traceRepair, String hypothesisKey) {
        final String familyId = traceRepair ? TRACE_REPAIR_FAMILY_ID : "LED_INDICATOR";
        final String variantId = traceRepair ? TRACE_REPAIR_VARIANT : DIRECT_SERIES_VARIANT;
        Random random = new Random(seed);
        int valueIndex = random.nextInt(SUPPLY_VOLTAGES.length);
        double supplyVoltage = SUPPLY_VOLTAGES[valueIndex];
        double resistorValue = RESISTOR_VALUES[valueIndex];
        TroubleshootBoard board = createBoard(familyId);
        BoardPhysicalSpecifications physicalSpecifications = new BoardPhysicalSpecifications();
        physicalSpecifications.addPhysicalDefinition("J1",
            new BasicPhysicalSpecification("J1_CONNECTOR"),
            new PhysicalNameplate("J1", "Power input connector"),
            PhysicalPackages.THROUGH_HOLE_CONNECTOR_2);
        StandardPhysicalDefinitionProviders.RESISTOR.add(physicalSpecifications,
            new ResistorNameplate("R1", resistorValue, 5));
        physicalSpecifications.addPowerInputNameplate(new PowerInputNameplate("VIN_INPUT",
            supplyVoltage));
        LedNameplate ledNameplate = new LedNameplate("LED1", "Generic red LED", "default-led",
            1, 0, 0);
        StandardPhysicalDefinitionProviders.LED.add(physicalSpecifications, ledNameplate);

        DCVoltageElm supply = new LimitedDcSupplyElm(160, 320);
        supply.drag(160, 160);
        supply.maxVoltage = supplyVoltage;

        SwitchElm isolationSwitch = new SwitchElm(160, 160);
        isolationSwitch.drag(240, 160);

        SwitchElm connectorFaultSwitch = new SwitchElm(240, 160);
        connectorFaultSwitch.drag(272, 160);
        // The trace-repair variant lays each crackable trace as two series switches instead of a
        // wire: the player's cut switch next to the pad, then the hidden crack.
        SwitchElm vinCut = traceRepair ? new SwitchElm(272, 160) : null;
        if (vinCut != null) vinCut.drag(288, 160);
        CircuitElm vinTrace = traceRepair ? new SwitchElm(288, 160) : new WireElm(272, 160);
        vinTrace.drag(320, 160);
        WireElm r1Lead1Link = new WireElm(320, 160);
        r1Lead1Link.drag(400, 240);
        ResistorElm resistor = new ResistorElm(400, 240);
        resistor.drag(480, 240);
        resistor.setResistance(resistorValue);

        SwitchElm r1FaultIsolation = new SwitchElm(480, 240);
        r1FaultIsolation.drag(512, 240);

        ResistorReplacementCatalog resistorCatalog = new ResistorReplacementCatalog();
        WireElm r1Lead2Link = new WireElm(512, 240);
        r1Lead2Link.drag(560, 160);
        SwitchElm ledNodeCut = traceRepair ? new SwitchElm(560, 160) : null;
        if (ledNodeCut != null) ledNodeCut.drag(576, 160);
        CircuitElm ledNodeTrace = traceRepair ? new SwitchElm(576, 160) : new WireElm(560, 160);
        ledNodeTrace.drag(640, 160);
        WireElm ledAnodeLink = new WireElm(640, 160);
        ledAnodeLink.drag(688, 240);
        SwitchElm ledFaultIsolation = new SwitchElm(688, 240);
        ledFaultIsolation.drag(720, 240);
        LEDElm led = new LEDElm(720, 240);
        led.drag(800, 240);
        led.modelName = ledNameplate.getModelName();
        led.setup();
        led.colorR = ledNameplate.getRed();
        led.colorG = ledNameplate.getGreen();
        led.colorB = ledNameplate.getBlue();
        WireElm ledCathodeLink = new WireElm(800, 240);
        ledCathodeLink.drag(800, 160);

        GroundElm ground = new GroundElm(800, 160);
        ground.drag(800, 192);

        WireElm supplyReturn = new WireElm(160, 320);
        supplyReturn.drag(800, 320);
        WireElm groundReturn = new WireElm(800, 320);
        groundReturn.drag(800, 160);

        Vector<CircuitElm> elements = new Vector<CircuitElm>();
        elements.add(supply);
        elements.add(isolationSwitch);
        elements.add(connectorFaultSwitch);
        if (vinCut != null) elements.add(vinCut);
        elements.add(vinTrace);
        elements.add(r1Lead1Link);
        elements.add(resistor);
        elements.add(r1Lead2Link);
        if (ledNodeCut != null) elements.add(ledNodeCut);
        elements.add(ledNodeTrace);
        elements.add(ledAnodeLink);
        elements.add(ledFaultIsolation);
        elements.add(led);
        elements.add(ledCathodeLink);
        elements.add(ground);
        elements.add(supplyReturn);
        elements.add(groundReturn);

        GeneratedComponentBindings componentBindings = new GeneratedComponentBindings(board);
        componentBindings.bindComponent("R1", resistor);
        componentBindings.bindComponent("LED1", led);
        GeneratedComponentOperationalStates operationalStates =
            new GeneratedComponentOperationalStates();
        operationalStates.bindLed("LED1", led);
        Vector<GeneratedFaultCandidate> faultCandidates =
            new Vector<GeneratedFaultCandidate>();
        faultCandidates.add(GeneratedFaultEngine.resistorOpen("LED_R1_OPEN", familyId,
            seed, "R1", r1FaultIsolation));
        faultCandidates.add(GeneratedFaultEngine.resistorIncorrectValue(
            "LED_R1_INCORRECT_VALUE", familyId, seed, "R1", resistor,
            resistorValue, resistorValue * 100));
        faultCandidates.add(GeneratedFaultEngine.ledOpen("LED_LED1_OPEN", familyId,
            seed, "LED1", ledFaultIsolation));
        faultCandidates.add(GeneratedFaultEngine.connectorOpenPath("LED_J1_OPEN_PATH",
            familyId, seed, "J1", connectorFaultSwitch, false));
        Vector<GeneratedFaultCandidate> normalCandidates = new Vector<GeneratedFaultCandidate>();
        if (traceRepair) {
            // The crack hypotheses come first; the part faults stay in the population as
            // decoys so the player cannot assume a crack from the family alone.
            faultCandidates.clear();
            faultCandidates.add(GeneratedFaultEngine.traceCrack("LED_TRACE_VIN_R1_CRACK", familyId,
                seed, "VIN_R1_TRACE", (SwitchElm) vinTrace, "J1.1", "R1.1"));
            faultCandidates.add(GeneratedFaultEngine.traceCrack("LED_TRACE_R1_LED_CRACK", familyId,
                seed, "R1_LED_TRACE", (SwitchElm) ledNodeTrace, "R1.2", "LED1.A"));
            faultCandidates.add(GeneratedFaultEngine.resistorOpen("LED_R1_OPEN", familyId,
                seed, "R1", r1FaultIsolation));
            faultCandidates.add(GeneratedFaultEngine.ledOpen("LED_LED1_OPEN", familyId,
                seed, "LED1", ledFaultIsolation));
            normalCandidates.add(faultCandidates.get(0));
            normalCandidates.add(faultCandidates.get(1));
        } else {
            normalCandidates.add(faultCandidates.get(0));
            normalCandidates.add(faultCandidates.get(1));
        }
        GeneratedFaultEngine.clearAll(faultCandidates);
        GeneratedFaultCandidate selectedFault = hypothesisKey != null ?
            GeneratedFaultEngine.selectHypothesis(hypothesisKey, faultCandidates) :
            traceRepair ? GeneratedFaultEngine.select(seed, normalCandidates) :
            forcedType == null ?
            selectNormalFault(seed, faultCandidates, normalCandidates) :
            GeneratedFaultEngine.select(forcedType, faultCandidates);
        for (GeneratedFaultCandidate candidate : faultCandidates)
            for (CircuitElm privateElement : candidate.getPrivateSimulationElements())
                if (!elements.contains(privateElement))
                    elements.add(privateElement);
        GeneratedFault fault = selectedFault.getFault();
        GeneratedFaultBinding faultBinding = selectedFault.getBinding();
        GeneratedFaultBinding resistorFaultBinding = "R1".equals(
            fault.getTargetComponentId()) ? faultBinding : null;
        CircuitPostMeasurementEndpoint resistorOpenPathUpstream = null;
        if (resistorFaultBinding != null && fault.getType() == GeneratedFaultType.RESISTOR_OPEN)
            resistorOpenPathUpstream = (CircuitPostMeasurementEndpoint)
                resistorFaultBinding.getPublicTerminal(resistor, 1);
        if (resistorOpenPathUpstream == null)
            resistorOpenPathUpstream = new CircuitPostMeasurementEndpoint(r1FaultIsolation, 1);
        ResistorSecondaryOpenPath originalOpenPath = ResistorSecondaryOpenPath.create(
            resistorOpenPathUpstream);
        elements.add(originalOpenPath.getSimulationElement());
        PhysicalBoardRuntime physicalRuntime = new PhysicalBoardRuntime(board);
        PhysicalPartInventory<PhysicalResistorPart> resistorInventory =
            new PhysicalPartInventory<PhysicalResistorPart>(physicalRuntime, "R1_REPLACEMENTS",
                PhysicalResistorPart.class);
        PhysicalPartInventory<PhysicalLedPart> ledInventory =
            new PhysicalPartInventory<PhysicalLedPart>(physicalRuntime, "LED1_REPLACEMENTS",
                PhysicalLedPart.class);
        PhysicalBoardSlot r1PhysicalSlot = physicalRuntime.createSlot("R1");
        PhysicalBoardSlot led1PhysicalSlot = physicalRuntime.createSlot("LED1");
        PhysicalBoardSlot j1PhysicalSlot = physicalRuntime.createSlot("J1");
        PhysicalResistorPart originalR1 = new PhysicalResistorPart("R1_ORIGINAL",
            StandardPhysicalDefinitionProviders.RESISTOR.require(physicalSpecifications, "R1"),
            new ResistorNameplate("R1_ORIGINAL", resistorValue, 5),
            physicalSpecifications.getNameplate("R1"), resistor,
            resistorFaultBinding, originalOpenPath, ResistorPartLocation.INSTALLED,
            new PhysicalPartProvenance(PhysicalPartProvenance.GENERATED_ORIGINAL, "R1"));
        componentBindings.bindAuxiliaryComponentElement("R1",
            originalOpenPath.getSimulationElement());
        LedReplacementCatalog ledCatalog = new LedReplacementCatalog();
        GeneratedFaultBinding ledFaultBinding = "LED1".equals(
            fault.getTargetComponentId()) ? faultBinding : null;
        PhysicalLedPart originalLed = new PhysicalLedPart("LED1_ORIGINAL", ledNameplate,
            ledNameplate, physicalSpecifications.getNameplate("LED1"), led, false,
            LedPartLocation.INSTALLED,
            new PhysicalPartProvenance(PhysicalPartProvenance.GENERATED_ORIGINAL, "LED1"),
            ledFaultBinding);
        ledInventory.add(originalLed);
        LedComponentSlot led1Slot = new LedComponentSlot("LED1", ledNameplate, originalLed,
            ledAnodeLink, ledCathodeLink, led1PhysicalSlot);
        resistorInventory.add(originalR1);
        ReplaceableComponentSlot r1Slot = new ReplaceableComponentSlot("R1",
            StandardPhysicalDefinitionProviders.RESISTOR.require(physicalSpecifications, "R1"),
            originalR1, r1Lead1Link,
            r1Lead2Link, r1PhysicalSlot);
        physicalRuntime.registerCapability(new ReplaceableResistorBoardCapability(r1Slot,
            resistorInventory, resistorCatalog));
        physicalRuntime.registerCapability(new ReplaceableLedBoardCapability(led1Slot,
            ledInventory, ledCatalog));
        GeneratedChallengeBehaviorContract behaviorContract =
            new GeneratedChallengeBehaviorAdapter(new LedIndicatorGeneratedBoardValidator(),
                new LedIndicatorFaultValidator(), new LedIndicatorRepairValidator());
        GeneratedScenarioCatalog<GeneratedObservedBehavior> scenarios =
            GeneratedScenarioLibrary.ledIndicator();
        GeneratedExternalPowerBindings powerBindings = new GeneratedExternalPowerBindings(board);
        Vector<CircuitElm> powerElements = new Vector<CircuitElm>();
        powerElements.add(supply);
        powerElements.add(isolationSwitch);
        powerBindings.bindPowerInput("VIN_INPUT", new ExternalPowerSimulationBinding(powerElements,
            new SwitchExternalPowerControl(isolationSwitch)));

        GeneratedComponentConnectionBindings connectionBindings =
            new GeneratedComponentConnectionBindings(board);

        BoardSimulationBindings bindings = board.getSimulationBindings();
        bindings.bindPad("J1.1", new CircuitPostMeasurementEndpoint(connectorFaultSwitch, 1));
        bindings.bindPad("R1.1", new CircuitPostMeasurementEndpoint(vinTrace, 1));
        bindings.bindPad("R1.2", new CircuitPostMeasurementEndpoint(
            ledNodeCut != null ? ledNodeCut : ledNodeTrace, 0));
        bindings.bindPad("LED1.A", new CircuitPostMeasurementEndpoint(ledNodeTrace, 1));
        bindings.bindPad("LED1.K", new CircuitPostMeasurementEndpoint(ground, 0));
        bindings.bindPad("J1.2", new CircuitPostMeasurementEndpoint(ground, 0));
        connectionBindings.bind("R1", "R1.1", bindings.getEndpoint("R1.1"),
            new CircuitPostMeasurementEndpoint(resistor, 0), r1Lead1Link);
        connectionBindings.bind("R1", "R1.2", bindings.getEndpoint("R1.2"),
            originalR1.getPublicTerminal(1), r1Lead2Link);
        connectionBindings.bind("LED1", "LED1.A", bindings.getEndpoint("LED1.A"),
            originalLed.getTerminalForBoardPad("LED1.A"), ledAnodeLink);
        connectionBindings.bind("LED1", "LED1.K", bindings.getEndpoint("LED1.K"),
            originalLed.getTerminalForBoardPad("LED1.K"), ledCathodeLink);

        FixedPhysicalPart<BasicPhysicalSpecification> connector =
            PhysicalFoundationPartFactory.fromBoardBindings("J1",
                (BasicPhysicalSpecification) physicalSpecifications.getSpecification("J1"),
                physicalSpecifications.getNameplate("J1"), PhysicalPackages.THROUGH_HOLE_CONNECTOR_2,
                bindings, connectorFaultSwitch,
                new PhysicalPartProvenance(PhysicalPartProvenance.FIXED_GENERATED, "J1"));
        j1PhysicalSlot.install(connector);

        String description = "Generated LED indicator, seed " + seed + ", " + supplyVoltage +
            " V";
        connectionBindings.declareConnectorHarness("J1", connectorFaultSwitch, 1, supply, 0);
        GeneratedBoardInstance generated = new GeneratedBoardInstance(board, elements, seed, familyId,
            variantId, description, componentBindings, powerBindings,
            connectionBindings, behaviorContract,
            ProceduralPcbLayout.generate(board, seed,
                traceRepair ? TRACE_REPAIR_LAYOUT_STREAM : familyId),
            physicalSpecifications, faultBinding,
            operationalStates, new GeneratedChallengeDefinition(
                traceRepair ? "LED_INDICATOR_B_NO_LIGHT" : "LED_INDICATOR_NO_LIGHT",
                familyId, variantId, seed, scenarios, fault,
                faultBinding, behaviorContract), new LedIndicatorFamilyState(),
            physicalRuntime, null, false, faultCandidates, null,
            traceRepair ? new LedTraceRepairDiagnosticProvider(seed) :
                new LedIndicatorDiagnosticProvider(seed));
        if (traceRepair) {
            // Only these two nets have a solver link, so only their traces can be cut.
            Vector<CopperCutLink> links = new Vector<CopperCutLink>();
            links.add(new CopperCutLink("VIN", vinCut, "J1.1", "R1.1"));
            links.add(new CopperCutLink("LED_NODE", ledNodeCut, "R1.2", "LED1.A"));
            generated.declareCopperCutLinks(links);
        }
        return generated;
    }

    private TroubleshootBoard createBoard(String familyId) {
        TroubleshootBoard board = new TroubleshootBoard(familyId);
        board.addNet(new BoardNet("VIN"));
        board.addNet(new BoardNet("LED_NODE"));
        board.addNet(new BoardNet("GND"));

        board.addComponent(new BoardComponent("J1", "CONNECTOR",
            PhysicalPackages.THROUGH_HOLE_CONNECTOR_2));
        board.addComponent(new BoardComponent("R1", "RESISTOR",
            PhysicalPackages.AXIAL_RESISTOR));
        board.addComponent(new BoardComponent("LED1", "LED",
            PhysicalPackages.THROUGH_HOLE_LED));

        board.addPad(new BoardPad("J1.1", "J1", "1", "VIN"));
        board.addPad(new BoardPad("J1.2", "J1", "2", "GND"));
        board.addPad(new BoardPad("R1.1", "R1", "1", "VIN"));
        board.addPad(new BoardPad("R1.2", "R1", "2", "LED_NODE"));
        board.addPad(new BoardPad("LED1.A", "LED1", "A", "LED_NODE"));
        board.addPad(new BoardPad("LED1.K", "LED1", "K", "GND"));
        board.addPowerInput(new ExternalBoardPowerInput(
            "VIN_INPUT", "J1.1", "J1.2", "VIN", "GND"));
        board.validate();
        return board;
    }

    double getExpectedCurrent(double supplyVoltage, double resistorValue) {
        return (supplyVoltage - LED_FORWARD_VOLTAGE) / resistorValue;
    }

    private long placementSeed(long seed) {
        return new NamedRandomStreams(NamedRandomStreams.DERIVATION_VERSION, seed,
            "LED_INDICATOR", 1).deviceSeed(
                NamedRandomStreams.Concern.PLACEMENT, 1, "pcb-layout");
    }

    private long routingSeed(long seed) {
        return new NamedRandomStreams(NamedRandomStreams.DERIVATION_VERSION, seed,
            "LED_INDICATOR", 1).deviceSeed(
                NamedRandomStreams.Concern.ROUTING, 1, "pcb-routing");
    }


    /**
     * Keep the established public LED seed contract while reserving seed 4 as
     * the first normal route for the newly admitted LED-owned fault.
     */
    private GeneratedFaultCandidate selectNormalFault(long seed,
            Vector<GeneratedFaultCandidate> allCandidates,
            Vector<GeneratedFaultCandidate> legacyCandidates) {
        if (seed == 4)
            return GeneratedFaultEngine.select(GeneratedFaultType.LED_OPEN, allCandidates);
        return GeneratedFaultEngine.select(seed, legacyCandidates);
    }

}
