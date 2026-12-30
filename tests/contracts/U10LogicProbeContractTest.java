package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** U10 logic probe: levels from solved voltages, against the board's own supply. */
public final class U10LogicProbeContractTest {
    private static int assertions;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            thresholds();
            boolean low = false, high = false;
            for (long seed = 2; seed <= 7 && !(low && high); seed++) {
                double supply = levels(seed);
                low |= supply < 4;
                high |= supply > 4;
            }
            check(low && high, "both board supplies were probed");
            pulses();
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: U10 logic probe contracts assertions=" + assertions);
    }

    /** The same voltage is a different level on a different supply. */
    private static void thresholds() {
        check(LogicProbe.level(1.4, 5).equals("LOW") && LogicProbe.level(1.4, 3.3).equals("MID"),
            "1.4 V is LOW on 5 V and between levels on 3.3 V");
        check(LogicProbe.level(2.4, 3.3).equals("HIGH") && LogicProbe.level(2.0, 5).equals("MID"),
            "HIGH starts at seven tenths of the supply");
        check(LogicProbe.level(2.5, 5).equals("FLOAT") && LogicProbe.level(1.65, 3.3).equals("FLOAT"),
            "half the supply is where only the probe's bias sits");
        check(LogicProbe.level(12, 5).equals("RANGE") && LogicProbe.level(-2, 5).equals("RANGE"),
            "a voltage outside the supply is called out");
    }

    private static double levels(long seed) {
        Fixture f = install(AlarmLatchGenerator.FAMILY_ID, seed);
        try {
            LogicProbe probe = f.sim.logicProbe;
            double supply = probe.supplyVolts();
            check(Math.abs(supply - 3.3) < 1e-9 || Math.abs(supply - 5) < 1e-9,
                "the thresholds come from the board's marked supply: " + supply);
            ProbeTarget ground = pad(f, "J1.2");
            check(read(f, pad(f, "J1.1"), ground).equals("HIGH"), "the supply pin reads HIGH");
            check(probe.isConnected(), "the probe's input is in the solver graph");
            check(read(f, ground, pad(f, "J1.1")).equals("RANGE"), "reversed probes are out of range");
            check(read(f, pad(f, "U1.NC1"), ground).equals("FLOAT"), "an unused pin floats, not LOW");
            check(read(f, ground, ground).equals("---"), "both probes on one point read nothing");

            ProbeTarget q = pad(f, "U1.Q");
            check(read(f, q, ground).equals("LOW"), "the latch output starts LOW");
            double loaded = volts(f, "U1.Q");
            probe.disconnect();
            settle(f);
            check(Math.abs(volts(f, "U1.Q") - loaded) < .01, "1 megohm barely loads a driven output");

            probe.fixedMillis = 5000;
            check(read(f, q, ground).equals("LOW"), "watching the output before the sensor trips");
            f.owner.invokeOperation(GeneratedBoardOperationIds.SENSOR_TRIP, f.sim);
            settle(f);
            check(probe.reading().equals("HIGH"), "one change of level reads HIGH, not PULSE");

            probe.fixedMillis = 10000;
            f.owner.invokeOperation(GeneratedBoardOperationIds.ALARM_RESET, f.sim);
            settle(f);
            f.owner.invokeOperation(GeneratedBoardOperationIds.SENSOR_TRIP, f.sim);
            settle(f);
            check(probe.reading().equals("PULSE"), "two changes of level close together read PULSE");
            probe.fixedMillis += LogicProbe.PULSE_HOLD_MILLIS + 1;
            check(probe.reading().equals("HIGH"), "and it goes back to the level once they stop");

            f.owner.invokeOperation(GeneratedBoardOperationIds.ALARM_RESET, f.sim);
            ProbeTarget sensor = pad(f, "U1.S");
            check(read(f, sensor, ground).equals("FLOAT"), "the sensor input floats while released");
            f.owner.invokeOperation(GeneratedBoardOperationIds.SENSOR_TRIP, f.sim);
            settle(f);
            check(probe.reading().equals("PULSE"), "one press of a button is caught as a pulse");
            probe.fixedMillis += LogicProbe.PULSE_HOLD_MILLIS + 1;
            check(probe.reading().equals("FLOAT"), "and the input floats again afterwards");
            probe.fixedMillis = -1;

            probe.disconnect();
            check(!f.sim.elmList.contains(probe) && !probe.isConnected(), "removal leaves no input behind");
            for (CircuitElm element : f.sim.elmList)
                check(!(element instanceof LogicProbe.Input), "no probe element remains");

            read(f, q, ground);
            f.sim.analyzeFlag = false;
            f.sim.setBoardPowerStateForGeneratedTemporalProfile(BoardPowerState.UNPOWERED);
            settle(f);
            check(probe.reading().equals("NO PWR") && !probe.isConnected(),
                "an unpowered board is not probed and not driven by the probe");
            return supply;
        } finally { detach(f); }
    }

    /** A running 555 reads PULSE, counted over solved time. */
    private static void pulses() {
        Fixture f = install("TIMER_555", 2L);
        try {
            LogicProbe probe = f.sim.logicProbe;
            probe.connect(pad(f, "U1.OUT"), pad(f, "J1.2"));
            f.sim.analyzeCircuit();
            probe.fixedMillis = 0;
            double until = f.sim.t + 2;
            while (f.sim.t < until)
                f.sim.solverExecutor.advanceSteps(1000);
            check(probe.reading().equals("PULSE"), "a blinking output reads PULSE: " + probe.reading());
        } finally { detach(f); }
    }

    private static String read(Fixture f, ProbeTarget red, ProbeTarget black) {
        f.sim.logicProbe.connect(red, black);
        settle(f);
        return f.sim.logicProbe.reading();
    }

    private static void settle(Fixture f) {
        f.sim.solverExecutor.invalidate();
        f.sim.analyzeFlag = true;
        f.sim.analyzeCircuit();
        f.sim.solverExecutor.advanceSteps(200);
    }

    private static double volts(Fixture f, String padId) {
        CircuitPostMeasurementEndpoint p = (CircuitPostMeasurementEndpoint)
            f.owner.getSimulationBindings().getEndpoint(padId);
        return p.getElement().getPostVoltage(p.getPostIndex());
    }

    private static ProbeTarget pad(Fixture f, String padId) {
        final CircuitMeasurementEndpoint endpoint = f.owner.getSimulationBindings().getEndpoint(padId);
        return new ProbeTarget() {
            public CircuitMeasurementEndpoint getMeasurementEndpoint() { return endpoint; }
            public boolean isValid() { return true; }
            public boolean isSameTarget(ProbeTarget other) { return other == this; }
            public Point getMarkerPoint() { return new Point(0, 0); }
        };
    }

    private static Fixture install(String family, long seed) {
        Q30ServiceFlowContractTest.NativeServiceCirSim sim =
            new Q30ServiceFlowContractTest.NativeServiceCirSim();
        Q30ServiceFlowContractTest.configureSimulator(sim);
        CircuitElm.sim = sim;
        GeneratedBoardInstance owner = QuickPlayFamilyRegistry.generate(family, seed);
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
        f.sim.logicProbe.disconnect();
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
        Fixture(CirSim sim, GeneratedBoardInstance owner) {
            this.sim = sim;
            this.owner = owner;
        }
    }
}
