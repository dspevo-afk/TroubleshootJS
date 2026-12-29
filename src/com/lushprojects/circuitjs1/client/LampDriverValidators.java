package com.lushprojects.circuitjs1.client;

/** Healthy board: the declared driver is wired so each switch works its own lamp. */
final class LampDriverGeneratedBoardValidator implements GeneratedBoardValidator {
    public void verify(GeneratedBoardInstance instance, BoardPowerState powerState) {
        if (!(instance.getComponentBindings().getSingleElement("U1") instanceof DarlingtonArrayElm))
            throw new IllegalStateException("Lamp driver board is missing its driver");
        String[] expected = { "U1.1B", "IN_A", "U1.2B", "IN_B", "U1.1C", "OUT_A", "U1.2C", "OUT_B",
            "U1.E", "GND", "U1.COM", "VCC" };
        for (int i = 0; i < expected.length; i += 2) {
            BoardPad pad = instance.getBoard().getPad(expected[i]);
            if (pad == null || !expected[i + 1].equals(pad.getNetId()))
                throw new IllegalStateException("Lamp driver topology mismatch at " + expected[i]);
        }
        if (powerState == BoardPowerState.POWERED &&
                !LampDriverFamilyState.of(instance).sweep(CircuitElm.sim, instance).healthy())
            throw new IllegalStateException("Healthy lamp driver does not follow its switches");
    }
}

/** The applied fault must change what a lamp does. */
final class LampDriverFaultValidator implements GeneratedFaultValidator {
    public void verify(GeneratedBoardInstance instance, BoardModificationController modifications,
            BoardPowerState powerState) {
        if (powerState != BoardPowerState.POWERED || instance.getFaultBinding() == null ||
                !instance.getFaultBinding().isApplied() || modifications == null ||
                !modifications.isFullyRestored())
            throw new IllegalStateException("Lamp driver fault validation requires a powered, untouched board");
        if (LampDriverFamilyState.of(instance).sweep(CircuitElm.sim, instance).healthy())
            throw new IllegalStateException("Admitted lamp driver fault has no symptom");
    }
}

/** Repaired means everything is fitted and both lamps follow their switches. */
final class LampDriverRepairValidator implements GeneratedRepairValidator {
    public GeneratedRepairStatus getRepairStatus(GeneratedBoardInstance instance,
            BoardModificationController modifications, BoardPowerState powerState,
            boolean activeMeasurementOverlay) {
        if (powerState != BoardPowerState.POWERED || activeMeasurementOverlay ||
                modifications == null || !modifications.isFullyRestored())
            return GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
        for (String id : instance.getBoard().getComponentIds())
            if (!id.startsWith("J") && !modifications.isComponentInstalled(id))
                return GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
        return LampDriverFamilyState.of(instance).sweep(CircuitElm.sim, instance).healthy() ?
            GeneratedRepairStatus.CORRECTLY_RESTORED : GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
    }

    public boolean isFunctionallyRepaired(GeneratedBoardInstance instance,
            BoardModificationController modifications, BoardPowerState powerState,
            boolean activeMeasurementOverlay) {
        return getRepairStatus(instance, modifications, powerState, activeMeasurementOverlay) ==
            GeneratedRepairStatus.CORRECTLY_RESTORED;
    }
}

/** A complaint fits when the public switch sweep shows it; the fault identity is never read. */
final class LampDriverScenarioCompatibility
        implements GeneratedScenarioCompatibility<GeneratedObservedBehavior>,
        GeneratedScenarioPresentation<GeneratedObservedBehavior> {
    public boolean matches(GeneratedBoardInstance instance, BoardModificationController modifications,
            BoardPowerState powerState, GeneratedObservedBehavior observedBehavior) {
        return powerState == BoardPowerState.POWERED &&
            instance.getFamilyState() instanceof LampDriverFamilyState &&
            LampDriverFamilyState.of(instance).sweep(CircuitElm.sim, instance).shows(observedBehavior);
    }

    public void present(CirSim sim, GeneratedBoardInstance instance,
            GeneratedObservedBehavior observedBehavior) {
        instance.invokeOperation(GeneratedBoardOperationIds.SWITCH_A_ON, sim);
        instance.invokeOperation(GeneratedBoardOperationIds.SWITCH_B_ON, sim);
    }
}
