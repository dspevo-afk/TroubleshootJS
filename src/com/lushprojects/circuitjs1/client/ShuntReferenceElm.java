package com.lushprojects.circuitjs1.client;

/**
 * E12 adjustable shunt reference of the TL431 kind: REF, A, K. With REF more than
 * 2.495 V above A it conducts from K to A, and otherwise it blocks. Conducting, K
 * stays near 2 V above A, as the part cannot pull its cathode to its anode.
 *
 * Bounded model: used as a comparator only. The decision follows the previous
 * accepted step, the conducting drop is a diode curve, REF draws no current and no
 * supply or current rating is enforced.
 */
final class ShuntReferenceElm extends ServiceChipElm {
    static final int DUMP_TYPE = 428;
    static final String[] PINS = { "REF", "A", "K" };
    static final int NEVER_CONDUCTS = 0, SHORTED = 1;
    static final double REFERENCE_VOLTS = 2.495;
    private static final int REF = 0, ANODE = 1, CATHODE = 2;
    private static final double HYSTERESIS_VOLTS = .005, SHORTED_OHMS = 10;

    private Diode junction;
    private boolean conducting;

    ShuntReferenceElm(int x, int y) {
        super(x, y, 3);
        junction = new Diode(sim);
        junction.setup(DiodeModel.getModelWithName("default-led"));
    }

    @Override String model() { return "TL431"; }
    @Override int failureModes() { return 2; }
    @Override int getDumpType() { return DUMP_TYPE; }

    @Override String canonical() {
        DiodeModel model = DiodeModel.getModelWithName("default-led");
        return "E12_REFERENCE;volts=" + REFERENCE_VOLTS + ";hysteresis=" + HYSTERESIS_VOLTS + ";shorted=" +
            SHORTED_OHMS + ";saturation=" + model.saturationCurrent + ";emission=" + model.emissionCoefficient;
    }

    private boolean on() { return conducting && !isFailed(NEVER_CONDUCTS) && !isFailed(SHORTED); }

    @Override void reset() {
        super.reset();
        conducting = false;
        junction.reset();
    }

    @Override void stamp() {
        super.stamp();
        junction.stamp(nodes[CATHODE], nodes[ANODE]);
    }

    @Override void doStep() {
        conductance(REF, ANODE, RELEASED);
        conductance(CATHODE, ANODE, isFailed(SHORTED) ? 1 / SHORTED_OHMS : RELEASED);
        if (on()) junction.doStep(volts[CATHODE] - volts[ANODE]);
    }

    @Override void solverStepAccepted() {
        double reference = volts[REF] - volts[ANODE];
        if (reference > REFERENCE_VOLTS) conducting = true;
        else if (reference < REFERENCE_VOLTS - HYSTERESIS_VOLTS) conducting = false;
    }

    @Override double getCurrentIntoNode(int n) {
        double forward = volts[CATHODE] - volts[ANODE];
        double sink = forward * (isFailed(SHORTED) ? 1 / SHORTED_OHMS : RELEASED) +
            (on() ? junction.calculateCurrent(forward) : 0);
        double reference = (volts[REF] - volts[ANODE]) * RELEASED;
        if (n == CATHODE) return -sink;
        if (n == REF) return -reference;
        return sink + reference;
    }

    @Override void getInfo(String[] arr) {
        arr[0] = "shunt reference";
        arr[1] = "REF = " + getVoltageText(volts[REF] - volts[ANODE]);
    }
}
