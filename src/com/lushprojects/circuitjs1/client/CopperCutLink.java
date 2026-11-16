package com.lushprojects.circuitjs1.client;

/**
 * E08: the solver realization of a cuttable trace. A family declares, for a board net, the
 * series switch that carries that net's copper between two pads. Cutting the net's copper opens
 * the switch; restoring it closes the switch again. Nets without a link cannot be cut.
 */
final class CopperCutLink {
    private final String netId;
    private final SwitchElm cutSwitch;
    private final String firstPadId, secondPadId;

    CopperCutLink(String netId, SwitchElm cutSwitch, String firstPadId, String secondPadId) {
        if (netId == null || netId.length() == 0 || cutSwitch == null || firstPadId == null ||
                secondPadId == null || firstPadId.equals(secondPadId))
            throw new IllegalArgumentException("A copper cut link needs a net, a switch and two distinct pads");
        this.netId = netId; this.cutSwitch = cutSwitch;
        this.firstPadId = firstPadId; this.secondPadId = secondPadId;
    }

    String getNetId() { return netId; }
    SwitchElm getSwitch() { return cutSwitch; }
    String getFirstPadId() { return firstPadId; }
    String getSecondPadId() { return secondPadId; }
    boolean isOpen() { return cutSwitch.position == 1; }
    void setOpen(boolean open) { if (isOpen() != open) cutSwitch.toggle(); }
}
