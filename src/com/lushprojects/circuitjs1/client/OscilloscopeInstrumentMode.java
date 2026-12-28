package com.lushprojects.circuitjs1.client;

/**
 * Two-channel scope.  The black probe is the ground of both channels, as on a
 * bench scope; CH1 is the red probe and CH2 its own tip.  Each connected input
 * loads the circuit with 10 MOhm ({@link ScopeInputLoads}).
 * Both traces come directly from accepted solver-time observations, which share
 * one clock; drawing them never advances CircuitJS.
 */
final class OscilloscopeInstrumentMode extends AbstractInstrumentModeStrategy {
    static final double[] TIME_PER_DIVISION = { .001, .005, .02, .1 };
    static final double[] VOLTS_PER_DIVISION = { .05, .2, 1, 5, 20 };
    /** Vertical divisions above and below the zero line. */
    static final int HALF_DIVISIONS = 4;
    /** Player controls, in the order they are laid out. */
    static final int PLACE = 0, REMOVE_TWO = 1, HOLD = 2, VOLTS_ONE = 3, VOLTS_TWO = 4,
        TIME = 5, COUPLING_ONE = 6, COUPLING_TWO = 7, EDGE = 8, SOURCE = 9, MATH = 10, EXIT = 11;
    static final int CONTROL_COUNT = 12;
    private static final String[] TRACE_COLORS = { "#ff8a7a", "#6fc3ff" };
    private static final String MATH_COLOR = "#f4f4c0";
    private static final SolverTimeSample[] NO_SAMPLES = new SolverTimeSample[0];

    private static final class Channel {
        int voltageScaleIndex = 2;
        boolean acCoupled;
        SolverTimeObservationService.Subscription samples;
        /* Selection is presentation state. It remains visible for a rejected
         * reference even though no solver subscription may be active. */
        ProbeTarget selectedTip;
        /* These are the exact endpoints owned by the active subscription. */
        ProbeTarget observedTip;
        ProbeTarget observedGround;
        long generation = -1;
        SignalMeasurementAnalysis.Result waveform;
        SignalMeasurementAnalysis.Result frequency;
        MeasurementReferencePolicy.Result reference;
    }

    /** A held capture stays valid only while the subscriptions it was copied from do. */
    private static final class Held {
        final SolverTimeSample[][] values = new SolverTimeSample[2][];
        final SolverTimeObservationService.Subscription[] sources =
            new SolverTimeObservationService.Subscription[2];
        final long[] generations = new long[2];
    }

    private final Channel[] channels = { new Channel(), new Channel() };
    private ProbeTarget selectedGround;
    private int timeScaleIndex;
    private SignalMeasurementAnalysis.Trigger trigger = SignalMeasurementAnalysis.Trigger.RISING;
    private int triggerChannel;
    private boolean placingChannelTwo;
    private boolean showDifference;
    private Held held;

    OscilloscopeInstrumentMode() {
        super("SCOPE", "SCOPE", "SCOPE: PROBES", 6,
            new InstrumentProbeRequirements(true, InstrumentProbePolarity.POSITIVE,
                InstrumentProbePolarity.NEGATIVE),
            InstrumentPowerPolicy.POWERED_OR_UNPOWERED, true);
    }

    public void activate(InstrumentController controller) {
        refresh(controller);
    }

    public void deactivate(InstrumentController controller) {
        for (int i = 0; i < channels.length; i++) {
            stopSubscription(controller, channels[i]);
            controller.disconnectScopeInputForStrategy(i);
            channels[i].selectedTip = null;
            channels[i].reference = null;
            clearAnalysis(channels[i]);
        }
        selectedGround = null;
        placingChannelTwo = false;
        held = null;
        getState().clearMeasurement();
    }

    public void onProbeChanged(InstrumentController controller) {
        /* A held capture belongs to the probe positions it was taken with.
         * Each channel rebinds in refresh only if its own endpoints moved. */
        held = null;
    }

    public void refresh(InstrumentController controller) {
        ensureSubscriptions(controller);
        analyze();
        controller.configureScopeControlsForStrategy(controlLabels(), held != null,
            placingChannelTwo);
        /* Refresh calls from topology/power lifecycle owners do not always
         * reach InstrumentController.updateReading(). Clear stale text/trace
         * now; this remains a read-only projection of existing samples. */
        display(controller);
    }

    public void measure(InstrumentController controller) {
        ensureSubscriptions(controller);
        analyze();
    }

    public void display(InstrumentController controller) {
        String text = displayText();
        getState().setDisplayText(text);
        controller.setInstrumentDisplayForStrategy(text);
        controller.renderScopeScreenForStrategy(screen());
    }

    public void onSimulationStepComplete(InstrumentController controller, boolean didAnalyze) {
        for (int i = 0; i < channels.length; i++)
            if (channels[i].samples != null || isWaitingForSamples(channels[i])) {
                controller.updateReadingForStrategy();
                return;
            }
    }

    public void draw(InstrumentController controller, Graphics graphics) {
        /* The workbench meter owns a native canvas above its opaque display.
         * Strategy display() projects accepted samples there; never paint a
         * duplicate waveform on the board canvas beneath the meter shell. */
    }

    /** True while a left click on the board places the CH2 tip instead of the red probe. */
    boolean isPlacingChannelTwo() {
        return placingChannelTwo;
    }

    /** One front-panel button press. EXIT belongs to the controller. */
    void press(InstrumentController controller, int control) {
        switch (control) {
        case PLACE:
            placingChannelTwo = !placingChannelTwo;
            break;
        case REMOVE_TWO:
            placingChannelTwo = false;
            held = null;
            controller.clearChannelTwoProbeForStrategy();
            break;
        case HOLD:
            toggleHold();
            break;
        case VOLTS_ONE:
        case VOLTS_TWO:
            Channel scaled = channels[control - VOLTS_ONE];
            scaled.voltageScaleIndex = (scaled.voltageScaleIndex + 1) % VOLTS_PER_DIVISION.length;
            break;
        case TIME:
            timeScaleIndex = (timeScaleIndex + 1) % TIME_PER_DIVISION.length;
            break;
        case COUPLING_ONE:
        case COUPLING_TWO:
            Channel coupled = channels[control - COUPLING_ONE];
            coupled.acCoupled = !coupled.acCoupled;
            break;
        case EDGE:
            trigger = trigger == SignalMeasurementAnalysis.Trigger.RISING ?
                SignalMeasurementAnalysis.Trigger.FALLING :
                trigger == SignalMeasurementAnalysis.Trigger.FALLING ?
                SignalMeasurementAnalysis.Trigger.ANY : SignalMeasurementAnalysis.Trigger.RISING;
            break;
        case SOURCE:
            triggerChannel = 1 - triggerChannel;
            break;
        case MATH:
            showDifference = !showDifference;
            break;
        default:
            return;
        }
        refresh(controller);
        controller.updateReadingForStrategy();
    }

    SolverTimeObservationService.Subscription getSubscriptionForDeveloperVerification() {
        return channels[0].samples;
    }

    private String[] controlLabels() {
        String[] labels = new String[CONTROL_COUNT];
        labels[PLACE] = placingChannelTwo ? "CLICK: CH2" : "CLICK: CH1";
        labels[REMOVE_TWO] = "CH2 OFF";
        labels[HOLD] = held != null ? "RUN" : "HOLD";
        for (int i = 0; i < 2; i++) {
            labels[VOLTS_ONE + i] = "CH" + (i + 1) + " " + voltsLabel(channels[i]);
            labels[COUPLING_ONE + i] = "CH" + (i + 1) + (channels[i].acCoupled ? " AC" : " DC");
        }
        labels[TIME] = CircuitElm.getUnitText(timePerDivision(), "s") + "/div";
        labels[EDGE] = "EDGE " + edgeSymbol();
        labels[SOURCE] = "TRIG CH" + (triggerChannel + 1);
        labels[MATH] = showDifference ? "MATH 1-2" : "MATH OFF";
        labels[EXIT] = "EXIT SCOPE";
        return labels;
    }

    private void toggleHold() {
        if (held != null) {
            held = null;
            return;
        }
        Held capture = new Held();
        boolean any = false;
        for (int i = 0; i < 2; i++) {
            SolverTimeObservationService.Subscription source = channels[i].samples;
            capture.sources[i] = source;
            capture.generations[i] = source == null ? -1 : source.getGeneration();
            capture.values[i] = source == null ? NO_SAMPLES : source.snapshot();
            any |= capture.values[i].length > 1;
        }
        if (any)
            held = capture;
    }

    private void ensureSubscriptions(InstrumentController controller) {
        selectedGround = controller.getBlackProbeForStrategy();
        ensureSubscription(controller, channels[0], controller.getRedProbeForStrategy());
        ensureSubscription(controller, channels[1], controller.getChannelTwoProbeForStrategy());
        /* Power, topology, owner, graph and probe changes all rebind or retire a
         * subscription, so a held capture can never outlive the board it showed. */
        if (held != null)
            for (int i = 0; i < 2; i++)
                if (channels[i].samples != held.sources[i] || (held.sources[i] != null &&
                        held.sources[i].getGeneration() != held.generations[i])) {
                    held = null;
                    break;
                }
    }

    private void ensureSubscription(InstrumentController controller, Channel channel,
            ProbeTarget tip) {
        ProbeTarget ground = selectedGround;
        channel.selectedTip = tip;
        int input = channel == channels[0] ? 0 : 1;
        if (tip == null || ground == null) {
            stopSubscription(controller, channel);
            controller.disconnectScopeInputForStrategy(input);
            channel.reference = null;
            return;
        }
        channel.reference = controller.assessDifferentialReferenceForStrategy(tip, ground);
        if (!admits(channel.reference)) {
            /* Reference rejection occurs before any subscription. Keep the
             * physical selection so the player sees REF? rather than PROBES. */
            stopSubscription(controller, channel);
            controller.disconnectScopeInputForStrategy(input);
            return;
        }
        if (channel.samples != null && same(channel.observedTip, tip) &&
                same(channel.observedGround, ground) &&
                channel.samples.getGeneration() == channel.generation) {
            controller.connectScopeInputForStrategy(input, tip, ground);
            return;
        }
        stopSubscription(controller, channel);
        channel.samples = controller.observeDifferentialVoltageForStrategy(tip, ground);
        if (channel.samples != null) {
            channel.observedTip = tip;
            channel.observedGround = ground;
            channel.generation = channel.samples.getGeneration();
        }
        // Subscribe first: connecting changes the graph, and a scope reads only a ready board.
        controller.connectScopeInputForStrategy(input, tip, ground);
    }

    private boolean isWaitingForSamples(Channel channel) {
        return channel.samples == null && channel.selectedTip != null && selectedGround != null &&
            admits(channel.reference);
    }

    private void stopSubscription(InstrumentController controller, Channel channel) {
        if (channel.samples != null)
            controller.stopObservingDifferentialVoltageForStrategy(channel.samples);
        channel.samples = null;
        channel.observedTip = null;
        channel.observedGround = null;
        channel.generation = -1;
    }

    private static void clearAnalysis(Channel channel) {
        channel.waveform = null;
        channel.frequency = null;
    }

    private SolverTimeSample[] values(int index) {
        if (held != null)
            return held.values[index];
        return channels[index].samples == null ? NO_SAMPLES : channels[index].samples.snapshot();
    }

    private void analyze() {
        SignalMeasurementAnalysis.Policy policy = policy();
        for (int i = 0; i < 2; i++) {
            Channel channel = channels[i];
            if (channel.samples == null) {
                clearAnalysis(channel);
                continue;
            }
            SolverTimeSample[] values = values(i);
            SolverTimeWindow window = new SolverTimeWindow(SolverTimeObservationService.MAX_CAPACITY);
            for (int j = 0; j < values.length; j++)
                window.append(values[j]);
            channel.waveform = SignalMeasurementAnalysis.measureDcMean(window, policy);
            channel.frequency = SignalMeasurementAnalysis.measureFrequency(window, policy);
        }
        Channel first = channels[0];
        if (first.frequency == null) {
            getState().setPrimaryValue(Double.NaN);
            getState().setSecondaryValue(Double.NaN);
            return;
        }
        getState().setPrimaryValue(first.frequency.isOk() ? first.frequency.getValue() : Double.NaN);
        getState().setSecondaryValue(first.waveform.isOk() ? first.waveform.getDcMean() :
            first.frequency.getDcMean());
    }

    private ScopeScreen screen() {
        double capture = timePerDivision() * 10;
        SolverTimeSample[][] values = { values(0), values(1) };
        /* Not NaN-seeded: GWT rewrites a negated comparison, which loses NaN. */
        double latest = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < 2; i++)
            if (values[i].length > 0)
                latest = Math.max(latest, values[i][values[i].length - 1].getTime());
        double viewStart = Double.NaN;
        if (finite(latest)) {
            viewStart = latest - capture;
            Channel source = channels[triggerChannel];
            double level = source.waveform == null ? Double.NaN : source.waveform.getDcMean();
            /* Only an edge with the rest of the screen already behind it, so a
             * triggered trace fills the display. */
            double triggered = latestTrigger(values[triggerChannel], level, trigger,
                latest - capture * .8);
            if (finite(triggered))
                viewStart = triggered - capture * .2;
        }
        ScopeScreen.Trace[] traces = new ScopeScreen.Trace[showDifference ? 3 : 2];
        double[] offsets = new double[2];
        boolean[] drawable = new boolean[2];
        for (int i = 0; i < 2; i++) {
            Channel channel = channels[i];
            drawable[i] = permitsWaveformRendering(channel.waveform, channel.frequency);
            offsets[i] = channel.acCoupled && drawable[i] ? channel.waveform.getDcMean() : 0;
            traces[i] = new ScopeScreen.Trace(caption(i, values[i], viewStart, capture, offsets[i]),
                TRACE_COLORS[i], voltsPerDivision(channel), offsets[i], values[i], drawable[i]);
        }
        if (showDifference)
            traces[2] = new ScopeScreen.Trace(null, MATH_COLOR, voltsPerDivision(channels[0]), 0,
                difference(values[0], offsets[0], values[1], offsets[1]),
                drawable[0] && drawable[1]);
        String header = "T " + CircuitElm.getUnitText(timePerDivision(), "s") + "/div  CH" +
            (triggerChannel + 1) + " " + edgeSymbol() +
            (showDifference ? "  1-2" : "") + (held != null ? "  HELD" : "");
        return new ScopeScreen(header, viewStart, capture, policy().maximumGap, traces);
    }

    private String caption(int index, SolverTimeSample[] values, double viewStart,
            double capture, double offset) {
        Channel channel = channels[index];
        String status;
        if (channel.selectedTip == null)
            status = "NO PROBE";
        else if (selectedGround == null)
            status = "NO GROUND";
        else if (!admits(channel.reference))
            status = "REF?";
        else {
            status = scopeStatusForContract(channel.waveform, channel.frequency);
            if (channel.frequency != null && channel.frequency.isOk() &&
                    channel.frequency.getValue() > 0)
                status += " " + CircuitElm.getUnitText(1 / channel.frequency.getValue(), "s");
            if (permitsWaveformRendering(channel.waveform, channel.frequency) &&
                    clips(values, viewStart, capture, voltsPerDivision(channel), offset))
                status += " CLIP";
        }
        return "CH" + (index + 1) + " " + voltsLabel(channel) + (channel.acCoupled ? " AC " : " DC ") +
            status;
    }

    private SignalMeasurementAnalysis.Policy policy() {
        return policyForContract(timePerDivision(), trigger);
    }

    /**
     * The timebase sets how much history and how fine a sample spacing are
     * needed. It declares no input bandwidth: the solver samples are the
     * signal, and the sample-spacing (Nyquist) check already rejects aliasing.
     * A limit tied to time/div hid 60 Hz mains at 5 ms/div.
     */
    static SignalMeasurementAnalysis.Policy policyForContract(double timePerDivision,
            SignalMeasurementAnalysis.Trigger trigger) {
        return new SignalMeasurementAnalysis.Policy(16, timePerDivision * 4, timePerDivision * .5,
            Double.NaN, CirSim.VOLTAGE_MEASUREMENT_MAXIMUM_ABS, 1e-6, trigger);
    }

    private String displayText() {
        Channel first = channels[0];
        return displayTextForContract(first.selectedTip != null && selectedGround != null,
            first.reference, first.waveform, first.frequency);
    }

    /** Shared presentation rule: selected invalid-reference probes are not
     * mistaken for missing probes just because no subscription was created. */
    static String displayTextForContract(boolean hasSelectedProbes,
            MeasurementReferencePolicy.Result reference,
            SignalMeasurementAnalysis.Result waveform,
            SignalMeasurementAnalysis.Result frequency) {
        if (!hasSelectedProbes)
            return "SCOPE: PROBES";
        if (!admits(reference))
            return "SCOPE: REF?";
        return "SCOPE: " + scopeStatusForContract(waveform, frequency);
    }

    static String scopeStatusForContract(SignalMeasurementAnalysis.Result waveform,
            SignalMeasurementAnalysis.Result frequency) {
        if (waveform == null)
            return "WINDOW";
        if (!waveform.isOk())
            return statusTextForContract(waveform);
        if (frequency == null)
            return "WINDOW";
        if (frequency.getStatus() == SignalMeasurementAnalysis.Status.INSUFFICIENT_WINDOW)
            return "FREQ?";
        return statusTextForContract(frequency);
    }

    private static String statusTextForContract(SignalMeasurementAnalysis.Result result) {
        if (result == null)
            return "WINDOW";
        switch (result.getStatus()) {
        case OK:
            return CircuitElm.getUnitText(result.getValue(), "Hz");
        case OVER_RANGE:
            return "OVER RANGE";
        case GAP:
            return "GAP";
        case BANDWIDTH_LIMITED:
            return "BANDWIDTH";
        case ALIASED:
            return "ALIASED";
        case NO_SIGNAL:
            return "NO SIGNAL";
        case NO_TRIGGER:
            return "NO TRIGGER";
        case NUMERICAL_LIMITED:
            return "MATH";
        case INSUFFICIENT_WINDOW:
        default:
            return "WINDOW";
        }
    }

    /** Shared with the focused contract: rendering depends on a qualified
     * waveform, not on success at assigning it a periodic frequency. A flat DC
     * trace and a one-shot are useful; unsafe acquisition, overrange and
     * aliased content are not drawable. */
    static boolean permitsWaveformRendering(SignalMeasurementAnalysis.Result waveform,
            SignalMeasurementAnalysis.Result frequency) {
        if (waveform == null || !waveform.isOk() || frequency == null)
            return false;
        switch (frequency.getStatus()) {
        case OVER_RANGE:
        case GAP:
        case BANDWIDTH_LIMITED:
        case ALIASED:
        case NUMERICAL_LIMITED:
            return false;
        default:
            return true;
        }
    }

    /** Time of the newest matching mean crossing at or before {@code notAfter}, else NaN. */
    static double latestTrigger(SolverTimeSample[] values, double level,
            SignalMeasurementAnalysis.Trigger edge, double notAfter) {
        if (values.length < 2 || !finite(level))
            return Double.NaN;
        for (int i = values.length - 1; i > 0; i--) {
            double a = values[i - 1].getValue() - level;
            double b = values[i].getValue() - level;
            if (!finite(a) || !finite(b) || a == b)
                continue;
            boolean rising = a <= 0 && b > 0;
            boolean falling = a >= 0 && b < 0;
            if ((edge == SignalMeasurementAnalysis.Trigger.RISING && !rising) ||
                    (edge == SignalMeasurementAnalysis.Trigger.FALLING && !falling) ||
                    (!rising && !falling))
                continue;
            double fraction = -a / (b - a);
            double crossing = values[i - 1].getTime() + fraction *
                (values[i].getTime() - values[i - 1].getTime());
            if (finite(crossing) && crossing <= notAfter)
                return crossing;
        }
        return Double.NaN;
    }

    /** CH1 minus CH2 at the solver instants both channels actually sampled. */
    static SolverTimeSample[] difference(SolverTimeSample[] first, double firstOffset,
            SolverTimeSample[] second, double secondOffset) {
        SolverTimeSample[] matched = new SolverTimeSample[Math.min(first.length, second.length)];
        int count = 0;
        for (int i = 0, j = 0; i < first.length && j < second.length;) {
            double a = first[i].getTime();
            double b = second[j].getTime();
            if (a < b)
                i++;
            else if (b < a)
                j++;
            else {
                matched[count++] = new SolverTimeSample(a,
                    first[i].getValue() - firstOffset - (second[j].getValue() - secondOffset));
                i++;
                j++;
            }
        }
        SolverTimeSample[] result = new SolverTimeSample[count];
        for (int k = 0; k < count; k++)
            result[k] = matched[k];
        return result;
    }

    /** True when any sample shown on screen lies beyond the top or bottom line. */
    static boolean clips(SolverTimeSample[] values, double viewStart, double capture,
            double voltsPerDivision, double offset) {
        double limit = voltsPerDivision * HALF_DIVISIONS * (1 + 1e-9);
        for (int i = 0; i < values.length; i++)
            if (values[i].getTime() >= viewStart && values[i].getTime() <= viewStart + capture &&
                    Math.abs(values[i].getValue() - offset) > limit)
                return true;
        return false;
    }

    private String edgeSymbol() {
        return trigger == SignalMeasurementAnalysis.Trigger.RISING ? "↑" :
            trigger == SignalMeasurementAnalysis.Trigger.FALLING ? "↓" : "±";
    }

    private static String voltsLabel(Channel channel) {
        return CircuitElm.getUnitText(voltsPerDivision(channel), "V");
    }

    private double timePerDivision() { return TIME_PER_DIVISION[timeScaleIndex]; }

    private static double voltsPerDivision(Channel channel) {
        return VOLTS_PER_DIVISION[channel.voltageScaleIndex];
    }

    private static boolean same(ProbeTarget a, ProbeTarget b) {
        return a == b || (a != null && b != null && a.isSameTarget(b));
    }

    private static boolean admits(MeasurementReferencePolicy.Result result) {
        return result != null && (result.admitsReading() ||
            result.getDecision() == MeasurementReferencePolicy.Decision.NOT_APPLICABLE);
    }

    private static boolean finite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }
}
