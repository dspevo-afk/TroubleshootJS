package com.lushprojects.circuitjs1.client;

/**
 * E10 set-reset latch on a DIP-8 adapter: S, R, NC, GND, Q, NQ, NC, VCC. S high
 * stores one and R high stores zero; R wins when both are high; neither holds. It
 * powers up at zero.
 */
final class SrLatchElm extends SequentialChipElm {
    static final int DUMP_TYPE = 431;
    static final String[] PINS = { "S", "R", "NC1", "GND", "Q", "NQ", "NC2", "VCC" };

    SrLatchElm(int x, int y) { super(x, y, 8, 7, 3, new int[] { 4, 5 }, new int[] { 0, 1 }); }

    @Override String model() { return "SR_LATCH"; }
    @Override int getDumpType() { return DUMP_TYPE; }
    @Override int outputCount() { return 2; }

    @Override int next(int state, boolean powerWasOn) {
        if (high(1)) return 0;
        return high(0) ? 1 : state;
    }

    @Override int outputLevels(int state) { return state != 0 ? 1 : 2; }
}
