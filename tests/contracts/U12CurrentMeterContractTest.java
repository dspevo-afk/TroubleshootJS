package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** U12: the meter's mA shunt in the real solver, on a lamp board with an opened lead. */
public final class U12CurrentMeterContractTest {
    private static int assertions;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            seriesReading();
            fuseAcrossSupply();
            display();
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: U12 current meter contracts assertions=" + assertions);
    }

    /** Lift R1's lead and put the meter across the gap: it carries the lamp's current. */
    private static void seriesReading() {
        Fixture f = install();
        try {
            DarlingtonArrayElm array = (DarlingtonArrayElm) f.owner.getComponentBindings()
                .getSingleElement("U1");
            double whole = -array.getCurrentIntoNode(DarlingtonArrayElm.outputPin(0));
            check(whole > .006 && whole < .012, "the lamp draws its usual current: " + whole);

            power(f, BoardPowerState.UNPOWERED);
            check(f.sim.boardModificationController.liftLead("R1", "R1.2"), "R1's lead lifts");
            f.sim.analyzeFlag = false;
            f.sim.generatedBoardVerificationPending = false;
            power(f, BoardPowerState.POWERED);
            settle(f);
            check(!f.owner.getOperationalStates().isIlluminated("LED1"), "the opened lamp is dark");

            // The board side of the gap and the lifted lead of the resistor.
            ProbeTarget boardSide = target(f, f.owner.getSimulationBindings().getEndpoint("R1.2"));
            ProbeTarget lead = target(f, componentEnd(f, "R1.2"));
            SeriesMeterShunt meter = f.sim.seriesMeter;
            meter.connect(lead, boardSide);
            settle(f);
            double reading = meter.current();
            check(Math.abs(reading - whole) < .0003, "the meter reads the lamp current: " + reading);
            check(f.owner.getOperationalStates().isIlluminated("LED1"), "and completes the circuit");
            meter.connect(boardSide, lead);
            settle(f);
            check(Math.abs(meter.current() + whole) < .0003, "swapped probes read negative");
            check(!meter.checkFuse(), "a lamp current does not trouble the fuse");
            GeneratedRuntimeInvariant.verify(f.owner, f.sim.boardModificationController, f.sim.elmList);
            assertions++;

            meter.disconnect();
            settle(f);
            check(!meter.isConnected() && !f.owner.getOperationalStates().isIlluminated("LED1"),
                "taking the meter out leaves the circuit open again");
        } finally { detach(f); }
    }

    /** Across the supply the meter is nearly a short, and its fuse opens. */
    private static void fuseAcrossSupply() {
        Fixture f = install();
        try {
            SeriesMeterShunt meter = f.sim.seriesMeter;
            meter.replaceFuse();
            meter.connect(target(f, f.owner.getSimulationBindings().getEndpoint("J1.1")),
                target(f, f.owner.getSimulationBindings().getEndpoint("J1.2")));
            settle(f);
            check(meter.current() > SeriesMeterShunt.FUSE_AMPS,
                "the supply drives more than the fuse rating: " + meter.current());
            check(meter.checkFuse() && !meter.isConnected(), "the fuse opens and takes the meter out");
            settle(f);
            meter.connect(target(f, f.owner.getSimulationBindings().getEndpoint("J1.1")),
                target(f, f.owner.getSimulationBindings().getEndpoint("J1.2")));
            check(!meter.isConnected(), "a blown fuse stays open");
            GeneratedBoardInstance board = f.sim.generatedBoardInstance;
            f.sim.generatedBoardInstance = new LampDriverGenerator().generate(3L);
            check(!meter.isFuseBlown(), "another board on the bench finds a sound fuse");
            f.sim.generatedBoardInstance = board;
            meter.replaceFuse();
            meter.disconnect();
        } finally { detach(f); }
    }

    private static void display() {
        check("8.25 mA".equals(DcCurrentInstrumentMode.displayText(.00825)), "milliamps to 10 uA");
        check("-120.0 mA".equals(DcCurrentInstrumentMode.displayText(-.12)), "sign is kept");
        check("0 mA".equals(DcCurrentInstrumentMode.displayText(1e-7)), "residue reads zero");
    }

    private static CircuitMeasurementEndpoint componentEnd(Fixture f, String padId) {
        return f.owner.getConnectionBindings().getOrNull(padId).getComponentEndpoint();
    }

    private static ProbeTarget target(Fixture f, final CircuitMeasurementEndpoint endpoint) {
        return new ProbeTarget() {
            public boolean isValid() { return true; }
            public CircuitMeasurementEndpoint getMeasurementEndpoint() { return endpoint; }
            public boolean isSameTarget(ProbeTarget other) { return other == this; }
            public Point getMarkerPoint() { return new Point(0, 0); }
        };
    }

    private static void settle(Fixture f) {
        f.sim.solverExecutor.invalidate();
        f.sim.analyzeFlag = true;
        f.sim.analyzeCircuit();
        f.sim.solverExecutor.advanceSteps(200);
    }

    private static void power(Fixture f, BoardPowerState state) {
        f.sim.analyzeFlag = false;
        f.sim.setBoardPowerStateForGeneratedTemporalProfile(state);
    }

    private static Fixture install() {
        Q30ServiceFlowContractTest.NativeServiceCirSim sim =
            new Q30ServiceFlowContractTest.NativeServiceCirSim();
        Q30ServiceFlowContractTest.configureSimulator(sim);
        CircuitElm.sim = sim;
        GeneratedBoardInstance owner = new LampDriverGenerator().generate(2L);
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
        sim.solverExecutor.advanceSteps(200);
        return new Fixture(sim, owner);
    }

    private static void detach(Fixture f) {
        f.sim.seriesMeter.disconnect();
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
        Fixture(CirSim sim, GeneratedBoardInstance owner) { this.sim = sim; this.owner = owner; }
    }
}
