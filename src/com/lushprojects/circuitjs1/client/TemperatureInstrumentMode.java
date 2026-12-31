package com.lushprojects.circuitjs1.client;

/**
 * X03: a thermocouple held on whichever part the player has selected. It needs no probe
 * leads and injects nothing, so it works with the board powered or off.
 */
final class TemperatureInstrumentMode extends AbstractInstrumentModeStrategy {
    static final String ID = "TEMPERATURE";

    TemperatureInstrumentMode() {
        super(ID, "TEMP", "--- \u00b0C", 11,
            new InstrumentProbeRequirements(false, InstrumentProbePolarity.UNSPECIFIED,
                InstrumentProbePolarity.UNSPECIFIED),
            InstrumentPowerPolicy.POWERED_OR_UNPOWERED, true);
    }

    public void refresh(InstrumentController controller) { display(controller); }

    public void onSimulationStepComplete(InstrumentController controller, boolean didAnalyze) {
        display(controller);
    }

    public void display(InstrumentController controller) {
        String partId = controller.getSelectedPartIdForStrategy();
        double celsius = partId == null ? Double.NaN : controller.getPartCelsiusForStrategy(partId);
        String text = Double.isNaN(celsius) ? getInitialDisplay() :
            Math.round(celsius) + " \u00b0C";
        String status = partId == null ? "Click a part to read its temperature" :
            Double.isNaN(celsius) ? "No temperature reading on this part" : "";
        getState().setPrimaryValue(celsius);
        getState().setDisplayText(text);
        controller.setSteadyInstrumentDisplayForStrategy(text, status);
    }
}
