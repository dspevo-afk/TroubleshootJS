package com.lushprojects.circuitjs1.client;

/**
 * E12 reset supervisor of the MCP120 kind: RST, VCC, GND. While its own supply is
 * under the part's threshold it pulls the open-drain RST pin to ground, and it
 * lets go 0.1 V above the threshold. Below 1 V it cannot drive the pin at all.
 *
 * Bounded model: no reset delay; the decision follows the previous accepted step.
 */
final class VoltageSupervisorElm extends ServiceChipElm {
    static final int DUMP_TYPE = 427;
    static final String[] PINS = { "RST", "VCC", "GND" };
    static final int NEVER_ASSERTS = 0, STUCK_ASSERTED = 1;
    private static final int RST = 0, VCC = 1, GND = 2;
    private static final double QUIESCENT_OHMS = 100000, OUTPUT_OHMS = 50;
    private static final double MINIMUM_VOLTS = 1, HYSTERESIS_VOLTS = .1;

    private final double threshold;
    private boolean asserted;

    VoltageSupervisorElm(int x, int y, double threshold) {
        super(x, y, 3);
        this.threshold = threshold;
    }

    static String modelFor(double threshold) { return "MCP120_" + (int) Math.round(threshold * 100); }

    @Override String model() { return modelFor(threshold); }
    @Override int failureModes() { return 2; }
    @Override int getDumpType() { return DUMP_TYPE; }

    @Override String canonical() {
        return "E12_SUPERVISOR;threshold=" + threshold + ";hysteresis=" + HYSTERESIS_VOLTS + ";minimum=" +
            MINIMUM_VOLTS + ";quiescent=" + QUIESCENT_OHMS + ";output=" + OUTPUT_OHMS;
    }

    private double pull() {
        boolean powered = volts[VCC] - volts[GND] >= MINIMUM_VOLTS;
        boolean low = powered && (isFailed(STUCK_ASSERTED) || asserted && !isFailed(NEVER_ASSERTS));
        return low ? 1 / OUTPUT_OHMS : RELEASED;
    }

    private boolean driving;

    @Override void reset() {
        super.reset();
        asserted = driving = false;
    }

    @Override void doStep() {
        conductance(VCC, GND, 1 / QUIESCENT_OHMS);
        conductance(RST, GND, driving ? 1 / OUTPUT_OHMS : RELEASED);
    }

    @Override void solverStepAccepted() {
        double supply = volts[VCC] - volts[GND];
        if (supply < threshold) asserted = true;
        else if (supply > threshold + HYSTERESIS_VOLTS) asserted = false;
        driving = pull() > RELEASED;
    }

    @Override double getCurrentIntoNode(int n) {
        double quiescent = (volts[VCC] - volts[GND]) / QUIESCENT_OHMS;
        double sink = (volts[RST] - volts[GND]) * (driving ? 1 / OUTPUT_OHMS : RELEASED);
        if (n == VCC) return -quiescent;
        if (n == RST) return -sink;
        return quiescent + sink;
    }

    @Override void getInfo(String[] arr) {
        arr[0] = "reset supervisor";
        arr[1] = "threshold = " + getVoltageText(threshold);
    }
}
