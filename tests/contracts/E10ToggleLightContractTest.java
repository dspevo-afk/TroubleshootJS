package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** E10 push-button light board in the real solver: flip-flop behaviour, every fault, and repair. */
public final class E10ToggleLightContractTest {
    private static int assertions;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            // Seeds 2 and 3 are the 3.3 V and 5 V boards.
            for (long seed = 2; seed <= 3; seed++) healthy(seed);
            clockEdges();
            for (long seed = 2; seed <= 3; seed++) faults(seed);
            chipReplacementRepairs();
            check(new ToggleLightDiagnosticProvider(2L).getObservationProgram() != null,
                "the diagnostic recipe builds");
            check(PlayerFamilyCatalog.candidateProfile(ToggleLightGenerator.FAMILY_ID) ==
                DifficultyProfile.MEDIUM, "a diagnosis with capacitor waits is offered as MEDIUM");
            routingOverJobSteps();
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: E10 toggle light contracts assertions=" + assertions);
    }

    private static void healthy(long seed) {
        Fixture f = install(seed, null);
        try {
            ToggleLightFamilyState.Sweep sweep = f.state.sweep(f.sim, f.owner);
            check(sweep.healthy(), "each press toggles and reset turns off, seed " + seed);
            double supply = volts(f, "J1.1");
            f.state.pressResetButton(f.sim);
            for (int press = 1; press <= 6; press++) {
                f.state.pressLightButton(f.sim);
                boolean lit = (press & 1) != 0;
                check(isLogic(volts(f, "U1.Q"), supply, lit), "Q after press " + press);
                check(isLogic(volts(f, "U1.NQ"), supply, !lit), "not-Q after press " + press);
            }
            // An observation puts the stored bit back, whichever way it was.
            f.state.pressLightButton(f.sim);
            boolean before = ToggleLightFamilyState.fittedChip(f.owner).getStoredBit();
            check(before, "the light is on before observing");
            f.state.sweep(f.sim, f.owner);
            check(ToggleLightFamilyState.fittedChip(f.owner).getStoredBit() == before &&
                lit(f, "LED1") && !lit(f, "LED2"), "a sweep leaves the light as it found it");
        } finally { detach(f); }
    }

    /** One edge per press, none while held, none for a button already held at power-up. */
    private static void clockEdges() {
        Fixture f = install(3L, null);
        try {
            ResistorElm button = f.state.lightContact();
            f.state.pressResetButton(f.sim);
            button.setResistance(ToggleLightGenerator.BUTTON_OHMS);
            run(f, 400);
            check(lit(f, "LED1"), "closing the button toggles at once");
            run(f, 2000);
            check(lit(f, "LED1"), "holding the button does not toggle again");
            button.setResistance(ToggleLightGenerator.OPEN_OHMS);
            run(f, 400);
            check(lit(f, "LED1"), "releasing the button does not toggle");

            button.setResistance(ToggleLightGenerator.BUTTON_OHMS);
            run(f, 400);
            setPower(f, BoardPowerState.UNPOWERED);
            run(f, 4000);
            check(!lit(f, "LED1") && !lit(f, "LED2"), "an unpowered chip drives neither lamp");
            setPower(f, BoardPowerState.POWERED);
            run(f, 4000);
            check(!lit(f, "LED1") && lit(f, "LED2"),
                "power-up resets to STANDBY even with the button held");
            button.setResistance(ToggleLightGenerator.OPEN_OHMS);
        } finally { detach(f); }
    }

    private static boolean isLogic(double volts, double supply, boolean high) {
        return high ? volts > .7 * supply : volts < .3 * supply;
    }

    private static void faults(long seed) {
        Vector<String> keys = hypotheses(seed);
        check(keys.size() == 8, "eight admitted faults");
        for (String key : keys) {
            Fixture f = install(seed, key);
            try {
                f.owner.getFaultBinding().setApplied(true);
                String id = f.owner.getFaultBinding().getFault().getId();
                ToggleLightFamilyState.Sweep sweep = f.state.sweep(f.sim, f.owner);
                check(!sweep.healthy(), id + " changes a lamp");
                boolean complaint = false;
                for (GeneratedScenario<GeneratedObservedBehavior> scenario :
                        f.owner.getChallengeDefinition().getScenarioCatalog().getCandidates())
                    complaint |= sweep.shows(scenario.getObservedBehavior());
                check(complaint, id + " has a customer complaint");
                f.owner.getFaultBinding().setApplied(false);
                check(f.state.sweep(f.sim, f.owner).healthy(), id + " clears to a healthy board");
            } finally { detach(f); }
        }
    }

    /** A dead Q output never lights ON; a new chip restores the toggle. */
    private static void chipReplacementRepairs() {
        String key = null;
        for (String candidate : hypotheses(2L))
            if (candidate.contains("TOGGLE_U1_Q_OPEN")) key = candidate;
        check(key != null, "the chip fault is admitted");
        Fixture f = install(2L, key);
        try {
            f.owner.getFaultBinding().setApplied(true);
            ToggleLightFamilyState.Sweep dead = f.state.sweep(f.sim, f.owner);
            check(!dead.on[1] && dead.standby[0], "ON never lights while STANDBY still does");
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
            ToggleLightFamilyState.Sweep empty = f.state.sweep(f.sim, f.owner);
            check(!empty.on[1] && !empty.standby[0], "with no chip neither lamp can light");
            setPower(f, BoardPowerState.UNPOWERED);
            f.sim.analyzeFlag = false;
            check(provider.installNewFromCatalog(
                PoweredChipSpecification.LVC1G74.getSpecificationId() + "_STANDARD"), "a new chip installs");
            setPower(f, BoardPowerState.POWERED);
            check(f.owner.getPhysicalBoardRuntime().getInstalledPart("U1") != original,
                "a different chip is fitted");
            check(f.state.sweep(f.sim, f.owner).healthy(), "the replacement chip toggles");
        } finally { detach(f); }
    }

    private static void routingOverJobSteps() {
        GenerationRequest.ConstructionSession staged = GenerationRequest
            .leaf(ToggleLightGenerator.FAMILY_ID, 9L, false)
            .resolve(new GenerationRequest.PlanCache()).beginConstruction();
        while (!staged.advance()) { }
        PcbBoardLayout spread = staged.result().instance.getPcbLayout();
        PcbBoardLayout direct = new ToggleLightGenerator().generate(9L).getPcbLayout();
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
        } finally { detach(f); }
    }

    private static CircuitPostMeasurementEndpoint endpoint(Fixture f, String padId) {
        return (CircuitPostMeasurementEndpoint) f.owner.getSimulationBindings().getEndpoint(padId);
    }

    private static double volts(Fixture f, String padId) {
        CircuitPostMeasurementEndpoint p = endpoint(f, padId);
        return p.getElement().getPostVoltage(p.getPostIndex());
    }

    private static boolean lit(Fixture f, String led) {
        return f.owner.getOperationalStates().isIlluminated(led);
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
    private static Fixture install(long seed, String hypothesis) {
        Q30ServiceFlowContractTest.NativeServiceCirSim sim =
            new Q30ServiceFlowContractTest.NativeServiceCirSim();
        configure(sim);
        GeneratedBoardInstance owner = hypothesis == null ? new ToggleLightGenerator().generate(seed) :
            new ToggleLightGenerator().generateForHypothesis(seed, hypothesis);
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
        sim.solverExecutor.advanceSteps(1000);
        return new Fixture(sim, owner, ToggleLightFamilyState.of(owner));
    }

    private static void detach(Fixture f) {
        f.owner.getExternalPowerBindings().setConnected(false);
        for (CircuitElm element : f.owner.getSimulationElements()) {
            f.sim.elmList.remove(element);
            element.delete();
        }
        check(f.sim.elmList.isEmpty(), "toggle light fixture detaches every solver element");
    }

    private static void check(boolean condition, String description) {
        assertions++;
        if (!condition) throw new AssertionError(description);
    }

    private static final class Fixture {
        final CirSim sim;
        final GeneratedBoardInstance owner;
        final ToggleLightFamilyState state;
        Fixture(CirSim sim, GeneratedBoardInstance owner, ToggleLightFamilyState state) {
            this.sim = sim; this.owner = owner; this.state = state;
        }
    }
}
