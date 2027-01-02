package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** E12 supply warning, battery check and signal selector boards in the real solver. */
public final class E12InterfaceBoardsContractTest {
    private static int assertions;
    private static final String[] FAMILIES = { SupplyWarningGenerator.FAMILY_ID,
        BatteryCheckGenerator.FAMILY_ID, SignalSelectorGenerator.FAMILY_ID };
    private static final int[] FAULTS = { 5, 6, 6 };

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            for (int board = 0; board < FAMILIES.length; board++) {
                for (long seed = 2; seed <= 3; seed++) {
                    healthy(FAMILIES[board], seed);
                    faults(FAMILIES[board], seed, FAULTS[board]);
                }
                check(PlayerFamilyCatalog.candidateProfile(FAMILIES[board]) == (board < 2 ?
                    DifficultyProfile.EASY : DifficultyProfile.MEDIUM),
                    FAMILIES[board] + " is offered at its part-count level");
                routingOverJobSteps(FAMILIES[board]);
            }
            supervisorThresholds();
            referenceDivider();
            replacement(SupplyWarningGenerator.FAMILY_ID, "WARNING_U1_NEVER_ASSERTS", 2L);
            replacement(BatteryCheckGenerator.FAMILY_ID, "BATTERY_U1_SHORTED", 3L);
            replacement(SignalSelectorGenerator.FAMILY_ID, "SELECTOR_U1_B2_DEAD", 2L);
            wrongThreshold();
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: E12 interface board contracts assertions=" + assertions);
    }

    private static void healthy(String family, long seed) {
        Fixture f = install(family, seed, null);
        try {
            check(f.state.sweepHealthy(f.sim, f.owner), family + " does its job, seed " + seed);
            check(f.owner.getDiagnosticProvider().getObservationProgram() != null,
                family + " diagnostic recipe builds");
            setPower(f, BoardPowerState.UNPOWERED);
            run(f, 100);
            check(!lit(f, "LED1"), family + " is dark without power");
        } finally { detach(f); }
    }

    private static void faults(String family, long seed, int expected) {
        Vector<String> keys = hypotheses(family, seed);
        check(keys.size() == expected, family + " admits " + expected + " faults");
        for (String key : keys) {
            Fixture f = install(family, seed, key);
            try {
                f.owner.getFaultBinding().setApplied(true);
                String id = f.owner.getFaultBinding().getFault().getId();
                check(!f.state.sweepHealthy(f.sim, f.owner), id + " changes a lamp");
                int complaints = 0;
                GeneratedObservedBehavior complaint = null;
                for (GeneratedScenario<GeneratedObservedBehavior> scenario :
                        f.owner.getChallengeDefinition().getScenarioCatalog().getCandidates())
                    if (f.state.sweepShows(f.sim, f.owner, scenario.getObservedBehavior())) {
                        complaints++;
                        complaint = scenario.getObservedBehavior();
                    }
                check(complaints == 1, id + " fits exactly one customer complaint");
                // The board opens where the customer would see it: a lamp that is wrong there.
                f.state.present(f.sim, f.owner, complaint);
                boolean expectSecond = f.state.isInputOperationActive(secondInput(family));
                int shown = (lit(f, "LED1") ? 1 : 0) | (lit(f, "LED2") ? 2 : 0);
                check(shown != healthyLamps(family, expectSecond),
                    id + " is visible in the position the ticket opens");
                f.owner.getFaultBinding().setApplied(false);
                run(f, 100);
                check(f.state.sweepHealthy(f.sim, f.owner), id + " clears to a healthy board");
            } finally { detach(f); }
        }
    }

    /** The supervisor releases above its threshold, asserts below it and cannot drive unpowered. */
    private static void supervisorThresholds() {
        Fixture f = install(SupplyWarningGenerator.FAMILY_ID, 3L, null);
        try {
            check(volts(f, "U1.RST") > 4.8, "released, the output is pulled up to the rail");
            f.state.apply(f.sim, true);
            check(volts(f, "U1.RST") < 1.5 && lit(f, "LED1"), "sagged, it pulls low and lights the lamp");
            check(volts(f, "J1.1") < 3.8, "the sag really lowers the rail");
            f.state.apply(f.sim, false);
            check(!lit(f, "LED1"), "and it releases again");
            check(f.state.isInputOperationActive(GeneratedBoardOperationIds.SUPPLY_NORMAL),
                "the supply control reports its position");
        } finally { detach(f); }
    }

    /** The reference switches where its divider reaches 2.495 V. */
    private static void referenceDivider() {
        for (long seed = 2; seed <= 3; seed++) {
            Fixture f = install(BatteryCheckGenerator.FAMILY_ID, seed, null);
            try {
                check(volts(f, "U1.REF") > ShuntReferenceElm.REFERENCE_VOLTS, "REF is high at full supply");
                double cathode = volts(f, "U1.K");
                check(cathode > 1.5 && cathode < 2.1, "conducting, the cathode sits near 2 V: " + cathode);
                f.state.apply(f.sim, true);
                check(volts(f, "U1.REF") < ShuntReferenceElm.REFERENCE_VOLTS && !lit(f, "LED1"),
                    "REF falls under the reference and the lamp goes out");
            } finally { detach(f); }
        }
    }

    /** A new chip of the right kind cures an internal failure. */
    private static void replacement(String family, String fault, long seed) {
        String key = null;
        for (String candidate : hypotheses(family, seed))
            if (candidate.contains(fault)) key = candidate;
        check(key != null, fault + " is admitted");
        Fixture f = install(family, seed, key);
        try {
            f.owner.getFaultBinding().setApplied(true);
            check(!f.state.sweepHealthy(f.sim, f.owner), fault + " shows");
            PhysicalPart<?> original = f.owner.getPhysicalBoardRuntime().getInstalledPart("U1");
            swapChip(f, f.owner.getDiagnosticProvider().getCorrectCatalogId(f.owner, "U1"));
            check(f.owner.getPhysicalBoardRuntime().getInstalledPart("U1") != original,
                "a different chip is fitted");
            check(f.state.sweepHealthy(f.sim, f.owner), fault + " is cured by a new chip");
        } finally { detach(f); }
    }

    /** The other supervisor fits but watches for the wrong voltage. */
    private static void wrongThreshold() {
        for (long seed = 2; seed <= 3; seed++) {
            Fixture f = install(SupplyWarningGenerator.FAMILY_ID, seed, null);
            try {
                check(f.owner.getPhysicalBoardRuntime().getWorkbenchPartsProvider("U1")
                    .getCatalogEntries().size() == 2, "the shop stocks both thresholds");
                ServiceChipSpecification wrong = SupplyWarningGenerator.supervisor(seed + 1);
                swapChip(f, wrong.catalogId());
                int[] lamps = f.state.read(f.sim, f.owner);
                // 4.50 V on a 3.3 V board warns always; 2.90 V on a 5 V board never does.
                check((seed & 1) == 0 ? lamps[0] == 1 && lamps[1] == 1 : lamps[0] == 0 && lamps[1] == 0,
                    "the wrong threshold misbehaves, seed " + seed);
                swapChip(f, SupplyWarningGenerator.supervisor(seed).catalogId());
                check(f.state.sweepHealthy(f.sim, f.owner), "the right threshold works again");
            } finally { detach(f); }
        }
    }

    private static void swapChip(Fixture f, String catalogId) {
        f.sim.analyzeFlag = false;
        setPower(f, BoardPowerState.UNPOWERED);
        PhysicalSlotMutationProvider provider = f.owner.getPhysicalBoardRuntime().getMutationProvider("U1");
        check(provider.removeInstalledPart(), "the chip lifts out of its footprint");
        f.sim.analyzeFlag = false;
        f.sim.generatedBoardVerificationPending = false;
        check(provider.installNewFromCatalog(catalogId), "a new chip installs: " + catalogId);
        f.sim.analyzeFlag = false;
        f.sim.generatedBoardVerificationPending = false;
        setPower(f, BoardPowerState.POWERED);
    }

    private static GeneratedBoardInstance generate(String family, long seed, String hypothesis) {
        if (SupplyWarningGenerator.FAMILY_ID.equals(family))
            return hypothesis == null ? new SupplyWarningGenerator().generate(seed) :
                new SupplyWarningGenerator().generateForHypothesis(seed, hypothesis);
        if (BatteryCheckGenerator.FAMILY_ID.equals(family))
            return hypothesis == null ? new BatteryCheckGenerator().generate(seed) :
                new BatteryCheckGenerator().generateForHypothesis(seed, hypothesis);
        return hypothesis == null ? new SignalSelectorGenerator().generate(seed) :
            new SignalSelectorGenerator().generateForHypothesis(seed, hypothesis);
    }

    private static void routingOverJobSteps(String family) {
        GenerationRequest.ConstructionSession staged = GenerationRequest.leaf(family, 9L, false)
            .resolve(new GenerationRequest.PlanCache()).beginConstruction();
        while (!staged.advance()) { }
        PcbBoardLayout spread = staged.result().instance.getPcbLayout();
        PcbBoardLayout direct = generate(family, 9L, null).getPcbLayout();
        check(spread.getGenerationRoutingAttempts() == direct.getGenerationRoutingAttempts() &&
            spread.getWidth() == direct.getWidth() && spread.getHeight() == direct.getHeight() &&
            spread.getTraces().size() == direct.getTraces().size(),
            family + " routes the same over job steps");
    }

    private static Vector<String> hypotheses(String family, long seed) {
        Fixture f = install(family, seed, null);
        try {
            Vector<String> keys = new Vector<String>();
            for (GeneratedFaultCandidate candidate : f.owner.getFaultCandidates())
                keys.add(candidate.getHypothesisKey());
            return keys;
        } finally { detach(f); }
    }

    private static String secondInput(String family) {
        return SignalSelectorGenerator.FAMILY_ID.equals(family) ?
            GeneratedBoardOperationIds.SELECT_LAMP_TWO : GeneratedBoardOperationIds.SUPPLY_SAGGED;
    }

    private static int healthyLamps(String family, boolean second) {
        if (SupplyWarningGenerator.FAMILY_ID.equals(family)) return second ? 1 : 0;
        if (BatteryCheckGenerator.FAMILY_ID.equals(family)) return second ? 0 : 1;
        return second ? 2 : 1;
    }

    private static boolean lit(Fixture f, String led) {
        return f.owner.getOperationalStates().isIlluminated(led);
    }

    private static double volts(Fixture f, String padId) {
        CircuitPostMeasurementEndpoint p = (CircuitPostMeasurementEndpoint)
            f.owner.getSimulationBindings().getEndpoint(padId);
        return p.getElement().getPostVoltage(p.getPostIndex());
    }

    private static void run(Fixture f, int steps) {
        f.sim.solverExecutor.invalidate();
        f.sim.analyzeFlag = true;
        f.sim.analyzeCircuit();
        f.sim.solverExecutor.advanceSteps(steps);
    }

    private static void setPower(Fixture f, BoardPowerState state) {
        f.sim.setBoardPowerStateForGeneratedTemporalProfile(state);
    }

    private static CirSim configure(CirSim sim) {
        Q30ServiceFlowContractTest.configureSimulator(sim);
        CircuitElm.sim = sim;
        return sim;
    }

    /** The simulator is installed first: CircuitJS models capture it when constructed. */
    private static Fixture install(String family, long seed, String hypothesis) {
        Q30ServiceFlowContractTest.NativeServiceCirSim sim =
            new Q30ServiceFlowContractTest.NativeServiceCirSim();
        configure(sim);
        GeneratedBoardInstance owner = generate(family, seed, hypothesis);
        sim.elmList = new Vector<CircuitElm>(owner.getSimulationElements());
        sim.adjustables = new Vector<Adjustable>();
        sim.undoStack = new Vector<String>();
        sim.redoStack = new Vector<String>();
        sim.generatedBoardInstance = owner;
        BoardModificationController modifications = new BoardModificationController(sim, owner);
        sim.boardModificationController = modifications;
        owner.getPhysicalBoardRuntime().installRegisteredCapabilities(sim, owner, modifications, 0);
        sim.getBoardPowerController().attach(owner.getExternalPowerBindings());
        owner.getPhysicalBoardRuntime().onBoardPowerStateChanged(BoardPowerState.POWERED);
        final GeneratedScenario<GeneratedObservedBehavior> scenario = owner.getChallengeDefinition()
            .getScenarioCatalog().getCandidates().firstElement();
        sim.generatedChallengeController = new GeneratedChallengeController(sim, owner) {
            @Override boolean allowsWorkbenchInteraction() { return true; }
            @Override GeneratedScenario<GeneratedObservedBehavior> getScenario() { return scenario; }
        };
        owner.getFaultBinding().setApplied(false);
        sim.analyzeCircuit();
        sim.solverExecutor.advanceSteps(100);
        return new Fixture(sim, owner, (TwoStateLampFamilyState) owner.getFamilyState());
    }

    private static void detach(Fixture f) {
        f.owner.getExternalPowerBindings().setConnected(false);
        for (CircuitElm element : f.owner.getSimulationElements()) {
            f.sim.elmList.remove(element);
            element.delete();
        }
        check(f.sim.elmList.isEmpty(), "fixture detaches every solver element");
    }

    private static void check(boolean condition, String description) {
        assertions++;
        if (!condition) throw new AssertionError(description);
    }

    private static final class Fixture {
        final CirSim sim;
        final GeneratedBoardInstance owner;
        final TwoStateLampFamilyState state;
        Fixture(CirSim sim, GeneratedBoardInstance owner, TwoStateLampFamilyState state) {
            this.sim = sim; this.owner = owner; this.state = state;
        }
    }
}
