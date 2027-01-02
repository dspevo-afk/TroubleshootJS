package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** E14 motor driver and relay reversing boards in the real solver: every fault and repair. */
public final class E14MotorDriveContractTest {
    private static int assertions;
    private static final String DRIVER = MotorDriverGenerator.FAMILY_ID;
    private static final String REVERSING = RelayReversingGenerator.FAMILY_ID;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            for (long seed = 2; seed <= 3; seed++) {
                healthy(seed);
                faults(DRIVER, seed, 6);
            }
            check(PlayerFamilyCatalog.candidateProfile(DRIVER) == DifficultyProfile.EASY,
                "the motor driver is offered as EASY");
            routingOverJobSteps(DRIVER);
            chipReplacement();
            for (long seed = 2; seed <= 3; seed++) {
                relayHealthy(seed);
                faults(REVERSING, seed, 4);
            }
            check(PlayerFamilyCatalog.candidateProfile(REVERSING) == DifficultyProfile.MEDIUM,
                "the reversing board is offered as MEDIUM");
            routingOverJobSteps(REVERSING);
            relayReplacement();
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: E14 motor drive contracts assertions=" + assertions);
    }

    private static void healthy(long seed) {
        Fixture f = install(DRIVER, seed, null);
        try {
            check(f.state.sweepHealthy(f.sim, f.owner), "stop, forward and reverse, seed " + seed);
            check(f.owner.getDiagnosticProvider().getObservationProgram() != null, "recipe builds");
            double supply = volts(f, "J1.1");
            f.state.apply(f.sim, MotorDriveFamilyState.FORWARD);
            double forward = volts(f, "J4.1") - volts(f, "J4.2");
            check(forward > .9 * supply, "forward puts the supply across the motor: " + forward);
            f.state.apply(f.sim, MotorDriveFamilyState.REVERSE);
            double reverse = volts(f, "J4.1") - volts(f, "J4.2");
            check(reverse < -.9 * supply, "reverse turns it around: " + reverse);
            f.state.apply(f.sim, MotorDriveFamilyState.STOP);
            check(Math.abs(volts(f, "J4.1") - volts(f, "J4.2")) < .05 && volts(f, "J4.1") < .2,
                "stopped, both sides of the motor sit at ground");
            MotorBridgeElm chip = (MotorBridgeElm) f.owner.getComponentBindings().getSingleElement("U1");
            double sum = 0;
            for (int pin = 0; pin < chip.getPostCount(); pin++) sum += chip.getCurrentIntoNode(pin);
            check(Math.abs(sum) < 1e-6, "the chip's pin currents balance: " + sum);
            setPower(f, BoardPowerState.UNPOWERED);
            run(f, 200);
            check(f.state.motorDirection() == 0, "nothing runs without power");
        } finally { detach(f); }
    }

    private static void relayHealthy(long seed) {
        Fixture f = install(REVERSING, seed, null);
        try {
            check(f.state.sweepHealthy(f.sim, f.owner), "relay reversing works, seed " + seed);
            check(f.owner.getDiagnosticProvider().getObservationProgram() != null, "recipe builds");
            double supply = volts(f, "J1.1");
            f.state.apply(f.sim, MotorDriveFamilyState.FORWARD);
            check(volts(f, "J4.1") - volts(f, "J4.2") > .9 * supply, "K1 drives the motor forward");
            f.state.apply(f.sim, MotorDriveFamilyState.REVERSE);
            check(volts(f, "J4.1") - volts(f, "J4.2") < -.9 * supply, "K2 drives it in reverse");
            ServiceRelayElm relay = (ServiceRelayElm) f.owner.getComponentBindings()
                .getSingleElement("K2");
            check(relay.coilCurrent > .005, "the pulled-in coil carries current");
            check(!MotorRelayReadiness.isDischarged(f.owner), "an energized coil is not discharged");
            setPower(f, BoardPowerState.UNPOWERED);
            run(f, 4000);
            check(MotorRelayReadiness.isDischarged(f.owner),
                "its current dies through the flyback diode: " + relay.coilCurrent);
            check(f.state.motorDirection() == 0, "nothing runs without power");
        } finally { detach(f); }
    }

    private static void relayReplacement() {
        String key = null;
        for (String candidate : hypotheses(REVERSING, 3L))
            if (candidate.contains("REVERSING_K1_RELAY_CONTACT_OPEN")) key = candidate;
        check(key != null, "the contact fault is admitted");
        Fixture f = install(REVERSING, 3L, key);
        try {
            f.owner.getFaultBinding().setApplied(true);
            MotorDriveFamilyState.Reading dead = f.state.read(f.sim, f.owner);
            check(dead.motor[MotorDriveFamilyState.FORWARD] == 0 &&
                dead.motor[MotorDriveFamilyState.REVERSE] == -1, "a dead contact stops one direction");
            PhysicalPart<?> original = f.owner.getPhysicalBoardRuntime().getInstalledPart("K1");
            f.sim.analyzeFlag = false;
            setPower(f, BoardPowerState.UNPOWERED);
            run(f, 4000);
            PhysicalSlotMutationProvider provider =
                f.owner.getPhysicalBoardRuntime().getMutationProvider("K1");
            f.sim.analyzeFlag = false;
            check(provider.removeInstalledPart(), "the relay lifts out of its footprint");
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            check(provider.installNewFromCatalog(RelayReversingGenerator.relayCatalogId(3L)),
                "a new relay installs");
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            setPower(f, BoardPowerState.POWERED);
            check(f.owner.getPhysicalBoardRuntime().getInstalledPart("K1") != original,
                "a different relay is fitted");
            check(f.state.sweepHealthy(f.sim, f.owner), "the replacement relay drives forward again");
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
                boolean back = f.state.isInputOperationActive(GeneratedBoardOperationIds.MOTOR_REVERSE);
                boolean right = f.state.motorDirection() == (back ? -1 : 1);
                check(!right, id + " is visible in the command the ticket opens");
                f.owner.getFaultBinding().setApplied(false);
                run(f, 2000);
                check(f.state.sweepHealthy(f.sim, f.owner), id + " clears to a healthy board");
            } finally { detach(f); }
        }
    }

    private static void chipReplacement() {
        String key = null;
        for (String candidate : hypotheses(DRIVER, 3L))
            if (candidate.contains("MOTOR_U1_B_LOW_OPEN")) key = candidate;
        check(key != null, "the low-side fault is admitted");
        Fixture f = install(DRIVER, 3L, key);
        try {
            f.owner.getFaultBinding().setApplied(true);
            MotorDriveFamilyState.Reading dead = f.state.read(f.sim, f.owner);
            check(dead.motor[MotorDriveFamilyState.FORWARD] == 0 &&
                dead.motor[MotorDriveFamilyState.REVERSE] == -1,
                "one dead low side stops one direction only");
            PhysicalPart<?> original = f.owner.getPhysicalBoardRuntime().getInstalledPart("U1");
            f.sim.analyzeFlag = false;
            setPower(f, BoardPowerState.UNPOWERED);
            PhysicalSlotMutationProvider provider =
                f.owner.getPhysicalBoardRuntime().getMutationProvider("U1");
            check(provider.removeInstalledPart(), "the driver lifts out of its footprint");
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            check(provider.installNewFromCatalog(ServiceChipSpecification.L9110.catalogId()),
                "a new driver installs");
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            setPower(f, BoardPowerState.POWERED);
            check(f.owner.getPhysicalBoardRuntime().getInstalledPart("U1") != original,
                "a different driver is fitted");
            check(f.state.sweepHealthy(f.sim, f.owner), "the replacement drives both ways");
        } finally { detach(f); }
    }

    private static GeneratedBoardInstance generate(String family, long seed, String hypothesis) {
        if (REVERSING.equals(family))
            return hypothesis == null ? new RelayReversingGenerator().generate(seed) :
                new RelayReversingGenerator().generateForHypothesis(seed, hypothesis);
        return hypothesis == null ? new MotorDriverGenerator().generate(seed) :
            new MotorDriverGenerator().generateForHypothesis(seed, hypothesis);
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
        return new Fixture(sim, owner, (MotorDriveFamilyState) owner.getFamilyState());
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
        final MotorDriveFamilyState state;
        Fixture(CirSim sim, GeneratedBoardInstance owner, MotorDriveFamilyState state) {
            this.sim = sim; this.owner = owner; this.state = state;
        }
    }
}
