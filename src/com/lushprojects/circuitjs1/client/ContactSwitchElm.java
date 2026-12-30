package com.lushprojects.circuitjs1.client;

/**
 * A switch whose closed contact has a little resistance. CircuitJS treats an ideal closed switch
 * as bare wire and refuses two of them side by side as a loop it cannot solve.
 */
final class ContactSwitchElm extends SwitchElm {
    private static final double CONTACT_OHMS = .05;

    ContactSwitchElm(int x, int y) { super(x, y); }

    @Override boolean isWire() { return false; }
    @Override int getVoltageSourceCount() { return 0; }

    @Override void stamp() {
        if (position == 0) sim.stampResistor(nodes[0], nodes[1], CONTACT_OHMS);
    }

    @Override void calculateCurrent() {
        current = position == 0 ? (volts[0] - volts[1]) / CONTACT_OHMS : 0;
    }
}
