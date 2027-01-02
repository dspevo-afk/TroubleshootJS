package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** E13 zero-cross optotriac and triac lamp board in the real solver: every fault and repair. */
public final class E13AcLampContractTest {
    private static int assertions;
    private static final String FAMILY = AcLampGenerator.FAMILY_ID;
    private static final double PEAK = E05AcInputModel.PEAK_VOLTS;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            for (long seed = 2; seed <= 3; seed++) {
                healthy(seed);
                faults(seed);
            }
            zeroCrossing();
            latching();
            check(PlayerFamilyCatalog.candidateProfile(FAMILY) == DifficultyProfile.MEDIUM,
                "the AC lamp board is offered as MEDIUM");
            routingOverJobSteps();
            replacement("AC_LAMP_Q1_SHORT", "Q1", ServiceChipSpecification.BT136);
            replacement("AC_LAMP_U1_OUTPUT_OPEN", "U1", ServiceChipSpecification.MOC3063);
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: E13 AC lamp contracts assertions=" + assertions);
    }

    private static void healthy(long seed) {
        Fixture f = install(seed, null);
        try {
            check(f.state.sweepHealthy(f.sim, f.owner), "the lamp follows the switch, seed " + seed);
            check(f.owner.getDiagnosticProvider().getObservationProgram() != null, "recipe builds");
            AcLampFamilyState.Reading reading = f.state.read(f.sim, f.owner);
            check(reading.rmsAmps[AcLampFamilyState.ON] > .4 && reading.rmsAmps[AcLampFamilyState.OFF] < .001,
                "lamp current on and off: " + reading.rmsAmps[1] + " " + reading.rmsAmps[0]);
            f.state.apply(f.sim, AcLampFamilyState.ON);
            ZeroCrossOptoTriacElm coupler = (ZeroCrossOptoTriacElm)
                f.owner.getComponentBindings().getSingleElement("U1");
            double volts = volts(f, "U1.A") - volts(f, "U1.K");
            check(volts > 1 && volts < 2.5, "the lit coupler LED drops its forward voltage: " + volts);
            double sum = 0;
            for (int pin = 0; pin < coupler.getPostCount(); pin++) sum += coupler.getCurrentIntoNode(pin);
            check(Math.abs(sum) < 1e-6, "the coupler's pin currents balance: " + sum);
            check(!coupler.getConnection(0, 3) && !coupler.getConnection(1, 5),
                "the coupler joins neither LED pin to the output side");
            setPower(f, BoardPowerState.UNPOWERED);
            run(f, 2000);
            check(Math.abs(volts(f, "Q1.MT2") - volts(f, "Q1.MT1")) < .25 &&
                Math.abs(volts(f, "J1.1") - volts(f, "J1.2")) < .25,
                "both supplies are off together and nothing holds a charge");
        } finally { detach(f); }
    }

    /** Switched on at the peak, the triac must wait for the voltage to come back near zero. */
    private static void zeroCrossing() {
        Fixture f = install(2L, null);
        try {
            f.state.apply(f.sim, AcLampFamilyState.OFF);
            int guard = 0;
            while (Math.abs(line(f)) < .9 * PEAK && guard++ < 2000) f.sim.solverExecutor.advanceSteps(1);
            check(guard < 2000, "the line reaches its peak");
            SwitchElm control = control(f);
            control.position = 0;
            f.sim.solverExecutor.invalidate();
            f.sim.analyzeFlag = true;
            f.sim.analyzeCircuit();
            TriacChipElm triac = (TriacChipElm) f.owner.getComponentBindings().getSingleElement("Q1");
            double previous = line(f), first = Double.NaN;
            for (int step = 0; step < 1000; step++) {
                f.sim.solverExecutor.advanceSteps(1);
                if (triac.isOn()) { first = line(f); break; }
                previous = line(f);
            }
            check(!Double.isNaN(first) && Math.abs(first) < ZeroCrossOptoTriacElm.INHIBIT_VOLTS + 5,
                "the triac first fires near a zero crossing, not at the peak: " + first + " " + previous);
        } finally {
            control(f).position = 1;
            detach(f);
        }
    }

    /** Once fired the triac stays on without gate drive until its current dies. */
    private static void latching() {
        Fixture f = install(2L, null);
        try {
            f.state.apply(f.sim, AcLampFamilyState.ON);
            TriacChipElm triac = (TriacChipElm) f.owner.getComponentBindings().getSingleElement("Q1");
            int guard = 0;
            while (!(triac.isOn() && line(f) > .9 * PEAK) && guard++ < 2000)
                f.sim.solverExecutor.advanceSteps(1);
            check(guard < 2000, "the triac conducts at the peak");
            SwitchElm control = control(f);
            control.position = 1;
            f.sim.solverExecutor.invalidate();
            f.sim.analyzeFlag = true;
            f.sim.analyzeCircuit();
            f.sim.solverExecutor.advanceSteps(20);
            check(triac.isOn(), "it holds after the drive is removed");
            f.sim.solverExecutor.advanceSteps(400);
            check(!triac.isOn(), "and lets go at the next current zero");
        } finally {
            control(f).position = 1;
            detach(f);
        }
    }

    private static void faults(long seed) {
        Vector<String> keys = hypotheses(seed);
        check(keys.size() == 6, "the board admits six faults");
        for (String key : keys) {
            Fixture f = install(seed, key);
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
                check((complaint == GeneratedObservedBehavior.AC_LAMP_ALWAYS_ON) == id.endsWith("Q1_SHORT"),
                    id + " is reported as " + complaint);
                f.owner.getFaultBinding().setApplied(false);
                run(f, 2000);
                check(f.state.sweepHealthy(f.sim, f.owner), id + " clears to a healthy board");
            } finally { detach(f); }
        }
    }

    private static void replacement(String fault, String part, ServiceChipSpecification spec) {
        String key = null;
        for (String candidate : hypotheses(3L))
            if (candidate.contains(fault)) key = candidate;
        check(key != null, fault + " is admitted");
        Fixture f = install(3L, key);
        try {
            f.owner.getFaultBinding().setApplied(true);
            check(!f.state.sweepHealthy(f.sim, f.owner), fault + " shows before repair");
            PhysicalPart<?> original = f.owner.getPhysicalBoardRuntime().getInstalledPart(part);
            f.sim.analyzeFlag = false;
            setPower(f, BoardPowerState.UNPOWERED);
            run(f, 200);
            PhysicalSlotMutationProvider provider =
                f.owner.getPhysicalBoardRuntime().getMutationProvider(part);
            f.sim.analyzeFlag = false;
            check(provider.removeInstalledPart(), part + " lifts out of its footprint");
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            check(provider.installNewFromCatalog(spec.catalogId()), "a new " + part + " installs");
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            setPower(f, BoardPowerState.POWERED);
            check(f.owner.getPhysicalBoardRuntime().getInstalledPart(part) != original,
                "a different " + part + " is fitted");
            check(f.state.sweepHealthy(f.sim, f.owner), "the replacement makes the lamp follow the switch");
        } finally { detach(f); }
    }

    private static GeneratedBoardInstance generate(long seed, String hypothesis) {
        return hypothesis == null ? new AcLampGenerator().generate(seed) :
            new AcLampGenerator().generateForHypothesis(seed, hypothesis);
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

    private static Vector<String> hypotheses(long seed) {
        Fixture f = install(seed, null);
        try {
            Vector<String> keys = new Vector<String>();
            for (GeneratedFaultCandidate candidate : f.owner.getFaultCandidates())
                keys.add(candidate.getHypothesisKey());
            return keys;
        } finally { detach(f); }
    }

    private static SwitchElm control(Fixture f) {
        return f.state.controlForDeveloperVerification();
    }

    private static double line(Fixture f) { return volts(f, "J2.1") - volts(f, "J2.2"); }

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
        sim.timeStep = sim.maxTimeStep = AcLampFamilyState.STEP_SECONDS;
        sim.analyzeCircuit();
        sim.solverExecutor.advanceSteps(100);
        return new Fixture(sim, owner, (AcLampFamilyState) owner.getFamilyState());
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
        final AcLampFamilyState state;
        Fixture(CirSim sim, GeneratedBoardInstance owner, AcLampFamilyState state) {
            this.sim = sim; this.owner = owner; this.state = state;
        }
    }
}
