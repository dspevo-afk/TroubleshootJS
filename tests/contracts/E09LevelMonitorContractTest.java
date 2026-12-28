package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** E09 level warning board in the real solver: healthy warnings, every admitted fault, and repair. */
public final class E09LevelMonitorContractTest {
    private static int assertions;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            // Seeds 2 and 3 are the 9 V and 12 V boards.
            for (long seed = 2; seed <= 3; seed++) healthy(seed);
            for (long seed = 2; seed <= 3; seed++) faults(seed);
            chipReplacementRepairs();
            // Preparation rejects a recipe that reads a pad its plan does not declare.
            check(new LevelMonitorDiagnosticProvider(2L).getObservationProgram() != null,
                "the diagnostic recipe builds");
            GenerationRequest.ConstructionSession staged = GenerationRequest
                .leaf(LevelMonitorGenerator.FAMILY_ID, 9L, false)
                .resolve(new GenerationRequest.PlanCache()).beginConstruction();
            int steps = 1;
            while (!staged.advance()) steps++;
            PcbBoardLayout spread = staged.result().instance.getPcbLayout();
            PcbBoardLayout direct = new LevelMonitorGenerator().generate(9L).getPcbLayout();
            check(steps > 1, "a level board routes over several job steps");
            check(spread.getGenerationRoutingAttempts() == direct.getGenerationRoutingAttempts() &&
                spread.getWidth() == direct.getWidth() && spread.getHeight() == direct.getHeight() &&
                spread.getTraces().size() == direct.getTraces().size(),
                "spreading the routing over job steps does not change the board");
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: E09 level monitor contracts assertions=" + assertions);
    }

    private static void healthy(long seed) {
        Fixture f = install(seed, null);
        try {
            LevelMonitorFamilyState.Sweep sweep = f.state.sweep(f.sim, f.owner);
            check(sweep.healthy(), "healthy board warns low and high only, seed " + seed);
            check(f.state.getCommandedLevel() == LevelMonitorFamilyState.Level.NORMAL,
                "a sweep leaves the sensor where it was");
            for (LevelMonitorFamilyState.Level level : LevelMonitorFamilyState.Level.values()) {
                f.state.apply(f.sim, level);
                double supply = volts(f, "J1.1"), sense = volts(f, "J2.1");
                double lowRef = volts(f, "U1.IN1-"), highRef = volts(f, "U1.IN2+");
                check(Math.abs(highRef - 2 * supply / 3) < .2 && Math.abs(lowRef - supply / 3) < .2,
                    "thresholds sit at one third and two thirds: " + lowRef + " " + highRef);
                if (level == LevelMonitorFamilyState.Level.LOW) check(sense < lowRef, "LOW is below");
                if (level == LevelMonitorFamilyState.Level.NORMAL)
                    check(sense > lowRef && sense < highRef, "NORMAL is between");
                if (level == LevelMonitorFamilyState.Level.HIGH) {
                    check(sense > highRef, "HIGH is above");
                    check(sense <= supply - 1.5, "HIGH stays in the LM393 input range: " + sense);
                }
            }
        } finally { detach(f, null); }
    }

    private static void faults(long seed) {
        Vector<String> keys = hypotheses(seed);
        check(keys.size() == 7, "seven admitted faults");
        for (String key : keys) {
            Fixture f = install(seed, key);
            try {
                f.owner.getFaultBinding().setApplied(true);
                String id = f.owner.getFaultBinding().getFault().getId();
                LevelMonitorFamilyState.Sweep sweep = f.state.sweep(f.sim, f.owner);
                check(!sweep.healthy(), id + " changes a warning");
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

    /** A dead output stage leaves with the chip: a new LM393 restores the board. */
    private static void chipReplacementRepairs() {
        Fixture probe = install(2L, null);
        String key = null;
        try {
            for (String candidate : hypotheses(2L))
                if (candidate.contains("LEVEL_U1_OUT1_OPEN")) key = candidate;
        } finally { detach(probe, null); }
        check(key != null, "the chip fault is admitted");
        Fixture f = install(2L, key);
        try {
            f.owner.getFaultBinding().setApplied(true);
            PhysicalPart<?> original = f.owner.getPhysicalBoardRuntime().getInstalledPart("U1");
            setPower(f, BoardPowerState.UNPOWERED);
            PhysicalSlotMutationProvider provider =
                f.owner.getPhysicalBoardRuntime().getMutationProvider("U1");
            check(provider.removeInstalledPart(), "the chip lifts out of its footprint");
            // A repaint does both in the app: the removal is analyzed and checked next frame.
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            setPower(f, BoardPowerState.POWERED);
            LevelMonitorFamilyState.Sweep empty = f.state.sweep(f.sim, f.owner);
            check(!empty.lowLamp[0] && !empty.highLamp[2], "with no chip neither lamp can light");
            setPower(f, BoardPowerState.UNPOWERED);
            f.sim.analyzeFlag = false;
            check(provider.installNewFromCatalog(
                PoweredChipSpecification.LM393.getSpecificationId() + "_STANDARD"), "a new chip installs");
            setPower(f, BoardPowerState.POWERED);
            check(f.owner.getPhysicalBoardRuntime().getInstalledPart("U1") != original,
                "a different chip is fitted");
            check(f.state.sweep(f.sim, f.owner).healthy(), "the replacement chip warns correctly");
        } finally { detach(f, null); }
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
        GeneratedBoardInstance owner = hypothesis == null ? new LevelMonitorGenerator().generate(seed) :
            new LevelMonitorGenerator().generateForHypothesis(seed, hypothesis);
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
        return new Fixture(sim, owner, LevelMonitorFamilyState.of(owner));
    }

    private static void detach(Fixture f, CirSim prior) {
        f.owner.getExternalPowerBindings().setConnected(false);
        for (CircuitElm element : f.owner.getSimulationElements()) {
            f.sim.elmList.remove(element);
            element.delete();
        }
        check(f.sim.elmList.isEmpty(), "level monitor fixture detaches every solver element");
        if (prior != null) CircuitElm.sim = prior;
    }

    private static void check(boolean condition, String description) {
        assertions++;
        if (!condition) throw new AssertionError(description);
    }

    private static final class Fixture {
        final CirSim sim;
        final GeneratedBoardInstance owner;
        final LevelMonitorFamilyState state;
        Fixture(CirSim sim, GeneratedBoardInstance owner, LevelMonitorFamilyState state) {
            this.sim = sim; this.owner = owner; this.state = state;
        }
    }
}
