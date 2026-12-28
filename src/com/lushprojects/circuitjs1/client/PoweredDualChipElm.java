package com.lushprojects.circuitjs1.client;

/**
 * Small powered chips whose two units share one supply pair: E09's dual comparator
 * and dual NAND, E10's D flip-flop with Q and not-Q, and E10's dual four-bit ripple
 * counter. Behaviour depends on the real supply pins. Each output is a finite
 * resistance to the chip's own GND or VCC pin, so an unpowered chip drives nothing
 * and a loaded output drops voltage.
 *
 * Bounded model: output state follows the previous accepted solver step, so there
 * is no propagation delay or ripple delay, slew, current limit, setup/hold time,
 * metastability or input clamp diode. The supply range is the declared one; outside
 * it every output is released and stored state is lost. The flip-flop and both
 * counters power up at zero.
 */
final class PoweredDualChipElm extends CircuitElm {
    static final int DUMP_TYPE = 424;
    private static final int MOST_PINS = 14;
    private static final double RELEASED = 1e-9;
    private static final double INPUT_LEAK = 1e-8;

    /** Pin numbers are zero-based package order. */
    enum Kind {
        /** LM393 dual open-collector comparator: OUT1 IN1- IN1+ GND IN2+ IN2- OUT2 VCC. */
        LM393_COMPARATOR(8, 7, 3, 2, 36, 12000, 40, false, new int[] { 0, 6 }),
        /** 74HC2G00 dual 2-input NAND: 1A 1B 2Y GND 2A 2B 1Y VCC. */
        HC2G00_NAND(8, 7, 3, 2, 6, 1000000, 80, true, new int[] { 6, 2 }),
        /** 74LVC1G74 D flip-flop: CP D notQ GND Q notRD notSD VCC. */
        LVC1G74_FLIPFLOP(8, 7, 3, 1.65, 5.5, 500000, 40, true, new int[] { 4, 2 }),
        /**
         * 74HC393 dual 4-bit ripple counter: 1CP 1MR 1Q0 1Q1 1Q2 1Q3 GND 2Q3 2Q2 2Q1
         * 2Q0 2MR 2CP VCC. Outputs are listed by counter, lowest bit first.
         */
        HC393_COUNTER(14, 13, 6, 2, 6, 500000, 50, true, new int[] { 2, 3, 4, 5, 10, 9, 8, 7 });

        final int pinCount, vccPin, gndPin;
        final double minimumSupply, maximumSupply, quiescentOhms, outputOhms;
        final boolean pushPull;
        private final int[] outputs;

        Kind(int pinCount, int vccPin, int gndPin, double minimumSupply, double maximumSupply,
                double quiescentOhms, double outputOhms, boolean pushPull, int[] outputs) {
            this.pinCount = pinCount;
            this.vccPin = vccPin;
            this.gndPin = gndPin;
            this.minimumSupply = minimumSupply;
            this.maximumSupply = maximumSupply;
            this.quiescentOhms = quiescentOhms;
            this.outputOhms = outputOhms;
            this.pushPull = pushPull;
            this.outputs = outputs;
        }

        int outputCount() { return outputs.length; }

        /**
         * For the two-output kinds, output 0 is comparator/gate one or Q and output 1 is
         * comparator/gate two or not-Q. The counter's eight are 1Q0..1Q3 then 2Q0..2Q3.
         */
        int outputPin(int output) { return outputs[output]; }

        private boolean isOutput(int pin) {
            for (int output : outputs) if (output == pin) return true;
            return false;
        }

        boolean isInput(int pin) { return pin != vccPin && pin != gndPin && !isOutput(pin); }

        String canonical() {
            return "E09_" + name() + ";supply=" + minimumSupply + ".." + maximumSupply +
                ";quiescent=" + quiescentOhms + ";output=" + outputOhms + ";inputLeak=" + INPUT_LEAK;
        }
    }

    private final Kind kind;
    private final Point[] pins;
    /** Output states: a comparator output sinks when low, a gate drives high or low. */
    private final boolean[] low;
    private final boolean[] inputHigh = new boolean[4];
    private boolean powered;
    /** Flip-flop only: the stored bit and the clock level at the last accepted step. */
    private boolean stored, clockWasHigh;
    /** Counter only: each half's count and its clock level at the last accepted step. */
    private final int[] counts = new int[2];
    private final boolean[] counterClockWasHigh = new boolean[2];
    /** A failed output stage, bit per output. Set only by the generated fault. */
    private int deadOutputs;

    PoweredDualChipElm(int x, int y, Kind kind) {
        super(x, y);
        if (kind == null) throw new IllegalArgumentException("Missing chip kind");
        this.kind = kind;
        pins = new Point[kind.pinCount];
        low = new boolean[kind.outputCount()];
        // The base constructor sized the nodes before the kind was known.
        allocNodes();
        noDiagonal = true;
        setPoints();
    }

    Kind getKind() { return kind; }

    void setOutputDead(int output, boolean dead) {
        requireOutput(output);
        deadOutputs = dead ? deadOutputs | 1 << output : deadOutputs & ~(1 << output);
    }

    boolean isOutputDead(int output) {
        requireOutput(output);
        return (deadOutputs & 1 << output) != 0;
    }

    private void requireOutput(int output) {
        if (output < 0 || output >= kind.outputCount())
            throw new IllegalArgumentException("Chip has no such output");
    }

    @Override int getPostCount() { return kind == null ? MOST_PINS : kind.pinCount; }
    @Override Point getPost(int n) { return pins[n]; }
    @Override int getDumpType() { return DUMP_TYPE; }
    @Override String dump() { return super.dump() + " " + kind.ordinal() + " " + deadOutputs; }
    @Override boolean nonLinear() { return true; }
    @Override boolean getConnection(int first, int second) { return true; }

    @Override void setPoints() {
        // Two columns of posts on the solver grid; the board draws the package.
        if (pins == null) return;
        int rows = pins.length / 2;
        for (int i = 0; i < pins.length; i++)
            pins[i] = new Point(x + (i < rows ? 0 : 64), y + 16 * (i % rows));
        setBbox(x, y, x + 64, y + 16 * (rows - 1));
    }

    @Override void reset() {
        super.reset();
        powered = false;
        clearState();
        for (int i = 0; i < inputHigh.length; i++) inputHigh[i] = false;
    }

    private void clearState() {
        for (int i = 0; i < low.length; i++) low[i] = false;
        stored = clockWasHigh = false;
        counts[0] = counts[1] = 0;
        counterClockWasHigh[0] = counterClockWasHigh[1] = false;
    }

    @Override void stamp() {
        for (int i = 0; i < kind.pinCount; i++) sim.stampNonLinear(nodes[i]);
    }

    @Override void doStep() {
        sim.stampConductance(nodes[kind.vccPin], nodes[kind.gndPin], 1 / kind.quiescentOhms);
        for (int pin = 0; pin < kind.pinCount; pin++)
            if (kind.isInput(pin)) sim.stampConductance(nodes[pin], nodes[kind.gndPin], INPUT_LEAK);
        for (int unit = 0; unit < kind.outputCount(); unit++) {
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
            clearState();
            return;
        }
        if (kind == Kind.HC393_COUNTER) {
            count(0, 0, 1, ground, supply, wasPowered);
            count(1, 12, 11, ground, supply, wasPowered);
        } else if (kind == Kind.LVC1G74_FLIPFLOP) {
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

    /**
     * One half of the counter: counts on a falling clock edge, and a high reset clears
     * it and overrides the clock. A clock already low when power arrives is not an edge.
     */
    private void count(int half, int clockPin, int resetPin, double ground, double supply,
            boolean wasPowered) {
        boolean clock = isHigh(2 * half, volts[clockPin] - ground, supply);
        if (isHigh(2 * half + 1, volts[resetPin] - ground, supply)) counts[half] = 0;
        else if (wasPowered && !clock && counterClockWasHigh[half])
            counts[half] = (counts[half] + 1) & 15;
        counterClockWasHigh[half] = clock;
        driveCount(half);
    }

    private void driveCount(int half) {
        for (int bit = 0; bit < 4; bit++) low[4 * half + bit] = (counts[half] & 1 << bit) == 0;
    }

    /** The first counter's count, so an observation can put it back the way it found it. */
    int getCount() { return counts[0]; }

    void setCount(int value) {
        counts[0] = value & 15;
        if (kind == Kind.HC393_COUNTER && powered) driveCount(0);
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
        for (int pin = 0; pin < kind.pinCount; pin++) {
            if (!kind.isInput(pin)) continue;
            double leak = (volts[pin] - ground) * INPUT_LEAK;
            if (n == pin) current -= leak;
            if (n == kind.gndPin) current += leak;
        }
        for (int unit = 0; unit < kind.outputCount(); unit++) {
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
        for (int i = 0; i < pins.length; i++) drawPost(g, pins[i]);
    }

    @Override void getInfo(String[] arr) {
        arr[0] = kind == Kind.LM393_COMPARATOR ? "LM393 comparator" :
            kind == Kind.HC2G00_NAND ? "74HC2G00 NAND" :
            kind == Kind.HC393_COUNTER ? "74HC393 counter" : "74LVC1G74 flip-flop";
        arr[1] = "Vcc = " + getVoltageText(volts[kind.vccPin] - volts[kind.gndPin]);
    }
}
