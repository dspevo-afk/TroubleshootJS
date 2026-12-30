package com.lushprojects.circuitjs1.client;

/**
 * The signal generator's front panel. While it is selected a left click places the red output clip
 * and a right click the black ground clip. Leaving the panel changes nothing: the generator is a
 * bench source, and stays clipped on and running while the meter and scope are used.
 */
final class GeneratorInstrumentMode extends AbstractInstrumentModeStrategy {
    static final int SHAPE = 0, LEVEL = 1, OFFSET = 2, FREQUENCY = 3, OUTPUT = 4, UNCLIP = 5, EXIT = 6;
    static final int CONTROL_COUNT = 7;

    GeneratorInstrumentMode() {
        super("GENERATOR", "GEN", "OUTPUT OFF", 10,
            new InstrumentProbeRequirements(true, InstrumentProbePolarity.POSITIVE,
                InstrumentProbePolarity.NEGATIVE),
            InstrumentPowerPolicy.POWERED_OR_UNPOWERED, true);
    }

    public void refresh(InstrumentController controller) {
        controller.configureGeneratorControlsForStrategy(controlLabels(controller.generator()),
            controller.generator().isOn());
        display(controller);
    }

    public void display(InstrumentController controller) {
        BenchGenerator generator = controller.generator();
        String text = generator.isOn() ? "OUTPUT ON" : "OUTPUT OFF";
        getState().setDisplayText(text);
        controller.setInstrumentDisplayForStrategy(text);
        controller.setInstrumentStatusForStrategy(status(generator));
    }

    void press(InstrumentController controller, int control) {
        BenchGenerator generator = controller.generator();
        switch (control) {
        case SHAPE: generator.toggleShape(); break;
        case LEVEL: generator.nextAmplitude(); break;
        case OFFSET: generator.nextOffset(); break;
        case FREQUENCY: generator.nextFrequency(); break;
        case OUTPUT: generator.setOutput(!generator.isOn()); break;
        case UNCLIP: generator.reset(); break;
        default: return;
        }
        refresh(controller);
    }

    private static String[] controlLabels(BenchGenerator generator) {
        String[] labels = new String[CONTROL_COUNT];
        labels[SHAPE] = generator.isSquare() ? "SQUARE" : "SINE";
        labels[LEVEL] = CircuitElm.getUnitText(generator.amplitudeVolts(), "V") + " pk";
        labels[OFFSET] = "+" + CircuitElm.getUnitText(generator.offsetVolts(), "V") + " DC";
        labels[FREQUENCY] = CircuitElm.getUnitText(generator.frequencyHz(), "Hz");
        labels[OUTPUT] = generator.isOn() ? "OUTPUT ON" : "OUTPUT OFF";
        labels[UNCLIP] = "UNCLIP";
        labels[EXIT] = "EXIT GEN";
        return labels;
    }

    private static String status(BenchGenerator generator) {
        if (generator.isTripped())
            return "Output cut out: too many volts on the clips.";
        String blocked = generator.blockedReason();
        if ("CLIPS".equals(blocked))
            return "Left click: red clip. Right click: black clip.";
        if (blocked.length() > 0)
            return "REF? Put the black clip on a board ground.";
        return "600 ohm output. Meter and scope keep working.";
    }
}
