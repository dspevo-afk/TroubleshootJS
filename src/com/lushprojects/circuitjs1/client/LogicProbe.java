package com.lushprojects.circuitjs1.client;

/**
 * A logic probe: its input really sits in the solver graph from the red probe to the
 * black one, 1 megohm biased to half the board's marked supply. A point nothing drives
 * sits where only that bias puts it and reads FLOAT, not LOW. LOW and HIGH are the CMOS
 * 0.3 and 0.7 of the supply. PULSE means the point left HIGH, LOW or FLOAT and came
 * back, watched on solved time steps, never on screen frames: a button press or a
 * blinking output, but not one change of level. The game runs the circuit far slower
 * than real time, so like a real probe's pulse lamp it is timed for the eye, within two
 * seconds of the player's clock.
 */
final class LogicProbe {
    static final double INPUT_OHMS = 1e6;
    static final double LOW_FRACTION = .3, HIGH_FRACTION = .7, FLOAT_FRACTION = .05;
    static final long PULSE_HOLD_MILLIS = 2000;

    /** Marked so the generated board's graph audit can tell the probe from a board part. */
    static final class Input extends ResistorElm {
        private final LogicProbe probe;
        double supplyVolts;
        /** The state the point is in and the one before it: 1, -1, 2 for floating, 0 for none. */
        private int state, before;
        private long leftAt = -1, pulsedAt = -1;

        Input(LogicProbe probe) {
            super(0, 0);
            this.probe = probe;
            setResistance(INPUT_OHMS);
        }

        @Override void reset() {
            super.reset();
            forget();
        }

        @Override void stamp() {
            sim.stampResistor(nodes[0], nodes[1], resistance);
            sim.stampCurrentSource(nodes[1], nodes[0], supplyVolts / 2 / resistance);
        }

        @Override void calculateCurrent() {
            current = (volts[0] - volts[1] - supplyVolts / 2) / resistance;
        }

        @Override void stepFinished() {
            String read = level(volts(), supplyVolts);
            // A voltage on its way between levels is not yet a change of state.
            int now = read.equals("HIGH") ? 1 : read.equals("LOW") ? -1 :
                read.equals("FLOAT") ? 2 : 0;
            if (now == 0 || now == state) return;
            long millis = probe.millis();
            if (now == before && millis - leftAt <= PULSE_HOLD_MILLIS)
                pulsedAt = millis;
            before = state;
            leftAt = millis;
            state = now;
        }

        double volts() { return volts[0] - volts[1]; }

        boolean isPulsing() {
            return pulsedAt >= 0 && probe.millis() - pulsedAt <= PULSE_HOLD_MILLIS;
        }

        void forget() {
            state = before = 0;
            leftAt = pulsedAt = -1;
        }
    }

    private final CirSim sim;
    private Input input;
    private ProbeTarget red, black;
    /** A contract test holds the clock here; otherwise it is negative. */
    long fixedMillis = -1;

    LogicProbe(CirSim sim) { this.sim = sim; }

    long millis() { return fixedMillis >= 0 ? fixedMillis : System.currentTimeMillis(); }

    void connect(ProbeTarget redTarget, ProbeTarget blackTarget) {
        if (redTarget != red || blackTarget != black) {
            if (input != null) input.forget();
        }
        red = redTarget;
        black = blackTarget;
        if (place())
            analyze();
    }

    void disconnect() { connect(null, null); }

    /** Keeps the input on its probes' current posts, and out of an unpowered board. */
    void beforeAnalysis() { place(); }

    boolean isConnected() { return input != null && sim.elmList.contains(input); }

    /** The marked DC supply the levels are judged against, or zero without one. */
    double supplyVolts() {
        GeneratedBoardInstance owner = sim.generatedBoardInstance;
        if (owner == null) return 0;
        double volts = 0;
        for (String id : owner.getBoard().getPowerInputIds()) {
            PowerInputNameplate plate = owner.getPhysicalSpecifications().getPowerInputNameplate(id);
            if (plate != null && plate.getConvention() == PowerInputNameplate.Convention.DC)
                volts = Math.max(volts, plate.getNominalVoltage());
        }
        return volts;
    }

    String reading() {
        double supply = supplyVolts();
        if (supply <= 0) return "NO DC";
        if (sim.getBoardPowerController().isElectricallyUnpowered()) return "NO PWR";
        if (!isConnected()) return "---";
        if (input.isPulsing()) return "PULSE";
        return level(input.volts(), supply);
    }

    static String level(double volts, double supply) {
        if (volts > supply * 1.1 || volts < -.5) return "RANGE";
        if (volts >= supply * HIGH_FRACTION) return "HIGH";
        if (volts <= supply * LOW_FRACTION) return "LOW";
        return Math.abs(volts - supply / 2) <= supply * FLOAT_FRACTION ? "FLOAT" : "MID";
    }

    private void analyze() {
        if (!sim.solverExecutor.isUnavailable() && sim.isGeneratedRuntimeSettled())
            sim.analyzeCircuit();
        else
            sim.analyzeFlag = true;
    }

    /** True when this changed the solver graph. */
    private boolean place() {
        double supply = supplyVolts();
        boolean usable = supply > 0 && !sim.getBoardPowerController().isElectricallyUnpowered();
        CircuitPostMeasurementEndpoint from = usable ? live(red) : null;
        CircuitPostMeasurementEndpoint to = usable ? live(black) : null;
        Point a = from == null ? null : from.getElement().getPost(from.getPostIndex());
        Point b = to == null ? null : to.getElement().getPost(to.getPostIndex());
        if (a == null || b == null || a.equals(b)) {
            if (input != null) input.forget();
            return input != null && sim.elmList.remove(input);
        }
        if (input == null)
            input = new Input(this);
        boolean moved = input.x != a.x || input.y != a.y || input.x2 != b.x || input.y2 != b.y ||
            input.supplyVolts != supply;
        if (moved) {
            input.supplyVolts = supply;
            input.setPosition(a.x, a.y, b.x, b.y);
        }
        if (sim.elmList.contains(input))
            return moved;
        sim.elmList.add(input);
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
