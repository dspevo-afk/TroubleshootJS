package com.lushprojects.circuitjs1.client;

/**
 * E13 packaged triac of the BT136 kind: MT1, MT2, gate.
 *
 * Bounded model: the gate is 100 ohm to MT1. At least 10 mA of gate current, either
 * way, latches the main path on, and it stays on until the main current falls below
 * the holding current, which on AC happens near each zero crossing. The decision
 * follows the previous accepted step. There is no on-state voltage drop beyond its
 * resistance, quadrant difference, dv/dt triggering, temperature or breakdown.
 */
final class TriacChipElm extends ServiceChipElm {
    static final int DUMP_TYPE = 435;
    static final String[] PINS = { "MT1", "MT2", "G" };
    static final int MAIN_OPEN = 0, MAIN_SHORT = 1;
    static final double TRIGGER_AMPS = .01, HOLDING_AMPS = .008;
    private static final int MT1 = 0, MT2 = 1, GATE = 2;
    private static final double GATE_OHMS = 100, ON_OHMS = .5, SHORT_OHMS = .05, OFF_OHMS = 1e7;

    private boolean on;

    TriacChipElm(int x, int y) { super(x, y, 3); }

    @Override String model() { return "BT136"; }
    @Override int failureModes() { return 2; }
    @Override int getDumpType() { return DUMP_TYPE; }

    @Override String canonical() {
        return "E13_TRIAC;trigger=" + TRIGGER_AMPS + ";holding=" + HOLDING_AMPS + ";gate=" + GATE_OHMS +
            ";on=" + ON_OHMS + ";short=" + SHORT_OHMS + ";off=" + OFF_OHMS;
    }

    boolean isOn() { return on; }

    private double mainOhms() {
        if (isFailed(MAIN_SHORT)) return SHORT_OHMS;
        return on && !isFailed(MAIN_OPEN) ? ON_OHMS : OFF_OHMS;
    }

    @Override void reset() {
        super.reset();
        on = false;
    }

    @Override void doStep() {
        conductance(GATE, MT1, 1 / GATE_OHMS);
        conductance(MT2, MT1, 1 / mainOhms());
    }

    @Override void solverStepAccepted() {
        double main = (volts[MT2] - volts[MT1]) / mainOhms();
        double gate = (volts[GATE] - volts[MT1]) / GATE_OHMS;
        if (on && Math.abs(main) < HOLDING_AMPS) on = false;
        if (!on && !isFailed(MAIN_OPEN) && Math.abs(gate) >= TRIGGER_AMPS) on = true;
        if (isFailed(MAIN_OPEN)) on = false;
    }

    @Override double getCurrentIntoNode(int n) {
        double main = (volts[MT2] - volts[MT1]) / mainOhms();
        double gate = (volts[GATE] - volts[MT1]) / GATE_OHMS;
        if (n == MT2) return -main;
        if (n == GATE) return -gate;
        return main + gate;
    }

    @Override void getInfo(String[] arr) {
        arr[0] = "triac";
        arr[1] = on ? "on" : "off";
    }
}
