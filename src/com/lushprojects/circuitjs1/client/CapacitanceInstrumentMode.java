package com.lushprojects.circuitjs1.client;

/** X08: the meter's capacitance range. Power off and discharged, like the ohm ranges. */
final class CapacitanceInstrumentMode extends AbstractInstrumentModeStrategy {
    static final String ID = "CAPACITANCE";

    CapacitanceInstrumentMode() {
        super(ID, "CAP", "--- F", 11,
            new InstrumentProbeRequirements(true, InstrumentProbePolarity.POSITIVE,
                InstrumentProbePolarity.NEGATIVE),
            InstrumentPowerPolicy.UNPOWERED_ONLY, true);
    }

    public void deactivate(InstrumentController controller) {
        resetState();
        controller.finishActiveMeasurementForStrategy();
    }

    public void refresh(InstrumentController controller) {
        resetState();
        getState().setRefreshPending(true);
        controller.setInstrumentDisplayForStrategy(getInitialDisplay());
    }

    public void measure(InstrumentController controller) {
        ProbeTarget red = controller.getRedProbeForStrategy();
        ProbeTarget black = controller.getBlackProbeForStrategy();
        if (red == null || black == null) {
            clearReading();
            return;
        }
        if (!getState().isRefreshPending())
            return;
        if (!controller.isMeasurementAllowedForStrategy(this, red, black)) {
            ActiveMeasurementReadiness readiness =
                controller.getActiveMeasurementReadinessForStrategy(red, black);
            getState().setRefreshPending(readiness == ActiveMeasurementReadiness.WAITING ||
                readiness == ActiveMeasurementReadiness.DISCHARGE);
            clearReading();
            return;
        }
        getState().setRefreshPending(false);
        CapacitanceReading reading = controller.measureCapacitanceForStrategy(this, red, black);
        getState().incrementMeasurementCount();
        controller.validateTargetsForStrategy();
        if (reading == null || controller.getRedProbeForStrategy() == null ||
                controller.getBlackProbeForStrategy() == null) {
            clearReading();
            return;
        }
        getState().setPrimaryValue(reading.farads);
        getState().setSecondaryValue(reading.status.ordinal());
    }

    public void display(InstrumentController controller) {
        ProbeTarget red = controller.getRedProbeForStrategy();
        ProbeTarget black = controller.getBlackProbeForStrategy();
        CapacitanceReading reading = getLatest();
        String text, status = "";
        if (red == null || black == null) {
            clearReading();
            text = getInitialDisplay();
        } else if (!controller.isMeasurementAllowedForStrategy(this, red, black) &&
                !(reading != null &&
                    controller.canDisplayCompletedMeasurementForStrategy(this, red, black))) {
            clearReading();
            text = controller.getActiveMeasurementReadinessForStrategy(red, black)
                .getDisplayText();
        } else if (reading == null) {
            text = getInitialDisplay();
        } else {
            text = reading.display();
            status = reading.advice();
        }
        getState().setDisplayText(text);
        controller.setInstrumentDisplayForStrategy(text);
        controller.setInstrumentStatusForStrategy(status);
    }

    public void onSimulationStepComplete(InstrumentController controller, boolean didAnalyze) {
        ActiveMeasurementReadiness readiness = controller.getActiveMeasurementReadinessForStrategy(
            controller.getRedProbeForStrategy(), controller.getBlackProbeForStrategy());
        if (getState().isRefreshPending() &&
                (didAnalyze || readiness == ActiveMeasurementReadiness.WAITING ||
                readiness == ActiveMeasurementReadiness.DISCHARGE ||
                (readiness == ActiveMeasurementReadiness.READY &&
                    controller.getRedProbeForStrategy() != null &&
                    controller.getBlackProbeForStrategy() != null)))
            controller.updateReadingForStrategy();
        else if (getLatest() != null)
            display(controller);
    }

    /** The completed test, or null before one. */
    CapacitanceReading getLatest() {
        double status = getState().getSecondaryValue();
        return Double.isNaN(status) ? null :
            CapacitanceReading.of(status, getState().getPrimaryValue());
    }

    private void clearReading() {
        getState().setPrimaryValue(Double.NaN);
        getState().setSecondaryValue(Double.NaN);
    }
}
