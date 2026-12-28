package com.lushprojects.circuitjs1.client;

/** Healthy board: the declared counter is wired to count presses and follows both buttons. */
final class ButtonCounterGeneratedBoardValidator implements GeneratedBoardValidator {
    public void verify(GeneratedBoardInstance instance, BoardPowerState powerState) {
        CircuitElm chip = instance.getComponentBindings().getSingleElement("U1");
        if (!(chip instanceof PoweredDualChipElm) ||
                ((PoweredDualChipElm) chip).getKind() != PoweredDualChipElm.Kind.HC393_COUNTER)
            throw new IllegalStateException("Counter board is missing its counter");
        String[] expected = { "U1.VCC", "VCC", "U1.GND", "GND", "U1.1CP", "CLOCK", "U1.1MR", "RESET",
            "U1.1Q0", "Q0", "U1.1Q1", "Q1", "U1.2CP", "GND", "U1.2MR", "GND" };
        for (int i = 0; i < expected.length; i += 2) {
            BoardPad pad = instance.getBoard().getPad(expected[i]);
            if (pad == null || !expected[i + 1].equals(pad.getNetId()))
                throw new IllegalStateException("Counter board topology mismatch at " + expected[i]);
        }
        if (powerState == BoardPowerState.POWERED &&
                !ButtonCounterFamilyState.of(instance).sweep(CircuitElm.sim, instance).healthy())
            throw new IllegalStateException("Healthy counter board does not count its presses");
    }
}

/** The applied fault must change what the lamps do when the buttons are pressed. */
final class ButtonCounterFaultValidator implements GeneratedFaultValidator {
    public void verify(GeneratedBoardInstance instance, BoardModificationController modifications,
            BoardPowerState powerState) {
        if (powerState != BoardPowerState.POWERED || instance.getFaultBinding() == null ||
                !instance.getFaultBinding().isApplied() || modifications == null ||
                !modifications.isFullyRestored())
            throw new IllegalStateException("Counter board fault validation requires a powered, untouched board");
        if (ButtonCounterFamilyState.of(instance).sweep(CircuitElm.sim, instance).healthy())
            throw new IllegalStateException("Admitted counter board fault has no symptom");
    }
}

/** Repaired means everything is fitted and the board counts and resets. */
final class ButtonCounterRepairValidator implements GeneratedRepairValidator {
    public GeneratedRepairStatus getRepairStatus(GeneratedBoardInstance instance,
            BoardModificationController modifications, BoardPowerState powerState,
            boolean activeMeasurementOverlay) {
        if (powerState != BoardPowerState.POWERED || activeMeasurementOverlay ||
                modifications == null || !modifications.isFullyRestored())
            return GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
        for (String id : instance.getBoard().getComponentIds())
            if (!id.startsWith("J") && !modifications.isComponentInstalled(id))
                return GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
        return ButtonCounterFamilyState.of(instance).sweep(CircuitElm.sim, instance).healthy() ?
            GeneratedRepairStatus.CORRECTLY_RESTORED : GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
    }

    public boolean isFunctionallyRepaired(GeneratedBoardInstance instance,
            BoardModificationController modifications, BoardPowerState powerState,
            boolean activeMeasurementOverlay) {
        return getRepairStatus(instance, modifications, powerState, activeMeasurementOverlay) ==
            GeneratedRepairStatus.CORRECTLY_RESTORED;
    }
}

/** A complaint fits when the public button sweep shows it; the fault identity is never read. */
final class ButtonCounterScenarioCompatibility
        implements GeneratedScenarioCompatibility<GeneratedObservedBehavior>,
        GeneratedScenarioPresentation<GeneratedObservedBehavior> {
    public boolean matches(GeneratedBoardInstance instance, BoardModificationController modifications,
            BoardPowerState powerState, GeneratedObservedBehavior observedBehavior) {
        return powerState == BoardPowerState.POWERED &&
            instance.getFamilyState() instanceof ButtonCounterFamilyState &&
            ButtonCounterFamilyState.of(instance).sweep(CircuitElm.sim, instance).shows(observedBehavior);
    }

    public void present(CirSim sim, GeneratedBoardInstance instance,
            GeneratedObservedBehavior observedBehavior) {
        instance.invokeOperation(GeneratedBoardOperationIds.RESET_BUTTON_PRESS, sim);
    }
}
