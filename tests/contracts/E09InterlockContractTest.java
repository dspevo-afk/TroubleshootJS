package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** E09 guard interlock board in the real solver: healthy logic, every admitted fault, and repair. */
public final class E09InterlockContractTest {
    private static int assertions;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            // Seeds 2 and 3 are the 3.3 V and 5 V boards.
            for (long seed = 2; seed <= 3; seed++) healthy(seed);
            for (long seed = 2; seed <= 3; seed++) faults(seed);
            chipReplacementRepairs();
            // Preparation rejects a recipe that reads a pad its plan does not declare.
            check(new InterlockDiagnosticProvider(2L).getObservationProgram() != null,
                "the diagnostic recipe builds");
            routingOverJobSteps();
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: E09 guard interlock contracts assertions=" + assertions);
    }

    private static void healthy(long seed) {
        Fixture f = install(seed, null);
        try {
            InterlockFamilyState.Sweep sweep = f.state.sweep(f.sim, f.owner);
            check(sweep.healthy(), "READY only with both closed, seed " + seed);
            check(f.state.isInputOperationActive(GeneratedBoardOperationIds.DOOR_CLOSED) &&
                f.state.isInputOperationActive(GeneratedBoardOperationIds.GUARD_CLOSED),
                "a sweep leaves the switches where they were");
            for (int state = 0; state < 4; state++) {
                boolean door = (state & 1) != 0, guard = (state & 2) != 0;
                f.state.apply(f.sim, door, guard);
                double supply = volts(f, "J1.1");
                check(isLogic(volts(f, "U1.1A"), supply, door), "door input follows its switch");
                check(isLogic(volts(f, "U1.1B"), supply, guard), "guard input follows its switch");
                check(isLogic(volts(f, "U1.1Y"), supply, !(door && guard)), "gate one is a NAND");
                check(isLogic(volts(f, "U1.2Y"), supply, door && guard), "gate two inverts it");
            }
        } finally { detach(f, null); }
    }

    private static boolean isLogic(double volts, double supply, boolean high) {
        return high ? volts > .7 * supply : volts < .3 * supply;
    }

    private static void faults(long seed) {
        Vector<String> keys = hypotheses(seed);
        check(keys.size() == 6, "six admitted faults");
        for (String key : keys) {
            Fixture f = install(seed, key);
            try {
                f.owner.getFaultBinding().setApplied(true);
                String id = f.owner.getFaultBinding().getFault().getId();
                InterlockFamilyState.Sweep sweep = f.state.sweep(f.sim, f.owner);
                check(!sweep.healthy(), id + " changes a lamp");
                boolean complaint = false;
                for (GeneratedScenario<GeneratedObservedBehavior> scenario :
                        f.owner.getChallengeDefinition().getScenarioCatalog().getCandidates())
                    complaint |= sweep.shows(scenario.getObservedBehavior());
                check(complaint, id + " has a customer complaint");
                f.owner.getFaultBinding().setApplied(false);
                check(f.state.sweep(f.sim, f.owner).healthy(), id + " clears to a healthy board");
            } finally { detach(f, null); }
        }
    }

    /** A dead first gate leaves READY on with the door open; a new chip restores the logic. */
    private static void chipReplacementRepairs() {
        Fixture probe = install(2L, null);
        String key = null;
        try {
            for (String candidate : hypotheses(2L))
                if (candidate.contains("INTERLOCK_U1_GATE1_OPEN")) key = candidate;
        } finally { detach(probe, null); }
        check(key != null, "the chip fault is admitted");
        Fixture f = install(2L, key);
        try {
            f.owner.getFaultBinding().setApplied(true);
            InterlockFamilyState.Sweep dead = f.state.sweep(f.sim, f.owner);
            check(dead.ready[InterlockFamilyState.Sweep.BOTH_OPEN], "READY stays on with both open");
            f.sim.analyzeFlag = false;
            PhysicalPart<?> original = f.owner.getPhysicalBoardRuntime().getInstalledPart("U1");
            setPower(f, BoardPowerState.UNPOWERED);
            PhysicalSlotMutationProvider provider =
                f.owner.getPhysicalBoardRuntime().getMutationProvider("U1");
            check(provider.removeInstalledPart(), "the chip lifts out of its footprint");
            // A repaint does both in the app: the removal is analyzed and checked next frame.
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            setPower(f, BoardPowerState.POWERED);
            InterlockFamilyState.Sweep empty = f.state.sweep(f.sim, f.owner);
            check(!empty.ready[InterlockFamilyState.Sweep.BOTH_CLOSED] &&
                !empty.notReady[InterlockFamilyState.Sweep.BOTH_OPEN], "with no chip neither lamp can light");
            setPower(f, BoardPowerState.UNPOWERED);
            f.sim.analyzeFlag = false;
            check(provider.installNewFromCatalog(
                PoweredChipSpecification.HC2G00.getSpecificationId() + "_STANDARD"), "a new chip installs");
            setPower(f, BoardPowerState.POWERED);
            check(f.owner.getPhysicalBoardRuntime().getInstalledPart("U1") != original,
                "a different chip is fitted");
            check(f.state.sweep(f.sim, f.owner).healthy(), "the replacement chip follows the switches");
        } finally { detach(f, null); }
    }

    private static void routingOverJobSteps() {
        GenerationRequest.ConstructionSession staged = GenerationRequest
            .leaf(InterlockGenerator.FAMILY_ID, 9L, false)
            .resolve(new GenerationRequest.PlanCache()).beginConstruction();
        int steps = 1;
        while (!staged.advance()) steps++;
        PcbBoardLayout spread = staged.result().instance.getPcbLayout();
        PcbBoardLayout direct = new InterlockGenerator().generate(9L).getPcbLayout();
        check(spread.getGenerationRoutingAttempts() == direct.getGenerationRoutingAttempts() &&
            spread.getWidth() == direct.getWidth() && spread.getHeight() == direct.getHeight() &&
            spread.getTraces().size() == direct.getTraces().size(),
            "spreading the routing over job steps does not change the board");
    }

    private static Vector<String> hypotheses(long seed) {
        Fixture f = install(seed, null);
        try {
            Vector<String> keys = new Vector<String>();
            for (GeneratedFaultCandidate candidate : f.owner.getFaultCandidates())
                keys.add(candidate.getHypothesisKey());
            return keys;
        } finally { detach(f, null); }
    }

    private static double volts(Fixture f, String padId) {
        CircuitPostMeasurementEndpoint p = (CircuitPostMeasurementEndpoint)
            f.owner.getSimulationBindings().getEndpoint(padId);
        return p.getElement().getPostVoltage(p.getPostIndex());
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
    private static Fixture install(long seed, String hypothesis) {
        Q30ServiceFlowContractTest.NativeServiceCirSim sim =
            new Q30ServiceFlowContractTest.NativeServiceCirSim();
        configure(sim);
        GeneratedBoardInstance owner = hypothesis == null ? new InterlockGenerator().generate(seed) :
            new InterlockGenerator().generateForHypothesis(seed, hypothesis);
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
        sim.solverExecutor.advanceSteps(8);
        return new Fixture(sim, owner, InterlockFamilyState.of(owner));
    }

    private static void detach(Fixture f, CirSim prior) {
        f.owner.getExternalPowerBindings().setConnected(false);
        for (CircuitElm element : f.owner.getSimulationElements()) {
            f.sim.elmList.remove(element);
            element.delete();
        }
        check(f.sim.elmList.isEmpty(), "interlock fixture detaches every solver element");
        if (prior != null) CircuitElm.sim = prior;
    }

    private static void check(boolean condition, String description) {
        assertions++;
        if (!condition) throw new AssertionError(description);
    }

    private static final class Fixture {
        final CirSim sim;
        final GeneratedBoardInstance owner;
        final InterlockFamilyState state;
        Fixture(CirSim sim, GeneratedBoardInstance owner, InterlockFamilyState state) {
            this.sim = sim; this.owner = owner; this.state = state;
        }
    }
}
