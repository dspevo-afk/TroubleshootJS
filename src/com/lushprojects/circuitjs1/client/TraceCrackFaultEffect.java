package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * E08: a hairline crack in one board trace. The solver effect is an open series switch at the
 * place the copper joins its two pads; the physical copper graph is deliberately unchanged
 * because the crack is finer than any modeled edge. The fault owns no part: the player finds it
 * by measuring and clears it by soldering a jumper between the two pads the crack separates.
 */
final class TraceCrackFaultEffect implements GeneratedFaultEffect {
    private final SwitchElm switchElement;
    private final String firstPadId, secondPadId;

    TraceCrackFaultEffect(SwitchElm switchElement, String firstPadId, String secondPadId) {
        if (switchElement == null || firstPadId == null || secondPadId == null ||
                firstPadId.equals(secondPadId))
            throw new IllegalArgumentException("A trace crack needs its switch and two distinct pads");
        this.switchElement = switchElement;
        this.firstPadId = firstPadId;
        this.secondPadId = secondPadId;
    }

    public void setApplied(boolean applied) {
        boolean open = switchElement.position == 1;
        if (open != applied) switchElement.toggle();
    }

    public boolean isApplied() { return switchElement.position == 1; }

    public CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backingElement, int terminal) {
        throw new IllegalArgumentException("A trace crack has no component terminals");
    }

    public Vector<CircuitElm> getPrivateSimulationElements() {
        Vector<CircuitElm> result = new Vector<CircuitElm>();
        result.add(switchElement);
        return result;
    }

    public CircuitElm getValueMutationTarget() { return null; }

    /** The two pads a jumper must join to bypass this crack. */
    String getFirstPadId() { return firstPadId; }
    String getSecondPadId() { return secondPadId; }
    SwitchElm getSwitch() { return switchElement; }
}
