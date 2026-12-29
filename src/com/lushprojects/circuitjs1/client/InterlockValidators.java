package com.lushprojects.circuitjs1.client;

/** Healthy board: the declared chip is wired to its supply, switches and lamps. */
final class InterlockGeneratedBoardValidator implements GeneratedBoardValidator {
    public void verify(GeneratedBoardInstance instance, BoardPowerState powerState) {
        CircuitElm chip = instance.getComponentBindings().getSingleElement("U1");
        if (!(chip instanceof PoweredDualChipElm) ||
                ((PoweredDualChipElm) chip).getKind() != PoweredDualChipElm.Kind.HC2G00_NAND)
            throw new IllegalStateException("Interlock is missing its gate chip");
        String[] expected = { "U1.VCC", "VCC", "U1.GND", "GND", "U1.1A", "DOOR_IN", "U1.1B", "GUARD_IN",
            "U1.1Y", "NOT_READY", "U1.2A", "NOT_READY", "U1.2B", "NOT_READY", "U1.2Y", "READY" };
        for (int i = 0; i < expected.length; i += 2) {
            BoardPad pad = instance.getBoard().getPad(expected[i]);
            if (pad == null || !expected[i + 1].equals(pad.getNetId()))
                throw new IllegalStateException("Interlock topology mismatch at " + expected[i]);
        }
        if (powerState == BoardPowerState.POWERED &&
                !InterlockFamilyState.of(instance).sweep(CircuitElm.sim, instance).healthy())
            throw new IllegalStateException("Healthy interlock does not follow its switches");
    }
}

/** The applied fault must change which lamp lights in some switch position. */
final class InterlockFaultValidator implements GeneratedFaultValidator {
    public void verify(GeneratedBoardInstance instance, BoardModificationController modifications,
            BoardPowerState powerState) {
        if (powerState != BoardPowerState.POWERED || instance.getFaultBinding() == null ||
                !instance.getFaultBinding().isApplied() || modifications == null ||
                !modifications.isFullyRestored())
            throw new IllegalStateException("Interlock fault validation requires a powered, untouched board");
        if (InterlockFamilyState.of(instance).sweep(CircuitElm.sim, instance).healthy())
            throw new IllegalStateException("Admitted interlock fault has no symptom");
    }
}

/** Repaired means everything is fitted and all four switch positions light correctly. */
final class InterlockRepairValidator implements GeneratedRepairValidator {
    public GeneratedRepairStatus getRepairStatus(GeneratedBoardInstance instance,
            BoardModificationController modifications, BoardPowerState powerState,
            boolean activeMeasurementOverlay) {
        if (powerState != BoardPowerState.POWERED || activeMeasurementOverlay ||
                modifications == null || !modifications.isFullyRestored())
            return GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
        for (String id : instance.getBoard().getComponentIds())
            if (!id.startsWith("J") && !modifications.isComponentInstalled(id))
                return GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
        return InterlockFamilyState.of(instance).sweep(CircuitElm.sim, instance).healthy() ?
            GeneratedRepairStatus.CORRECTLY_RESTORED : GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
    }

    public boolean isFunctionallyRepaired(GeneratedBoardInstance instance,
            BoardModificationController modifications, BoardPowerState powerState,
            boolean activeMeasurementOverlay) {
        return getRepairStatus(instance, modifications, powerState, activeMeasurementOverlay) ==
            GeneratedRepairStatus.CORRECTLY_RESTORED;
    }
}

/** A complaint fits when the public four-position sweep shows it; the fault identity is never read. */
final class InterlockScenarioCompatibility
        implements GeneratedScenarioCompatibility<GeneratedObservedBehavior>,
        GeneratedScenarioPresentation<GeneratedObservedBehavior> {
    public boolean matches(GeneratedBoardInstance instance, BoardModificationController modifications,
            BoardPowerState powerState, GeneratedObservedBehavior observedBehavior) {
        return powerState == BoardPowerState.POWERED &&
            instance.getFamilyState() instanceof InterlockFamilyState &&
            InterlockFamilyState.of(instance).sweep(CircuitElm.sim, instance).shows(observedBehavior);
    }

    public void present(CirSim sim, GeneratedBoardInstance instance,
            GeneratedObservedBehavior observedBehavior) {
        // Open the job where the customer sees it: the READY lamp's absence needs both closed.
        boolean closed = observedBehavior == GeneratedObservedBehavior.INTERLOCK_READY_LAMP_DEAD;
        instance.invokeOperation(closed ? GeneratedBoardOperationIds.DOOR_CLOSED :
            GeneratedBoardOperationIds.DOOR_OPEN, sim);
        instance.invokeOperation(closed ? GeneratedBoardOperationIds.GUARD_CLOSED :
            GeneratedBoardOperationIds.GUARD_OPEN, sim);
    }
}
