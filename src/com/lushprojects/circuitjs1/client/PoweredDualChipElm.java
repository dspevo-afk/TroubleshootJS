package com.lushprojects.circuitjs1.client;

/**
 * Small powered chips in an 8-pin package with two outputs sharing one supply pair:
 * E09's dual comparator and dual NAND, and E10's D flip-flop with Q and not-Q.
 * Behaviour depends on the real supply pins. Each output is a finite resistance to
 * the chip's own GND or VCC pin, so an unpowered chip drives nothing and a loaded
 * output drops voltage.
 *
 * Bounded model: output state follows the previous accepted solver step, so there
 * is no propagation delay, slew, current limit, setup/hold time, metastability or
 * input clamp diode. The supply range is the declared one; outside it both outputs
 * are released and the flip-flop forgets its state. It powers up with Q low.
 */
final class PoweredDualChipElm extends CircuitElm {
    static final int DUMP_TYPE = 424;
    static final int PIN_COUNT = 8;
    private static final double RELEASED = 1e-9;
    private static final double INPUT_LEAK = 1e-8;

    /** Pin numbers are zero-based package order. */
    enum Kind {
        /** LM393 dual open-collector comparator: OUT1 IN1- IN1+ GND IN2+ IN2- OUT2 VCC. */
        LM393_COMPARATOR(7, 3, 2, 36, 12000, 40, false),
        /** 74HC2G00 dual 2-input NAND: 1A 1B 2Y GND 2A 2B 1Y VCC. */
        HC2G00_NAND(7, 3, 2, 6, 1000000, 80, true),
        /** 74LVC1G74 D flip-flop: CP D notQ GND Q notRD notSD VCC. */
        LVC1G74_FLIPFLOP(7, 3, 1.65, 5.5, 500000, 40, true);

        final int vccPin, gndPin;
        final double minimumSupply, maximumSupply, quiescentOhms, outputOhms;
        final boolean pushPull;

        Kind(int vccPin, int gndPin, double minimumSupply, double maximumSupply,
                double quiescentOhms, double outputOhms, boolean pushPull) {
            this.vccPin = vccPin;
            this.gndPin = gndPin;
            this.minimumSupply = minimumSupply;
            this.maximumSupply = maximumSupply;
            this.quiescentOhms = quiescentOhms;
            this.outputOhms = outputOhms;
            this.pushPull = pushPull;
        }

        /** Output 0 is comparator/gate one or Q; output 1 is comparator/gate two or not-Q. */
        int outputPin(int unit) {
            if (this == LM393_COMPARATOR) return unit == 0 ? 0 : 6;
            if (this == LVC1G74_FLIPFLOP) return unit == 0 ? 4 : 2;
            return unit == 0 ? 6 : 2;
        }

        private boolean isOutput(int pin) { return pin == outputPin(0) || pin == outputPin(1); }

        boolean isInput(int pin) { return pin != vccPin && pin != gndPin && !isOutput(pin); }

        String canonical() {
            return "E09_" + name() + ";supply=" + minimumSupply + ".." + maximumSupply +
                ";quiescent=" + quiescentOhms + ";output=" + outputOhms + ";inputLeak=" + INPUT_LEAK;
        }
    }

    private final Kind kind;
    private final Point[] pins = new Point[PIN_COUNT];
    /** Unit output states: a comparator output sinks when low, a gate drives high or low. */
    private final boolean[] low = new boolean[2];
    private final boolean[] inputHigh = new boolean[4];
    private boolean powered;
    /** Flip-flop only: the stored bit and the clock level at the last accepted step. */
    private boolean stored, clockWasHigh;
    /** A failed output stage, bit per unit. Set only by the generated fault. */
    private int deadOutputs;

    PoweredDualChipElm(int x, int y, Kind kind) {
        super(x, y);
        if (kind == null) throw new IllegalArgumentException("Missing chip kind");
        this.kind = kind;
        noDiagonal = true;
        setPoints();
    }

    Kind getKind() { return kind; }

    void setOutputDead(int unit, boolean dead) {
        requireUnit(unit);
        deadOutputs = dead ? deadOutputs | 1 << unit : deadOutputs & ~(1 << unit);
    }

    boolean isOutputDead(int unit) {
        requireUnit(unit);
        return (deadOutputs & 1 << unit) != 0;
    }

    private static void requireUnit(int unit) {
        if (unit != 0 && unit != 1) throw new IllegalArgumentException("Chip has two units");
    }

    @Override int getPostCount() { return PIN_COUNT; }
    @Override Point getPost(int n) { return pins[n]; }
    @Override int getDumpType() { return DUMP_TYPE; }
    @Override String dump() { return super.dump() + " " + kind.ordinal() + " " + deadOutputs; }
    @Override boolean nonLinear() { return true; }
    @Override boolean getConnection(int first, int second) { return true; }

    @Override void setPoints() {
        // Two columns of four posts on the solver grid; the board draws the package.
        if (pins == null) return;
        for (int i = 0; i < PIN_COUNT; i++)
            pins[i] = new Point(x + (i < 4 ? 0 : 64), y + 16 * (i % 4));
        setBbox(x, y, x + 64, y + 48);
    }

    @Override void reset() {
        super.reset();
        powered = false;
        low[0] = low[1] = false;
        stored = clockWasHigh = false;
        for (int i = 0; i < inputHigh.length; i++) inputHigh[i] = false;
    }

    @Override void stamp() {
        for (int i = 0; i < PIN_COUNT; i++) sim.stampNonLinear(nodes[i]);
    }

    @Override void doStep() {
        sim.stampConductance(nodes[kind.vccPin], nodes[kind.gndPin], 1 / kind.quiescentOhms);
        for (int pin = 0; pin < PIN_COUNT; pin++)
            if (kind.isInput(pin)) sim.stampConductance(nodes[pin], nodes[kind.gndPin], INPUT_LEAK);
        for (int unit = 0; unit < 2; unit++) {
            int out = nodes[kind.outputPin(unit)];
            sim.stampConductance(out, nodes[kind.gndPin], toGround(unit));
            sim.stampConductance(out, nodes[kind.vccPin], toSupply(unit));
        }
    }

    private boolean drives(int unit) { return powered && !isOutputDead(unit); }

    private double toGround(int unit) {
        return drives(unit) && low[unit] ? 1 / kind.outputOhms : RELEASED;
    }

    private double toSupply(int unit) {
        return kind.pushPull && drives(unit) && !low[unit] ? 1 / kind.outputOhms : RELEASED;
    }

    @Override void solverStepAccepted() {
        double ground = volts[kind.gndPin], supply = volts[kind.vccPin] - ground;
        boolean wasPowered = powered;
        powered = supply >= kind.minimumSupply && supply <= kind.maximumSupply;
        if (!powered) {
            low[0] = low[1] = false;
            stored = clockWasHigh = false;
            return;
        }
        if (kind == Kind.LVC1G74_FLIPFLOP) {
            clockFlipFlop(ground, supply, wasPowered);
        } else if (kind == Kind.LM393_COMPARATOR) {
            // A millivolt of hysteresis keeps equal inputs from chattering numerically.
            compare(0, volts[2] - volts[1]);
            compare(1, volts[4] - volts[5]);
        } else {
            low[0] = isHigh(0, volts[0] - ground, supply) & isHigh(1, volts[1] - ground, supply);
            low[1] = isHigh(2, volts[4] - ground, supply) & isHigh(3, volts[5] - ground, supply);
        }
    }

    /**
     * Stores D on a rising clock edge. Clear and preset are active low, override the
     * clock, and drive both outputs high if both are held, as the part does. A clock
     * already high when power arrives is not an edge.
     */
    private void clockFlipFlop(double ground, double supply, boolean wasPowered) {
        boolean clock = isHigh(0, volts[0] - ground, supply);
        boolean data = isHigh(1, volts[1] - ground, supply);
        boolean clear = !isHigh(2, volts[5] - ground, supply);
        boolean preset = !isHigh(3, volts[6] - ground, supply);
        if (clear) stored = false;
        else if (preset) stored = true;
        else if (wasPowered && clock && !clockWasHigh) stored = data;
        clockWasHigh = clock;
        low[0] = !(preset || stored);
        low[1] = !(clear || !stored && !preset);
    }

    /** The flip-flop's stored bit, so an observation can put it back the way it found it. */
    boolean getStoredBit() { return stored; }

    void setStoredBit(boolean value) {
        stored = value;
        if (kind == Kind.LVC1G74_FLIPFLOP && powered) {
            low[0] = !value;
            low[1] = value;
        }
    }

    private void compare(int unit, double difference) {
        if (difference < -.001) low[unit] = true;
        else if (difference > .001) low[unit] = false;
    }

    /** CMOS thresholds: above 0.7 Vcc is high, below 0.3 Vcc is low, between keeps state. */
    private boolean isHigh(int input, double voltage, double supply) {
        if (voltage > .7 * supply) inputHigh[input] = true;
        else if (voltage < .3 * supply) inputHigh[input] = false;
        return inputHigh[input];
    }

    @Override double getCurrentIntoNode(int n) {
        double ground = volts[kind.gndPin], vcc = volts[kind.vccPin];
        double fromVcc = (vcc - ground) / kind.quiescentOhms;
        double current = 0;
        if (n == kind.vccPin) current -= fromVcc;
        if (n == kind.gndPin) current += fromVcc;
        for (int pin = 0; pin < PIN_COUNT; pin++) {
            if (!kind.isInput(pin)) continue;
            double leak = (volts[pin] - ground) * INPUT_LEAK;
            if (n == pin) current -= leak;
            if (n == kind.gndPin) current += leak;
        }
        for (int unit = 0; unit < 2; unit++) {
            int out = kind.outputPin(unit);
            double sink = (volts[out] - ground) * toGround(unit);
            double source = (vcc - volts[out]) * toSupply(unit);
            if (n == out) current += source - sink;
            if (n == kind.gndPin) current += sink;
            if (n == kind.vccPin) current -= source;
        }
        return current;
    }

    @Override void draw(Graphics g) {
        for (int i = 0; i < PIN_COUNT; i++) drawPost(g, pins[i]);
    }

    @Override void getInfo(String[] arr) {
        arr[0] = kind == Kind.LM393_COMPARATOR ? "LM393 comparator" :
            kind == Kind.HC2G00_NAND ? "74HC2G00 NAND" : "74LVC1G74 flip-flop";
        arr[1] = "Vcc = " + getVoltageText(volts[kind.vccPin] - volts[kind.gndPin]);
    }
}
