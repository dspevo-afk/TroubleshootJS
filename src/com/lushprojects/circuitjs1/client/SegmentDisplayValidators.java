package com.lushprojects.circuitjs1.client;

/** Healthy board: the declared display is wired to show 1, and 7 with the switch. */
final class SegmentDisplayGeneratedBoardValidator implements GeneratedBoardValidator {
    public void verify(GeneratedBoardInstance instance, BoardPowerState powerState) {
        CircuitElm display = instance.getComponentBindings().getSingleElement("DS1");
        if (!(display instanceof SevenSegmentElm))
            throw new IllegalStateException("Display board is missing its display");
        String common = ((SevenSegmentElm) display).isCommonAnode() ? "VCC" : "GND";
        String[] expected = { "DS1.COM1", common, "DS1.COM2", common, "DS1.A", "SEG_A",
            "DS1.B", "SEG_B", "DS1.C", "SEG_C" };
        for (int i = 0; i < expected.length; i += 2) {
            BoardPad pad = instance.getBoard().getPad(expected[i]);
            if (pad == null || !expected[i + 1].equals(pad.getNetId()))
                throw new IllegalStateException("Display board topology mismatch at " + expected[i]);
        }
        if (powerState == BoardPowerState.POWERED &&
                !SegmentDisplayFamilyState.of(instance).sweep(CircuitElm.sim, instance).healthy())
            throw new IllegalStateException("Healthy display board does not show its digits");
    }
}

/** The applied fault must change what the digit shows. */
final class SegmentDisplayFaultValidator implements GeneratedFaultValidator {
    public void verify(GeneratedBoardInstance instance, BoardModificationController modifications,
            BoardPowerState powerState) {
        if (powerState != BoardPowerState.POWERED || instance.getFaultBinding() == null ||
                !instance.getFaultBinding().isApplied() || modifications == null ||
                !modifications.isFullyRestored())
            throw new IllegalStateException("Display board fault validation requires a powered, untouched board");
        if (SegmentDisplayFamilyState.of(instance).sweep(CircuitElm.sim, instance).healthy())
            throw new IllegalStateException("Admitted display board fault has no symptom");
    }
}

/** Repaired means everything is fitted and both digits read correctly. */
final class SegmentDisplayRepairValidator implements GeneratedRepairValidator {
    public GeneratedRepairStatus getRepairStatus(GeneratedBoardInstance instance,
            BoardModificationController modifications, BoardPowerState powerState,
            boolean activeMeasurementOverlay) {
        if (powerState != BoardPowerState.POWERED || activeMeasurementOverlay ||
                modifications == null || !modifications.isFullyRestored())
            return GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
        for (String id : instance.getBoard().getComponentIds())
            if (!id.startsWith("J") && !modifications.isComponentInstalled(id))
                return GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
        return SegmentDisplayFamilyState.of(instance).sweep(CircuitElm.sim, instance).healthy() ?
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
final class SegmentDisplayScenarioCompatibility
        implements GeneratedScenarioCompatibility<GeneratedObservedBehavior>,
        GeneratedScenarioPresentation<GeneratedObservedBehavior> {
    public boolean matches(GeneratedBoardInstance instance, BoardModificationController modifications,
            BoardPowerState powerState, GeneratedObservedBehavior observedBehavior) {
        return powerState == BoardPowerState.POWERED &&
            instance.getFamilyState() instanceof SegmentDisplayFamilyState &&
            SegmentDisplayFamilyState.of(instance).sweep(CircuitElm.sim, instance).shows(observedBehavior);
    }

    public void present(CirSim sim, GeneratedBoardInstance instance,
            GeneratedObservedBehavior observedBehavior) {
        instance.invokeOperation(GeneratedBoardOperationIds.DIGIT_SELECT_SEVEN, sim);
    }
}
