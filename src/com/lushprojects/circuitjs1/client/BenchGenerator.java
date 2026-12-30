package com.lushprojects.circuitjs1.client;

/**
 * The bench signal generator: a floating source behind 600 ohms that the player clips across two
 * pads. While the output is on it is a real part of the live solver graph, so it loads the board
 * and the board loads it; while the output is off it is not in the circuit at all. It stays on the
 * board while the meter and scope are used, and never survives the board it was clipped to.
 *
 * On the low-voltage side the output resistance keeps the current to tens of milliamps, so an
 * overloaded output simply sags. Clipped across something larger, such as the mains, the output's
 * protection opens: it cuts out above 30 V across the clips and stays off until switched on again.
 */
final class BenchGenerator {
    static final double OUTPUT_OHMS = 600;
    static final double PROTECTION_VOLTS = 30;
    /** Peak volts. */
    static final double[] AMPLITUDE_VOLTS = { .1, .5, 1, 5 };
    static final double[] OFFSET_VOLTS = { 0, 1, 2.5, 5 };
    /** 100 Hz first: the AC volts range reads up to 200 Hz, and the scope reads either. */
    static final double[] FREQUENCY_HZ = { 100, 1000 };
    /** Circuit time advanced per frame while the output is on, so the scope keeps moving. */
    static final double LIVE_STEP_SECONDS = .001;

    /** Marked so the generated board's graph audit can tell an instrument from a board part. */
    static final class Source extends ResistorElm {
        double amplitude, offset, frequency;
        boolean square;
        /** Set by an accepted step; the bench opens the output as soon as that step is over. */
        boolean overloaded;

        Source() {
            super(0, 0);
            setResistance(OUTPUT_OHMS);
        }

        /** Volts the output would show into an open circuit. */
        double openVolts(double time) {
            double wave = Math.sin(2 * Math.PI * frequency * time);
            if (square)
                wave = wave >= 0 ? 1 : -1;
            return offset + amplitude * wave;
        }

        void stamp() {
            super.stamp();
            sim.stampRightSide(nodes[0]);
            sim.stampRightSide(nodes[1]);
        }

        void doStep() {
            sim.stampCurrentSource(nodes[1], nodes[0], openVolts(sim.t) / resistance);
        }

        void stepFinished() {
            if (Math.abs(volts[0] - volts[1]) > PROTECTION_VOLTS)
                overloaded = true;
        }

        void calculateCurrent() {
            current = (volts[0] - volts[1] - openVolts(sim.t)) / resistance;
        }
    }

    private final CirSim sim;
    private Source source;
    private ProbeTarget red, black;
    private boolean on, square, tripped;
    private int amplitude, offset, frequency;

    BenchGenerator(CirSim sim) { this.sim = sim; }

    ProbeTarget getRed() { return red; }
    ProbeTarget getBlack() { return black; }
    boolean isOn() { return on; }
    /** True after the protection cut the output, until the player acts on the generator again. */
    boolean isTripped() { return tripped; }
    boolean isSquare() { return square; }
    double amplitudeVolts() { return AMPLITUDE_VOLTS[amplitude]; }
    double offsetVolts() { return OFFSET_VOLTS[offset]; }
    double frequencyHz() { return FREQUENCY_HZ[frequency]; }

    /** True while the source is actually in the circuit. */
    boolean isDriving() { return source != null && sim.elmList.contains(source); }

    void clip(boolean redClip, ProbeTarget target) {
        tripped = false;
        if (redClip)
            red = target;
        else
            black = target;
        update();
    }

    void toggleShape() { square = !square; update(); }
    void nextAmplitude() { amplitude = (amplitude + 1) % AMPLITUDE_VOLTS.length; update(); }
    void nextOffset() { offset = (offset + 1) % OFFSET_VOLTS.length; update(); }
    void nextFrequency() { frequency = (frequency + 1) % FREQUENCY_HZ.length; update(); }

    void setOutput(boolean value) {
        tripped = false;
        on = value;
        update();
    }

    /** Opens the output if the last steps put more than its rating across it. True when it did. */
    boolean checkProtection() {
        if (source == null || !source.overloaded)
            return false;
        source.overloaded = false;
        if (!on)
            return false;
        on = false;
        tripped = true;
        update();
        return true;
    }

    /** The diagnostic program's one stimulus: a 100 Hz sine of 100 mV peak with no offset. */
    void driveDiagnosticSignal(ProbeTarget redTarget, ProbeTarget blackTarget) {
        square = false;
        amplitude = offset = frequency = 0;
        red = redTarget;
        black = blackTarget;
        setOutput(true);
    }

    /** "" when the output may be on, "CLIPS" without both clips, "REF?" on an unsafe reference. */
    String blockedReason() {
        CircuitPostMeasurementEndpoint tip = live(red), ground = live(black);
        if (tip == null || ground == null)
            return "CLIPS";
        MeasurementReferencePolicy.Result reference = sim.assessMeasurementReference(tip, ground);
        return reference.admitsReading() ||
            reference.getDecision() == MeasurementReferencePolicy.Decision.NOT_APPLICABLE ? "" : "REF?";
    }

    /** Takes a clip off a pad that no longer exists, which also stops the output. */
    void dropInvalidClips() {
        boolean lost = (red != null && !red.isValid()) || (black != null && !black.isValid());
        if (!lost)
            return;
        if (red != null && !red.isValid())
            red = null;
        if (black != null && !black.isValid())
            black = null;
        on = false;
        update();
    }

    /** Output off and clips off: the bench is left as the next job expects it. */
    void reset() {
        on = tripped = false;
        red = black = null;
        update();
    }

    /** Keeps the source on its clips' current posts, which a part change or a cut can move. */
    void beforeAnalysis() { place(); }

    private void update() {
        if (on && !isDriving() && blockedReason().length() > 0)
            on = false;
        if (source != null) {
            source.square = square;
            source.amplitude = amplitudeVolts();
            source.offset = offsetVolts();
            source.frequency = frequencyHz();
        }
        if (!place())
            return;
        // Analyse at once when nothing else is pending, so the board stays ready for readings.
        if (!sim.solverExecutor.isUnavailable() && sim.isGeneratedRuntimeSettled())
            sim.analyzeCircuit();
        else
            sim.analyzeFlag = true;
    }

    /** True when this changed the solver graph. */
    private boolean place() {
        CircuitPostMeasurementEndpoint tip = on ? live(red) : null;
        CircuitPostMeasurementEndpoint ground = on ? live(black) : null;
        if (tip == null || ground == null)
            return source != null && sim.elmList.remove(source);
        if (source == null) {
            source = new Source();
            source.square = square;
            source.amplitude = amplitudeVolts();
            source.offset = offsetVolts();
            source.frequency = frequencyHz();
        }
        Point from = tip.getElement().getPost(tip.getPostIndex());
        Point to = ground.getElement().getPost(ground.getPostIndex());
        boolean moved = source.x != from.x || source.y != from.y ||
            source.x2 != to.x || source.y2 != to.y;
        if (moved)
            source.setPosition(from.x, from.y, to.x, to.y);
        if (sim.elmList.contains(source))
            return moved;
        sim.elmList.add(source);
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
