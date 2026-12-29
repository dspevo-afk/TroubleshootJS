package com.lushprojects.circuitjs1.client;

/**
 * E12 seven-channel Darlington sink driver of the ULN2003 kind, in one package:
 * inputs 1B to 7B (pins 1 to 7), E the shared emitter return (pin 8), COM the
 * clamp-diode common (pin 9) and outputs 7C to 1C (pins 10 to 16).
 *
 * Bounded model: an input loads its driver with the part's internal resistance,
 * and turns its channel on above 2 V and off below 1 V, measured from E, on the
 * previous accepted step. A channel that is on is a resistance from its output to
 * E, so it can only sink, needs a return through pin 8 and drops voltage under
 * load. Each output has a real clamp diode to COM. No current limit, thermal or
 * switching-time behavior. Failure mode n is a dead output transistor on channel n.
 */
final class DarlingtonArrayElm extends ServiceChipElm {
    static final int DUMP_TYPE = 426;
    static final int CHANNELS = 7;
    static final String[] PINS = { "1B", "2B", "3B", "4B", "5B", "6B", "7B", "E",
        "COM", "7C", "6C", "5C", "4C", "3C", "2C", "1C" };
    private static final int POSTS = 16, EMITTER = 7, COMMON = 8;
    private static final double INPUT_OHMS = 10500, SATURATION_OHMS = 70;
    private static final double ON_VOLTS = 2, OFF_VOLTS = 1;

    private Diode[] clamps;
    private final boolean[] on = new boolean[CHANNELS];

    DarlingtonArrayElm(int x, int y) {
        super(x, y, POSTS);
        clamps = new Diode[CHANNELS];
        for (int i = 0; i < CHANNELS; i++) {
            clamps[i] = new Diode(sim);
            clamps[i].setup(DiodeModel.getModelWithName("default"));
        }
    }

    static int inputPin(int channel) { return channel; }
    static int outputPin(int channel) { return POSTS - 1 - channel; }

    @Override String model() { return "ULN2003"; }
    @Override int failureModes() { return CHANNELS; }
    @Override int getDumpType() { return DUMP_TYPE; }

    @Override String canonical() {
        DiodeModel clamp = DiodeModel.getModelWithName("default");
        return "E12_DARLINGTON7;input=" + INPUT_OHMS + ";saturation=" + SATURATION_OHMS +
            ";on=" + ON_VOLTS + ";off=" + OFF_VOLTS + ";released=" + RELEASED +
            ";clampSaturation=" + clamp.saturationCurrent + ";clampEmission=" + clamp.emissionCoefficient;
    }

    private double sinking(int channel) {
        return on[channel] && !isFailed(channel) ? 1 / SATURATION_OHMS : RELEASED;
    }

    @Override void reset() {
        super.reset();
        for (int i = 0; i < CHANNELS; i++) {
            on[i] = false;
            clamps[i].reset();
        }
    }

    @Override void stamp() {
        super.stamp();
        for (int i = 0; i < CHANNELS; i++) clamps[i].stamp(nodes[outputPin(i)], nodes[COMMON]);
    }

    @Override void doStep() {
        for (int i = 0; i < CHANNELS; i++) {
            conductance(inputPin(i), EMITTER, 1 / INPUT_OHMS);
            conductance(outputPin(i), EMITTER, sinking(i));
            // Keeps an output with nothing on it out of a singular matrix.
            conductance(outputPin(i), COMMON, RELEASED);
            clamps[i].doStep(volts[outputPin(i)] - volts[COMMON]);
        }
    }

    @Override void solverStepAccepted() {
        for (int i = 0; i < CHANNELS; i++) {
            double input = volts[inputPin(i)] - volts[EMITTER];
            if (input > ON_VOLTS) on[i] = true;
            else if (input < OFF_VOLTS) on[i] = false;
        }
    }

    @Override double getCurrentIntoNode(int n) {
        double current = 0;
        for (int i = 0; i < CHANNELS; i++) {
            int in = inputPin(i), out = outputPin(i);
            double drive = (volts[in] - volts[EMITTER]) / INPUT_OHMS;
            double sink = (volts[out] - volts[EMITTER]) * sinking(i);
            double forward = volts[out] - volts[COMMON];
            double clamp = forward * RELEASED + clamps[i].calculateCurrent(forward);
            if (n == in) current -= drive;
            if (n == out) current -= sink + clamp;
            if (n == EMITTER) current += drive + sink;
            if (n == COMMON) current += clamp;
        }
        return current;
    }

    @Override void getInfo(String[] arr) {
        arr[0] = "seven-channel Darlington driver";
        arr[1] = "E = " + getVoltageText(volts[EMITTER]);
    }
}
