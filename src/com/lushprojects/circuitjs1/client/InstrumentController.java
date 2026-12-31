package com.lushprojects.circuitjs1.client;

import java.util.HashMap;
import java.util.Vector;

import com.google.gwt.canvas.client.Canvas;
import com.google.gwt.core.client.Scheduler;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.dom.client.NativeEvent;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.Grid;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.VerticalPanel;

/** Common probe/UI lifecycle; all mode behavior is delegated to providers. */
class InstrumentController {
    private static final int PROBE_MARKER_RADIUS = 5;
    private static final int SCOPE_TRACE_WIDTH = 202;
    private static final int SCOPE_TRACE_HEIGHT = 166;
    static final double DIODE_MINIMUM_CURRENT = .00001;
    static final double DIODE_COMPLIANCE_THRESHOLD = 2.95;
    private static final Color CHANNEL_TWO_COLOR = new Color(30, 120, 255);

    private final CirSim sim;
    private final CircuitMeasurementBoundary measurementAdapter;
    private final HashMap<String, Button> modeButtons = new HashMap<String, Button>();
    private final HashMap<String, ClickHandler> modeHandlers =
        new HashMap<String, ClickHandler>();
    private final Grid modeGrid;
    private final VerticalPanel meterPanel;
    private final Label readingLabel;
    private final Label statusLabel;
    private final Label continuityLabel;
    private final Canvas scopeTraceCanvas;
    private final Grid scopeControls;
    private final Button[] scopeButtons = new Button[OscilloscopeInstrumentMode.CONTROL_COUNT];
    private final Grid generatorControls;
    private final Button[] generatorButtons = new Button[GeneratorInstrumentMode.CONTROL_COUNT];
    private final ContinuityFeedback continuityFeedback;
    private final InstrumentModeRegistry modeRegistry;
    private boolean interactionEnabled = true;
    private InstrumentModeStrategy activeStrategy;
    private ProbeTarget redProbe;
    private ProbeTarget blackProbe;
    /** The scope's second tip; its ground is the black probe. */
    private ProbeTarget channelTwoProbe;
    /* A solver-complete callback may request, but never run, another meter
     * transaction.  The deferred turn keeps measurement ownership outside the
     * just-finished solver operation and outside every paint path. */
    private boolean deferredMeasurementUpdateQueued;
    private int deferredMeasurementUpdateEpoch;
    private InstrumentModeStrategy deferredMeasurementStrategy;
    private int dcVoltagePlaceholderDisplayCount;
    private int dcVoltageDisplayChangeCount;

    static final class DeveloperState {
        final InstrumentModeStrategy activeStrategy;
        final ProbeTarget redProbe;
        final ProbeTarget blackProbe;
        final ProbeTarget channelTwoProbe;
        final boolean interactionEnabled;
        final String readingText;
        final String statusText;
        final boolean continuityVisible;
        final boolean continuityRequested;
        final int continuityPrepareCount;
        final int continuityStartCount;
        final int continuityStopCount;
        final int dcVoltagePlaceholderDisplayCount;
        final int dcVoltageDisplayChangeCount;
        final Vector<ModeState> modeStates;

        DeveloperState(InstrumentModeStrategy activeStrategy, ProbeTarget redProbe,
                ProbeTarget blackProbe, ProbeTarget channelTwoProbe, boolean interactionEnabled,
                String readingText, String statusText,
                boolean continuityVisible, boolean continuityRequested,
                int continuityPrepareCount, int continuityStartCount, int continuityStopCount,
                int dcVoltagePlaceholderDisplayCount, int dcVoltageDisplayChangeCount,
                Vector<ModeState> modeStates) {
            this.activeStrategy = activeStrategy;
            this.redProbe = redProbe;
            this.blackProbe = blackProbe;
            this.channelTwoProbe = channelTwoProbe;
            this.interactionEnabled = interactionEnabled;
            this.readingText = readingText;
            this.statusText = statusText;
            this.continuityVisible = continuityVisible;
            this.continuityRequested = continuityRequested;
            this.continuityPrepareCount = continuityPrepareCount;
            this.continuityStartCount = continuityStartCount;
            this.continuityStopCount = continuityStopCount;
            this.dcVoltagePlaceholderDisplayCount = dcVoltagePlaceholderDisplayCount;
            this.dcVoltageDisplayChangeCount = dcVoltageDisplayChangeCount;
            this.modeStates = modeStates;
        }
    }

    static final class ModeState {
        final String id;
        final String displayText;
        final double primaryValue;
        final double secondaryValue;
        final int measurementCount;
        final boolean continuityDetected;
        final boolean refreshPending;

        ModeState(String id, InstrumentModeState state) {
            this.id = id;
            displayText = state.getDisplayText();
            primaryValue = state.getPrimaryValue();
            secondaryValue = state.getSecondaryValue();
            measurementCount = state.getMeasurementCount();
            continuityDetected = state.isContinuityDetected();
            refreshPending = state.isRefreshPending();
        }
    }

    InstrumentController(final CirSim sim, VerticalPanel panel) {
        this.sim = sim;
        measurementAdapter = new CircuitMeasurementAdapter(sim);
        modeRegistry = StandardInstrumentModeProviders.createRegistry();
        activeStrategy = modeRegistry.get("NONE");

        meterPanel = new VerticalPanel();
        meterPanel.getElement().setAttribute("data-mode", "NONE");
        meterPanel.setStyleName("tsj-meter-panel");
        Label meterTitle = new Label("MULTIMETER");
        meterTitle.setStyleName("tsj-section-title");
        meterPanel.add(meterTitle);

        modeGrid = new Grid(1, 2);
        modeGrid.setStyleName("tsj-meter-modes");
        Vector<InstrumentModeStrategy> visibleModes = modeRegistry.getPlayerVisibleModes();
        for (int i = 0; i < visibleModes.size(); i++)
            addVisibleModeButton(visibleModes.elementAt(i));
        meterPanel.add(modeGrid);

        readingLabel = new Label(activeStrategy.getInitialDisplay());
        readingLabel.setStyleName("tsj-meter-display");
        meterPanel.add(readingLabel);
        statusLabel = new Label("");
        statusLabel.setStyleName("tsj-meter-status");
        statusLabel.getElement().setAttribute("role", "status");
        statusLabel.setVisible(false);
        meterPanel.add(statusLabel);
        scopeTraceCanvas = Canvas.createIfSupported();
        if (scopeTraceCanvas != null) {
            scopeTraceCanvas.setCoordinateSpaceWidth(SCOPE_TRACE_WIDTH);
            scopeTraceCanvas.setCoordinateSpaceHeight(SCOPE_TRACE_HEIGHT);
            scopeTraceCanvas.setPixelSize(SCOPE_TRACE_WIDTH, SCOPE_TRACE_HEIGHT);
            scopeTraceCanvas.setStyleName("tsj-scope-trace");
            scopeTraceCanvas.getElement().setAttribute("role", "img");
            scopeTraceCanvas.getElement().setAttribute("aria-label", "Oscilloscope: probes required");
            scopeTraceCanvas.setVisible(false);
            meterPanel.add(scopeTraceCanvas);
        }
        continuityLabel = new Label("BEEP");
        continuityLabel.setStyleName("tsj-continuity-indicator");
        continuityLabel.setVisible(false);
        meterPanel.add(continuityLabel);
        scopeControls = new Grid(4, 3);
        scopeControls.setStyleName("tsj-scope-controls");
        final String[][] scopeButtonText = {
            { "CLICK: CH1", "Choose which scope channel a left click places" },
            { "CH2 OFF", "Remove the scope channel 2 probe" },
            { "HOLD", "Hold or resume the oscilloscope capture" },
            { "CH1 V", "Cycle oscilloscope volts per division" },
            { "CH2 V", "Cycle oscilloscope channel 2 volts per division" },
            { "TIME", "Cycle oscilloscope time per division" },
            { "CH1 DC", "Switch channel 1 between DC and AC coupling" },
            { "CH2 DC", "Switch channel 2 between DC and AC coupling" },
            { "EDGE", "Cycle oscilloscope trigger edge" },
            { "TRIG CH1", "Switch the oscilloscope trigger channel" },
            { "MATH OFF", "Show or hide channel 1 minus channel 2" },
            { "EXIT SCOPE", "Exit the oscilloscope" }
        };
        for (int i = 0; i < scopeButtons.length; i++) {
            final int control = i;
            Button button = new Button(scopeButtonText[i][0]);
            button.getElement().setAttribute("aria-label", scopeButtonText[i][1]);
            button.getElement().setAttribute("data-scope-control", Integer.toString(i));
            button.addClickHandler(new ClickHandler() {
                public void onClick(ClickEvent event) { pressScopeControl(control); }
            });
            scopeButtons[i] = button;
            scopeControls.setWidget(i / 3, i % 3, button);
        }
        scopeControls.setVisible(false);
        meterPanel.add(scopeControls);
        generatorControls = new Grid(3, 3);
        generatorControls.setStyleName("tsj-scope-controls");
        generatorControls.addStyleName("tsj-generator-controls");
        final String[][] generatorButtonText = {
            { "SINE", "Switch the generator between sine and square" },
            { "LEVEL", "Cycle the generator peak level" },
            { "OFFSET", "Cycle the generator DC offset" },
            { "FREQ", "Cycle the generator frequency" },
            { "OUTPUT OFF", "Turn the generator output on or off" },
            { "UNCLIP", "Turn the generator off and remove its clips" },
            { "EXIT GEN", "Leave the generator panel" }
        };
        for (int i = 0; i < generatorButtons.length; i++) {
            final int control = i;
            Button button = new Button(generatorButtonText[i][0]);
            button.getElement().setAttribute("aria-label", generatorButtonText[i][1]);
            button.getElement().setAttribute("data-generator-control", Integer.toString(i));
            button.addClickHandler(new ClickHandler() {
                public void onClick(ClickEvent event) { pressGeneratorControl(control); }
            });
            generatorButtons[i] = button;
            generatorControls.setWidget(i / 3, i % 3, button);
        }
        generatorControls.setVisible(false);
        meterPanel.add(generatorControls);
        panel.add(meterPanel);
        continuityFeedback = new BrowserContinuityFeedback();
    }

    boolean isHandlingPointerInput() {
        return isCurrentPlayerInteractionAllowed() &&
            activeStrategy.getProbeRequirements().requiresTwoProbes();
    }

    void setInteractionEnabled(boolean enabled) {
        interactionEnabled = enabled;
        for (Button button : modeButtons.values())
            button.setEnabled(enabled);
        setScopeButtonsEnabled(enabled);
        setGeneratorButtonsEnabled(enabled);
        /*
         * A pending verification or temporary analysis only suspends player
         * input.  Keep the selected mode and probes so that settlement can
         * resume the same meter without triggering another measurement from
         * this UI refresh.  Completion is terminal and may clear the mode as
         * the previous lifecycle did.
         */
        GeneratedChallengeController challenge = sim.getGeneratedChallengeController();
        if (!enabled && challenge != null && challenge.isCompleted())
            exitInstrumentModeForDeveloperVerification();
    }

    private boolean isCurrentPlayerInteractionAllowed() {
        /* Button enabled state is a rendering cache; always consult the live
         * simulator predicate at the entry boundary. */
        return sim.isChallengeInteractionEnabled();
    }

    boolean isInteractionEnabledForDeveloperVerification() {
        return interactionEnabled;
    }

    boolean isModeButtonEnabledForDeveloperVerification(String id) {
        Button button = id == null ? null : modeButtons.get(id);
        return button != null && button.isEnabled();
    }

    ClickHandler getPlayerModeHandlerForDeveloperVerification(String id) {
        return id == null ? null : modeHandlers.get(id);
    }

    DeveloperState captureForDeveloperVerification() {
        Vector<ModeState> states = new Vector<ModeState>();
        for (InstrumentModeStrategy strategy : modeRegistry.getAll())
            states.add(new ModeState(strategy.getId(), strategy.getState()));
        return new DeveloperState(activeStrategy, redProbe, blackProbe, channelTwoProbe,
            interactionEnabled, readingLabel.getText(), statusLabel.getText(), continuityLabel.isVisible(),
            continuityFeedback.isRequestedActive(),
            continuityFeedback.getPrepareCount(), continuityFeedback.getStartCount(),
            continuityFeedback.getStopCount(), dcVoltagePlaceholderDisplayCount,
            dcVoltageDisplayChangeCount, states);
    }

    void restoreForDeveloperVerification(DeveloperState saved) {
        if (saved == null)
            throw new IllegalArgumentException("Missing instrument state snapshot");
        /* The verifier may have selected a different strategy after capture.
         * Let that live strategy release external resources (notably a scope
         * subscription) before restoring the saved presentation/state. */
        if (activeStrategy != null && activeStrategy != saved.activeStrategy)
            activeStrategy.deactivate(this);
        activeStrategy = saved.activeStrategy;
        meterPanel.getElement().setAttribute("data-mode", activeStrategy.getId());
        redProbe = saved.redProbe;
        blackProbe = saved.blackProbe;
        channelTwoProbe = saved.channelTwoProbe;
        interactionEnabled = saved.interactionEnabled;
        dcVoltagePlaceholderDisplayCount = saved.dcVoltagePlaceholderDisplayCount;
        dcVoltageDisplayChangeCount = saved.dcVoltageDisplayChangeCount;
        for (ModeState savedState : saved.modeStates) {
            InstrumentModeState state = modeRegistry.get(savedState.id).getState();
            state.setDisplayText(savedState.displayText);
            state.setPrimaryValue(savedState.primaryValue);
            state.setSecondaryValue(savedState.secondaryValue);
            state.setMeasurementCountForDeveloperVerification(savedState.measurementCount);
            state.setContinuityDetected(savedState.continuityDetected);
            state.setRefreshPending(savedState.refreshPending);
        }
        readingLabel.setText(saved.readingText);
        readingLabel.getElement().setAttribute("data-compact-reading",
            Boolean.toString(saved.readingText != null && saved.readingText.length() > 12));
        setInstrumentStatusForStrategy(saved.statusText);
        continuityLabel.setVisible(saved.continuityVisible);
        continuityFeedback.setActive(saved.continuityRequested);
        if (!(continuityFeedback instanceof BrowserContinuityFeedback))
            throw new IllegalStateException("Task 41 cannot restore continuity feedback counters");
        ((BrowserContinuityFeedback) continuityFeedback).restoreCountersForDeveloperVerification(
            saved.continuityPrepareCount, saved.continuityStartCount, saved.continuityStopCount);
        for (String id : modeButtons.keySet())
            modeButtons.get(id).setStyleName("chsel", activeStrategy.getId().equals(id));
        for (Button button : modeButtons.values())
            button.setEnabled(interactionEnabled);
        setScopeButtonsEnabled(interactionEnabled);
        setGeneratorButtonsEnabled(interactionEnabled);
        generatorControls.setVisible(activeStrategy instanceof GeneratorInstrumentMode);
        scopeControls.setVisible(activeStrategy instanceof OscilloscopeInstrumentMode);
        setScopePresentationVisible(activeStrategy instanceof OscilloscopeInstrumentMode);
        if (activeStrategy instanceof OscilloscopeInstrumentMode) {
            /* A verifier can temporarily select another strategy, whose
             * deactivation retires the old scope subscription. Rebind through
             * the normal strategy seam instead of restoring a stale cursor. */
            activeStrategy.refresh(this);
            updateReading();
        }
    }

    void handlePointerInput(int button, int screenX, int screenY) {
        if (!isCurrentPlayerInteractionAllowed())
            return;
        handlePointerInput(button, sim.findPostTarget(screenX, screenY));
    }

    void handlePointerInput(int button, ProbeTarget target) {
        if (!isCurrentPlayerInteractionAllowed())
            return;
        boolean changed = false;
        if (target != null && activeStrategy instanceof GeneratorInstrumentMode) {
            if (button == NativeEvent.BUTTON_LEFT || button == NativeEvent.BUTTON_RIGHT) {
                sim.benchGenerator.clip(button == NativeEvent.BUTTON_LEFT, target);
                activeStrategy.refresh(this);
            }
        } else if (target != null) {
            if (button == NativeEvent.BUTTON_LEFT && isPlacingChannelTwo()) {
                changed = channelTwoProbe == null || !channelTwoProbe.isSameTarget(target);
                channelTwoProbe = target;
            } else if (button == NativeEvent.BUTTON_LEFT) {
                changed = redProbe == null || !redProbe.isSameTarget(target);
                redProbe = target;
            } else if (button == NativeEvent.BUTTON_RIGHT) {
                changed = blackProbe == null || !blackProbe.isSameTarget(target);
                blackProbe = target;
            }
        }
        if (changed) {
            activeStrategy.onProbeChanged(this);
            activeStrategy.refresh(this);
            updateReading();
        }
        sim.repaint();
    }

    void clearTargets() {
        // A reading queued against the previous board must not run on the next one.
        invalidateDeferredMeasurementUpdate();
        redProbe = null;
        blackProbe = null;
        channelTwoProbe = null;
        activeStrategy.refresh(this);
        updateReading();
    }

    void refreshActiveMeasurement() {
        activeStrategy.refresh(this);
    }

    void onCircuitTopologyChanged() {
        sim.benchGenerator.dropInvalidClips();
        validateTargetsForStrategy();
        activeStrategy.refresh(this);
    }

    /** Refresh readings only when a physical target disappears (tray, face or copper revision). */
    void onPhysicalProjectionChanged() {
        sim.benchGenerator.dropInvalidClips();
        boolean redCleared = redProbe != null && !redProbe.isValid();
        boolean blackCleared = blackProbe != null && !blackProbe.isValid();
        boolean secondCleared = channelTwoProbe != null && !channelTwoProbe.isValid();
        if (!redCleared && !blackCleared && !secondCleared)
            return;
        if (redCleared)
            redProbe = null;
        if (blackCleared)
            blackProbe = null;
        if (secondCleared)
            channelTwoProbe = null;
        activeStrategy.refresh(this);
        updateReading();
        setContinuityFeedbackForStrategy(false);
        // Display/feedback widgets update immediately. The renderer or page
        // handler owns the next paint; do not schedule one from this callback,
        // which may run while a renderer repaint is already in progress.
    }

    void onSimulationStepComplete(boolean didAnalyze) {
        if (sim.activeMeasurementOverlay || !sim.isChallengeInteractionEnabled())
            return;
        activeStrategy.onSimulationStepComplete(this, didAnalyze);
    }

    void setResistanceProbesForDeveloperVerification(ProbeTarget red, ProbeTarget black) {
        setActiveMode("RESISTANCE", true);
        redProbe = red;
        blackProbe = black;
        activeStrategy.refresh(this);
        updateReading();
    }

    void activateResistanceModeForDeveloperVerification() {
        setActiveMode("RESISTANCE", true);
        updateReading();
    }

    void activateDcVoltageModeForDeveloperVerification() {
        setActiveMode("DC_VOLTAGE", true);
        updateReading();
    }

    void activateAcVoltageModeForDeveloperVerification() {
        setActiveMode("AC_VOLTAGE", true);
        updateReading();
    }

    void activateScopeModeForDeveloperVerification() {
        setActiveMode("SCOPE", true);
        updateReading();
    }

    String getReadingForDeveloperVerification() {
        return readingLabel.getText();
    }

    double getLatestResistanceReadingForDeveloperVerification() {
        return getModeState("RESISTANCE").getPrimaryValue();
    }

    double getDcVoltageDifferenceForDeveloperVerification(ProbeTarget red, ProbeTarget black) {
        return measurementAdapter.measureDcVoltage(red, black);
    }

    double getLatestDcVoltageForDeveloperVerification() {
        return getModeState("DC_VOLTAGE").getPrimaryValue();
    }

    double getLatestAcVoltageForDeveloperVerification() {
        return getModeState("AC_VOLTAGE").getPrimaryValue();
    }

    double getLatestScopeFrequencyForDeveloperVerification() {
        return getModeState("SCOPE").getPrimaryValue();
    }

    SolverTimeObservationService.Subscription getScopeSubscriptionForDeveloperVerification() {
        InstrumentModeStrategy strategy = modeRegistry.get("SCOPE");
        return strategy instanceof OscilloscopeInstrumentMode ?
            ((OscilloscopeInstrumentMode) strategy).getSubscriptionForDeveloperVerification() : null;
    }

    int getDcVoltageMeasurementCountForDeveloperVerification() {
        return getModeState("DC_VOLTAGE").getMeasurementCount();
    }

    int getDcVoltagePlaceholderDisplayCountForDeveloperVerification() {
        return dcVoltagePlaceholderDisplayCount;
    }

    int getDcVoltageDisplayChangeCountForDeveloperVerification() {
        return dcVoltageDisplayChangeCount;
    }

    /** Settlement may omit an idle frame only when no meter callback is owed. */
    boolean isIdleForGeneratedSettlement() {
        return activeStrategy != null && "NONE".equals(activeStrategy.getId()) &&
            !deferredMeasurementUpdateQueued;
    }

    boolean isResistanceRefreshPendingForDeveloperVerification() {
        return getModeState("RESISTANCE").isRefreshPending();
    }

    int getActiveModeForDeveloperVerification() {
        return activeStrategy.getDeveloperCode();
    }

    int getResistanceMeasurementCountForDeveloperVerification() {
        return getModeState("RESISTANCE").getMeasurementCount();
    }

    void setContinuityProbesForDeveloperVerification(ProbeTarget red, ProbeTarget black) {
        setActiveMode("CONTINUITY", true);
        redProbe = red;
        blackProbe = black;
        activeStrategy.refresh(this);
        updateReading();
    }

    void setDiodeProbesForDeveloperVerification(ProbeTarget red, ProbeTarget black) {
        setActiveMode("DIODE", true);
        redProbe = red;
        blackProbe = black;
        activeStrategy.refresh(this);
        updateReading();
    }

    /** Places the probes in the AC V mode and returns the reading it captures. */
    VoltageMeasurementResult setAcVoltageProbesForDeveloperVerification(ProbeTarget red,
            ProbeTarget black) {
        setActiveMode("AC_VOLTAGE", true);
        redProbe = red;
        blackProbe = black;
        activeStrategy.refresh(this);
        updateReading();
        return ((AcVoltageInstrumentMode) activeStrategy).getLatest();
    }

    void setDcVoltageProbesForDeveloperVerification(ProbeTarget red, ProbeTarget black) {
        /* A real player can move consecutive DC probes without first turning
         * the meter off. Preserve the same left/right target interaction, but
         * avoid refreshing an already-selected mode before clearTargets()
         * immediately refreshes it below. */
        if (!"DC_VOLTAGE".equals(activeStrategy.getId()))
            setActiveMode("DC_VOLTAGE", true);
        clearTargets();
        handlePointerInput(NativeEvent.BUTTON_LEFT, red);
        handlePointerInput(NativeEvent.BUTTON_RIGHT, black);
    }

    double getLatestDiodeVoltageForDeveloperVerification() {
        return getModeState("DIODE").getPrimaryValue();
    }

    double getLatestDiodeCurrentForDeveloperVerification() {
        return getModeState("DIODE").getSecondaryValue();
    }

    int getDiodeMeasurementCountForDeveloperVerification() {
        return getModeState("DIODE").getMeasurementCount();
    }

    boolean isContinuityDetectedForDeveloperVerification() {
        return getModeState("CONTINUITY").isContinuityDetected();
    }

    boolean isContinuityIndicatorVisibleForDeveloperVerification() {
        return continuityLabel.isVisible();
    }

    boolean isContinuityFeedbackRequestedForDeveloperVerification() {
        return continuityFeedback.isRequestedActive();
    }

    int getContinuityFeedbackStartCountForDeveloperVerification() {
        return continuityFeedback.getStartCount();
    }

    int getContinuityFeedbackPrepareCountForDeveloperVerification() {
        return continuityFeedback.getPrepareCount();
    }

    int getContinuityFeedbackStopCountForDeveloperVerification() {
        return continuityFeedback.getStopCount();
    }

    int getContinuityMeasurementCountForDeveloperVerification() {
        return getModeState("CONTINUITY").getMeasurementCount();
    }

    /** Deliberately perturbs only developer feedback so rollback tests prove counter restore. */
    void perturbContinuityFeedbackForDeveloperVerification() {
        boolean requested = continuityFeedback.isRequestedActive();
        continuityFeedback.prepare();
        continuityFeedback.setActive(!requested);
        continuityFeedback.setActive(requested);
        continuityLabel.setVisible(requested);
    }

    void exitInstrumentModeForDeveloperVerification() {
        setActiveMode("NONE", true);
        updateReading();
    }

    /**
     * D01 retains a real meter transaction for every sample, but consecutive
     * program boundaries sometimes ask to exit an already-idle meter. Keep
     * the ordinary exit behavior when a mode is active and avoid a no-op UI
     * refresh only when it is already NONE.
     */
    void exitInstrumentModeIfActiveForDeveloperVerification() {
        if (!"NONE".equals(activeStrategy.getId()))
            exitInstrumentModeForDeveloperVerification();
    }

    void registerDeveloperInstrumentModeForVerification(InstrumentModeStrategy strategy) {
        modeRegistry.registerDeveloperOnly(strategy);
    }

    /** Register a production provider and refresh the visible mode controls. */
    void registerInstrumentModeProvider(InstrumentModeProvider provider) {
        modeRegistry.registerProduction(provider);
        if (provider.isPlayerVisible())
            addVisibleModeButton(provider);
    }

    boolean isPlayerVisibleModeButtonRegisteredForDeveloperVerification(String id) {
        return id != null && modeButtons.containsKey(id);
    }

    void clickPlayerVisibleModeButtonForDeveloperVerification(String id) {
        Button button = id == null ? null : modeButtons.get(id);
        if (button == null)
            throw new IllegalArgumentException("No player-visible instrument mode button: " + id);
        button.click();
    }

    void activateDeveloperInstrumentModeForVerification(String id) {
        setActiveStrategy(modeRegistry.get(id), false);
    }

    void setDeveloperReadingForVerification(String text) {
        readingLabel.setText(text);
    }

    void draw(Graphics graphics) {
        activeStrategy.draw(this, graphics);
        // The generator's clips stay on the board, so they stay drawn in every mode.
        drawClip(graphics, sim.benchGenerator.getRed(), Color.green,
            sim.benchGenerator.isOn() ? "GEN ON" : "GEN");
        drawClip(graphics, sim.benchGenerator.getBlack(), Color.gray, "GEN COM");
        if (activeStrategy instanceof GeneratorInstrumentMode)
            return;
        // Probe targets survive mode changes, but leads are only shown while a
        // probing mode is selected; with the meter off the board stays clear.
        if (!activeStrategy.getProbeRequirements().requiresTwoProbes())
            return;
        drawProbe(graphics, redProbe, Color.red);
        drawProbe(graphics, blackProbe, Color.black);
        if (activeStrategy instanceof OscilloscopeInstrumentMode)
            drawProbe(graphics, channelTwoProbe, CHANNEL_TWO_COLOR);
    }

    /** The bench dial uses the same live guard, strategy and cleanup as native buttons. */
    boolean selectPlayerMode(String id) {
        if (!isCurrentPlayerInteractionAllowed() || id == null ||
                !("NONE".equals(id) || modeButtons.containsKey(id))) return false;
        toggleMode(id);
        updateReading();
        return true;
    }

    private void toggleMode(String id) {
        if (activeStrategy.getId().equals(id))
            setActiveMode("NONE", true);
        else
            setActiveMode(id, true);
    }

    private void setActiveMode(String id, boolean refresh) {
        setActiveStrategy(modeRegistry.get(id), refresh);
    }

    private void setActiveStrategy(InstrumentModeStrategy strategy, boolean refresh) {
        if (strategy == null)
            throw new IllegalArgumentException("Missing instrument strategy");
        if (activeStrategy != null && !activeStrategy.getId().equals(strategy.getId())) {
            invalidateDeferredMeasurementUpdate();
            activeStrategy.deactivate(this);
        }
        boolean changed = activeStrategy != strategy;
        activeStrategy = strategy;
        meterPanel.getElement().setAttribute("data-mode", activeStrategy.getId());
        scopeControls.setVisible(activeStrategy instanceof OscilloscopeInstrumentMode);
        setScopePresentationVisible(activeStrategy instanceof OscilloscopeInstrumentMode);
        generatorControls.setVisible(activeStrategy instanceof GeneratorInstrumentMode);
        if (changed)
            activeStrategy.activate(this);
        for (String id : modeButtons.keySet())
            modeButtons.get(id).setStyleName("chsel", activeStrategy.getId().equals(id));
        if (refresh)
            activeStrategy.refresh(this);
        setContinuityFeedbackForStrategy(activeStrategy.getState().isContinuityDetected());
        sim.repaint();
    }

    private void setScopePresentationVisible(boolean visible) {
        if (scopeTraceCanvas == null)
            return;
        scopeTraceCanvas.setVisible(visible);
        if (!visible)
            clearScopeTrace();
    }

    private void clearScopeTrace() {
        if (scopeTraceCanvas == null)
            return;
        Graphics graphics = new Graphics(scopeTraceCanvas.getContext2d());
        graphics.setColor("#0e171b");
        graphics.fillRect(0, 0, SCOPE_TRACE_WIDTH, SCOPE_TRACE_HEIGHT);
        scopeTraceCanvas.getElement().setAttribute("aria-label", "Oscilloscope: inactive");
    }

    private static boolean finite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }

    /** A trace never invents a segment across an unqualified solver-time gap. */
    static boolean isSafeScopeSegment(double priorTime, double currentTime, double maximumGap) {
        if (!finite(priorTime) || !finite(currentTime) || currentTime <= priorTime)
            return false;
        return !finite(maximumGap) || currentTime - priorTime <= maximumGap;
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private void addVisibleModeButton(final InstrumentModeStrategy strategy) {
        if (strategy == null || !strategy.isPlayerVisible() ||
                modeButtons.containsKey(strategy.getId()))
            return;
        final Button button = new Button(strategy.getLabel());
        button.addStyleName("chbut");
        button.getElement().setAttribute("data-instrument-mode", strategy.getId());
        int index = modeButtons.size();
        modeButtons.put(strategy.getId(), button);
        int rows = Math.max(1, (modeButtons.size() + 1) / 2);
        modeGrid.resize(rows, 2);
        modeGrid.setWidget(index / 2, index % 2, button);
        button.setEnabled(interactionEnabled);
        ClickHandler modeHandler = new ClickHandler() {
            public void onClick(ClickEvent event) {
                if (!isCurrentPlayerInteractionAllowed())
                    return;
                toggleMode(strategy.getId());
                updateReading();
            }
        };
        modeHandlers.put(strategy.getId(), modeHandler);
        button.addClickHandler(modeHandler);
    }

    private void updateReading() {
        validateTargetsForStrategy();
        activeStrategy.measure(this);
        activeStrategy.display(this);
        setContinuityFeedbackForStrategy(activeStrategy.getState().isContinuityDetected());
    }

    void updateReadingForStrategy() {
        updateReading();
    }

    /**
     * Queue one bounded meter update after the current event-loop turn.  This
     * is used by solver-time instruments after a completed accepted operation;
     * it is intentionally not a recursive solver callback and never originates
     * from draw/display code.
     */
    void requestDeferredMeasurementUpdateForStrategy(final InstrumentModeStrategy strategy) {
        if (strategy == null || activeStrategy != strategy || deferredMeasurementUpdateQueued)
            return;
        deferredMeasurementUpdateQueued = true;
        deferredMeasurementStrategy = strategy;
        final int requestEpoch = ++deferredMeasurementUpdateEpoch;
        Scheduler.get().scheduleDeferred(new Scheduler.ScheduledCommand() {
            public void execute() {
                runDeferredMeasurementUpdate(requestEpoch, strategy);
            }
        });
    }

    /**
     * The accepted-step callback only queues meter work.  CirSim calls this
     * after that callback has returned, at the outer update boundary, so a
     * bounded voltage transaction never recursively runs from a solver
     * callback.  The scheduled command above remains necessary for accepted
     * operations completed outside an ordinary UI update.
     */
    void completeDeferredMeasurementUpdateAfterSolverStep() {
        if (!deferredMeasurementUpdateQueued)
            return;
        runDeferredMeasurementUpdate(deferredMeasurementUpdateEpoch,
            deferredMeasurementStrategy);
    }

    private void runDeferredMeasurementUpdate(int requestEpoch,
            InstrumentModeStrategy requestedStrategy) {
        if (!deferredMeasurementUpdateQueued || requestEpoch != deferredMeasurementUpdateEpoch ||
                requestedStrategy == null || requestedStrategy != deferredMeasurementStrategy)
            return;
        deferredMeasurementUpdateQueued = false;
        deferredMeasurementStrategy = null;
        if (activeStrategy != requestedStrategy || !isCurrentPlayerInteractionAllowed() ||
                sim.activeMeasurementOverlay || sim.solverExecutor.isUnavailable())
            return;
        updateReading();
    }

    private void invalidateDeferredMeasurementUpdate() {
        deferredMeasurementUpdateQueued = false;
        deferredMeasurementStrategy = null;
        deferredMeasurementUpdateEpoch++;
    }

    /** Current CircuitJS time is read only to schedule a later bounded capture. */
    double getSimulationTimeForStrategy() {
        return sim.t;
    }

    void setInstrumentDisplayForStrategy(String text) {
        setInstrumentStatusForStrategy("");
        if (activeStrategy.getId().equals("DC_VOLTAGE")) {
            String prior = readingLabel.getText();
            if (!text.equals(prior)) {
                dcVoltageDisplayChangeCount++;
                if ("--- V".equals(text))
                    dcVoltagePlaceholderDisplayCount++;
            }
        }
        readingLabel.setText(text);
        String displayed = readingLabel.getText();
        readingLabel.getElement().setAttribute("data-compact-reading",
            Boolean.toString(displayed != null && displayed.length() > 12));
    }

    void setInstrumentStatusForStrategy(String text) {
        statusLabel.setText(text);
        statusLabel.setVisible(text != null && text.length() > 0);
    }

    ProbeTarget getRedProbeForStrategy() {
        return redProbe;
    }

    ProbeTarget getBlackProbeForStrategy() {
        return blackProbe;
    }

    ProbeTarget getChannelTwoProbeForStrategy() {
        return channelTwoProbe;
    }

    void clearChannelTwoProbeForStrategy() {
        channelTwoProbe = null;
        sim.repaint();
    }

    private boolean isPlacingChannelTwo() {
        return activeStrategy instanceof OscilloscopeInstrumentMode &&
            ((OscilloscopeInstrumentMode) activeStrategy).isPlacingChannelTwo();
    }

    double measureDcVoltageForStrategy(ProbeTarget red, ProbeTarget black) {
        return measurementAdapter.measureDcVoltage(red, black);
    }

    VoltageMeasurementResult measureDcVoltageResultForStrategy(ProbeTarget red,
            ProbeTarget black) {
        return measurementAdapter.measureDcVoltageResult(red, black);
    }

    VoltageMeasurementResult measureAcVoltageForStrategy(ProbeTarget red,
            ProbeTarget black) {
        return measurementAdapter.measureAcVoltage(red, black);
    }

    MeasurementReferencePolicy.Result assessDifferentialReferenceForStrategy(
            ProbeTarget red, ProbeTarget black) {
        return measurementAdapter.assessDifferentialReference(red, black);
    }

    SolverTimeObservationService.Subscription observeDifferentialVoltageForStrategy(
            ProbeTarget red, ProbeTarget black) {
        return measurementAdapter.observeDifferentialVoltage(red, black);
    }

    void stopObservingDifferentialVoltageForStrategy(
            SolverTimeObservationService.Subscription samples) {
        measurementAdapter.stopObservingDifferentialVoltage(samples);
    }

    SeriesMeterShunt seriesMeterForStrategy() { return sim.seriesMeter; }

    LogicProbe logicProbeForStrategy() { return sim.logicProbe; }

    /**
     * Takes the mA range or the logic probe out of the circuit: left across an open
     * part either would stand in for it, so nothing is judged while one is connected.
     */
    void removeInsertedInstrument() {
        if (activeStrategy instanceof DcCurrentInstrumentMode ||
                activeStrategy instanceof LogicProbeInstrumentMode) {
            setActiveMode("NONE", true);
            updateReading();
        }
    }

    void connectScopeInputForStrategy(int channel, ProbeTarget tip, ProbeTarget ground) {
        sim.scopeInputs.connect(channel, tip, ground);
    }

    void disconnectScopeInputForStrategy(int channel) {
        sim.scopeInputs.disconnect(channel);
    }

    void configureScopeControlsForStrategy(String[] labels, boolean held,
            boolean placingChannelTwo) {
        for (int i = 0; i < scopeButtons.length; i++)
            scopeButtons[i].setText(labels[i]);
        scopeButtons[OscilloscopeInstrumentMode.HOLD].setStyleName("chsel", held);
        scopeButtons[OscilloscopeInstrumentMode.PLACE].setStyleName("chsel", placingChannelTwo);
    }

    private void setScopeButtonsEnabled(boolean enabled) {
        for (int i = 0; i < scopeButtons.length; i++)
            scopeButtons[i].setEnabled(enabled);
    }

    /**
     * Paints a bounded, read-only projection of the active scope capture into
     * the native meter screen. It never advances or reads CircuitJS on its own;
     * the screen already holds accepted solver-time samples.
     */
    void renderScopeScreenForStrategy(ScopeScreen screen) {
        if (scopeTraceCanvas == null)
            return;
        Graphics graphics = new Graphics(scopeTraceCanvas.getContext2d());
        graphics.setColor("#0e171b");
        graphics.fillRect(0, 0, SCOPE_TRACE_WIDTH, SCOPE_TRACE_HEIGHT);
        graphics.setColor("#34515a");
        graphics.setLineWidth(1);
        final int graphTop = 14;
        final int graphHeight = 128;
        for (int i = 0; i <= 10; i++) {
            int x = i * (SCOPE_TRACE_WIDTH - 1) / 10;
            graphics.drawLine(x, graphTop, x, graphTop + graphHeight);
        }
        for (int i = 0; i <= 2 * OscilloscopeInstrumentMode.HALF_DIVISIONS; i++) {
            int y = graphTop + i * graphHeight / (2 * OscilloscopeInstrumentMode.HALF_DIVISIONS);
            graphics.drawLine(0, y, SCOPE_TRACE_WIDTH - 1, y);
        }
        graphics.setColor("#7f9aa2");
        graphics.drawLine(0, graphTop + graphHeight / 2, SCOPE_TRACE_WIDTH - 1,
            graphTop + graphHeight / 2);
        graphics.setFont(new Font("monospace", Font.BOLD, 8));
        graphics.setColor("#d5f7cc");
        graphics.drawString(screen.header, 3, 10);
        int captionY = SCOPE_TRACE_HEIGHT - 14;
        for (int t = 0; t < screen.traces.length; t++) {
            ScopeScreen.Trace trace = screen.traces[t];
            if (trace.caption != null) {
                graphics.setColor(trace.color);
                graphics.drawString(trace.caption, 3, captionY);
                captionY += 11;
            }
            drawScopeTrace(graphics, screen, trace, graphTop, graphHeight);
        }
        scopeTraceCanvas.getElement().setAttribute("aria-label",
            "Oscilloscope: " + screen.description());
    }

    private void drawScopeTrace(Graphics graphics, ScopeScreen screen, ScopeScreen.Trace trace,
            int graphTop, int graphHeight) {
        if (!trace.drawable || !finite(screen.viewStart) || !finite(screen.captureSeconds) ||
                screen.captureSeconds <= 0 || !finite(trace.voltsPerDivision) ||
                trace.voltsPerDivision <= 0)
            return;
        double pixelsPerVolt = (graphHeight / (2.0 * OscilloscopeInstrumentMode.HALF_DIVISIONS)) /
            trace.voltsPerDivision;
        int priorX = Integer.MIN_VALUE;
        int priorY = 0;
        double priorTime = Double.NaN;
        graphics.setColor(trace.color);
        graphics.setLineWidth(1.25);
        for (int i = 0; i < trace.samples.length; i++) {
            SolverTimeSample sample = trace.samples[i];
            if (sample == null || sample.getTime() < screen.viewStart ||
                    sample.getTime() > screen.viewStart + screen.captureSeconds) {
                priorX = Integer.MIN_VALUE;
                continue;
            }
            int x = clamp((int)Math.round((sample.getTime() - screen.viewStart) *
                (SCOPE_TRACE_WIDTH - 1) / screen.captureSeconds), 0, SCOPE_TRACE_WIDTH - 1);
            int y = clamp((int)Math.round(graphTop + graphHeight * .5 -
                (sample.getValue() - trace.offset) * pixelsPerVolt), graphTop,
                graphTop + graphHeight);
            if (priorX != Integer.MIN_VALUE && isSafeScopeSegment(priorTime,
                    sample.getTime(), screen.maximumGap))
                graphics.drawLine(priorX, priorY, x, y);
            priorX = x;
            priorY = y;
            priorTime = sample.getTime();
        }
    }

    ActiveMeasurementReadiness getActiveMeasurementReadinessForStrategy(ProbeTarget red,
            ProbeTarget black) {
        return measurementAdapter.getActiveMeasurementReadiness(red, black,
            activeStrategy == null ? null : activeStrategy.getMode());
    }

    /** Preflight a declared observation before it selects its instrument mode. */
    ActiveMeasurementReadiness getActiveMeasurementReadinessForMode(String modeId,
            ProbeTarget red, ProbeTarget black) {
        return measurementAdapter.getActiveMeasurementReadiness(red, black,
            modeRegistry.get(modeId).getMode());
    }

    double measureResistanceForStrategy(ProbeTarget red, ProbeTarget black) {
        InstrumentModeStrategy strategy = activeStrategy;
        double reading = measurementAdapter.measureResistance(red, black,
            strategy == null ? null : strategy.getMode());
        return activeStrategy == strategy && redProbe == red && blackProbe == black &&
            strategy != null && !strategy.getState().isRefreshPending() &&
            sim.isChallengeInteractionEnabled() && sim.getBoardPowerController().isElectricallyUnpowered() ?
            reading : Double.NaN;
    }

    /** A completed active-test result may coexist with a block on the next injection. */
    boolean canDisplayCompletedMeasurementForStrategy(InstrumentModeStrategy strategy,
            ProbeTarget red, ProbeTarget black) {
        if (strategy == null || activeStrategy != strategy ||
                !isCompletedMeasurementMode(strategy.getId()) ||
                redProbe != red || blackProbe != black || red == null || black == null ||
                !red.isValid() || !black.isValid() || !sim.isChallengeInteractionEnabled() ||
                !sim.getBoardPowerController().isElectricallyUnpowered() ||
                sim.activeMeasurementOverlay) return false;
        ActiveMeasurementReadiness readiness = getActiveMeasurementReadinessForStrategy(red, black);
        return canRetainCompletedMeasurementAtReadiness(strategy.getId(), true, readiness);
    }

    /** Shared retained-reading policy; READY admits refresh and DISCHARGE only retains a past sample. */
    static boolean canRetainCompletedMeasurementAtReadiness(String modeId, boolean completed,
            ActiveMeasurementReadiness readiness) {
        return completed && isCompletedMeasurementMode(modeId) &&
            (readiness == ActiveMeasurementReadiness.READY || readiness == ActiveMeasurementReadiness.DISCHARGE);
    }

    private static boolean isCompletedMeasurementMode(String modeId) {
        return "RESISTANCE".equals(modeId) || "CONTINUITY".equals(modeId) || "DIODE".equals(modeId) ||
            CapacitanceInstrumentMode.ID.equals(modeId);
    }

    CapacitanceReading measureCapacitanceForStrategy(InstrumentModeStrategy strategy,
            ProbeTarget red, ProbeTarget black) {
        if (strategy == null || activeStrategy != strategy || redProbe != red || blackProbe != black ||
                strategy.getState().isRefreshPending() || !isMeasurementAllowedForStrategy(strategy, red, black))
            return null;
        CapacitanceReading reading = measurementAdapter.measureCapacitance(red, black,
            strategy.getMode());
        return activeStrategy == strategy && redProbe == red && blackProbe == black &&
            !strategy.getState().isRefreshPending() && sim.isChallengeInteractionEnabled() &&
            sim.getBoardPowerController().isElectricallyUnpowered() ? reading : null;
    }

    /** Places the probes in the CAP mode and returns the reading it captures. */
    CapacitanceReading setCapacitanceProbesForDeveloperVerification(ProbeTarget red,
            ProbeTarget black) {
        setActiveMode(CapacitanceInstrumentMode.ID, true);
        redProbe = red;
        blackProbe = black;
        activeStrategy.refresh(this);
        updateReading();
        return ((CapacitanceInstrumentMode) activeStrategy).getLatest();
    }

    DiodeMeasurementResult measureDiodeForStrategy(InstrumentModeStrategy strategy,
            ProbeTarget red, ProbeTarget black) {
        if (strategy == null || activeStrategy != strategy || redProbe != red || blackProbe != black ||
                strategy.getState().isRefreshPending() || !isMeasurementAllowedForStrategy(strategy, red, black))
            return null;
        ActiveMeasurementSession session = new ActiveMeasurementSession(sim, red, black);
        try {
            if (!session.hasValidTargets())
                return null;
            DiodeMeasurementResult result = measurementAdapter.measureDiode(red, black, strategy.getMode());
            return activeStrategy == strategy && redProbe == red && blackProbe == black &&
                !strategy.getState().isRefreshPending() && sim.isChallengeInteractionEnabled() &&
                sim.getBoardPowerController().isElectricallyUnpowered() &&
                !sim.activeMeasurementOverlay && sim.stopMessage == null &&
                sim.isGeneratedRuntimeSettled() && session.hasValidTargets() ? result : null;
        } finally {
            session.close();
        }
    }

    boolean isMeasurementAllowedForStrategy(InstrumentModeStrategy strategy,
            ProbeTarget red, ProbeTarget black) {
        if (strategy == null || red == null || black == null || !red.isValid() || !black.isValid())
            return false;
        if (!sim.isChallengeInteractionEnabled())
            return false;
        if (strategy.getPowerPolicy() == InstrumentPowerPolicy.UNPOWERED_ONLY)
            return measurementAdapter.isActiveMeasurementAllowed(red, black, strategy.getMode());
        if (strategy.getPowerPolicy() == InstrumentPowerPolicy.POWERED_ONLY)
            return !sim.getBoardPowerController().isElectricallyUnpowered();
        return true;
    }

    void validateTargetsForStrategy() {
        if (redProbe != null && !redProbe.isValid())
            redProbe = null;
        if (blackProbe != null && !blackProbe.isValid())
            blackProbe = null;
        if (channelTwoProbe != null && !channelTwoProbe.isValid())
            channelTwoProbe = null;
        if (redProbe == null || blackProbe == null) {
            activeStrategy.getState().setContinuityDetected(false);
            setContinuityFeedbackForStrategy(false);
        }
    }

    void prepareContinuityFeedbackForStrategy() {
        continuityFeedback.prepare();
    }

    void setContinuityFeedbackForStrategy(boolean active) {
        continuityLabel.setVisible(active);
        boolean audible = active;
        if (active && activeStrategy != null && "CONTINUITY".equals(activeStrategy.getId())) {
            ActiveMeasurementReadiness readiness = getActiveMeasurementReadinessForStrategy(redProbe, blackProbe);
            // The captured indicator can stay visible, but an old continuity result
            // must not keep sounding while stored energy blocks a new injection.
            audible = readiness == ActiveMeasurementReadiness.READY;
        }
        continuityFeedback.setActive(audible);
    }

    void finishActiveMeasurementForStrategy() {
        sim.finishActiveMeasurementBeforeInstrumentExit();
    }

    private void pressScopeControl(int control) {
        if (!isCurrentPlayerInteractionAllowed() || !(activeStrategy instanceof OscilloscopeInstrumentMode))
            return;
        if (control == OscilloscopeInstrumentMode.EXIT) {
            toggleMode("SCOPE");
            updateReading();
            return;
        }
        ((OscilloscopeInstrumentMode) activeStrategy).press(this, control);
    }

    BenchGenerator generator() { return sim.benchGenerator; }

    /** Redraws the thermometer as parts warm or the selection moves; other modes ignore it. */
    void refreshThermometer() {
        if (activeStrategy instanceof TemperatureInstrumentMode && sim.isChallengeInteractionEnabled())
            activeStrategy.display(this);
    }

    /** The installed or loose part the player has selected, or null. */
    String getSelectedPartIdForStrategy() {
        GeneratedBoardInstance instance = sim.getGeneratedBoardInstance();
        if (instance == null || sim.pcbWorkbenchController == null) return null;
        PcbWorkbenchRenderer renderer = sim.pcbWorkbenchController.getRenderer();
        String componentId = renderer.getSelectedComponentId();
        if (componentId == null) return renderer.getSelectedPartId();
        PhysicalPart<?> part = instance.getPhysicalBoardRuntime().getInstalledPart(componentId);
        return part == null ? null : part.getId();
    }

    double getPartCelsiusForStrategy(String partId) {
        return sim.getGeneratedBoardInstance().getPhysicalBoardRuntime().getThermal().celsius(partId);
    }

    /** For a reading redrawn every frame: the screen is only touched when it changes. */
    void setSteadyInstrumentDisplayForStrategy(String text, String status) {
        if (!text.equals(readingLabel.getText())) {
            readingLabel.setText(text);
            readingLabel.getElement().setAttribute("data-compact-reading", "false");
        }
        if (!status.equals(statusLabel.getText()) ||
                status.length() > 0 != statusLabel.isVisible())
            setInstrumentStatusForStrategy(status);
    }

    void configureGeneratorControlsForStrategy(String[] labels, boolean outputOn) {
        for (int i = 0; i < generatorButtons.length; i++)
            generatorButtons[i].setText(labels[i]);
        generatorButtons[GeneratorInstrumentMode.OUTPUT].setStyleName("chsel", outputOn);
    }

    private void setGeneratorButtonsEnabled(boolean enabled) {
        for (int i = 0; i < generatorButtons.length; i++)
            generatorButtons[i].setEnabled(enabled);
    }

    private void pressGeneratorControl(int control) {
        if (!isCurrentPlayerInteractionAllowed() || !(activeStrategy instanceof GeneratorInstrumentMode))
            return;
        if (control == GeneratorInstrumentMode.EXIT) {
            toggleMode("GENERATOR");
            updateReading();
            return;
        }
        ((GeneratorInstrumentMode) activeStrategy).press(this, control);
        sim.repaint();
    }

    private void drawClip(Graphics graphics, ProbeTarget target, Color color, String label) {
        if (target == null || !target.isValid())
            return;
        Point point = target.getMarkerPoint();
        if (point == null)
            return;
        drawProbe(graphics, target, color);
        // A small tag above the clip, clear of the part it is on.
        graphics.context.save();
        graphics.setFont(new Font("sans-serif", Font.BOLD, 8));
        graphics.setColor(Color.white);
        graphics.context.setTextAlign("right");
        graphics.drawString(label, point.x - PROBE_MARKER_RADIUS, point.y - PROBE_MARKER_RADIUS);
        graphics.context.restore();
    }

    private InstrumentModeState getModeState(String id) {
        return modeRegistry.get(id).getState();
    }

    private void drawProbe(Graphics graphics, ProbeTarget target, Color color) {
        if (target == null || !target.isValid())
            return;
        Point point = target.getMarkerPoint();
        if (point == null)
            return;
        graphics.setColor(Color.white);
        graphics.fillOval(point.x - PROBE_MARKER_RADIUS, point.y - PROBE_MARKER_RADIUS,
            PROBE_MARKER_RADIUS * 2 + 1, PROBE_MARKER_RADIUS * 2 + 1);
        graphics.setColor(color);
        graphics.fillOval(point.x - 3, point.y - 3, 7, 7);
    }
}
