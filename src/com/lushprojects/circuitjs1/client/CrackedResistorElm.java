package com.lushprojects.circuitjs1.client;

/**
 * X01: a resistor with a cracked body. Sound, it is an ordinary resistor. Cracked, it opens on
 * a fixed cycle of solver time while voltage is on it, and makes contact again when the voltage
 * goes, so it measures correctly with the power off.
 */
final class CrackedResistorElm extends ResistorElm {
    static final int DUMP_TYPE = 460;
    /** Solver seconds of one cycle, and how far into it the crack opens. */
    static final double CYCLE_SECONDS = .6, OPENS_AT_SECONDS = .45;
    private static final double DRIVEN_VOLTS = 2.5, OPEN_OHMS = 1e9;
    boolean cracked;
    private double driven;

    CrackedResistorElm(int x, int y) { super(x, y); }
    CrackedResistorElm(int x, int y, int x2, int y2, int flags, StringTokenizer st) {
        super(x, y, x2, y2, flags, st);
        String state = st.nextToken();
        if (!"true".equals(state) && !"false".equals(state))
            throw new IllegalArgumentException("Invalid cracked resistor state");
        cracked = "true".equals(state);
    }
    int getDumpType() { return DUMP_TYPE; }
    String dump() { return super.dump() + " " + cracked; }
    boolean isOpen() { return cracked && driven % CYCLE_SECONDS >= OPENS_AT_SECONDS; }
    private double effective() { return isOpen() ? OPEN_OHMS : resistance; }
    boolean nonLinear() { return cracked; }
    void stamp() {
        if (!cracked) { super.stamp(); return; }
        sim.stampNonLinear(nodes[0]);
        sim.stampNonLinear(nodes[1]);
    }
    void doStep() {
        if (cracked) sim.stampResistor(nodes[0], nodes[1], effective());
    }
    void calculateCurrent() { current = (volts[0]-volts[1])/effective(); }
    void stepFinished() {
        if (Math.max(Math.abs(volts[0]), Math.abs(volts[1])) > DRIVEN_VOLTS)
            driven += sim.timeStep;
        else driven = 0;
    }
    void reset() {
        super.reset();
        driven = 0;
    }
}
