package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** E09 powered chip model in the real solver: supply, drive, loading and power loss. */
public final class E09PoweredChipContractTest {
    private static int assertions;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            comparator();
            gates();
            releaseOutsideSupply();
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: E09 powered chip contracts assertions=" + assertions);
    }

    /** Unit 0 compares IN1+ (2) with IN1- (1); its open collector sinks a pull-up. */
    private static void comparator() {
        Bench b = new Bench(PoweredDualChipElm.Kind.LM393_COMPARATOR, 9);
        ResistorElm plus = b.input(2, 6), minus = b.input(1, 3), otherPlus = b.input(4, 3);
        b.input(5, 6);
        b.pullUp(0, 1000);
        b.pullUp(6, 1000);
        b.run();
        check(b.pin(0) > 8.9, "a comparator with IN+ above IN- releases its output");
        check(b.pin(6) < .5, "the second unit sinks on its own inputs");
        b.set(plus, 2);
        b.run();
        double saturation = b.pin(0);
        check(saturation > .1 && saturation < .5, "sinking output has a finite saturation, " + saturation);
        check(Math.abs(b.chip.getCurrentIntoNode(0) + (9 - saturation) / 1000) < 1e-4,
            "output current matches the pull-up current");
        check(b.pin(6) < .5, "one unit switching leaves the other alone");
        b.chip.setOutputDead(0, true);
        b.run();
        check(b.pin(0) > 8.9, "a failed output stage drives nothing");
        check(b.pin(6) < .5, "the failed stage does not take the other unit with it");
        b.chip.setOutputDead(0, false);
        b.run();
        check(b.pin(0) < .5, "a good output stage sinks again");
        b.detach();
    }

    private static void gates() {
        for (int a = 0; a < 2; a++)
            for (int c = 0; c < 2; c++) {
                Bench b = new Bench(PoweredDualChipElm.Kind.HC2G00_NAND, 5);
                b.input(0, a * 5); b.input(1, c * 5);
                b.input(4, 0); b.input(5, 0);
                b.load(6, 1000);
                b.run();
                double out = b.pin(6);
                if (a == 1 && c == 1) check(out < .1, "both inputs high drive the output low");
                else check(out > 4.4 && out < 4.8, "a loaded high output drops across its resistance, " + out);
                b.detach();
            }
    }

    private static void releaseOutsideSupply() {
        for (double volts : new double[] { 0, 1, 9 }) {
            Bench b = new Bench(PoweredDualChipElm.Kind.HC2G00_NAND, volts);
            b.input(0, 0); b.input(1, 0); b.input(4, 0); b.input(5, 0);
            b.load(6, 1000);
            b.run();
            check(Math.abs(b.pin(6)) < .01,
                "a gate at " + volts + " V is outside 2..6 V and drives nothing");
            b.detach();
        }
    }

    private static void check(boolean condition, String description) {
        assertions++;
        if (!condition) throw new AssertionError(description);
    }

    /** One chip with its GND pin grounded and ideal sources on the pins a case drives. */
    private static final class Bench {
        final Q30ServiceFlowContractTest.NativeServiceCirSim sim =
            new Q30ServiceFlowContractTest.NativeServiceCirSim();
        final Vector<CircuitElm> elements = new Vector<CircuitElm>();
        final PoweredDualChipElm chip;
        /** Multiples of the 16-unit drag grid, so dragged posts stay where they are wired. */
        private int nextX = 1024;

        Bench(PoweredDualChipElm.Kind kind, double supply) {
            Q30ServiceFlowContractTest.configureSimulator(sim);
            CircuitElm.sim = sim;
            chip = new PoweredDualChipElm(160, 160, kind);
            elements.add(chip);
            GroundElm ground = new GroundElm(chip.getPost(3).x, chip.getPost(3).y);
            ground.drag(ground.x, ground.y + 16);
            elements.add(ground);
            source(7, supply);
        }

        private DCVoltageElm source(int pin, double volts) {
            int x = nextX += 64;
            DCVoltageElm source = new DCVoltageElm(x, 640);
            source.drag(x, 576);
            source.maxVoltage = volts;
            GroundElm ground = new GroundElm(x, 640);
            ground.drag(x, 656);
            elements.add(source); elements.add(ground);
            wire(x, 576, chip.getPost(pin));
            return source;
        }

        /** An input is driven through 1 kohm so the value can be changed by resistance. */
        ResistorElm input(int pin, double volts) {
            int x = nextX += 64;
            DCVoltageElm source = new DCVoltageElm(x, 640);
            source.drag(x, 576);
            source.maxVoltage = 9;
            GroundElm ground = new GroundElm(x, 640);
            ground.drag(x, 656);
            ResistorElm upper = new ResistorElm(x, 576);
            upper.drag(x, 512);
            ResistorElm lower = new ResistorElm(x, 512);
            lower.drag(x, 448);
            lower.setResistance(1000);
            GroundElm lowerGround = new GroundElm(x, 448);
            lowerGround.drag(x, 432);
            elements.add(source); elements.add(ground); elements.add(upper);
            elements.add(lower); elements.add(lowerGround);
            wire(x, 512, chip.getPost(pin));
            set(upper, volts);
            return upper;
        }

        /** Choose the upper divider resistor that puts the wanted voltage on a 1 kohm leg. */
        void set(ResistorElm upper, double volts) {
            upper.setResistance(volts <= 0 ? 1e9 : Math.max(1e-3, 1000 * (9 / volts - 1)));
        }

        void pullUp(int pin, double ohms) { resistorTo(pin, ohms, chip.getPost(7)); }

        void load(int pin, double ohms) {
            int x = nextX += 64;
            ResistorElm load = new ResistorElm(x, 320);
            load.drag(x, 384);
            load.setResistance(ohms);
            GroundElm ground = new GroundElm(x, 384);
            ground.drag(x, 400);
            elements.add(load); elements.add(ground);
            wire(x, 320, chip.getPost(pin));
        }

        private void resistorTo(int pin, double ohms, Point other) {
            int x = nextX += 64;
            ResistorElm resistor = new ResistorElm(x, 320);
            resistor.drag(x, 384);
            resistor.setResistance(ohms);
            elements.add(resistor);
            wire(x, 320, chip.getPost(pin));
            wire(x, 384, other);
        }

        private void wire(int x, int y, Point to) {
            WireElm wire = new WireElm(x, y);
            wire.x2 = to.x; wire.y2 = to.y; wire.setPoints();
            elements.add(wire);
        }

        void run() {
            sim.elmList = new Vector<CircuitElm>(elements);
            sim.adjustables = new Vector<Adjustable>();
            sim.solverExecutor.invalidate();
            sim.analyzeCircuit();
            sim.solverExecutor.advanceSteps(8);
        }

        double pin(int pin) { return chip.getPostVoltage(pin); }

        void detach() {
            for (CircuitElm element : elements) element.delete();
        }
    }
}
