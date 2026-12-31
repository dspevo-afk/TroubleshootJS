package com.lushprojects.circuitjs1.client;

/**
 * X08 capacitance mode against solved circuits. The fit is checked on samples built here
 * from the trapezoidal rule, then against every capacitor on every player board.
 * The board harness is the return-visit one.
 */
public final class CapacitanceContractTest {
    private static int assertions;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim, singleton = CirSim.theSim;
        ServiceReturnContractTest.BoardSim sim = new ServiceReturnContractTest.BoardSim();
        CircuitElm.sim = sim;
        try {
            fitFindsValuesAndPaths();
            everyBoardCapacitorReadsItsValue(sim);
        } finally { CircuitElm.sim = prior; CirSim.theSim = singleton; }
        System.out.println("PASS: capacitance contracts assertions=" + assertions);
    }

    /** Charge a capacitor with a parallel path through the meter's resistance, by hand. */
    private static CapacitanceReading synthetic(double farads, double pathOhms, double dt,
            double startVolts) {
        double source = .04, ohms = 1000;
        double conductance = pathOhms > 0 ? 1 / pathOhms : 0;
        double[] time = new double[401], volts = new double[401];
        volts[0] = startVolts;
        for (int k = 1; k <= 400; k++) {
            time[k] = k * dt;
            // farads * (v - last) / dt = mean of the currents left over at each end.
            double total = 1 / ohms + conductance;
            double last = volts[k - 1];
            volts[k] = (farads / dt * last + source / ohms - total * last / 2) /
                (farads / dt + total / 2);
        }
        return CapacitanceReading.fit(time, volts, source, ohms);
    }

    private static void fitFindsValuesAndPaths() {
        double[] values = { 1.5e-9, 10e-9, 100e-9, 1e-6, 33e-6, 220e-6, 4700e-6 };
        for (double farads : values)
            for (double dt : new double[] { 5e-6, 1e-3 }) {
                CapacitanceReading reading = synthetic(farads, 0, dt, 0);
                check(reading.status == CapacitanceReading.Status.VALUE &&
                    near(reading.farads, farads, .01), farads + " F at " + dt + " s reads " +
                    reading.status + " " + reading.farads);
            }
        check(synthetic(1e-12, 0, 5e-6, 0).status == CapacitanceReading.Status.UNDER_RANGE,
            "an open circuit is under range");
        check(synthetic(20e-3, 0, 1e-3, 0).status == CapacitanceReading.Status.OVER_RANGE,
            "a huge capacitance is over range");
        for (double pathOhms : new double[] { 100, 10000, 500000 }) {
            CapacitanceReading reading = synthetic(33e-6, pathOhms, 5e-6, 0);
            check(reading.status == CapacitanceReading.Status.PATH && Double.isNaN(reading.farads),
                pathOhms + " ohm beside the capacitor gives no number: " + reading.status);
        }
        check(synthetic(33e-6, 1, 5e-6, 0).status == CapacitanceReading.Status.SHORT,
            "a short is named");
        check(synthetic(33e-6, 2e6, 5e-6, 0).status == CapacitanceReading.Status.VALUE,
            "a path above the limit is tolerated");
    }

    /** Lift one lead of every fitted capacitor and compare the reading with what is fitted. */
    private static void everyBoardCapacitorReadsItsValue(ServiceReturnContractTest.BoardSim sim) {
        int measured = 0;
        for (String family : QuickPlayFamilyRegistry.getNormalPlayerFamilyIds()) {
            ServiceReturnContractTest.Board board;
            try {
                board = ServiceReturnContractTest.open(sim,
                    QuickPlayFamilyRegistry.generate(family, 0));
            } catch (RuntimeException unrouted) { continue; }
            try {
                board.heal(); // a faulty capacitor is meant to read otherwise
                drain(board);
                for (String id : board.owner.getBoard().getComponentIds()) {
                    PhysicalPart<?> part = board.installed(id);
                    if (!(part instanceof PhysicalCapacitorPart) || !board.modifications
                            .isDetachmentReady()) continue;
                    if (board.owner.getPhysicalBoardRuntime().getMutationProvider(id) == null)
                        continue;
                    PhysicalCapacitorPart capacitor = (PhysicalCapacitorPart) part;
                    String pad = id + "." + part.getPackage().getTerminalIds().get(0);
                    check(board.modifications.liftLead(id, pad), family + " lifts " + pad);
                    board.analyze();
                    settle(board, capacitor);
                    int elements = sim.elmList.size();
                    double fitted = capacitor.getElement().getCapacitance();
                    for (int again = 0; again < 2; again++) {
                        CapacitanceReading reading = read(sim, capacitor);
                        check(reading != null &&
                            reading.status == CapacitanceReading.Status.VALUE &&
                            near(reading.farads, fitted, .02), family + " " + id + " reading " +
                            again + " of " + fitted + " F: " + (reading == null ? "none, " +
                            sim.getActiveMeasurementReadiness((CircuitPostMeasurementEndpoint)
                                capacitor.getTerminals().get(0).getEndpoint(),
                                (CircuitPostMeasurementEndpoint)
                                capacitor.getTerminals().get(1).getEndpoint()) :
                            reading.status + " " + reading.farads));
                    }
                    check(sim.elmList.size() == elements && !sim.activeMeasurementOverlay &&
                        sim.stopMessage == null, family + " " + id + " leaves the graph alone");
                    check(board.modifications.reconnectLead(id, pad), family + " reconnects");
                    board.analyze();
                    drain(board);
                    measured++;
                }
            } finally { board.close(); }
        }
        check(measured >= 10, "capacitors measured across the boards: " + measured);
    }

    /**
     * Power off and wait for every fitted capacitor to drain through the board, with a
     * coarse solver step because only the end matters.
     */
    static void drain(ServiceReturnContractTest.Board board) {
        double step = board.sim.timeStep;
        board.sim.timeStep = board.sim.maxTimeStep = board.sim.minTimeStep = .001;
        board.power(BoardPowerState.UNPOWERED);
        for (int wait = 0; wait < 400 && charged(board); wait++) board.advance(.1);
        board.sim.timeStep = board.sim.maxTimeStep = board.sim.minTimeStep = step;
        board.analyze();
    }

    /** Wait, power off, until the meter will test this part. */
    private static void settle(ServiceReturnContractTest.Board board, PhysicalCapacitorPart part) {
        double step = board.sim.timeStep;
        board.sim.timeStep = board.sim.maxTimeStep = board.sim.minTimeStep = .001;
        board.analyze();
        for (int wait = 0; wait < 400 && !board.sim.getActiveMeasurementReadiness(
                (CircuitPostMeasurementEndpoint) part.getTerminals().get(0).getEndpoint(),
                (CircuitPostMeasurementEndpoint) part.getTerminals().get(1).getEndpoint())
                .isReady(); wait++) board.advance(.1);
        board.sim.timeStep = board.sim.maxTimeStep = board.sim.minTimeStep = step;
        board.analyze();
    }

    private static boolean charged(ServiceReturnContractTest.Board board) {
        for (PhysicalPart<?> part : board.owner.getPhysicalBoardRuntime().getPhysicalParts())
            if (part instanceof PhysicalCapacitorPart && part.isInstalled() && Math.abs(
                    ((PhysicalCapacitorPart) part).getElement().getVoltageDiff()) > .04)
                return true;
        return false;
    }

    static CapacitanceReading read(ServiceReturnContractTest.BoardSim sim,
            PhysicalCapacitorPart part) {
        return sim.measureCapacitance(
            (CircuitPostMeasurementEndpoint) part.getTerminals().get(0).getEndpoint(),
            (CircuitPostMeasurementEndpoint) part.getTerminals().get(1).getEndpoint(),
            new InstrumentMode(CapacitanceInstrumentMode.ID));
    }

    static boolean near(double value, double expected, double fraction) {
        return Math.abs(value - expected) <= Math.abs(expected) * fraction;
    }

    private static void check(boolean condition, String description) {
        assertions++;
        if (!condition) throw new AssertionError(description);
    }
}
