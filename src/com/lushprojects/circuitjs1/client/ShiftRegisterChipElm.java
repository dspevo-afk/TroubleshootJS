package com.lushprojects.circuitjs1.client;

/**
 * E10 eight-bit serial-in shift register of the 74HC164 kind, DIP-14: A, B, QA, QB,
 * QC, QD, GND, CLK, NCLR, QE, QF, QG, QH, VCC. On a rising clock edge every bit moves
 * one place toward QH and QA takes A and B both high. NCLR low clears it.
 */
final class ShiftRegisterChipElm extends SequentialChipElm {
    static final int DUMP_TYPE = 433;
    static final String[] PINS = { "A", "B", "QA", "QB", "QC", "QD", "GND", "CLK", "NCLR", "QE",
        "QF", "QG", "QH", "VCC" };

    private boolean clockWasHigh;

    ShiftRegisterChipElm(int x, int y) {
        super(x, y, 14, 13, 6, new int[] { 2, 3, 4, 5, 9, 10, 11, 12 }, new int[] { 0, 1, 7, 8 });
    }

    @Override String model() { return "HC164"; }
    @Override int getDumpType() { return DUMP_TYPE; }
    @Override int outputCount() { return 8; }

    @Override void reset() {
        super.reset();
        clockWasHigh = false;
    }

    @Override int next(int state, boolean powerWasOn) {
        boolean clock = high(7), edge = powerWasOn && clock && !clockWasHigh;
        clockWasHigh = clock;
        if (!high(8)) return 0;
        return edge ? (state << 1 | (high(0) && high(1) ? 1 : 0)) & 0xff : state;
    }

    @Override int outputLevels(int state) { return state; }
}
