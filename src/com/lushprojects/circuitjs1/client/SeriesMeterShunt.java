package com.lushprojects.circuitjs1.client;

/**
 * The meter in its mA range: a 1 ohm shunt that is really in the solver graph
 * between the two probed posts, so current flows through it and nowhere else would
 * unless the board lets it. Its fuse opens above 200 mA and stays open until the
 * range is selected again or another board is put on the bench.
 */
final class SeriesMeterShunt {
    static final double SHUNT_OHMS = 1;
    static final double FUSE_AMPS = .2;

    /** Marked so the generated board's graph audit can tell the meter from a board part. */
    static final class Shunt extends ResistorElm {
        Shunt() {
            super(0, 0);
            setResistance(SHUNT_OHMS);
        }
    }

    private final CirSim sim;
    private Shunt shunt;
    private ProbeTarget red, black;
    private boolean fuseBlown;
    private GeneratedBoardInstance blownOn;

    SeriesMeterShunt(CirSim sim) { this.sim = sim; }

    void connect(ProbeTarget redTarget, ProbeTarget blackTarget) {
        red = redTarget;
        black = blackTarget;
        if (place())
            analyze();
    }

    void disconnect() { connect(null, null); }

    /** Keeps the shunt on its probes' current posts, which a part change or a cut can move. */
    void beforeAnalysis() { place(); }

    boolean isFuseBlown() { return fuseBlown && blownOn == sim.generatedBoardInstance; }

    /** A new fuse, as when the range is selected again. */
    void replaceFuse() { fuseBlown = false; }

    boolean isConnected() { return shunt != null && sim.elmList.contains(shunt); }

    /** Current into the red probe and out of the black one, from the last solved step. */
    double current() {
        return isConnected() ? (shunt.volts[0] - shunt.volts[1]) / SHUNT_OHMS : 0;
    }

    /** True once the fuse has opened on an overload, which also takes the shunt out. */
    boolean checkFuse() {
        if (!isFuseBlown() && Math.abs(current()) > FUSE_AMPS) {
            fuseBlown = true;
            blownOn = sim.generatedBoardInstance;
            if (place())
                analyze();
        }
        return isFuseBlown();
    }

    private void analyze() {
        // Analyse at once when nothing else is pending, so the board stays ready.
        if (!sim.solverExecutor.isUnavailable() && sim.isGeneratedRuntimeSettled())
            sim.analyzeCircuit();
        else
            sim.analyzeFlag = true;
    }

    /** True when this changed the solver graph. */
    private boolean place() {
        CircuitPostMeasurementEndpoint from = isFuseBlown() ? null : live(red);
        CircuitPostMeasurementEndpoint to = isFuseBlown() ? null : live(black);
        Point a = from == null ? null : from.getElement().getPost(from.getPostIndex());
        Point b = to == null ? null : to.getElement().getPost(to.getPostIndex());
        // Both probes on one post measure nothing.
        if (a == null || b == null || a.equals(b))
            return shunt != null && sim.elmList.remove(shunt);
        if (shunt == null)
            shunt = new Shunt();
        boolean moved = shunt.x != a.x || shunt.y != a.y || shunt.x2 != b.x || shunt.y2 != b.y;
        if (moved)
            shunt.setPosition(a.x, a.y, b.x, b.y);
        if (sim.elmList.contains(shunt))
            return moved;
        sim.elmList.add(shunt);
        return true;
    }

    private CircuitPostMeasurementEndpoint live(ProbeTarget target) {
        if (target == null || !target.isValid())
            return null;
        CircuitMeasurementEndpoint endpoint = target.getMeasurementEndpoint();
        if (!(endpoint instanceof CircuitPostMeasurementEndpoint))
            return null;
        CircuitPostMeasurementEndpoint post = (CircuitPostMeasurementEndpoint) endpoint;
        return sim.elmList.contains(post.getElement()) ? post : null;
    }
}
