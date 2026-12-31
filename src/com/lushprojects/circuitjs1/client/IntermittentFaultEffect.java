package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** X01: the defect stays with the part it is in, so replacing that part removes it. */
final class IntermittentFaultEffect implements GeneratedFaultEffect {
    private final CircuitElm part;
    private final GeneratedFaultType type;
    private boolean applied;

    IntermittentFaultEffect(CircuitElm part, GeneratedFaultType type) {
        boolean relay = part instanceof ServiceRelayElm &&
            (type == GeneratedFaultType.RELAY_COIL_DROPOUT ||
                type == GeneratedFaultType.RELAY_CONTACT_INTERMITTENT);
        boolean resistor = part instanceof CrackedResistorElm &&
            type == GeneratedFaultType.RESISTOR_INTERMITTENT_OPEN;
        if (!relay && !resistor)
            throw new IllegalArgumentException("Missing intermittent fault target");
        this.part = part;
        this.type = type;
    }

    public void setApplied(boolean value) {
        applied = value;
        if (type == GeneratedFaultType.RESISTOR_INTERMITTENT_OPEN)
            ((CrackedResistorElm) part).cracked = value;
        else ((ServiceRelayElm) part).intermittent = !value ? ServiceRelayElm.SOUND :
            type == GeneratedFaultType.RELAY_COIL_DROPOUT ? ServiceRelayElm.COIL_DROPS_WHEN_WARM :
            ServiceRelayElm.CONTACT_MISSES_ALTERNATE;
    }

    public boolean isApplied() { return applied; }

    public CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backing, int terminal) {
        if (backing != part || terminal < 0 || terminal >= part.getPostCount())
            throw new IllegalArgumentException("Invalid faulted component terminal");
        return new CircuitPostMeasurementEndpoint(part, terminal);
    }

    public Vector<CircuitElm> getPrivateSimulationElements() { return new Vector<CircuitElm>(); }

    public CircuitElm getValueMutationTarget() { return part; }
}
