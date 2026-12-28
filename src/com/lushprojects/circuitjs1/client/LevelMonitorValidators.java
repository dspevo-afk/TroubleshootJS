package com.lushprojects.circuitjs1.client;

/** Healthy board: the declared chip is wired to its supply, sensor and thresholds. */
final class LevelMonitorGeneratedBoardValidator implements GeneratedBoardValidator {
    public void verify(GeneratedBoardInstance instance, BoardPowerState powerState) {
        CircuitElm chip = instance.getComponentBindings().getSingleElement("U1");
        if (!(chip instanceof PoweredDualChipElm) ||
                ((PoweredDualChipElm) chip).getKind() != PoweredDualChipElm.Kind.LM393_COMPARATOR)
            throw new IllegalStateException("Level monitor is missing its comparator");
        String[] expected = { "U1.VCC", "VCC", "U1.GND", "GND", "U1.IN1+", "SENSE", "U1.IN2-", "SENSE",
            "U1.IN1-", "LOW_REF", "U1.IN2+", "HIGH_REF", "U1.OUT1", "LOW_OUT", "U1.OUT2", "HIGH_OUT" };
        for (int i = 0; i < expected.length; i += 2) {
            BoardPad pad = instance.getBoard().getPad(expected[i]);
            if (pad == null || !expected[i + 1].equals(pad.getNetId()))
                throw new IllegalStateException("Level monitor topology mismatch at " + expected[i]);
        }
        if (powerState == BoardPowerState.POWERED &&
                !LevelMonitorFamilyState.of(instance).sweep(CircuitElm.sim, instance).healthy())
            throw new IllegalStateException("Healthy level monitor does not warn correctly");
    }
}

/** The applied fault must change which lamp lights at some sensor level. */
final class LevelMonitorFaultValidator implements GeneratedFaultValidator {
    public void verify(GeneratedBoardInstance instance, BoardModificationController modifications,
            BoardPowerState powerState) {
        if (powerState != BoardPowerState.POWERED || instance.getFaultBinding() == null ||
                !instance.getFaultBinding().isApplied() || modifications == null ||
                !modifications.isFullyRestored())
            throw new IllegalStateException("Level monitor fault validation requires a powered, untouched board");
        if (LevelMonitorFamilyState.of(instance).sweep(CircuitElm.sim, instance).healthy())
            throw new IllegalStateException("Admitted level monitor fault has no symptom");
    }
}

/** Repaired means everything is fitted and all three levels warn correctly. */
final class LevelMonitorRepairValidator implements GeneratedRepairValidator {
    public GeneratedRepairStatus getRepairStatus(GeneratedBoardInstance instance,
            BoardModificationController modifications, BoardPowerState powerState,
            boolean activeMeasurementOverlay) {
        if (powerState != BoardPowerState.POWERED || activeMeasurementOverlay ||
                modifications == null || !modifications.isFullyRestored())
            return GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
        for (String id : instance.getBoard().getComponentIds())
            if (!id.startsWith("J") && !modifications.isComponentInstalled(id))
                return GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
        return LevelMonitorFamilyState.of(instance).sweep(CircuitElm.sim, instance).healthy() ?
            GeneratedRepairStatus.CORRECTLY_RESTORED : GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
    }

    public boolean isFunctionallyRepaired(GeneratedBoardInstance instance,
            BoardModificationController modifications, BoardPowerState powerState,
            boolean activeMeasurementOverlay) {
        return getRepairStatus(instance, modifications, powerState, activeMeasurementOverlay) ==
            GeneratedRepairStatus.CORRECTLY_RESTORED;
    }
}

/** A complaint fits when the public three-level sweep shows it; the fault identity is never read. */
final class LevelMonitorScenarioCompatibility
        implements GeneratedScenarioCompatibility<GeneratedObservedBehavior>,
        GeneratedScenarioPresentation<GeneratedObservedBehavior> {
    public boolean matches(GeneratedBoardInstance instance, BoardModificationController modifications,
            BoardPowerState powerState, GeneratedObservedBehavior observedBehavior) {
        return powerState == BoardPowerState.POWERED &&
            instance.getFamilyState() instanceof LevelMonitorFamilyState &&
            LevelMonitorFamilyState.of(instance).sweep(CircuitElm.sim, instance).shows(observedBehavior);
    }

    public void present(CirSim sim, GeneratedBoardInstance instance,
            GeneratedObservedBehavior observedBehavior) {
        instance.invokeOperation(GeneratedBoardOperationIds.SENSOR_CONDITION_MID, sim);
    }
}
