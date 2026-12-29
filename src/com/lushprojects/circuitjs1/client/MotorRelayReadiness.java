package com.lushprojects.circuitjs1.client;

/**
 * Stored-energy guard for a board with relay coils: the meter and part service
 * wait until every fitted coil's current has died away through its flyback diode.
 */
final class MotorRelayReadiness implements ActiveMeasurementReadinessCapability,
        ActiveMeasurementSettlingCapability, PhysicalBoardInstallationProvider {
    static final String ID = "MOTOR_RELAY_READINESS";
    static final double DISCHARGED_AMPS = 1e-5;
    /** Many coil time constants, so both sampling and source removal see a settled coil. */
    private static final double SETTLE_SECONDS = .025;
    private final ServiceRelayElm[] original;
    private CirSim sim;
    private GeneratedBoardInstance owner;

    MotorRelayReadiness(ServiceRelayElm... original) { this.original = original; }

    public String getCapabilityId() { return ID; }

    public PhysicalSlotMutationProvider install(CirSim sim, GeneratedBoardInstance owner,
            BoardModificationController modifications, double initialSimulationTime) {
        this.sim = sim;
        this.owner = owner;
        return null;
    }

    static boolean isDischarged(GeneratedBoardInstance owner) {
        for (CircuitElm element : owner.getSimulationElements())
            if (element instanceof ServiceRelayElm &&
                    Math.abs(((ServiceRelayElm) element).coilCurrent) > DISCHARGED_AMPS)
                return false;
        return true;
    }

    public ActiveMeasurementReadiness getActiveMeasurementReadiness(CircuitPostMeasurementEndpoint red,
            CircuitPostMeasurementEndpoint black, BoardPowerState power, boolean electricallyUnpowered) {
        if (power != BoardPowerState.UNPOWERED || !electricallyUnpowered)
            return ActiveMeasurementReadiness.POWER_OFF;
        if (sim == null || sim.getGeneratedBoardInstance() != owner)
            return ActiveMeasurementReadiness.UNKNOWN;
        return isDischarged(owner) ? ActiveMeasurementReadiness.READY : ActiveMeasurementReadiness.DISCHARGE;
    }

    public void settleMeasurement(CirSim selected, GeneratedBoardInstance instance, boolean stimulusInstalled) {
        if (sim != selected || owner != instance)
            throw new IllegalStateException("Relay settling requires its own board");
        // The meter energizes a coil it measures; let that die away, never reset it.
        sim.solverExecutor.advanceFor(SETTLE_SECONDS);
    }
}
