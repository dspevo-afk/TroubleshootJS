package com.lushprojects.circuitjs1.client;

/**
 * What the E12 boards' shared validators ask of a board: a player-operable sweep
 * that is either healthy or shows a customer symptom, and the wiring it relies on.
 */
interface SweptFamilyState extends GeneratedBoardFamilyState, GeneratedActiveInputOperations {
    boolean sweepHealthy(CirSim sim, GeneratedBoardInstance instance);
    boolean sweepShows(CirSim sim, GeneratedBoardInstance instance, GeneratedObservedBehavior behavior);
    /** The inputs that put the board where the customer sees the complaint. */
    void present(CirSim sim, GeneratedBoardInstance instance, GeneratedObservedBehavior behavior);
}

/** Healthy board: the declared pads are on their nets and the powered sweep passes. */
final class SweptBoardValidator implements GeneratedBoardValidator {
    private final String[] wiring;

    SweptBoardValidator(String... wiring) { this.wiring = wiring; }

    public void verify(GeneratedBoardInstance instance, BoardPowerState powerState) {
        for (int i = 0; i < wiring.length; i += 2) {
            BoardPad pad = instance.getBoard().getPad(wiring[i]);
            if (pad == null || !wiring[i + 1].equals(pad.getNetId()))
                throw new IllegalStateException("Board topology mismatch at " + wiring[i]);
        }
        if (powerState == BoardPowerState.POWERED &&
                !((SweptFamilyState) instance.getFamilyState()).sweepHealthy(CircuitElm.sim, instance))
            throw new IllegalStateException("Healthy board does not do its job: " +
                instance.getCircuitFamilyId());
    }
}

/** The applied fault must change what the sweep shows. */
final class SweptFaultValidator implements GeneratedFaultValidator {
    public void verify(GeneratedBoardInstance instance, BoardModificationController modifications,
            BoardPowerState powerState) {
        if (powerState != BoardPowerState.POWERED || instance.getFaultBinding() == null ||
                !instance.getFaultBinding().isApplied() || modifications == null ||
                !modifications.isFullyRestored())
            throw new IllegalStateException("Fault validation requires a powered, untouched board");
        if (((SweptFamilyState) instance.getFamilyState()).sweepHealthy(CircuitElm.sim, instance))
            throw new IllegalStateException("Admitted fault has no symptom: " +
                instance.getCircuitFamilyId());
    }
}

/** Repaired means everything is fitted and the sweep passes, whichever parts it took. */
final class SweptRepairValidator implements GeneratedRepairValidator {
    public GeneratedRepairStatus getRepairStatus(GeneratedBoardInstance instance,
            BoardModificationController modifications, BoardPowerState powerState,
            boolean activeMeasurementOverlay) {
        if (powerState != BoardPowerState.POWERED || activeMeasurementOverlay ||
                modifications == null || !modifications.isFullyRestored())
            return GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
        for (String id : instance.getBoard().getComponentIds())
            if (!id.startsWith("J") && !modifications.isComponentInstalled(id))
                return GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
        return ((SweptFamilyState) instance.getFamilyState()).sweepHealthy(CircuitElm.sim, instance) ?
            GeneratedRepairStatus.CORRECTLY_RESTORED : GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
    }

    public boolean isFunctionallyRepaired(GeneratedBoardInstance instance,
            BoardModificationController modifications, BoardPowerState powerState,
            boolean activeMeasurementOverlay) {
        return getRepairStatus(instance, modifications, powerState, activeMeasurementOverlay) ==
            GeneratedRepairStatus.CORRECTLY_RESTORED;
    }
}

/** A complaint fits when the public sweep shows it; the fault identity is never read. */
final class SweptScenarioCompatibility
        implements GeneratedScenarioCompatibility<GeneratedObservedBehavior>,
        GeneratedScenarioPresentation<GeneratedObservedBehavior> {
    public boolean matches(GeneratedBoardInstance instance, BoardModificationController modifications,
            BoardPowerState powerState, GeneratedObservedBehavior observedBehavior) {
        return powerState == BoardPowerState.POWERED &&
            instance.getFamilyState() instanceof SweptFamilyState &&
            ((SweptFamilyState) instance.getFamilyState())
                .sweepShows(CircuitElm.sim, instance, observedBehavior);
    }

    public void present(CirSim sim, GeneratedBoardInstance instance,
            GeneratedObservedBehavior observedBehavior) {
        ((SweptFamilyState) instance.getFamilyState()).present(sim, instance, observedBehavior);
    }
}
