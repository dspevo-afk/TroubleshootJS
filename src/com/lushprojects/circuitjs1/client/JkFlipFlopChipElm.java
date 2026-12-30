package com.lushprojects.circuitjs1.client;

/**
 * E10 JK flip-flop on a DIP-8 adapter: CLK, J, K, GND, Q, NQ, NRST, VCC. On a rising
 * clock edge J alone sets, K alone clears, both toggle and neither holds. NRST low
 * clears it whatever the clock does.
 */
final class JkFlipFlopChipElm extends SequentialChipElm {
    static final int DUMP_TYPE = 432;
    static final String[] PINS = { "CLK", "J", "K", "GND", "Q", "NQ", "NRST", "VCC" };

    private boolean clockWasHigh;

    JkFlipFlopChipElm(int x, int y) { super(x, y, 8, 7, 3, new int[] { 4, 5 }, new int[] { 0, 1, 2, 6 }); }

    @Override String model() { return "JK_FLIPFLOP"; }
    @Override int getDumpType() { return DUMP_TYPE; }
    @Override int outputCount() { return 2; }

    @Override void reset() {
        super.reset();
        clockWasHigh = false;
    }

    @Override int next(int state, boolean powerWasOn) {
        boolean clock = high(0), edge = powerWasOn && clock && !clockWasHigh;
        clockWasHigh = clock;
        if (!high(6)) return 0;
        if (!edge) return state;
        boolean set = high(1), clear = high(2);
        if (set && clear) return state ^ 1;
        return set ? 1 : clear ? 0 : state;
    }

    @Override int outputLevels(int state) { return state != 0 ? 1 : 2; }
}
