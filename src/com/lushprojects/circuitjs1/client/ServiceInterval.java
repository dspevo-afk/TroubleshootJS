package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * X04: what happens to a board after it is handed back. The running board is sampled as it
 * was returned, and the wear each sample does is stretched over the time the customer would
 * use it. Nothing is scripted: a part fails only if the live circuit drives it over its
 * rating, and it then fails in the real graph.
 */
final class ServiceInterval {
    /** Running time between handing a board back and hearing from the customer again. */
    static final double SERVICE_SECONDS = 40 * 3600;
    /** A failure changes the circuit, so the interval is walked in pieces. */
    private static final int PIECES = 10, SAMPLE_STEPS = 200;
    /** Run first, so a power-on surge is never mistaken for how the board is used. */
    private static final int SETTLE_STEPS = 4000;

    private ServiceInterval() { }

    static void run(CirSim sim, GeneratedBoardInstance owner) {
        if (sim == null || owner == null || sim.getGeneratedBoardInstance() != owner ||
                sim.activeMeasurementOverlay)
            throw new IllegalStateException("This board is not in service");
        PhysicalBoardRuntime runtime = owner.getPhysicalBoardRuntime();
        PartStressMonitor parts = runtime.getPartStress();
        double piece = SERVICE_SECONDS / PIECES;
        parts.commit(sim);
        analyze(sim);
        sim.solverExecutor.advanceSteps(SETTLE_STEPS);
        for (ResistorStressDamageSystem resistors : resistors(runtime))
            resistors.synchronizeSimulationTime(sim.t);
        for (int i = 0; i < PIECES; i++) {
            parts.commit(sim);
            analyze(sim);
            double[] before = parts.damageNow();
            double start = sim.t;
            sim.solverExecutor.advanceSteps(SAMPLE_STEPS);
            if (sim.stopMessage != null || !(sim.t > start))
                throw new IllegalStateException("The board could not be run");
            parts.serve(before, piece / (sim.t - start));
            for (ResistorStressDamageSystem resistors : resistors(runtime))
                resistors.advanceServiceTime(piece);
        }
        parts.commit(sim);
        analyze(sim);
        // Settle whatever the last failure changed before the board is judged.
        sim.solverExecutor.advanceSteps(SAMPLE_STEPS);
    }

    /** As the frame loop does it, so the board counts as settled afterwards. */
    private static void analyze(CirSim sim) {
        sim.analyzeCircuit();
        sim.analyzeFlag = false;
    }

    private static Vector<ResistorStressDamageSystem> resistors(PhysicalBoardRuntime runtime) {
        Vector<ResistorStressDamageSystem> result = new Vector<ResistorStressDamageSystem>();
        for (PhysicalBoardRuntimeCapability capability : runtime.getCapabilities())
            if (capability instanceof ReplaceableResistorBoardCapability)
                result.add(((ReplaceableResistorBoardCapability) capability).getStressDamageSystem());
        return result;
    }
}
