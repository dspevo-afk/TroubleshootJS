package com.lushprojects.circuitjs1.client;

/**
 * E12 single-pole analog switch of the 74LVC1G3157 kind on a DIP-8 adapter: B2,
 * GND, B1, two unused pins, A, VCC, S. A is connected to B1 while S is low and to
 * B2 while S is high, through 10 ohms in either direction.
 *
 * Bounded model: needs 1.65 to 5.5 V, and outside that connects neither side.
 * The select decision follows the previous accepted step. No charge injection,
 * leakage beyond a released path, or signal-range clamping. Failure mode 0 is a
 * dead B1 path and 1 a dead B2 path.
 */
final class AnalogSpdtElm extends ServiceChipElm {
    static final int DUMP_TYPE = 429;
    static final String[] PINS = { "B2", "GND", "B1", "NC1", "A", "NC2", "VCC", "S" };
    static final int B1_DEAD = 0, B2_DEAD = 1;
    private static final int B2 = 0, GND = 1, B1 = 2, A = 4, VCC = 6, S = 7;
    private static final double ON_OHMS = 10, QUIESCENT_OHMS = 1000000, INPUT_LEAK = 1e-8;
    private static final double MINIMUM_VOLTS = 1.65, MAXIMUM_VOLTS = 5.5;

    private boolean powered, selected;

    AnalogSpdtElm(int x, int y) { super(x, y, 8); }

    @Override String model() { return "LVC1G3157"; }
    @Override int failureModes() { return 2; }
    @Override int getDumpType() { return DUMP_TYPE; }

    @Override String canonical() {
        return "E12_ANALOG_SPDT;on=" + ON_OHMS + ";supply=" + MINIMUM_VOLTS + ".." + MAXIMUM_VOLTS +
            ";quiescent=" + QUIESCENT_OHMS + ";inputLeak=" + INPUT_LEAK;
    }

    private double first() { return powered && !selected && !isFailed(B1_DEAD) ? 1 / ON_OHMS : RELEASED; }
    private double second() { return powered && selected && !isFailed(B2_DEAD) ? 1 / ON_OHMS : RELEASED; }

    @Override void reset() {
        super.reset();
        powered = selected = false;
    }

    @Override void doStep() {
        conductance(VCC, GND, 1 / QUIESCENT_OHMS);
        conductance(S, GND, INPUT_LEAK);
        conductance(A, B1, first());
        conductance(A, B2, second());
        conductance(3, GND, RELEASED);
        conductance(5, GND, RELEASED);
    }

    @Override void solverStepAccepted() {
        double supply = volts[VCC] - volts[GND];
        powered = supply >= MINIMUM_VOLTS && supply <= MAXIMUM_VOLTS;
        double select = volts[S] - volts[GND];
        if (!powered) selected = false;
        else if (select > .7 * supply) selected = true;
        else if (select < .3 * supply) selected = false;
    }

    @Override double getCurrentIntoNode(int n) {
        double quiescent = (volts[VCC] - volts[GND]) / QUIESCENT_OHMS;
        double leak = (volts[S] - volts[GND]) * INPUT_LEAK;
        double one = (volts[A] - volts[B1]) * first(), two = (volts[A] - volts[B2]) * second();
        if (n == VCC) return -quiescent;
        if (n == S) return -leak;
        if (n == GND) return quiescent + leak;
        if (n == A) return -one - two;
        if (n == B1) return one;
        if (n == B2) return two;
        return 0;
    }

    @Override void getInfo(String[] arr) {
        arr[0] = "analog switch";
        arr[1] = selected ? "A to B2" : "A to B1";
    }
}
