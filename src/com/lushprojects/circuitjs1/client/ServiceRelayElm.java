package com.lushprojects.circuitjs1.client;

/** One inherited RL coil, mechanically coupled but electrically isolated SPDT contacts. */
final class ServiceRelayElm extends RelayElm {
    /** X01: intermittent defects that only show while the relay is being driven. */
    static final int SOUND = 0, COIL_DROPS_WHEN_WARM = 1, CONTACT_MISSES_ALTERNATE = 2;
    /** Solver seconds energized before a warm coil opens, and de-energized before it recovers. */
    static final double WARM_SECONDS = .9, COOL_SECONDS = .2;
    /** A failed warm winding: too resistive to hold the relay, still a path for its node. */
    private static final double DROPPED_OHMS = 1e5;
    boolean contactOpen;
    /** X02: the winding burned out from overvoltage. Set only by the part stress owner. */
    boolean coilBurned;
    int intermittent;
    private double ncCurrent, noCurrent, warm, cold;
    private boolean energized;
    private int operations;
    ServiceRelayElm(int x,int y) { super(x,y); }
    ServiceRelayElm(int x,int y,int x2,int y2,int flags,StringTokenizer st) {
        super(x,y,x2,y2,flags,st);
        String state = st.nextToken();
        if (!"true".equals(state) && !"false".equals(state))
            throw new IllegalArgumentException("Invalid relay contact state");
        contactOpen = "true".equals(state);
        if (st.hasMoreTokens()) intermittent = Integer.parseInt(st.nextToken());
        if (intermittent < SOUND || intermittent > CONTACT_MISSES_ALTERNATE)
            throw new IllegalArgumentException("Unsupported relay defect");
        if (poleCount != 1) throw new IllegalArgumentException("Only one relay pole is qualified");
        if (!LowVoltageSourceModel.finite(coilCurrent) || inductance != .2 || r_on != .2 || r_off != 1e9 ||
                (coilR != 125 && coilR != 720 && coilR != 1e9) ||
                (onCurrent != .65*5/125 && onCurrent != .65*12/720))
            throw new IllegalArgumentException("Unsupported relay model parameters");
    }
    int getDumpType() { return 452; }
    String dump() {
        return super.dump() + " " + contactOpen +
            (intermittent == SOUND ? "" : " " + intermittent);
    }
    /** A coil that can open while running is stamped step by step instead of once. */
    void stamp() {
        if (!coilChangesByStep()) { super.stamp(); return; }
        ind.stamp(nodes[nCoil1], nodes[nCoil3]);
        sim.stampNonLinear(nodes[nCoil3]);
        sim.stampNonLinear(nodes[nCoil2]);
        for (int i = 0; i != poleCount*3; i++) sim.stampNonLinear(nodes[nSwitch0+i]);
    }
    void doStep() {
        ind.doStep(volts[nCoil1]-volts[nCoil3]);
        if (coilChangesByStep())
            sim.stampResistor(nodes[nCoil3], nodes[nCoil2], isCoilDropped() ? DROPPED_OHMS : coilR);
        sim.stampResistor(nodes[0],nodes[1],i_position==0?r_on:r_off);
        sim.stampResistor(nodes[0],nodes[2],noResistance());
    }
    void stepFinished() {
        super.stepFinished();
        // Driven means at least half the coil's own rating is across its pins.
        boolean driven = Math.abs(volts[nCoil1]-volts[nCoil2]) > (coilR == 720 ? 6 : 2.5);
        if (driven) {
            if (!energized) operations++;
            warm += sim.timeStep;
            cold = 0;
        } else {
            cold += sim.timeStep;
            if (cold >= COOL_SECONDS) warm = 0;
        }
        energized = driven;
    }
    void reset() {
        super.reset();
        warm = cold = 0;
        operations = 0;
        energized = false;
    }
    boolean isCoilDropped() {
        return coilBurned || intermittent == COIL_DROPS_WHEN_WARM && warm >= WARM_SECONDS;
    }
    private boolean coilChangesByStep() {
        return coilBurned || intermittent == COIL_DROPS_WHEN_WARM;
    }
    double coilVolts() { return Math.abs(volts[nCoil1]-volts[nCoil2]); }
    private boolean contactMissing() {
        return intermittent == CONTACT_MISSES_ALTERNATE && operations > 0 && operations % 2 == 0;
    }
    private double noResistance() {
        return !contactOpen && !contactMissing() && i_position==1?r_on:r_off;
    }
    void calculateCurrent() {
        coilCurrent = ind.calculateCurrent(volts[nCoil1]-volts[nCoil3]);
        ncCurrent = (volts[0]-volts[1])/(i_position==0?r_on:r_off);
        noCurrent = (volts[0]-volts[2])/noResistance();
        switchCurrent[0] = ncCurrent + noCurrent;
    }
    double getCurrentIntoNode(int n) {
        switch(n) {
        case 0: return -ncCurrent-noCurrent;
        case 1: return ncCurrent;
        case 2: return noCurrent;
        case 3: return -coilCurrent;
        case 4: return coilCurrent;
        default: return 0;
        }
    }
}
