package com.lushprojects.circuitjs1.client;

/** Healthy board: the declared flip-flop is wired to toggle and follows both buttons. */
final class ToggleLightGeneratedBoardValidator implements GeneratedBoardValidator {
    public void verify(GeneratedBoardInstance instance, BoardPowerState powerState) {
        CircuitElm chip = instance.getComponentBindings().getSingleElement("U1");
        if (!(chip instanceof PoweredDualChipElm) ||
                ((PoweredDualChipElm) chip).getKind() != PoweredDualChipElm.Kind.LVC1G74_FLIPFLOP)
            throw new IllegalStateException("Light board is missing its flip-flop");
        String[] expected = { "U1.VCC", "VCC", "U1.GND", "GND", "U1.CLK", "CLOCK", "U1.D", "TOGGLE",
            "U1.NQ", "TOGGLE", "U1.Q", "Q", "U1.NRST", "RESET_N", "U1.NSET", "VCC" };
        for (int i = 0; i < expected.length; i += 2) {
            BoardPad pad = instance.getBoard().getPad(expected[i]);
            if (pad == null || !expected[i + 1].equals(pad.getNetId()))
                throw new IllegalStateException("Light board topology mismatch at " + expected[i]);
        }
        if (powerState == BoardPowerState.POWERED &&
                !ToggleLightFamilyState.of(instance).sweep(CircuitElm.sim, instance).healthy())
            throw new IllegalStateException("Healthy light board does not follow its buttons");
    }
}

/** The applied fault must change what the lamps do when the buttons are pressed. */
final class ToggleLightFaultValidator implements GeneratedFaultValidator {
    public void verify(GeneratedBoardInstance instance, BoardModificationController modifications,
            BoardPowerState powerState) {
        if (powerState != BoardPowerState.POWERED || instance.getFaultBinding() == null ||
                !instance.getFaultBinding().isApplied() || modifications == null ||
                !modifications.isFullyRestored())
            throw new IllegalStateException("Light board fault validation requires a powered, untouched board");
        if (ToggleLightFamilyState.of(instance).sweep(CircuitElm.sim, instance).healthy())
            throw new IllegalStateException("Admitted light board fault has no symptom");
    }
}

/** Repaired means everything is fitted and the light toggles and resets. */
final class ToggleLightRepairValidator implements GeneratedRepairValidator {
    public GeneratedRepairStatus getRepairStatus(GeneratedBoardInstance instance,
            BoardModificationController modifications, BoardPowerState powerState,
            boolean activeMeasurementOverlay) {
        if (powerState != BoardPowerState.POWERED || activeMeasurementOverlay ||
                modifications == null || !modifications.isFullyRestored())
            return GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
        for (String id : instance.getBoard().getComponentIds())
            if (!id.startsWith("J") && !modifications.isComponentInstalled(id))
                return GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
        return ToggleLightFamilyState.of(instance).sweep(CircuitElm.sim, instance).healthy() ?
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
final class ToggleLightScenarioCompatibility
        implements GeneratedScenarioCompatibility<GeneratedObservedBehavior>,
        GeneratedScenarioPresentation<GeneratedObservedBehavior> {
    public boolean matches(GeneratedBoardInstance instance, BoardModificationController modifications,
            BoardPowerState powerState, GeneratedObservedBehavior observedBehavior) {
        return powerState == BoardPowerState.POWERED &&
            instance.getFamilyState() instanceof ToggleLightFamilyState &&
            ToggleLightFamilyState.of(instance).sweep(CircuitElm.sim, instance).shows(observedBehavior);
    }

    public void present(CirSim sim, GeneratedBoardInstance instance,
            GeneratedObservedBehavior observedBehavior) {
        instance.invokeOperation(GeneratedBoardOperationIds.RESET_BUTTON_PRESS, sim);
    }
}
