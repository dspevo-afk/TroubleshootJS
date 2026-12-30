package com.lushprojects.circuitjs1.client;

/**
 * E13 zero-cross optotriac of the MOC3063 kind: anode, cathode, NC, main terminal,
 * substrate (NC), main terminal. The LED side and the output side share no
 * connection.
 *
 * Bounded model: the LED is a diode. With at least 5 mA through it the output turns
 * on, but only while the voltage across the output is within 20 V of zero, and it
 * then stays on until its current falls below the holding current. The decision
 * follows the previous accepted step. There is no dv/dt triggering, turn-off time,
 * temperature behavior or breakdown.
 */
final class ZeroCrossOptoTriacElm extends ServiceChipElm {
    static final int DUMP_TYPE = 434;
    static final String[] PINS = { "A", "K", "NC1", "T1", "NC2", "T2" };
    static final int LED_OPEN = 0, OUTPUT_OPEN = 1;
    static final double TRIGGER_AMPS = .005, HOLDING_AMPS = .0004, INHIBIT_VOLTS = 20;
    private static final int ANODE = 0, CATHODE = 1, T1 = 3, T2 = 5;
    private static final String LED_MODEL = "default-led";
    private static final double ON_OHMS = 30, OFF_OHMS = 1e8;

    private Diode led;
    private boolean on;

    ZeroCrossOptoTriacElm(int x, int y) { super(x, y, 6); }

    @Override String model() { return "MOC3063"; }
    @Override int failureModes() { return 2; }
    @Override int getDumpType() { return DUMP_TYPE; }

    @Override String canonical() {
        return "E13_ZERO_CROSS_OPTOTRIAC;trigger=" + TRIGGER_AMPS + ";holding=" + HOLDING_AMPS +
            ";inhibit=" + INHIBIT_VOLTS + ";on=" + ON_OHMS + ";off=" + OFF_OHMS + ";led=" +
            LED_MODEL;
    }

    private Diode led() {
        if (led == null) {
            led = new Diode(sim);
            led.setup(DiodeModel.getModelWithName(LED_MODEL));
        }
        return led;
    }

    boolean isOn() { return on; }

    @Override void reset() {
        super.reset();
        led().reset();
        on = false;
    }

    @Override void stamp() {
        super.stamp();
        led().stamp(nodes[ANODE], nodes[CATHODE]);
    }

    @Override void doStep() {
        if (isFailed(LED_OPEN)) conductance(ANODE, CATHODE, 1 / OFF_OHMS);
        else led().doStep(volts[ANODE] - volts[CATHODE]);
        conductance(T2, T1, on ? 1 / ON_OHMS : 1 / OFF_OHMS);
    }

    private double ledCurrent() {
        double volts = this.volts[ANODE] - this.volts[CATHODE];
        return isFailed(LED_OPEN) ? volts / OFF_OHMS : led().calculateCurrent(volts);
    }

    private double outputCurrent() { return (volts[T2] - volts[T1]) / (on ? ON_OHMS : OFF_OHMS); }

    @Override void solverStepAccepted() {
        if (on && Math.abs(outputCurrent()) < HOLDING_AMPS) on = false;
        if (!on && !isFailed(OUTPUT_OPEN) && !isFailed(LED_OPEN) && ledCurrent() >= TRIGGER_AMPS &&
                Math.abs(volts[T2] - volts[T1]) <= INHIBIT_VOLTS)
            on = true;
        if (isFailed(OUTPUT_OPEN)) on = false;
    }

    @Override boolean getConnection(int first, int second) {
        return (first == ANODE && second == CATHODE) || (first == CATHODE && second == ANODE) ||
            (first == T1 && second == T2) || (first == T2 && second == T1);
    }

    @Override double getCurrentIntoNode(int n) {
        if (n == ANODE) return -ledCurrent();
        if (n == CATHODE) return ledCurrent();
        if (n == T2) return -outputCurrent();
        return n == T1 ? outputCurrent() : 0;
    }

    @Override void getInfo(String[] arr) {
        arr[0] = "zero-cross optotriac";
        arr[1] = on ? "on" : "off";
    }
}
