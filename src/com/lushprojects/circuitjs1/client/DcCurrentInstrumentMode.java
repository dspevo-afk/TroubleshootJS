package com.lushprojects.circuitjs1.client;

/**
 * DC milliamps: the player opens the circuit, by lifting a lead or cutting a trace,
 * and puts the two probes across the break. The meter carries the current through
 * its shunt; probed across a supply instead, its fuse blows.
 */
final class DcCurrentInstrumentMode extends AbstractInstrumentModeStrategy {
    DcCurrentInstrumentMode() {
        super("DC_CURRENT", "mA", "--- mA", 7,
            new InstrumentProbeRequirements(true, InstrumentProbePolarity.POSITIVE,
                InstrumentProbePolarity.NEGATIVE),
            InstrumentPowerPolicy.POWERED_OR_UNPOWERED, true);
    }

    public void activate(InstrumentController controller) {
        controller.seriesMeterForStrategy().replaceFuse();
    }

    public void deactivate(InstrumentController controller) {
        controller.seriesMeterForStrategy().disconnect();
    }

    public void refresh(InstrumentController controller) {
        controller.seriesMeterForStrategy().connect(controller.getRedProbeForStrategy(),
            controller.getBlackProbeForStrategy());
        display(controller);
    }

    public void measure(InstrumentController controller) {
        controller.seriesMeterForStrategy().checkFuse();
    }

    public void display(InstrumentController controller) {
        SeriesMeterShunt meter = controller.seriesMeterForStrategy();
        boolean probed = controller.getRedProbeForStrategy() != null &&
            controller.getBlackProbeForStrategy() != null;
        String text = meter.isFuseBlown() ? "FUSE" : probed ? displayText(meter.current()) :
            getInitialDisplay();
        getState().setPrimaryValue(meter.isConnected() ? meter.current() : Double.NaN);
        getState().setDisplayText(text);
        controller.setInstrumentDisplayForStrategy(text);
    }

    public void onSimulationStepComplete(InstrumentController controller, boolean didAnalyze) {
        SeriesMeterShunt meter = controller.seriesMeterForStrategy();
        boolean overloaded = !meter.isFuseBlown() && Math.abs(meter.current()) > SeriesMeterShunt.FUSE_AMPS;
        if (overloaded) controller.requestDeferredMeasurementUpdateForStrategy(this);
        else if (!displayText(meter.current()).equals(getState().getDisplayText()) && meter.isConnected())
            display(controller);
    }

    /** The range resolves 10 uA; anything smaller reads as zero. */
    static String displayText(double amps) {
        double milliamps = Math.round(amps * 100000) / 100.0;
        return (milliamps == 0 ? "0" : String.valueOf(milliamps)) + " mA";
    }
}
