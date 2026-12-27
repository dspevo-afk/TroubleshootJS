package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * U09 two-channel scope: both channels are sampled from the real solver on one
 * clock, CH1 minus CH2 is taken only at shared instants, a triggered view keeps
 * a full screen behind its edge, and clipped traces are reported as clipped.
 */
public final class U09TwoChannelScopeContractTest {
    private static int assertions;

    private U09TwoChannelScopeContractTest() { }

    public static void main(String[] args) {
        differenceUsesOnlySharedInstants();
        triggerKeepsAFullScreenBehindTheEdge();
        clippingIsDetectedOnScreenOnly();
        screenDescribesBothChannels();
        CirSim prior = CircuitElm.sim;
        try {
            twoChannelsShareTheSolverClock();
        } finally {
            CircuitElm.sim = prior;
        }
        System.out.println("PASS: U09 two-channel scope contracts assertions=" + assertions);
    }

    private static void differenceUsesOnlySharedInstants() {
        SolverTimeSample[] first = { sample(1, 5), sample(2, 6), sample(3, 7) };
        SolverTimeSample[] second = { sample(2, 1), sample(3, 10), sample(4, 2) };
        SolverTimeSample[] difference = OscilloscopeInstrumentMode.difference(first, 0, second, 0);
        check(difference.length == 2 && difference[0].getTime() == 2 && difference[0].getValue() == 5 &&
            difference[1].getTime() == 3 && difference[1].getValue() == -3,
            "difference is taken at shared instants only");
        SolverTimeSample[] coupled = OscilloscopeInstrumentMode.difference(first, 6, second, 1);
        check(coupled[0].getValue() == 0 && coupled[1].getValue() == -8,
            "difference subtracts the coupled channels");
        check(OscilloscopeInstrumentMode.difference(first, 0, new SolverTimeSample[0], 0).length == 0,
            "a missing channel gives no difference trace");
    }

    private static void triggerKeepsAFullScreenBehindTheEdge() {
        SolverTimeSample[] square = new SolverTimeSample[100];
        for (int i = 0; i < square.length; i++)
            square[i] = sample(i, (i / 10) % 2 == 0 ? 0 : 5);
        double newest = OscilloscopeInstrumentMode.latestTrigger(square, 2.5,
            SignalMeasurementAnalysis.Trigger.RISING, 99);
        double bounded = OscilloscopeInstrumentMode.latestTrigger(square, 2.5,
            SignalMeasurementAnalysis.Trigger.RISING, 60);
        check(newest == 89.5 && bounded == 49.5,
            "trigger takes the newest rising edge that is old enough: " + newest + " " + bounded);
        check(OscilloscopeInstrumentMode.latestTrigger(square, 2.5,
                SignalMeasurementAnalysis.Trigger.FALLING, 90) == 79.5,
            "falling edge selection");
        check(OscilloscopeInstrumentMode.latestTrigger(square, 2.5,
                SignalMeasurementAnalysis.Trigger.ANY, 60) == 59.5, "either edge selection");
        check(Double.isNaN(OscilloscopeInstrumentMode.latestTrigger(square, 2.5,
                SignalMeasurementAnalysis.Trigger.RISING, 5)),
            "no edge old enough means no trigger");
        check(Double.isNaN(OscilloscopeInstrumentMode.latestTrigger(square, Double.NaN,
                SignalMeasurementAnalysis.Trigger.RISING, 99)),
            "no level means no trigger");
    }

    private static void clippingIsDetectedOnScreenOnly() {
        SolverTimeSample[] values = { sample(1, 20), sample(5, 3), sample(6, -3) };
        check(!OscilloscopeInstrumentMode.clips(values, 4, 4, 1, 0),
            "samples off screen do not clip");
        check(OscilloscopeInstrumentMode.clips(values, 4, 4, .5, 0), "3 V clips at 500 mV/div");
        check(OscilloscopeInstrumentMode.clips(values, 0, 4, 1, 0), "20 V clips at 1 V/div");
        check(!OscilloscopeInstrumentMode.clips(values, 0, 4, 5, 0), "20 V fits at 5 V/div");
        check(OscilloscopeInstrumentMode.clips(values, 4, 4, 1, -3),
            "the coupling offset moves the trace before clipping is judged");
    }

    private static void screenDescribesBothChannels() {
        ScopeScreen screen = new ScopeScreen("T 5 ms/div", 0, 1, 1, new ScopeScreen.Trace[] {
            new ScopeScreen.Trace("CH1 1 V DC 60 Hz", "#fff", 1, 0, new SolverTimeSample[0], false),
            new ScopeScreen.Trace("CH2 1 V DC NO PROBE", "#fff", 1, 0, new SolverTimeSample[0], false),
            new ScopeScreen.Trace(null, "#fff", 1, 0, new SolverTimeSample[0], false) });
        check("T 5 ms/div. CH1 1 V DC 60 Hz. CH2 1 V DC NO PROBE".equals(screen.description()),
            "screen text names the time base and each channel");
    }

    /** Seed 0 is the free-running 555: OUT and the timing capacitor, one ground. */
    private static void twoChannelsShareTheSolverClock() {
        Q30ServiceFlowContractTest.NativeServiceCirSim sim =
            new Q30ServiceFlowContractTest.NativeServiceCirSim();
        Q30ServiceFlowContractTest.configureSimulator(sim);
        CircuitElm.sim = sim;
        GeneratedBoardInstance owner = new Timer555Generator().generate(0L);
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
        owner.getFaultBinding().setApplied(false);
        // The step the timer board runs at in play.
        sim.timeStep = sim.maxTimeStep = Timer555TemporalBehavior.SOLVER_MAX_STEP_SECONDS;
        sim.minTimeStep = Timer555TemporalBehavior.SOLVER_MIN_STEP_SECONDS;
        sim.adjustTimeStep = true;
        sim.analyzeCircuit();
        sim.solverExecutor.advanceSteps(8);

        CircuitElm output = owner.getComponentBindings().getSingleElement("R3");
        CircuitElm timing = owner.getComponentBindings().getSingleElement("C1");
        CircuitPostMeasurementEndpoint outputPin = new CircuitPostMeasurementEndpoint(output, 0);
        CircuitPostMeasurementEndpoint capacitorPin = new CircuitPostMeasurementEndpoint(timing, 0);
        CircuitPostMeasurementEndpoint ground = new CircuitPostMeasurementEndpoint(timing, 1);
        SolverTimeObservationService.Subscription first = sim.solverTimeObservations.subscribe(
            outputPin, ground, SolverTimeObservationService.MAX_CAPACITY, false);
        SolverTimeObservationService.Subscription second = sim.solverTimeObservations.subscribe(
            capacitorPin, ground, SolverTimeObservationService.MAX_CAPACITY, false);
        for (int slice = 0; slice < 100; slice++)
            sim.solverExecutor.advanceFor(.02);

        SolverTimeSample[] out = first.snapshot();
        SolverTimeSample[] cap = second.snapshot();
        check(out.length > 100 && out.length == cap.length,
            "both channels hold the same number of samples: " + out.length + " " + cap.length);
        boolean aligned = true;
        double outLow = 1e9, outHigh = -1e9, capLow = 1e9, capHigh = -1e9;
        for (int i = 0; i < out.length; i++) {
            aligned &= out[i].getTime() == cap[i].getTime();
            outLow = Math.min(outLow, out[i].getValue());
            outHigh = Math.max(outHigh, out[i].getValue());
        }
        // Skip the first charge from empty.
        for (int i = cap.length / 2; i < cap.length; i++) {
            capLow = Math.min(capLow, cap[i].getValue());
            capHigh = Math.max(capHigh, cap[i].getValue());
        }
        check(aligned, "the two channels have no skew: every instant matches");
        check(outHigh - outLow > 3, "CH1 sees the output switching: " + outLow + " to " + outHigh);
        check(capHigh - capLow > 1 && capLow > 0 && capHigh < outHigh + 1,
            "CH2 sees the timing capacitor ramp: " + capLow + " to " + capHigh);
        SolverTimeSample[] difference = OscilloscopeInstrumentMode.difference(out, 0, cap, 0);
        int middle = difference.length / 2;
        check(difference.length == out.length && Math.abs(difference[middle].getValue() -
                (out[middle].getValue() - cap[middle].getValue())) < 1e-12,
            "math is CH1 minus CH2 at the same instant");

        sim.solverExecutor.invalidate();
        check(first.snapshot().length == 0 && second.snapshot().length == 0,
            "a board change clears both channels");
        sim.stopObservingDifferentialVoltage(first);
        sim.stopObservingDifferentialVoltage(second);
        owner.getExternalPowerBindings().setConnected(false);
        for (CircuitElm element : owner.getSimulationElements()) {
            sim.elmList.remove(element);
            element.delete();
        }
    }

    private static SolverTimeSample sample(double time, double value) {
        return new SolverTimeSample(time, value);
    }

    private static void check(boolean condition, String description) {
        assertions++;
        if (!condition) throw new AssertionError(description);
    }
}
