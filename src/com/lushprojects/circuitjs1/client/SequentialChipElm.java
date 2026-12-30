package com.lushprojects.circuitjs1.client;

/**
 * A small CMOS sequential chip: inputs with CMOS thresholds and a little leakage,
 * push-pull outputs of finite resistance to its own supply pins, and stored bits
 * that change only on accepted solver steps and are lost when power is.
 *
 * Bounded model: needs 2 to 6 V, and outside that drives nothing and forgets. No
 * propagation delay, setup or hold time, metastability or clamp diodes. A clock
 * already high when power arrives is not an edge. Failure mode n is a dead output
 * stage on output n.
 */
abstract class SequentialChipElm extends ServiceChipElm {
    private static final double OUTPUT_OHMS = 60, INPUT_LEAK = 1e-8, QUIESCENT_OHMS = 500000;
    private static final double MINIMUM_VOLTS = 2, MAXIMUM_VOLTS = 6;

    private final int vccPin, gndPin;
    private final int[] outputs, inputs;
    private final boolean[] level;
    private boolean powered, wasPowered;
    private int state;

    SequentialChipElm(int x, int y, int pinCount, int vccPin, int gndPin, int[] outputs, int[] inputs) {
        super(x, y, pinCount);
        this.vccPin = vccPin;
        this.gndPin = gndPin;
        this.outputs = outputs;
        this.inputs = inputs;
        level = new boolean[pinCount];
    }

    /** The next stored bits, from the inputs as they stand after an accepted step. */
    abstract int next(int state, boolean powerWasOn);
    /** Which outputs are high for these stored bits, one bit per output. */
    abstract int outputLevels(int state);

    @Override final int failureModes() { return outputCount(); }
    abstract int outputCount();

    /** An input pin's logic level, holding its last value between the two thresholds. */
    final boolean high(int pin) { return level[pin]; }

    /** The stored bits, so an observation can put them back the way it found them. */
    final int getState() { return state; }

    final void setState(int value) { state = value; }

    @Override final String canonical() {
        return "E10_" + model() + ";output=" + OUTPUT_OHMS + ";inputLeak=" + INPUT_LEAK + ";quiescent=" +
            QUIESCENT_OHMS + ";supply=" + MINIMUM_VOLTS + ".." + MAXIMUM_VOLTS;
    }

    private double toSupply(int output) {
        return powered && !isFailed(output) && (outputLevels(state) & 1 << output) != 0 ?
            1 / OUTPUT_OHMS : RELEASED;
    }

    private double toGround(int output) {
        return powered && !isFailed(output) && (outputLevels(state) & 1 << output) == 0 ?
            1 / OUTPUT_OHMS : RELEASED;
    }

    @Override void reset() {
        super.reset();
        powered = wasPowered = false;
        state = 0;
        for (int i = 0; i < level.length; i++) level[i] = false;
    }

    @Override void doStep() {
        conductance(vccPin, gndPin, 1 / QUIESCENT_OHMS);
        for (int pin = 0; pin < getPostCount(); pin++)
            if (pin != vccPin && pin != gndPin && !isOutput(pin)) conductance(pin, gndPin, INPUT_LEAK);
        for (int i = 0; i < outputs.length; i++) {
            conductance(outputs[i], vccPin, toSupply(i));
            conductance(outputs[i], gndPin, toGround(i));
        }
    }

    private boolean isOutput(int pin) {
        for (int output : outputs) if (output == pin) return true;
        return false;
    }

    @Override void solverStepAccepted() {
        double supply = volts[vccPin] - volts[gndPin];
        wasPowered = powered;
        powered = supply >= MINIMUM_VOLTS && supply <= MAXIMUM_VOLTS;
        if (!powered) {
            state = 0;
            return;
        }
        for (int pin : inputs) {
            double voltage = volts[pin] - volts[gndPin];
            if (voltage > .7 * supply) level[pin] = true;
            else if (voltage < .3 * supply) level[pin] = false;
        }
        state = next(state, wasPowered);
    }

    @Override double getCurrentIntoNode(int n) {
        double quiescent = (volts[vccPin] - volts[gndPin]) / QUIESCENT_OHMS;
        double current = 0;
        if (n == vccPin) current -= quiescent;
        if (n == gndPin) current += quiescent;
        for (int pin = 0; pin < getPostCount(); pin++) {
            if (pin == vccPin || pin == gndPin || isOutput(pin)) continue;
            double leak = (volts[pin] - volts[gndPin]) * INPUT_LEAK;
            if (n == pin) current -= leak;
            if (n == gndPin) current += leak;
        }
        for (int i = 0; i < outputs.length; i++) {
            int out = outputs[i];
            double source = (volts[vccPin] - volts[out]) * toSupply(i);
            double sink = (volts[out] - volts[gndPin]) * toGround(i);
            if (n == out) current += source - sink;
            if (n == gndPin) current += sink;
            if (n == vccPin) current -= source;
        }
        return current;
    }

    @Override void getInfo(String[] arr) {
        arr[0] = model();
        arr[1] = "Vcc = " + getVoltageText(volts[vccPin] - volts[gndPin]);
    }
}
