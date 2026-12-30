package com.lushprojects.circuitjs1.client;

/** LOGIC: the black probe on ground, the red one on the point whose level is wanted. */
final class LogicProbeInstrumentMode extends AbstractInstrumentModeStrategy {
    LogicProbeInstrumentMode() {
        super("LOGIC", "LOGIC", "---", 8,
            new InstrumentProbeRequirements(true, InstrumentProbePolarity.POSITIVE,
                InstrumentProbePolarity.NEGATIVE),
            InstrumentPowerPolicy.POWERED_OR_UNPOWERED, true);
    }

    public void deactivate(InstrumentController controller) {
        controller.logicProbeForStrategy().disconnect();
    }

    public void refresh(InstrumentController controller) {
        controller.logicProbeForStrategy().connect(controller.getRedProbeForStrategy(),
            controller.getBlackProbeForStrategy());
        display(controller);
    }

    public void display(InstrumentController controller) {
        LogicProbe probe = controller.logicProbeForStrategy();
        String text = probe.reading();
        getState().setDisplayText(text);
        controller.setInstrumentDisplayForStrategy(text);
        double supply = probe.supplyVolts();
        controller.setInstrumentStatusForStrategy(supply > 0 ?
            CircuitElm.getVoltageText(supply) + " CMOS" : "");
    }

    public void onSimulationStepComplete(InstrumentController controller, boolean didAnalyze) {
        if (!controller.logicProbeForStrategy().reading().equals(getState().getDisplayText()))
            display(controller);
    }
}
