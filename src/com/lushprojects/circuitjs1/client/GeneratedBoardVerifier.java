package com.lushprojects.circuitjs1.client;

import java.util.Vector;

class GeneratedBoardVerifier {
    private static final double NET_TOLERANCE = .001;

    static void verify(GeneratedBoardInstance instance, BoardPowerState powerState,
            BoardModificationController modifications, Vector<CircuitElm> activeElements,
            boolean verifyHealthyFamily) {
        TroubleshootBoard board = instance.getBoard();
        BoardSimulationBindings bindings = instance.getSimulationBindings();
        instance.getComponentBindings().validateElementsAreOwnedBy(instance.getSimulationElements());
        instance.getExternalPowerBindings().validateElementsAreOwnedBy(instance.getSimulationElements());
        if (modifications != null)
            modifications.verifyStructuralState();
        for (CircuitElm element : instance.getSimulationElements()) {
            if (!activeElements.contains(element) &&
                    !instance.getConnectionBindings().isConnectionElement(element) &&
                    !instance.isJumperWire(element) &&
                    !instance.getPhysicalBoardRuntime().isDisconnectedDockingAttachment(element))
                throw new IllegalStateException("Undeclared generated element missing from graph");
        }
        for (String padId : board.getPadIds()) {
            CircuitMeasurementEndpoint endpoint = bindings.getEndpoint(padId);
            if (endpoint == null)
                throw new IllegalStateException("Missing simulation binding for board pad: " + padId);
            verifyEndpointIsOwned(endpoint, activeElements, padId);
        }
        for (String netId : board.getNetIds()) {
            // A cracked trace splits its net electrically while the copper graph still joins the
            // pads, so the two sides may legitimately read different voltages until bridged.
            if (isCrackedNet(instance, board, netId) || isSplitByCopper(instance, board, netId)) continue;
            verifyNetVoltage(bindings.getEndpointsForNet(netId), board.getNet(netId).getPadIds(),
                netId);
        }
        if (verifyHealthyFamily && instance.getBehaviorContract() != null &&
            (modifications == null || modifications.isFullyRestored()))
            instance.getBehaviorContract().verifyHealthy(instance, powerState);
    }

    /** A cut (without a bypassing jumper) leaves a net's pads on separate islands. */
    private static boolean isSplitByCopper(GeneratedBoardInstance instance, TroubleshootBoard board,
            String netId) {
        PcbConductorGraph.Snapshot copper = instance.getCurrentConductorSnapshot();
        if (copper == null || copper.getCutEdgeIds().isEmpty()) return false;
        Vector<String> pads = board.getNet(netId).getPadIds();
        for (int i = 1; i < pads.size(); i++)
            if (!copper.padsConnected(pads.get(0), pads.get(i))) return true;
        return false;
    }

    private static boolean isCrackedNet(GeneratedBoardInstance instance, TroubleshootBoard board,
            String netId) {
        GeneratedFaultBinding fault = instance.getFaultBinding();
        if (fault == null || !fault.isApplied() ||
                !(fault.getEffect() instanceof TraceCrackFaultEffect)) return false;
        TraceCrackFaultEffect crack = (TraceCrackFaultEffect) fault.getEffect();
        return board.getPad(crack.getFirstPadId()) != null &&
            netId.equals(board.getPad(crack.getFirstPadId()).getNetId());
    }

    private static void verifyNetVoltage(Vector<CircuitMeasurementEndpoint> endpoints,
            Vector<String> padIds, String netId) {
        if (endpoints.isEmpty())
            throw new IllegalStateException("Missing endpoints for board net: " + netId);
        double referenceVoltage = getVoltage(endpoints.firstElement());
        if (!isFinite(referenceVoltage))
            throw new IllegalStateException("Non-finite voltage on board net: " + netId);
        for (int index = 0; index < endpoints.size(); index++) {
            double voltage = getVoltage(endpoints.get(index));
            if (!isFinite(voltage))
                throw new IllegalStateException("Non-finite voltage on board net: " + netId);
            if (Math.abs(voltage - referenceVoltage) > NET_TOLERANCE)
                throw new IllegalStateException("Inconsistent voltage on board net: " + netId +
                    " reference=" + referenceVoltage + " actual=" + voltage + " pad=" +
                    (index < padIds.size() ? padIds.get(index) : "unknown"));
        }
    }

    private static double getVoltage(CircuitMeasurementEndpoint endpoint) {
        if (!(endpoint instanceof CircuitPostMeasurementEndpoint))
            throw new IllegalStateException("Unsupported generated measurement endpoint");
        CircuitPostMeasurementEndpoint circuitPost =
            (CircuitPostMeasurementEndpoint) endpoint;
        return circuitPost.getElement().getPostVoltage(circuitPost.getPostIndex());
    }

    private static boolean isFinite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }

    private static void verifyEndpointIsOwned(CircuitMeasurementEndpoint endpoint,
            Vector<CircuitElm> simulationElements, String padId) {
        if (!(endpoint instanceof CircuitPostMeasurementEndpoint))
            throw new IllegalStateException("Unsupported generated measurement endpoint: " + padId);
        CircuitPostMeasurementEndpoint circuitPost =
            (CircuitPostMeasurementEndpoint) endpoint;
        CircuitElm element = circuitPost.getElement();
        if (!simulationElements.contains(element))
            throw new IllegalStateException("Pad binding is not owned by generated board: " + padId);
        if (circuitPost.getPostIndex() < 0 || circuitPost.getPostIndex() >= element.getPostCount())
            throw new IllegalStateException("Pad binding has an invalid post index: " + padId);
    }
}
