package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** MCU-2 fan controller in the real solver: the program's behaviour, every fault and repair. */
public final class McuFanControllerContractTest {
    private static int assertions;
    private static final String FAN = FanControllerGenerator.FAMILY_ID;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            healthy();
            interlockAndRunOn();
            supplyAndReset();
            faults();
            controllerReplacement();
            check(PlayerFamilyCatalog.candidateProfile(FAN) == DifficultyProfile.MEDIUM,
                "the fan board is offered as MEDIUM");
            routingOverJobSteps(FAN);
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: MCU fan controller contracts assertions=" + assertions);
    }

    private static void healthy() {
        for (long seed = 2; seed <= 3; seed++) {
            Fixture f = install(FAN, seed, null);
            try {
                check(f.state.sweepHealthy(f.sim, f.owner), "the board does its job, seed " + seed);
                check(f.owner.getDiagnosticProvider().getObservationProgram() != null, "recipe builds");
                f.state.apply(f.sim, false, true);
                double supply = volts(f, "J1.1");
                check(volts(f, "U1.RST") > .95 * supply, "R1 holds reset high");
                check(volts(f, "U1.SENSE") < .4 * supply, "cool sensor reads low: " + volts(f, "U1.SENSE"));
                check(volts(f, "U1.LED") > .9 * supply, "the run output is high");
                check(volts(f, "U1.OUT") < .1, "the fan drive is held low: " + volts(f, "U1.OUT"));
                f.state.apply(f.sim, true, true);
                check(volts(f, "U1.SENSE") > .6 * supply, "hot sensor reads high: " + volts(f, "U1.SENSE"));
                double out = volts(f, "U1.OUT");
                check(out > .9 * supply && out < supply - .1, "the loaded output sags through its own " +
                    "resistance: " + out);
                check(f.state.fanRunning() && volts(f, "Q1.C") < .5, "Q1 switches the fan on");
                ApplianceControllerElm chip = controller(f);
                double sum = 0;
                for (int pin = 0; pin < chip.getPostCount(); pin++) sum += chip.getCurrentIntoNode(pin);
                check(Math.abs(sum) < 1e-6, "the controller's pin currents balance: " + sum);
                check("HOT+CLOSED".equals(f.state.getSessionInputSignature()), "session inputs");
                setPower(f, BoardPowerState.UNPOWERED);
                run(f, 200);
                check(!controller(f).isRunning() && !f.state.fanRunning(), "nothing runs without power");
            } finally { detach(f); }
        }
    }

    private static void interlockAndRunOn() {
        Fixture f = install(FAN, 3L, null);
        try {
            f.state.apply(f.sim, true, true);
            f.state.apply(f.sim, true, false);
            check(!f.state.fanRunning(), "an open guard stops the fan while hot");
            f.state.apply(f.sim, true, true);
            command(f, FanControllerFamilyState.COOL_OHMS);
            advance(f, .01);
            check(f.state.fanRunning(), "the fan runs on after the sensor cools");
            advance(f, .02);
            check(!f.state.fanRunning(), "and stops when the run-on ends");
            f.state.apply(f.sim, true, true);
            command(f, FanControllerFamilyState.COOL_OHMS);
            f.state.guard.position = 1;
            advance(f, .005);
            check(!f.state.fanRunning(), "an open guard cancels the run-on at once");
        } finally { detach(f); }
    }

    private static void supplyAndReset() {
        Fixture f = install(FAN, 3L, null);
        try {
            f.state.apply(f.sim, true, true);
            LimitedDcSupplyElm supply = supply(f);
            supply.maxVoltage = 3.15;
            run(f, 100);
            check(controller(f).isRunning(), "a running controller rides down to 3.15 V");
            supply.maxVoltage = 2.8;
            run(f, 100);
            check(!controller(f).isRunning() && !f.state.fanRunning(), "brownout drops it out");
            check(volts(f, "U1.LED") < .5, "and releases its outputs");
            supply.maxVoltage = 3.15;
            advance(f, .03);
            check(!controller(f).isRunning(), "3.15 V is not enough to start it again");
            supply.maxVoltage = 5;
            advance(f, .005);
            check(!controller(f).isRunning(), "it waits out its start-up delay");
            advance(f, .02);
            check(controller(f).isRunning(), "then runs again");
        } finally { detach(f); }
    }

    private static void faults() {
        Vector<String> keys = hypotheses(FAN, 2L);
        check(keys.size() == 7, "the board admits seven faults, not " + keys.size());
        for (String key : keys) {
            Fixture f = install(FAN, 2L, key);
            try {
                f.owner.getFaultBinding().setApplied(true);
                String id = f.owner.getFaultBinding().getFault().getId();
                check(!f.state.sweepHealthy(f.sim, f.owner), id + " changes what the board does");
                int complaints = 0;
                GeneratedObservedBehavior complaint = null;
                for (GeneratedScenario<GeneratedObservedBehavior> scenario :
                        f.owner.getChallengeDefinition().getScenarioCatalog().getCandidates())
                    if (f.state.sweepShows(f.sim, f.owner, scenario.getObservedBehavior())) {
                        complaints++;
                        complaint = scenario.getObservedBehavior();
                    }
                check(complaints == 1, id + " fits exactly one customer complaint");
                f.state.present(f.sim, f.owner, complaint);
                boolean status = f.owner.getOperationalStates().isIlluminated("LED1");
                boolean right = status && f.state.fanRunning() == f.state.isHot();
                check(!right, id + " is visible in the condition the ticket opens");
                double reset = volts(f, "U1.RST");
                check(id.equals("FAN_R1_OPEN") == (reset < 1), id + " reset pin reads " + reset);
                f.owner.getFaultBinding().setApplied(false);
                run(f, 200);
                check(f.state.sweepHealthy(f.sim, f.owner), id + " clears to a healthy board");
            } finally { detach(f); }
        }
    }

    private static void controllerReplacement() {
        String key = null;
        for (String candidate : hypotheses(FAN, 3L))
            if (candidate.contains("FAN_U1_OUT_DEAD")) key = candidate;
        check(key != null, "the dead output is admitted");
        Fixture f = install(FAN, 3L, key);
        try {
            f.owner.getFaultBinding().setApplied(true);
            PhysicalPart<?> original = f.owner.getPhysicalBoardRuntime().getInstalledPart("U1");
            swap(f, ServiceChipSpecification.MCU_BLANK);
            check(!f.state.sweepHealthy(f.sim, f.owner), "a blank controller does nothing");
            check(f.state.read(f.sim, f.owner).shows(GeneratedObservedBehavior.FAN_BOARD_DEAD),
                "not even the status lamp");
            swap(f, ServiceChipSpecification.MCU_FAN);
            check(f.owner.getPhysicalBoardRuntime().getInstalledPart("U1") != original,
                "a different controller is fitted");
            check(f.state.sweepHealthy(f.sim, f.owner), "the programmed replacement works");
        } finally { detach(f); }
    }

    private static void swap(Fixture f, ServiceChipSpecification part) {
        f.sim.analyzeFlag = false;
        setPower(f, BoardPowerState.UNPOWERED);
        PhysicalSlotMutationProvider provider =
            f.owner.getPhysicalBoardRuntime().getMutationProvider("U1");
        check(provider.removeInstalledPart(), "the controller lifts out of its footprint");
        f.sim.analyzeFlag = false;
        f.sim.generatedBoardVerificationPending = false;
        check(FanControllerFamilyState.fittedController(f.owner) == null, "no controller is fitted");
        check(provider.installNewFromCatalog(part.catalogId()), part.partName() + " installs");
        f.sim.analyzeFlag = false;
        f.sim.generatedBoardVerificationPending = false;
        setPower(f, BoardPowerState.POWERED);
    }

    private static ApplianceControllerElm controller(Fixture f) {
        return FanControllerFamilyState.fittedController(f.owner);
    }

    private static LimitedDcSupplyElm supply(Fixture f) {
        for (CircuitElm element : f.owner.getSimulationElements())
            if (element instanceof LimitedDcSupplyElm) return (LimitedDcSupplyElm) element;
        throw new AssertionError("no bench supply");
    }

    /** Change the sensor without waiting out the run-on. */
    private static void command(Fixture f, double ohms) {
        f.state.sensor.setResistance(ohms);
        f.sim.solverExecutor.invalidate();
        f.sim.analyzeFlag = true;
        f.sim.analyzeCircuit();
    }

    private static void advance(Fixture f, double seconds) {
        f.sim.timeStep = f.sim.maxTimeStep = FanControllerFamilyState.STEP_SECONDS;
        f.sim.solverExecutor.invalidate();
        f.sim.analyzeFlag = true;
        f.sim.analyzeCircuit();
        f.sim.solverExecutor.advanceFor(seconds);
    }

    private static GeneratedBoardInstance generate(String family, long seed, String hypothesis) {
        return hypothesis == null ? new FanControllerGenerator().generate(seed) :
            new FanControllerGenerator().generateForHypothesis(seed, hypothesis);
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
        return new Fixture(sim, owner, (FanControllerFamilyState) owner.getFamilyState());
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
        final FanControllerFamilyState state;
        Fixture(CirSim sim, GeneratedBoardInstance owner, FanControllerFamilyState state) {
            this.sim = sim; this.owner = owner; this.state = state;
        }
    }
}
