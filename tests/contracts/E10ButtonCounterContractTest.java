package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** E10 button counter board in the real solver: counting behaviour, every fault, and repair. */
public final class E10ButtonCounterContractTest {
    private static int assertions;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            // Seeds 2 and 3 are the 3.3 V and 5 V boards.
            for (long seed = 2; seed <= 3; seed++) healthy(seed);
            clockAndReset();
            for (long seed = 2; seed <= 3; seed++) faults(seed);
            chipReplacementRepairs();
            check(new ButtonCounterDiagnosticProvider(2L).getObservationProgram() != null,
                "the diagnostic recipe builds");
            check(PlayerFamilyCatalog.candidateProfile(ButtonCounterGenerator.FAMILY_ID) ==
                DifficultyProfile.MEDIUM, "a diagnosis with capacitor waits is offered as MEDIUM");
            routingOverJobSteps();
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: E10 button counter contracts assertions=" + assertions);
    }

    private static void healthy(long seed) {
        Fixture f = install(seed, null);
        try {
            check(f.state.sweep(f.sim, f.owner).healthy(), "the board counts and resets, seed " + seed);
            double supply = volts(f, "J1.1");
            f.state.pressResetButton(f.sim);
            // All four bits of the counter in use, past its wrap from 15 to 0.
            for (int press = 1; press <= 18; press++) {
                f.state.pressCountButton(f.sim);
                int count = press % 16;
                check(isLogic(volts(f, "U1.1Q0"), supply, (count & 1) != 0), "bit 0 after " + press);
                check(isLogic(volts(f, "U1.1Q1"), supply, (count & 2) != 0), "bit 1 after " + press);
                check(isLogic(volts(f, "U1.1Q2"), supply, (count & 4) != 0), "bit 2 after " + press);
                check(isLogic(volts(f, "U1.1Q3"), supply, (count & 8) != 0), "bit 3 after " + press);
                check(isLogic(volts(f, "U1.2Q0"), supply, false), "the unused counter stays at zero");
            }
            int before = ButtonCounterFamilyState.fittedChip(f.owner).getCount();
            check(before == 2, "the count wraps after fifteen");
            f.state.sweep(f.sim, f.owner);
            check(ButtonCounterFamilyState.fittedChip(f.owner).getCount() == before &&
                !lit(f, "LED1") && lit(f, "LED2"), "a sweep leaves the count as it found it");
        } finally { detach(f); }
    }

    /** One count per release, none while held, and the reset overrides the clock. */
    private static void clockAndReset() {
        Fixture f = install(3L, null);
        try {
            ResistorElm button = f.state.countContact();
            f.state.pressResetButton(f.sim);
            button.setResistance(ButtonCounterGenerator.BUTTON_OHMS);
            run(f, 2000);
            check(!lit(f, "LED1") && !lit(f, "LED2"), "pressing alone does not count");
            button.setResistance(ButtonCounterGenerator.OPEN_OHMS);
            run(f, 400);
            check(lit(f, "LED1") && !lit(f, "LED2"), "releasing counts once");

            setPower(f, BoardPowerState.UNPOWERED);
            run(f, 40000);
            check(!lit(f, "LED1") && !lit(f, "LED2"), "an unpowered chip drives neither lamp");
            setPower(f, BoardPowerState.POWERED);
            run(f, 2000);
            check(ButtonCounterFamilyState.fittedChip(f.owner).getCount() == 0,
                "power-up starts from zero");
            f.state.pressCountButton(f.sim);
            check(lit(f, "LED1"), "and counts again after the power-on reset releases");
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
                ButtonCounterFamilyState.Sweep sweep = f.state.sweep(f.sim, f.owner);
                check(!sweep.healthy(), id + " changes a lamp");
                boolean complaint = false;
                for (GeneratedScenario<GeneratedObservedBehavior> scenario :
                        f.owner.getChallengeDefinition().getScenarioCatalog().getCandidates())
                    complaint |= sweep.shows(scenario.getObservedBehavior());
                check(complaint, id + " has a customer complaint");
                f.owner.getFaultBinding().setApplied(false);
                // A stuck reset leaves C1 charged the wrong way; let it settle again.
                run(f, 2000);
                check(f.state.sweep(f.sim, f.owner).healthy(), id + " clears to a healthy board");
            } finally { detach(f); }
        }
    }

    /** A dead bit-one output never lights TWOS; a new chip restores the count. */
    private static void chipReplacementRepairs() {
        String key = null;
        for (String candidate : hypotheses(2L))
            if (candidate.contains("COUNTER_U1_1Q1_OPEN")) key = candidate;
        check(key != null, "the chip fault is admitted");
        Fixture f = install(2L, key);
        try {
            f.owner.getFaultBinding().setApplied(true);
            ButtonCounterFamilyState.Sweep dead = f.state.sweep(f.sim, f.owner);
            check(!dead.twos[2] && dead.ones[1] && dead.ones[3], "TWOS never lights while ONES does");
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
            ButtonCounterFamilyState.Sweep empty = f.state.sweep(f.sim, f.owner);
            check(!empty.ones[1] && !empty.twos[2], "with no chip neither lamp can light");
            setPower(f, BoardPowerState.UNPOWERED);
            f.sim.analyzeFlag = false;
            check(provider.installNewFromCatalog(
                PoweredChipSpecification.HC393.getSpecificationId() + "_STANDARD"), "a new chip installs");
            setPower(f, BoardPowerState.POWERED);
            check(f.owner.getPhysicalBoardRuntime().getInstalledPart("U1") != original,
                "a different chip is fitted");
            check(f.state.sweep(f.sim, f.owner).healthy(), "the replacement chip counts");
        } finally { detach(f); }
    }

    private static void routingOverJobSteps() {
        GenerationRequest.ConstructionSession staged = GenerationRequest
            .leaf(ButtonCounterGenerator.FAMILY_ID, 9L, false)
            .resolve(new GenerationRequest.PlanCache()).beginConstruction();
        while (!staged.advance()) { }
        PcbBoardLayout spread = staged.result().instance.getPcbLayout();
        PcbBoardLayout direct = new ButtonCounterGenerator().generate(9L).getPcbLayout();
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

    private static double volts(Fixture f, String padId) {
        CircuitPostMeasurementEndpoint p = (CircuitPostMeasurementEndpoint)
            f.owner.getSimulationBindings().getEndpoint(padId);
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
        GeneratedBoardInstance owner = hypothesis == null ? new ButtonCounterGenerator().generate(seed) :
            new ButtonCounterGenerator().generateForHypothesis(seed, hypothesis);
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
        return new Fixture(sim, owner, ButtonCounterFamilyState.of(owner));
    }

    private static void detach(Fixture f) {
        f.owner.getExternalPowerBindings().setConnected(false);
        for (CircuitElm element : f.owner.getSimulationElements()) {
            f.sim.elmList.remove(element);
            element.delete();
        }
        check(f.sim.elmList.isEmpty(), "button counter fixture detaches every solver element");
    }

    private static void check(boolean condition, String description) {
        assertions++;
        if (!condition) throw new AssertionError(description);
    }

    private static final class Fixture {
        final CirSim sim;
        final GeneratedBoardInstance owner;
        final ButtonCounterFamilyState state;
        Fixture(CirSim sim, GeneratedBoardInstance owner, ButtonCounterFamilyState state) {
            this.sim = sim; this.owner = owner; this.state = state;
        }
    }
}
