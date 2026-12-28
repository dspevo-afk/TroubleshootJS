package com.lushprojects.circuitjs1.client;

/**
 * The scope's two inputs as real loads. While a channel's tip and the ground clip are both on the
 * board, a 10 MOhm resistor sits between those two posts in the live solver graph, so the readings
 * come from a loaded circuit. No input capacitance is modelled.
 */
final class ScopeInputLoads {
    static final double INPUT_RESISTANCE = DcVoltageMeasurementStimulus.INPUT_RESISTANCE;

    /** Marked so the generated board's graph audit can tell an instrument from a board part. */
    static final class Load extends ResistorElm {
        Load() {
            super(0, 0);
            setResistance(INPUT_RESISTANCE);
        }
    }

    private final CirSim sim;
    private final Load[] loads = new Load[2];
    private final ProbeTarget[] tips = new ProbeTarget[2];
    private final ProbeTarget[] grounds = new ProbeTarget[2];

    ScopeInputLoads(CirSim sim) { this.sim = sim; }

    void connect(int channel, ProbeTarget tip, ProbeTarget ground) {
        tips[channel] = tip;
        grounds[channel] = ground;
        if (!place(channel))
            return;
        // Analyse at once when nothing else is pending, so the board stays ready for readings.
        if (!sim.solverExecutor.isUnavailable() && sim.isGeneratedRuntimeSettled())
            sim.analyzeCircuit();
        else
            sim.analyzeFlag = true;
    }

    void disconnect(int channel) { connect(channel, null, null); }

    /** Keeps each load on its probes' current posts, which a part change or a cut can move. */
    void beforeAnalysis() {
        place(0);
        place(1);
    }

    /** True when this changed the solver graph. */
    private boolean place(int channel) {
        CircuitPostMeasurementEndpoint tip = live(tips[channel]);
        CircuitPostMeasurementEndpoint ground = live(grounds[channel]);
        Load load = loads[channel];
        if (tip == null || ground == null)
            return load != null && sim.elmList.remove(load);
        if (load == null)
            load = loads[channel] = new Load();
        Point from = tip.getElement().getPost(tip.getPostIndex());
        Point to = ground.getElement().getPost(ground.getPostIndex());
        boolean moved = load.x != from.x || load.y != from.y || load.x2 != to.x || load.y2 != to.y;
        if (moved)
            load.setPosition(from.x, from.y, to.x, to.y);
        if (sim.elmList.contains(load))
            return moved;
        sim.elmList.add(load);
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
