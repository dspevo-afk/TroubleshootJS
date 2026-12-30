package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** U11 signal preamp board in the real solver: every fault, the retest and the repairs. */
public final class U11PreampContractTest {
    private static final String FAMILY = SignalAmpGenerator.FAMILY_ID;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            healthy(2);
            healthy(3);
            faults(3);
            check(PlayerFamilyCatalog.candidateProfile(FAMILY) == DifficultyProfile.MEDIUM,
                "the preamp board is offered as MEDIUM");
            routingOverJobSteps();
            replacement("SIGNAL_AMP_C1_OPEN", "C1", "C_CERAMIC_1UF_25V", true);
            replacement("SIGNAL_AMP_C1_OPEN", "C1", "C_CERAMIC_10NF_25V", false);
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: U11 preamp board contracts assertions=" + assertions);
    }

    private static void healthy(long seed) {
        Fixture f = install(seed, null);
        try {
            double out = f.state.outputRmsVolts(f.sim);
            check(out > .17 && out < .26, "the preamp amplifies its sensor, seed " + seed + ": " + out);
            check(f.state.sweepHealthy(f.sim, f.owner), "healthy board passes, seed " + seed);
            check(f.owner.getDiagnosticProvider().getObservationProgram() != null, "recipe builds");
            run(f, .1);
            double base = volts(f, "Q1.B"), collector = volts(f, "Q1.C"), emitter = volts(f, "Q1.E");
            check(base - emitter > .5 && base - emitter < .8 && collector - emitter > 1,
                "the transistor is biased in its active region: " + base + " " + collector + " " + emitter);
            check(Math.abs(volts(f, "J2.1")) < .01 && Math.abs(volts(f, "J3.1")) < .01,
                "both ends rest at ground behind the coupling capacitors");
            check(f.state.getSessionInputSignature().equals("SENSOR_UNPLUGGED"), "sensor is left out");
        } finally { detach(f); }
    }

    private static void faults(long seed) {
        Vector<String> keys = hypotheses(seed);
        check(keys.size() == 6, "the board admits six faults");
        for (String key : keys) {
            Fixture f = install(seed, key);
            try {
                f.owner.getFaultBinding().setApplied(true);
                String id = f.owner.getFaultBinding().getFault().getId();
                check(f.state.sweepShows(f.sim, f.owner, GeneratedObservedBehavior.AMP_NO_OUTPUT),
                    id + " silences the preamp, which is the customer's complaint");
                f.owner.getFaultBinding().setApplied(false);
                run(f, .2);
                check(f.state.sweepHealthy(f.sim, f.owner), id + " clears to a healthy board");
            } finally { detach(f); }
        }
    }

    private static void replacement(String fault, String part, String catalogId, boolean repairs) {
        Fixture f = install(3L, hypothesis(3L, fault));
        try {
            f.owner.getFaultBinding().setApplied(true);
            check(!f.state.sweepHealthy(f.sim, f.owner), fault + " shows before repair");
            PhysicalPart<?> original = f.owner.getPhysicalBoardRuntime().getInstalledPart(part);
            f.sim.analyzeFlag = false;
            setPower(f, BoardPowerState.UNPOWERED);
            run(f, .3);
            PhysicalSlotMutationProvider provider =
                f.owner.getPhysicalBoardRuntime().getMutationProvider(part);
            f.sim.analyzeFlag = false;
            check(provider.removeInstalledPart(), part + " lifts out of its footprint");
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            check(provider.installNewFromCatalog(catalogId), "a new " + part + " installs");
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            setPower(f, BoardPowerState.POWERED);
            check(f.owner.getPhysicalBoardRuntime().getInstalledPart(part) != original,
                "a different " + part + " is fitted");
            check(f.state.sweepHealthy(f.sim, f.owner) == repairs,
                catalogId + (repairs ? " restores the output" : " is too small to pass the signal"));
        } finally { detach(f); }
    }

    private static void routingOverJobSteps() {
        GenerationRequest.ConstructionSession staged = GenerationRequest.leaf(FAMILY, 9L, false)
            .resolve(new GenerationRequest.PlanCache()).beginConstruction();
        while (!staged.advance()) { }
        PcbBoardLayout spread = staged.result().instance.getPcbLayout();
        PcbBoardLayout direct = generate(9L, null).getPcbLayout();
        check(spread.getGenerationRoutingAttempts() == direct.getGenerationRoutingAttempts() &&
            spread.getWidth() == direct.getWidth() && spread.getHeight() == direct.getHeight() &&
            spread.getTraces().size() == direct.getTraces().size(),
            "the board routes the same over job steps");
    }

    static String hypothesis(long seed, String fragment) {
        String key = null;
        for (String candidate : hypotheses(seed))
            if (candidate.contains(fragment)) key = candidate;
        check(key != null, fragment + " is admitted");
        return key;
    }

    static GeneratedBoardInstance generate(long seed, String hypothesis) {
        return hypothesis == null ? new SignalAmpGenerator().generate(seed) :
            new SignalAmpGenerator().generateForHypothesis(seed, hypothesis);
    }


    static Vector<String> hypotheses(long seed) {
        Fixture f = install(seed, null);
        try {
            Vector<String> keys = new Vector<String>();
            for (GeneratedFaultCandidate candidate : f.owner.getFaultCandidates())
                keys.add(candidate.getHypothesisKey());
            return keys;
        } finally { detach(f); }
    }

    static CircuitPostMeasurementEndpoint endpoint(Fixture f, String padId) {
        return (CircuitPostMeasurementEndpoint) f.owner.getSimulationBindings().getEndpoint(padId);
    }

    static ProbeTarget probe(Fixture f, String padId) {
        CircuitPostMeasurementEndpoint p = endpoint(f, padId);
        return new CircuitPostProbeTarget(f.sim, p.getElement(), p.getPostIndex());
    }

    static double volts(Fixture f, String padId) {
        CircuitPostMeasurementEndpoint p = endpoint(f, padId);
        return p.getElement().getPostVoltage(p.getPostIndex());
    }

    static void run(Fixture f, double seconds) {
        f.sim.solverExecutor.invalidate();
        f.sim.analyzeFlag = true;
        f.sim.analyzeCircuit();
        f.sim.solverExecutor.advanceFor(seconds);
    }

    static void setPower(Fixture f, BoardPowerState state) {
        f.sim.setBoardPowerStateForGeneratedTemporalProfile(state);
    }

    private static CirSim configure(CirSim sim) {
        Q30ServiceFlowContractTest.configureSimulator(sim);
        CircuitElm.sim = sim;
        return sim;
    }

    /** The simulator is installed first: CircuitJS models capture it when constructed. */
    static Fixture install(long seed, String hypothesis) {
        Q30ServiceFlowContractTest.NativeServiceCirSim sim =
            new Q30ServiceFlowContractTest.NativeServiceCirSim();
        configure(sim);
        GeneratedBoardInstance owner = generate(seed, hypothesis);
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
        sim.timeStep = sim.maxTimeStep = SignalAmpFamilyState.STEP_SECONDS;
        sim.analyzeCircuit();
        sim.solverExecutor.advanceFor(.1);
        return new Fixture(sim, owner, (SignalAmpFamilyState) owner.getFamilyState());
    }

    static void detach(Fixture f) {
        f.owner.getExternalPowerBindings().setConnected(false);
        for (CircuitElm element : f.owner.getSimulationElements()) {
            f.sim.elmList.remove(element);
            element.delete();
        }
        check(f.sim.elmList.isEmpty(), "fixture detaches every solver element");
    }

    static int assertions;

    static void check(boolean condition, String description) {
        assertions++;
        if (!condition) throw new AssertionError(description);
    }

    static final class Fixture {
        final CirSim sim;
        final GeneratedBoardInstance owner;
        final SignalAmpFamilyState state;
        Fixture(CirSim sim, GeneratedBoardInstance owner, SignalAmpFamilyState state) {
            this.sim = sim; this.owner = owner; this.state = state;
        }
    }
}
