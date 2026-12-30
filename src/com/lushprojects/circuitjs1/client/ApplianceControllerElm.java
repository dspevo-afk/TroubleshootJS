package com.lushprojects.circuitjs1.client;

/**
 * MCU-1/MCU-2 programmed controller, DIP-8: VDD, DOOR, OUT, RST, SENSE, LED, TEST, VSS.
 * It runs one fixed fan control program; it is not a processor emulator and takes no
 * firmware. Everything it decides comes from its own pin voltages and the solver's clock,
 * and everything it does reaches the board through its pins.
 *
 * Power: starts above 3.3 V and drops out below 3.0 V (brownout) or above 6 V. RST is
 * active low with no internal pull-up, so the board must hold it high. After reset the
 * program waits 10 ms, then drives LED high while it runs. SENSE is read against VDD:
 * above 0.6 of it is hot, below 0.4 is cool. OUT is high while it is hot and DOOR is high,
 * and for 20 ms after it cools. DOOR has a 50 k internal pull-down, and a low DOOR stops
 * OUT at once. TEST high holds OUT low.
 * Outputs are push-pull with 40 ohms; unpowered or in reset they let go.
 *
 * Failure mode 0 is a dead OUT stage, mode 1 a dead LED stage. A blank part never runs.
 */
final class ApplianceControllerElm extends ServiceChipElm {
    static final int DUMP_TYPE = 436;
    static final String[] PINS = { "VDD", "DOOR", "OUT", "RST", "SENSE", "LED", "TEST", "VSS" };
    static final int OUT_STAGE = 0, LED_STAGE = 1;
    static final double STARTUP_SECONDS = .01, RUN_ON_SECONDS = .02;
    private static final double START_VOLTS = 3.3, BROWNOUT_VOLTS = 3.0, MAXIMUM_VOLTS = 6;
    private static final double OUTPUT_OHMS = 40, INPUT_LEAK = 1e-8, QUIESCENT_OHMS = 2000,
        DOOR_PULL_DOWN_OHMS = 50000;
    private static final int VDD = 0, DOOR = 1, OUT = 2, RST = 3, SENSE = 4, LED = 5, TEST = 6, VSS = 7;

    private final boolean programmed;
    private boolean powered, released, hot, door, test;
    private double booted, runOn;

    ApplianceControllerElm(int x, int y, boolean programmed) {
        super(x, y, 8);
        this.programmed = programmed;
    }

    @Override String model() { return programmed ? "TSJ_C8_FAN1" : "TSJ_C8_BLANK"; }
    @Override int getDumpType() { return DUMP_TYPE; }
    @Override int failureModes() { return 2; }

    @Override String canonical() {
        return "MCU1_" + model() + ";output=" + OUTPUT_OHMS + ";inputLeak=" + INPUT_LEAK + ";quiescent=" +
            QUIESCENT_OHMS + ";doorPull=" + DOOR_PULL_DOWN_OHMS + ";supply=" + BROWNOUT_VOLTS + "," + START_VOLTS + ".." + MAXIMUM_VOLTS +
            ";startup=" + STARTUP_SECONDS + ";runOn=" + RUN_ON_SECONDS;
    }

    /** Whether the program is past reset and start-up. */
    boolean isRunning() { return programmed && powered && released && booted >= STARTUP_SECONDS; }

    private boolean fanWanted() {
        return isRunning() && !test && door && (hot || runOn > 0);
    }

    /** Everything the program remembers, so an observation can put it back. */
    double[] snapshot() {
        return new double[] { powered ? 1 : 0, released ? 1 : 0, hot ? 1 : 0, door ? 1 : 0, test ? 1 : 0,
            booted, runOn };
    }

    void restore(double[] state) {
        powered = state[0] != 0;
        released = state[1] != 0;
        hot = state[2] != 0;
        door = state[3] != 0;
        test = state[4] != 0;
        booted = state[5];
        runOn = state[6];
    }

    @Override void reset() {
        super.reset();
        powered = released = hot = door = test = false;
        booted = runOn = 0;
    }

    private double drive(int stage, boolean high) {
        boolean active = isRunning() && !isFailed(stage);
        boolean wanted = stage == LED_STAGE ? true : fanWanted();
        return active && wanted == high ? 1 / OUTPUT_OHMS : RELEASED;
    }

    @Override void doStep() {
        conductance(VDD, VSS, 1 / QUIESCENT_OHMS);
        for (int pin : new int[] { RST, SENSE, DOOR, TEST }) conductance(pin, VSS, inputSiemens(pin));
        conductance(LED, VDD, drive(LED_STAGE, true));
        conductance(LED, VSS, drive(LED_STAGE, false));
        conductance(OUT, VDD, drive(OUT_STAGE, true));
        conductance(OUT, VSS, drive(OUT_STAGE, false));
    }

    private static double inputSiemens(int pin) {
        return pin == DOOR ? 1 / DOOR_PULL_DOWN_OHMS : INPUT_LEAK;
    }

    private boolean level(boolean was, int pin, double supply, double low, double high) {
        double voltage = volts[pin] - volts[VSS];
        return voltage > high * supply ? true : voltage < low * supply ? false : was;
    }

    @Override void solverStepAccepted() {
        double supply = volts[VDD] - volts[VSS];
        powered = supply <= MAXIMUM_VOLTS && supply >= (powered ? BROWNOUT_VOLTS : START_VOLTS);
        if (powered) released = level(released, RST, supply, .3, .7);
        if (!powered || !released) {
            released = false;
            hot = door = test = false;
            booted = runOn = 0;
            return;
        }
        hot = level(hot, SENSE, supply, .4, .6);
        door = level(door, DOOR, supply, .3, .7);
        test = level(test, TEST, supply, .3, .7);
        if (booted < STARTUP_SECONDS) {
            booted += sim.timeStep;
            return;
        }
        if (!door) runOn = 0;
        else if (hot) runOn = RUN_ON_SECONDS;
        else if (runOn > 0) runOn = Math.max(0, runOn - sim.timeStep);
    }

    @Override double getCurrentIntoNode(int n) {
        double quiescent = (volts[VDD] - volts[VSS]) / QUIESCENT_OHMS;
        double current = 0;
        if (n == VDD) current -= quiescent;
        if (n == VSS) current += quiescent;
        for (int pin : new int[] { RST, SENSE, DOOR, TEST }) {
            double leak = (volts[pin] - volts[VSS]) * inputSiemens(pin);
            if (n == pin) current -= leak;
            if (n == VSS) current += leak;
        }
        for (int stage = 0; stage < 2; stage++) {
            int pin = stage == LED_STAGE ? LED : OUT;
            double source = (volts[VDD] - volts[pin]) * drive(stage, true);
            double sink = (volts[pin] - volts[VSS]) * drive(stage, false);
            if (n == pin) current += source - sink;
            if (n == VSS) current += sink;
            if (n == VDD) current -= source;
        }
        return current;
    }

    @Override void getInfo(String[] arr) {
        arr[0] = programmed ? "TSJ-C8 controller" : "TSJ-C8 controller, blank";
        arr[1] = "Vdd = " + getVoltageText(volts[VDD] - volts[VSS]);
    }
}
