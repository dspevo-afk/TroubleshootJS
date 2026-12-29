package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** E11 display board in the real solver: segment currents, every fault, and repair. */
public final class E11SegmentDisplayContractTest {
    private static int assertions;
    private static final int A = 1 << SevenSegmentElm.SEGMENT_A, B = 1 << SevenSegmentElm.SEGMENT_B,
        C = 1 << SevenSegmentElm.SEGMENT_C;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            // Seeds 0 to 3: both polarities at both supply voltages.
            for (long seed = 0; seed <= 3; seed++) healthy(seed);
            for (long seed = 0; seed <= 3; seed++) faults(seed);
            for (long seed = 0; seed <= 3; seed += 2) displayReplacement(seed);
            check(new SegmentDisplayDiagnosticProvider(2L).getObservationProgram() != null,
                "the diagnostic recipe builds");
            check(PlayerFamilyCatalog.candidateProfile(SegmentDisplayGenerator.FAMILY_ID) ==
                DifficultyProfile.EASY, "a static display diagnosis is offered as EASY");
            routingOverJobSteps();
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: E11 segment display contracts assertions=" + assertions);
    }

    private static void healthy(long seed) {
        Fixture f = install(seed, null);
        try {
            SevenSegmentElm display = SegmentDisplayFamilyState.fittedDisplay(f.owner);
            check(display.isCommonAnode() == ((seed & 2) != 0), "the seed picks the polarity");
            f.state.apply(f.sim, false);
            check(SegmentDisplayFamilyState.litSegments(f.owner) == (B | C), "1 lights b and c only");
            f.state.apply(f.sim, true);
            check(SegmentDisplayFamilyState.litSegments(f.owner) == (A | B | C), "7 adds the top bar");
            double supply = volts(f, "J1.1");
            for (int segment = 0; segment < 3; segment++) {
                double current = display.getSegmentCurrent(segment);
                check(current > .007 && current < .012,
                    "segment " + segment + " is limited to about 10 mA, was " + current);
                double pin = volts(f, "DS1." + SevenSegmentElm.PINS[SevenSegmentElm.pinOf(segment)]);
                double drop = display.isCommonAnode() ? supply - pin : pin;
                check(drop > 1.6 && drop < 2.0, "a lit segment drops a diode voltage, was " + drop);
                // The resistor's current is the segment's current.
                double resistor = Math.abs(volts(f, "R" + (segment + 1) + ".1") -
                    volts(f, "R" + (segment + 1) + ".2")) / (supply > 4 ? 330 : 150);
                check(Math.abs(resistor - current) < 2e-4, "solver current passes through the resistor");
            }
            for (int segment = 3; segment < SevenSegmentElm.SEGMENTS; segment++)
                check(display.getSegmentCurrent(segment) < 1e-6, "unconnected segments carry nothing");
            f.state.apply(f.sim, false);
            f.state.sweep(f.sim, f.owner);
            check(f.state.isInputOperationActive(GeneratedBoardOperationIds.DIGIT_SELECT_ONE),
                "a sweep leaves the switch as it found it");
            setPower(f, BoardPowerState.UNPOWERED);
            run(f, 100);
            check(SegmentDisplayFamilyState.litSegments(f.owner) == 0, "no segment glows without power");
        } finally { detach(f); }
    }

    private static void faults(long seed) {
        Vector<String> keys = hypotheses(seed);
        check(keys.size() == 7, "seven admitted faults");
        Vector<String> signatures = new Vector<String>();
        for (String key : keys) {
            Fixture f = install(seed, key);
            try {
                f.owner.getFaultBinding().setApplied(true);
                String id = f.owner.getFaultBinding().getFault().getId();
                SegmentDisplayFamilyState.Sweep sweep = f.state.sweep(f.sim, f.owner);
                check(!sweep.healthy(), id + " changes the digit");
                int complaints = 0;
                for (GeneratedScenario<GeneratedObservedBehavior> scenario :
                        f.owner.getChallengeDefinition().getScenarioCatalog().getCandidates())
                    if (sweep.shows(scenario.getObservedBehavior())) complaints++;
                check(complaints == 1, id + " fits exactly one customer complaint");
                // Meter readings at the segment pins separate a resistor from a bond fault.
                f.state.apply(f.sim, true);
                StringBuilder signature = new StringBuilder();
                for (String pad : new String[] { "DS1.A", "DS1.B", "DS1.C" })
                    signature.append(Math.round(volts(f, pad) * 2) / 2.0).append(' ');
                check(!signatures.contains(signature.toString()) || id.indexOf("OPEN") < 0,
                    id + " reads differently at the display pins: " + signature);
                signatures.add(signature.toString());
                f.owner.getFaultBinding().setApplied(false);
                run(f, 100);
                check(f.state.sweep(f.sim, f.owner).healthy(), id + " clears to a healthy board");
            } finally { detach(f); }
        }
    }

    /** A dead segment is cured by the matching display; the other polarity stays dark. */
    private static void displayReplacement(long seed) {
        String key = null;
        for (String candidate : hypotheses(seed))
            if (candidate.contains("DISPLAY_DS1_SEGMENT_A_OPEN")) key = candidate;
        check(key != null, "the segment fault is admitted");
        Fixture f = install(seed, key);
        try {
            f.owner.getFaultBinding().setApplied(true);
            SegmentDisplayFamilyState.Sweep dead = f.state.sweep(f.sim, f.owner);
            check(dead.seven == (B | C) && dead.one == (B | C), "7 reads as 1 with segment a dead");
            f.sim.analyzeFlag = false;
            PhysicalPart<?> original = f.owner.getPhysicalBoardRuntime().getInstalledPart("DS1");
            setPower(f, BoardPowerState.UNPOWERED);
            PhysicalSlotMutationProvider provider =
                f.owner.getPhysicalBoardRuntime().getMutationProvider("DS1");
            check(f.owner.getPhysicalBoardRuntime().getWorkbenchPartsProvider("DS1")
                .getCatalogEntries().size() == 2, "the shop stocks both polarities");
            check(provider.removeInstalledPart(), "the display lifts out of its footprint");
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            setPower(f, BoardPowerState.POWERED);
            run(f, 20);
            check(SegmentDisplayFamilyState.litSegments(f.owner) == 0, "nothing glows with it removed");
            setPower(f, BoardPowerState.UNPOWERED);
            f.sim.analyzeFlag = false;
            boolean anode = (seed & 2) != 0;
            SevenSegmentSpecification wrong = anode ? SevenSegmentSpecification.COMMON_CATHODE :
                SevenSegmentSpecification.COMMON_ANODE;
            SevenSegmentSpecification right = anode ? SevenSegmentSpecification.COMMON_ANODE :
                SevenSegmentSpecification.COMMON_CATHODE;
            check(provider.installNewFromCatalog(wrong.catalogId()), "the other polarity fits");
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            setPower(f, BoardPowerState.POWERED);
            SegmentDisplayFamilyState.Sweep reversed = f.state.sweep(f.sim, f.owner);
            check(reversed.one == 0 && reversed.seven == 0, "the wrong polarity stays completely dark");
            setPower(f, BoardPowerState.UNPOWERED);
            f.sim.analyzeFlag = false;
            check(provider.removeInstalledPart(), "the wrong display comes out again");
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            check(provider.installNewFromCatalog(right.catalogId()), "the matching display installs");
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            setPower(f, BoardPowerState.POWERED);
            check(f.owner.getPhysicalBoardRuntime().getInstalledPart("DS1") != original,
                "a different display is fitted");
            check(f.state.sweep(f.sim, f.owner).healthy(), "the replacement shows both digits");
        } finally { detach(f); }
    }

    private static void routingOverJobSteps() {
        for (long seed = 8; seed <= 10; seed += 2) {
            GenerationRequest.ConstructionSession staged = GenerationRequest
                .leaf(SegmentDisplayGenerator.FAMILY_ID, seed, false)
                .resolve(new GenerationRequest.PlanCache()).beginConstruction();
            while (!staged.advance()) { }
            PcbBoardLayout spread = staged.result().instance.getPcbLayout();
            PcbBoardLayout direct = new SegmentDisplayGenerator().generate(seed).getPcbLayout();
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
        GeneratedBoardInstance owner = hypothesis == null ? new SegmentDisplayGenerator().generate(seed) :
            new SegmentDisplayGenerator().generateForHypothesis(seed, hypothesis);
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
        return new Fixture(sim, owner, SegmentDisplayFamilyState.of(owner));
    }

    private static void detach(Fixture f) {
        f.owner.getExternalPowerBindings().setConnected(false);
        for (CircuitElm element : f.owner.getSimulationElements()) {
            f.sim.elmList.remove(element);
            element.delete();
        }
        check(f.sim.elmList.isEmpty(), "display fixture detaches every solver element");
    }

    private static void check(boolean condition, String description) {
        assertions++;
        if (!condition) throw new AssertionError(description);
    }

    private static final class Fixture {
        final CirSim sim;
        final GeneratedBoardInstance owner;
        final SegmentDisplayFamilyState state;
        Fixture(CirSim sim, GeneratedBoardInstance owner, SegmentDisplayFamilyState state) {
            this.sim = sim; this.owner = owner; this.state = state;
        }
    }
}
