package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** E10 alarm latch, shift light and JK control boards in the real solver. */
public final class E10SequentialBoardsContractTest {
    private static int assertions;
    private static final String[] FAMILIES = { AlarmLatchGenerator.FAMILY_ID, ShiftLightGenerator.FAMILY_ID,
        JkSelectorGenerator.FAMILY_ID };
    private static final int[] FAULTS = { 8, 8, 9 };

    public static void main(String[] args) {
        System.out.println("PASS: E10 sequential board contracts assertions=" + run(0, 2, true));
    }

    /** A range of the boards, so each bounded run holds only as many as it can build in time. */
    static int run(int first, int end, boolean memory) {
        CirSim prior = CircuitElm.sim;
        try {
            for (int board = first; board < end; board++) {
                for (long seed = 2; seed <= 3; seed++) {
                    healthy(FAMILIES[board], seed);
                    faults(FAMILIES[board], seed, FAULTS[board]);
                }
                check(PlayerFamilyCatalog.candidateProfile(FAMILIES[board]) == DifficultyProfile.MEDIUM,
                    FAMILIES[board] + " is offered as MEDIUM");
                routingOverJobSteps(FAMILIES[board]);
                replacement(FAMILIES[board]);
            }
            if (memory) memory();
        } finally { CircuitElm.sim = prior; }
        return assertions;
    }

    private static void healthy(String family, long seed) {
        Fixture f = install(family, seed, null);
        try {
            check(f.state.sweepHealthy(f.sim, f.owner), family + " does its job, seed " + seed);
            check(f.owner.getDiagnosticProvider().getObservationProgram() != null,
                family + " diagnostic recipe builds");
            setPower(f, BoardPowerState.UNPOWERED);
            run(f, 100);
            check(!lit(f, "LED1") && !lit(f, "LED2"), family + " is dark without power");
        } finally { detach(f); }
    }

    private static void faults(String family, long seed, int expected) {
        Vector<String> keys = hypotheses(family, seed);
        check(keys.size() == expected, family + " admits " + expected + " faults, had " + keys.size());
        for (String key : keys) {
            Fixture f = install(family, seed, key);
            try {
                f.owner.getFaultBinding().setApplied(true);
                String id = f.owner.getFaultBinding().getFault().getId();
                check(!f.state.sweepHealthy(f.sim, f.owner), id + " changes a lamp");
                int complaints = 0;
                for (GeneratedScenario<GeneratedObservedBehavior> scenario :
                        f.owner.getChallengeDefinition().getScenarioCatalog().getCandidates())
                    if (f.state.sweepShows(f.sim, f.owner, scenario.getObservedBehavior())) complaints++;
                check(complaints == 1, id + " fits exactly one customer complaint, fit " + complaints);
                f.owner.getFaultBinding().setApplied(false);
                run(f, 200);
                check(f.state.sweepHealthy(f.sim, f.owner), id + " clears to a healthy board");
            } finally { detach(f); }
        }
    }

    /** A dead output is cured by a new chip. */
    private static void replacement(String family) {
        String key = null;
        for (String candidate : hypotheses(family, 3L))
            if (candidate.contains("_DEAD") && key == null) key = candidate;
        check(key != null, family + " admits a chip fault");
        Fixture f = install(family, 3L, key);
        try {
            f.owner.getFaultBinding().setApplied(true);
            check(!f.state.sweepHealthy(f.sim, f.owner), family + " chip fault shows");
            PhysicalPart<?> original = f.owner.getPhysicalBoardRuntime().getInstalledPart("U1");
            f.sim.analyzeFlag = false;
            setPower(f, BoardPowerState.UNPOWERED);
            PhysicalSlotMutationProvider provider =
                f.owner.getPhysicalBoardRuntime().getMutationProvider("U1");
            check(provider.removeInstalledPart(), "the chip lifts out of its footprint");
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            check(provider.installNewFromCatalog(
                f.owner.getDiagnosticProvider().getCorrectCatalogId(f.owner, "U1")), "a new chip installs");
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            setPower(f, BoardPowerState.POWERED);
            check(f.owner.getPhysicalBoardRuntime().getInstalledPart("U1") != original,
                "a different chip is fitted");
            check(f.state.sweepHealthy(f.sim, f.owner), family + " works with the new chip");
        } finally { detach(f); }
    }

    /** The chips remember, forget without power, and a judged sequence leaves them as they were. */
    private static void memory() {
        Fixture f = install(AlarmLatchGenerator.FAMILY_ID, 3L, null);
        try {
            f.owner.invokeOperation(GeneratedBoardOperationIds.SENSOR_TRIP, f.sim);
            check(lit(f, "LED1") && !lit(f, "LED2"), "the alarm holds after the sensor releases");
            f.state.read(f.sim, f.owner);
            check(lit(f, "LED1"), "a judged sequence leaves the alarm as it found it");
            setPower(f, BoardPowerState.UNPOWERED);
            run(f, 200);
            setPower(f, BoardPowerState.POWERED);
            run(f, 200);
            check(!lit(f, "LED1") && lit(f, "LED2"), "losing power clears the latch");
        } finally { detach(f); }
        f = install(ShiftLightGenerator.FAMILY_ID, 3L, null);
        try {
            f.owner.invokeOperation(GeneratedBoardOperationIds.DATA_ONE, f.sim);
            check(!lit(f, "LED1"), "data alone shifts nothing");
            f.owner.invokeOperation(GeneratedBoardOperationIds.CLOCK_PRESS, f.sim);
            check(lit(f, "LED1") && !lit(f, "LED2"), "one press takes the data");
            f.owner.invokeOperation(GeneratedBoardOperationIds.DATA_ZERO, f.sim);
            f.owner.invokeOperation(GeneratedBoardOperationIds.CLOCK_PRESS, f.sim);
            check(!lit(f, "LED1") && lit(f, "LED2"), "the next moves it along");
            check(f.state.getSessionInputSignature().equals(GeneratedBoardOperationIds.DATA_ZERO),
                "the session records the switch position");
        } finally { detach(f); }
    }

    private static GeneratedBoardInstance generate(String family, long seed, String hypothesis) {
        if (AlarmLatchGenerator.FAMILY_ID.equals(family))
            return hypothesis == null ? new AlarmLatchGenerator().generate(seed) :
                new AlarmLatchGenerator().generateForHypothesis(seed, hypothesis);
        if (ShiftLightGenerator.FAMILY_ID.equals(family))
            return hypothesis == null ? new ShiftLightGenerator().generate(seed) :
                new ShiftLightGenerator().generateForHypothesis(seed, hypothesis);
        return hypothesis == null ? new JkSelectorGenerator().generate(seed) :
            new JkSelectorGenerator().generateForHypothesis(seed, hypothesis);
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
        return new Fixture(sim, owner, (ScriptedLampFamilyState) owner.getFamilyState());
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
        final ScriptedLampFamilyState state;
        Fixture(CirSim sim, GeneratedBoardInstance owner, ScriptedLampFamilyState state) {
            this.sim = sim; this.owner = owner; this.state = state;
        }
    }
}
