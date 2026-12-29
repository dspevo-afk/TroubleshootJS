package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** E12 lamp driver board in the real solver: channel behaviour, every fault, and repair. */
public final class E12LampDriverContractTest {
    private static int assertions;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            // Seeds 2 and 3 are the 5 V and 12 V boards.
            for (long seed = 2; seed <= 3; seed++) healthy(seed);
            for (long seed = 2; seed <= 3; seed++) faults(seed);
            returnPinAndReplacement();
            check(new LampDriverDiagnosticProvider(2L).getObservationProgram() != null,
                "the diagnostic recipe builds");
            check(PlayerFamilyCatalog.candidateProfile(LampDriverGenerator.FAMILY_ID) ==
                DifficultyProfile.EASY, "a two-channel driver diagnosis is offered as EASY");
            routingOverJobSteps();
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: E12 lamp driver contracts assertions=" + assertions);
    }

    private static void healthy(long seed) {
        Fixture f = install(seed, null);
        try {
            check(f.state.sweep(f.sim, f.owner).healthy(), "each switch works its lamp, seed " + seed);
            double supply = volts(f, "J1.1");
            f.state.apply(f.sim, true, false);
            check(lit(f, "LED1") && !lit(f, "LED2"), "switch A lights lamp A only");
            check(volts(f, "U1.1B") > .85 * supply, "the input sits near the rail through R3");
            check(volts(f, "U1.1C") > .3 && volts(f, "U1.1C") < 1.2,
                "a sinking output drops a saturation voltage, was " + volts(f, "U1.1C"));
            check(volts(f, "U1.2B") < .2, "the open switch leaves its input low");
            check(volts(f, "U1.2C") > .6 * supply, "an off channel lets its output float high");
            check(volts(f, "U1.3C") < supply + .1, "an unused output stays within the clamp");
            DarlingtonArrayElm array = (DarlingtonArrayElm) f.owner.getComponentBindings()
                .getSingleElement("U1");
            double sunk = -array.getCurrentIntoNode(DarlingtonArrayElm.outputPin(0));
            check(sunk > .006 && sunk < .012, "lamp current goes into the output, was " + sunk);
            f.state.apply(f.sim, false, true);
            f.state.sweep(f.sim, f.owner);
            check(f.state.isInputOperationActive(GeneratedBoardOperationIds.SWITCH_B_ON) &&
                f.state.isInputOperationActive(GeneratedBoardOperationIds.SWITCH_A_OFF),
                "a sweep leaves the switches as it found them");
        } finally { detach(f); }
    }

    private static void faults(long seed) {
        Vector<String> keys = hypotheses(seed);
        check(keys.size() == 8, "eight admitted faults");
        for (String key : keys) {
            Fixture f = install(seed, key);
            try {
                f.owner.getFaultBinding().setApplied(true);
                String id = f.owner.getFaultBinding().getFault().getId();
                LampDriverFamilyState.Sweep sweep = f.state.sweep(f.sim, f.owner);
                check(!sweep.healthy(), id + " changes a lamp");
                int complaints = 0;
                for (GeneratedScenario<GeneratedObservedBehavior> scenario :
                        f.owner.getChallengeDefinition().getScenarioCatalog().getCandidates())
                    if (sweep.shows(scenario.getObservedBehavior())) complaints++;
                check(complaints == 1, id + " fits exactly one customer complaint");
                f.owner.getFaultBinding().setApplied(false);
                run(f, 100);
                check(f.state.sweep(f.sim, f.owner).healthy(), id + " clears to a healthy board");
            } finally { detach(f); }
        }
    }

    /** The array needs its return pin, and a new array cures a dead channel. */
    private static void returnPinAndReplacement() {
        String key = null;
        for (String candidate : hypotheses(2L))
            if (candidate.contains("DRIVER_U1_CHANNEL2_OPEN")) key = candidate;
        check(key != null, "the channel fault is admitted");
        Fixture f = install(2L, key);
        try {
            f.owner.getFaultBinding().setApplied(true);
            LampDriverFamilyState.Sweep dead = f.state.sweep(f.sim, f.owner);
            check(dead.lampA[3] && !dead.lampB[3], "lamp B is dead while lamp A still works");
            f.sim.analyzeFlag = false;
            setPower(f, BoardPowerState.UNPOWERED);
            check(f.sim.boardModificationController.liftLead("U1", "U1.E"), "the return lead lifts");
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            setPower(f, BoardPowerState.POWERED);
            f.state.apply(f.sim, true, true);
            // What little flows now returns through the grounded inputs' own resistors.
            DarlingtonArrayElm lifted = (DarlingtonArrayElm) f.owner.getComponentBindings()
                .getSingleElement("U1");
            double sunk = -lifted.getCurrentIntoNode(DarlingtonArrayElm.outputPin(0));
            check(sunk < .002, "with its return lifted the array loses most of its drive, was " + sunk);
            setPower(f, BoardPowerState.UNPOWERED);
            f.sim.analyzeFlag = false;
            check(f.sim.boardModificationController.reconnectLead("U1", "U1.E"), "the lead goes back");
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            PhysicalPart<?> original = f.owner.getPhysicalBoardRuntime().getInstalledPart("U1");
            PhysicalSlotMutationProvider provider =
                f.owner.getPhysicalBoardRuntime().getMutationProvider("U1");
            check(provider.removeInstalledPart(), "the array lifts out of its footprint");
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            check(provider.installNewFromCatalog(
                ServiceChipSpecification.ULN2003.catalogId()),
                "a new array installs");
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            setPower(f, BoardPowerState.POWERED);
            check(f.owner.getPhysicalBoardRuntime().getInstalledPart("U1") != original,
                "a different array is fitted");
            check(f.state.sweep(f.sim, f.owner).healthy(), "the replacement array drives both lamps");
        } finally { detach(f); }
    }

    private static void routingOverJobSteps() {
        for (long seed = 9; seed <= 9; seed++) {
            GenerationRequest.ConstructionSession staged = GenerationRequest
                .leaf(LampDriverGenerator.FAMILY_ID, seed, false)
                .resolve(new GenerationRequest.PlanCache()).beginConstruction();
            while (!staged.advance()) { }
            PcbBoardLayout spread = staged.result().instance.getPcbLayout();
            PcbBoardLayout direct = new LampDriverGenerator().generate(seed).getPcbLayout();
            check(spread.getGenerationRoutingAttempts() == direct.getGenerationRoutingAttempts() &&
                spread.getWidth() == direct.getWidth() && spread.getHeight() == direct.getHeight() &&
                spread.getTraces().size() == direct.getTraces().size(),
                "spreading the routing over job steps does not change the board");
        }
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
    private static Fixture install(long seed, String hypothesis) {
        Q30ServiceFlowContractTest.NativeServiceCirSim sim =
            new Q30ServiceFlowContractTest.NativeServiceCirSim();
        configure(sim);
        GeneratedBoardInstance owner = hypothesis == null ? new LampDriverGenerator().generate(seed) :
            new LampDriverGenerator().generateForHypothesis(seed, hypothesis);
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
        return new Fixture(sim, owner, LampDriverFamilyState.of(owner));
    }

    private static void detach(Fixture f) {
        f.owner.getExternalPowerBindings().setConnected(false);
        for (CircuitElm element : f.owner.getSimulationElements()) {
            f.sim.elmList.remove(element);
            element.delete();
        }
        check(f.sim.elmList.isEmpty(), "lamp driver fixture detaches every solver element");
    }

    private static void check(boolean condition, String description) {
        assertions++;
        if (!condition) throw new AssertionError(description);
    }

    private static final class Fixture {
        final CirSim sim;
        final GeneratedBoardInstance owner;
        final LampDriverFamilyState state;
        Fixture(CirSim sim, GeneratedBoardInstance owner, LampDriverFamilyState state) {
            this.sim = sim; this.owner = owner; this.state = state;
        }
    }
}
