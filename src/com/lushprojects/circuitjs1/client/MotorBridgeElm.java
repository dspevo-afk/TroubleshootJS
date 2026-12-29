package com.lushprojects.circuitjs1.client;

/**
 * E14 packaged motor driver of the L9110 kind: OA, VCC, VCC, OB, GND, IA, IB, GND.
 * One input high drives its output to VCC and the other output to ground, so the
 * load runs one way or the other. Inputs equal, both outputs are held at ground.
 *
 * Bounded model: needs 2.5 to 13 V, and outside that drives nothing. An input is
 * high above 2 V and low below 0.8 V, measured from ground, and loads its driver
 * with 100 kohm. The decision follows the previous accepted step. An output switch
 * is 1.5 ohm; there is no current limit, thermal behavior, body diode or switching
 * time. Each failure mode is one of the four output switches that no longer closes.
 */
final class MotorBridgeElm extends ServiceChipElm {
    static final int DUMP_TYPE = 430;
    static final String[] PINS = { "OA", "VCC", "VCC2", "OB", "GND", "IA", "IB", "GND2" };
    static final int A_HIGH_DEAD = 0, A_LOW_DEAD = 1, B_HIGH_DEAD = 2, B_LOW_DEAD = 3;
    private static final int OA = 0, VCC = 1, VCC2 = 2, OB = 3, GND = 4, IA = 5, IB = 6, GND2 = 7;
    private static final double ON_OHMS = 1.5, BOND_OHMS = .05, INPUT_OHMS = 100000;
    private static final double QUIESCENT_OHMS = 10000, MINIMUM_VOLTS = 2.5, MAXIMUM_VOLTS = 13;

    private boolean powered, inputA, inputB;

    MotorBridgeElm(int x, int y) { super(x, y, 8); }

    @Override String model() { return "L9110"; }
    @Override int failureModes() { return 4; }
    @Override int getDumpType() { return DUMP_TYPE; }

    @Override String canonical() {
        return "E14_MOTOR_BRIDGE;on=" + ON_OHMS + ";bond=" + BOND_OHMS + ";input=" + INPUT_OHMS +
            ";quiescent=" + QUIESCENT_OHMS + ";supply=" + MINIMUM_VOLTS + ".." + MAXIMUM_VOLTS;
    }

    private boolean high(boolean first) { return first ? inputA && !inputB : inputB && !inputA; }

    private double toSupply(boolean first) {
        int mode = first ? A_HIGH_DEAD : B_HIGH_DEAD;
        return powered && high(first) && !isFailed(mode) ? 1 / ON_OHMS : RELEASED;
    }

    private double toGround(boolean first) {
        int mode = first ? A_LOW_DEAD : B_LOW_DEAD;
        return powered && !high(first) && !isFailed(mode) ? 1 / ON_OHMS : RELEASED;
    }

    @Override void reset() {
        super.reset();
        powered = inputA = inputB = false;
    }

    @Override void doStep() {
        conductance(VCC, VCC2, 1 / BOND_OHMS);
        conductance(GND, GND2, 1 / BOND_OHMS);
        conductance(VCC, GND, 1 / QUIESCENT_OHMS);
        conductance(IA, GND, 1 / INPUT_OHMS);
        conductance(IB, GND, 1 / INPUT_OHMS);
        conductance(OA, VCC, toSupply(true));
        conductance(OA, GND, toGround(true));
        conductance(OB, VCC, toSupply(false));
        conductance(OB, GND, toGround(false));
    }

    @Override void solverStepAccepted() {
        double supply = volts[VCC] - volts[GND];
        powered = supply >= MINIMUM_VOLTS && supply <= MAXIMUM_VOLTS;
        double a = volts[IA] - volts[GND], b = volts[IB] - volts[GND];
        if (a > 2) inputA = true;
        else if (a < .8) inputA = false;
        if (b > 2) inputB = true;
        else if (b < .8) inputB = false;
    }

    @Override double getCurrentIntoNode(int n) {
        double quiescent = (volts[VCC] - volts[GND]) / QUIESCENT_OHMS;
        double fromA = (volts[IA] - volts[GND]) / INPUT_OHMS, fromB = (volts[IB] - volts[GND]) / INPUT_OHMS;
        double sourceA = (volts[VCC] - volts[OA]) * toSupply(true);
        double sinkA = (volts[OA] - volts[GND]) * toGround(true);
        double sourceB = (volts[VCC] - volts[OB]) * toSupply(false);
        double sinkB = (volts[OB] - volts[GND]) * toGround(false);
        double supplyLink = (volts[VCC2] - volts[VCC]) / BOND_OHMS;
        double groundLink = (volts[GND2] - volts[GND]) / BOND_OHMS;
        if (n == VCC) return supplyLink - quiescent - sourceA - sourceB;
        if (n == VCC2) return -supplyLink;
        if (n == GND) return groundLink + quiescent + fromA + fromB + sinkA + sinkB;
        if (n == GND2) return -groundLink;
        if (n == IA) return -fromA;
        if (n == IB) return -fromB;
        if (n == OA) return sourceA - sinkA;
        return sourceB - sinkB;
    }

    @Override void getInfo(String[] arr) {
        arr[0] = "motor driver";
        arr[1] = inputA == inputB ? "stopped" : inputA ? "forward" : "reverse";
    }
}
