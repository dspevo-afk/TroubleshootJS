package com.lushprojects.circuitjs1.client;

import java.util.HashMap;
import java.util.Vector;

import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.event.dom.client.ChangeEvent;
import com.google.gwt.event.dom.client.ChangeHandler;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.ListBox;
import com.google.gwt.user.client.ui.VerticalPanel;
import com.google.gwt.user.client.ui.HorizontalPanel;
import com.google.gwt.user.client.ui.PopupPanel;
import com.google.gwt.event.logical.shared.CloseEvent;
import com.google.gwt.event.logical.shared.CloseHandler;
import com.google.gwt.core.client.JavaScriptObject;
import com.google.gwt.dom.client.NativeEvent;
import com.google.gwt.user.client.Window;
import com.google.gwt.canvas.client.Canvas;
import com.google.gwt.canvas.dom.client.Context2d;

class PcbWorkbenchController implements WorkbenchCapabilityContext {
    private final CirSim sim;
    private final GeneratedBoardInstance instance;
    private final BoardModificationController modifications;
    private final PcbWorkbenchRenderer renderer;
    private final WorkbenchRenderHost renderHost;
    private final VerticalPanel panel = new VerticalPanel();
    private final VerticalPanel ticketPanel = new VerticalPanel();
    /** Direct toolbar access to the board's own customer controls (e.g. START). */
    private final HorizontalPanel boardControls = new HorizontalPanel();
    private final VerticalPanel partsPanel = new VerticalPanel();
    private final Label feedback = new Label();
    private PopupPanel componentMenu;
    private Object componentMenuLease;
    private Boolean lastDetachmentReady;
    private PhysicalPart<?> draggedPart;
    private String draggedFromComponent;
    private int dragStartX, dragStartY, dragX, dragY;
    private boolean partDragging;
    private PopupPanel interactionNotice;
    private com.google.gwt.user.client.Timer noticeTimer;
    private BenchPowerPanel benchPowerPanel;
    private final VerticalPanel viewPanel = new VerticalPanel();
    private final Label viewFeedback = new Label();
    private final Label jumperStatus = new Label();
    private boolean cutMode;
    private PcbBoardSide faceBeforeTab = PcbBoardSide.TOP;
    private Button cutButton;
    private JavaScriptObject viewListeners;
    private JavaScriptObject viewFrame;
    private int viewFrameRequests, viewFramesPresented, viewFramesSkipped;
    private double lastViewRequestTime, maximumViewLatencyMs, maximumViewDrawMs;
    private boolean panning;
    private boolean tabViewHeld;
    private int panX, panY;
    private final boolean quickPlay;
    private VerticalPanel sidebar;
    private boolean attachedToSidebar;
    private final Object benchInstrumentOwner = new Object();
    private String finishFeedbackText = "";
    private String customerRetestFeedbackText = "";
    /*
     * Keep references to the handlers that the player-facing widgets really
     * receive.  The developer lifecycle verifier uses these references to
     * replay a retained callback after its owner has been replaced; no test
     * only callback is synthesized.
     */
    private final HashMap<String, ClickHandler> semanticOperationHandlers =
        new HashMap<String, ClickHandler>();
    private ClickHandler lastSemanticOperationHandler;
    private ClickHandler lastCustomerRetestHandler;
    private ClickHandler lastFinishHandler;
    private ClickHandler lastPhysicalActionHandler;

    private boolean isCurrentOwner() {
        return sim.getGeneratedBoardInstance() == instance &&
            sim.pcbWorkbenchController == this;
    }

    private boolean isCurrentOwner(GeneratedChallengeController challenge) {
        return isCurrentOwner() && sim.getGeneratedChallengeController() == challenge;
    }

    private boolean isCurrentPhysicalActionable() {
        return isCurrentOwner() && sim.isChallengeInteractionEnabled();
    }

    private boolean isCurrentSemanticActionable(GeneratedChallengeController challenge) {
        return isCurrentOwner(challenge) && sim.isGeneratedSemanticInteractionEnabled();
    }

    ClickHandler getSemanticOperationHandlerForDeveloperVerification(String stableId) {
        return stableId == null ? null : semanticOperationHandlers.get(stableId);
    }

    boolean isSemanticOperationControlEnabledForDeveloperVerification(String stableId) {
        GeneratedBoardOperation operation = instance.getOperationCatalog().find(stableId);
        if (!isCurrentOwner() || operation == null) return false;
        int matches = 0;
        boolean enabled = false;
        for (int i = 0; i < ticketPanel.getWidgetCount(); i++) {
            if (!(ticketPanel.getWidget(i) instanceof Button)) continue;
            Button button = (Button) ticketPanel.getWidget(i);
            if (operation.getPlayerLabel().equals(button.getText())) {
                matches++;
                enabled = button.isEnabled();
            }
        }
        return matches == 1 && enabled;
    }

    ClickHandler getLastSemanticOperationHandlerForDeveloperVerification() {
        return lastSemanticOperationHandler;
    }

    ClickHandler getCustomerRetestHandlerForDeveloperVerification() {
        return lastCustomerRetestHandler;
    }

    ClickHandler getFinishHandlerForDeveloperVerification() {
        return lastFinishHandler;
    }

    ClickHandler getPhysicalActionHandlerForDeveloperVerification() {
        return lastPhysicalActionHandler;
    }

    PcbWorkbenchController(CirSim sim, GeneratedBoardInstance instance,
            BoardModificationController modifications, PcbBoardLayout layout,
            VerticalPanel sidebar, boolean quickPlay) {
        this(sim, instance, modifications, layout, sidebar, quickPlay, true);
    }

    PcbWorkbenchController(CirSim sim, GeneratedBoardInstance instance,
            BoardModificationController modifications, PcbBoardLayout layout,
            VerticalPanel sidebar, boolean quickPlay, boolean attachToSidebar) {
        this.sim = sim;
        this.instance = instance;
        this.modifications = modifications;
        this.quickPlay = quickPlay;
        renderer = new PcbWorkbenchRenderer(instance, modifications, layout);
        renderHost = new WorkbenchRenderHost(sim, instance, modifications, renderer);
        final CirSim simulation = sim;
        renderer.setLooseProjectionTransitionListener(
            new PcbWorkbenchRenderer.LooseProjectionTransitionListener() {
                public void onLooseProjectionTransition() {
                    if (!isCurrentOwner())
                        return;
                    if (simulation.instrumentController != null)
                        simulation.instrumentController.onPhysicalProjectionChanged();
                }
            });
        ticketPanel.setStyleName("tsj-component-panel");
        ticketPanel.getElement().setAttribute("aria-label", "Service ticket");
        ticketPanel.setVisible(false);
        boardControls.setStyleName("tsj-board-controls");
        boardControls.getElement().setAttribute("aria-label", "Board controls");
        boardControls.setVisible(false);
        panel.setStyleName("tsj-component-panel");
        panel.getElement().setAttribute("aria-label", "Component");
        panel.setVisible(false);
        partsPanel.setStyleName("tsj-component-panel");
        partsPanel.getElement().setAttribute("aria-label", "Parts Tray");
        viewPanel.setStyleName("tsj-component-panel");
        viewPanel.getElement().setAttribute("aria-label", "Board view");
        viewFeedback.getElement().setAttribute("role", "status");
        rebuildViewPanel();
        if (attachToSidebar)
            attachToSidebar(sidebar);
    }

    void attachToSidebar(VerticalPanel targetSidebar) {
        if (attachedToSidebar) {
            if (sidebar != targetSidebar)
                throw new IllegalStateException("Workbench is attached to another sidebar");
            return;
        }
        if (targetSidebar == null)
            throw new IllegalArgumentException("Missing workbench sidebar");
        sidebar = targetSidebar;
        try {
            if (benchPowerPanel == null) benchPowerPanel = new BenchPowerPanel(sim, instance);
            sidebar.add(benchPowerPanel);
            benchPowerPanel.start();
            sidebar.add(viewPanel);
            sidebar.add(ticketPanel);
            sidebar.add(boardControls);
            sidebar.add(panel);
            sidebar.add(partsPanel);
            attachedToSidebar = true;
            // Normal players use the drawer. Detached/developer renderer fixtures
            // retain their canonical tray projection as an independent geometry oracle.
            if (sim.playerSessionController != null) renderer.enableTrayDrawer();
            viewListeners = installViewListeners(this, sim.cv.getElement());
            sim.cv.getElement().setAttribute("role", "group");
            sim.cv.getElement().setAttribute("aria-label",
                "Circuit board. Use the Board view button to place probes and choose parts from the keyboard.");
            sim.registerAttachedPcbWorkbenchForDeveloperVerification(this);
        } catch (Throwable failure) {
            try {
                detachFromSidebar();
            } catch (Throwable cleanup) {
                if (cleanup != failure) failure.addSuppressed(cleanup);
            }
            rethrowAttachFailure(failure);
        }
    }

    void detachFromSidebar() {
        Throwable failure = null;
        try { suspendBenchInstrument(benchInstrumentOwner); }
        catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
        try { suspendTrayDrawer(this); }
        catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
        try { closeComponentMenu(); }
        catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
        try { closeInteractionNotice(); }
        catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
        try { cancelViewFrame(viewFrame); }
        catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
        viewFrame = null;
        try { tabView(false); }
        catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
        try { cancelViewGesture(); }
        catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
        try {
            sim.cv.getElement().removeAttribute("role");
            sim.cv.getElement().removeAttribute("aria-label");
        }
        catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
        try { removeViewListeners(viewListeners); }
        catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
        viewListeners = null;
        VerticalPanel attachedSidebar = sidebar;
        if (attachedSidebar != null) {
            try { attachedSidebar.remove(ticketPanel); }
            catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
            try { attachedSidebar.remove(boardControls); }
            catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
            try { attachedSidebar.remove(panel); }
            catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
            try { attachedSidebar.remove(partsPanel); }
            catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
            try { attachedSidebar.remove(viewPanel); }
            catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
            try {
                if (benchPowerPanel != null) attachedSidebar.remove(benchPowerPanel);
            } catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
        }
        try {
            if (benchPowerPanel != null) benchPowerPanel.stop();
        } catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
        attachedToSidebar = false;
        try { sim.unregisterAttachedPcbWorkbenchForDeveloperVerification(this); }
        catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
        sidebar = null;
        rethrowDetachFailure(failure);
    }

    void disposeForDeveloperVerification() {
        Throwable failure = null;
        try { detachFromSidebar(); }
        catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
        try { renderHost.detach(); }
        catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
        try { ticketPanel.clear(); boardControls.clear(); }
        catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
        try { panel.clear(); }
        catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
        try { partsPanel.clear(); }
        catch (Throwable cleanup) { failure = retainDetachFailure(failure, cleanup); }
        rethrowDetachFailure(failure);
    }

    private static Throwable retainDetachFailure(Throwable primary, Throwable cleanup) {
        if (primary == null) return cleanup;
        if (cleanup != null && cleanup != primary) primary.addSuppressed(cleanup);
        return primary;
    }

    private static void rethrowAttachFailure(Throwable failure) {
        if (failure instanceof Error) throw (Error)failure;
        if (failure instanceof RuntimeException) throw (RuntimeException)failure;
        throw new IllegalStateException("PCB workbench attach failed", failure);
    }

    private static void rethrowDetachFailure(Throwable failure) {
        if (failure == null) return;
        if (failure instanceof Error) throw (Error)failure;
        if (failure instanceof RuntimeException) throw (RuntimeException)failure;
        throw new IllegalStateException("PCB workbench detach failed", failure);
    }

    boolean isAttachedToSidebarForDeveloperVerification() { return attachedToSidebar; }

    void draw(Graphics graphics, Rectangle area) {
        if (isCurrentOwner()) {
            if (sim.dialogIsShowing() || !sim.isChallengeInteractionEnabled()) {
                tabView(false); cancelViewGesture();
            }
            renderHost.draw(graphics, area);
            presentTrayDrawer();
            presentBenchInstrument();
            drawPartDrag(graphics);
        }
    }

    private void setTrayDrawer(boolean open, int scroll) {
        if (!isCurrentOwner() || !attachedToSidebar || !renderHost.isProduction()) return;
        if (draggedPart != null && !open) return;
        if (draggedPart != null && renderer.getTrayDrawer() != null) scroll = renderer.getTrayDrawer().scroll();
        if (renderer.setTrayDrawer(open, scroll)) { renderer.getViewport().dismiss(); requestViewFrame(); sim.repaint(); }
    }
    private void presentTrayDrawer() {
        PartsTrayViewport tray = renderer.getTrayDrawer();
        if (!attachedToSidebar || tray == null || !renderHost.isProduction()) return;
        projectTrayDrawer(this, sim.cv.getElement(), tray.isOpen(), tray.scroll(), tray.contentWidth(),
            tray.height(), renderer.loosePartCount(), draggedPart != null);
    }
    private static native void projectTrayDrawer(PcbWorkbenchController owner, com.google.gwt.dom.client.Element canvas,
            boolean open, int scroll, int width, int height, int count, boolean dragging) /*-{
        if (!$wnd.tsjTrayDrawer) return;
        $wnd.tsjTrayDrawer.present(owner, canvas, {open:open, scroll:scroll, width:width, height:height, count:count, dragging:dragging},
            $entry(function(show, offset) {
                owner.@com.lushprojects.circuitjs1.client.PcbWorkbenchController::setTrayDrawer(ZI)(show, offset);
            }));
    }-*/;
    private static native void suspendTrayDrawer(PcbWorkbenchController owner) /*-{
        if ($wnd.tsjTrayDrawer) $wnd.tsjTrayDrawer.suspend(owner);
    }-*/;

    /** Read-only presentation seam: no circuit, solution, or controller references cross it. */
    private void presentBenchInstrument() {
        if (!attachedToSidebar) return;
        if (!renderHost.isProduction()) { suspendBenchInstrument(benchInstrumentOwner); return; }
        // The meter sits on the bench, so it follows the same camera as the board,
        // including the Space loupe's magnification.
        PcbViewport.Transform camera = renderer.getViewport().current();
        Rectangle home = renderer.getMeterHome(), area = renderer.getViewport().getArea();
        projectBenchInstrument(benchInstrumentOwner, sim.cv.getElement(), camera.scale, camera.x, camera.y,
            area.x, area.y, area.width, area.height, home.x, home.y, home.width, home.height);
    }
    private static native void projectBenchInstrument(Object owner, com.google.gwt.dom.client.Element canvas,
            double scale, double x, double y, int ax, int ay, int aw, int ah,
            int hx, int hy, int hw, int hh) /*-{
        if ($wnd.tsjBenchInstruments) $wnd.tsjBenchInstruments.project(owner, canvas, {
            scale: scale, x: x, y: y, area: {x: ax, y: ay, width: aw, height: ah},
            home: {x: hx, y: hy, width: hw, height: hh}
        });
    }-*/;
    private static native void suspendBenchInstrument(Object owner) /*-{
        if ($wnd.tsjBenchInstruments) $wnd.tsjBenchInstruments.suspend(owner);
    }-*/;

    ProbeTarget findProbeTarget(int x, int y) {
        ProbeTarget target = !isCurrentOwner() ? null : renderer.hasViewportFixture() ?
            renderer.findProbeTarget(sim, x, y) : renderHost.resolve(renderHost.hit(x, y, true));
        if (renderer.wasTargetAmbiguous()) viewFeedback.setText("Several terminals overlap. Zoom in to choose one.");
        return target;
    }

    void cancelViewGesture() {
        cancelPartDrag();
        panning = false; renderer.getViewport().dismiss(); renderer.updateProjection();
    }
    /** Camera paints coalesce at display cadence without advancing the electrical simulation. */
    void requestViewFrame() {
        if (!isCurrentOwner() || !attachedToSidebar) return;
        viewFrameRequests++;
        lastViewRequestTime = viewClock();
        if (viewFrame == null) viewFrame = scheduleViewFrame(this);
    }
    private void presentViewFrame(JavaScriptObject token) {
        if (token != viewFrame) return;
        viewFrame = null;
        if (!isCurrentOwner() || !attachedToSidebar || sim.dialogIsShowing() ||
                !sim.isChallengeInteractionEnabled() || sim.activeMeasurementOverlay ||
                sim.analyzeFlag || sim.dcAnalysisFlag) {
            viewFramesSkipped++;
            return;
        }
        double started = viewClock();
        sim.backcontext.setTransform(1, 0, 0, 1, 0, 0);
        Graphics graphics = new Graphics(sim.backcontext);
        renderHost.draw(graphics, sim.circuitArea);
        presentTrayDrawer();
        presentBenchInstrument();
        drawPartDrag(graphics);
        sim.instrumentController.draw(graphics);
        if (sim.backcontext.getCanvas().getWidth() > 0 && sim.backcontext.getCanvas().getHeight() > 0) sim.cvcontext.drawImage(sim.backcontext.getCanvas(), 0.0, 0.0);
        viewFramesPresented++;
        maximumViewLatencyMs = Math.max(maximumViewLatencyMs, started - lastViewRequestTime);
        maximumViewDrawMs = Math.max(maximumViewDrawMs, viewClock() - started);
    }
    private static native double viewClock() /*-{ return $wnd.performance.now(); }-*/;
    private static native JavaScriptObject scheduleViewFrame(PcbWorkbenchController owner) /*-{
        var token = { id: 0 };
        token.id = $wnd.requestAnimationFrame($entry(function() {
            owner.@com.lushprojects.circuitjs1.client.PcbWorkbenchController::presentViewFrame(Lcom/google/gwt/core/client/JavaScriptObject;)(token);
        }));
        return token;
    }-*/;
    private static native void cancelViewFrame(JavaScriptObject token) /*-{
        if (token) $wnd.cancelAnimationFrame(token.id);
    }-*/;
    String viewFrameEvidenceForDeveloperVerification() {
        return "{\"requests\":" + viewFrameRequests + ",\"presented\":" + viewFramesPresented +
            ",\"skipped\":" + viewFramesSkipped + ",\"pending\":" + (viewFrame != null) +
            ",\"maxLatencyMs\":" + maximumViewLatencyMs + ",\"maxDrawMs\":" + maximumViewDrawMs + "}";
    }
    int viewFramesPresentedForDeveloperVerification() { return viewFramesPresented; }
    boolean hasPendingViewFrameForDeveloperVerification() { return viewFrame != null; }
    void pointerMove(int x, int y) {
        if (!isCurrentOwner()) return;
        PartsTrayViewport tray = renderer.getTrayDrawer();
        if (tray != null && y >= renderer.getViewport().getArea().height - 22)
            setTrayDrawer(true, tray.scroll());
        if (draggedPart != null) {
            dragX=x; dragY=y;
            if (Math.abs(x-dragStartX)+Math.abs(y-dragStartY)>8) partDragging=true;
        }
        if (panning) { renderer.getViewport().pan(x - panX, y - panY); panX = x; panY = y; }
        renderer.getViewport().moveCursor(x, y);
        if (panning || draggedPart != null || renderer.getViewport().isInspecting()) {
            renderer.updateProjection(); requestViewFrame();
        }
    }
    boolean beginPan(int button, boolean shift, int x, int y) {
        if (!isCurrentPhysicalActionable() || !renderer.getViewport().contains(x, y) ||
                renderer.trayContains(x, y) || renderer.getViewport().isInspecting()) return false;
        if (button != NativeEvent.BUTTON_MIDDLE && !(button == NativeEvent.BUTTON_LEFT && shift)) return false;
        panning = true; panX = x; panY = y; return true;
    }
    void endPan() { panning = false; }
    void beginPartDrag(int x,int y) {
        cancelPartDrag();
        if (!isCurrentPhysicalActionable() || !renderHost.isProduction() || !selectComponentAt(x,y)) return;
        draggedFromComponent=renderer.getSelectedComponentId();
        draggedPart=draggedFromComponent==null?instance.getPhysicalBoardRuntime().getPart(renderer.getSelectedPartId()):
            instance.getPhysicalBoardRuntime().getInstalledPart(draggedFromComponent);
        dragStartX=dragX=x; dragStartY=dragY=y;
        // The drawer chrome must release pointer hits before the first move.
        presentTrayDrawer();
    }
    void cancelPartDrag() {
        boolean hadPart=draggedPart!=null;
        draggedPart=null; draggedFromComponent=null; partDragging=false;
        if (hadPart) presentTrayDrawer();
    }
    private void drawPartDrag(Graphics graphics) {
        if (partDragging && draggedPart!=null && renderHost.isProduction())
            renderer.drawDraggedPart(graphics,draggedPart,draggedFromComponent,dragX-dragStartX,dragY-dragStartY);
    }
    void releasePartDrag(int x,int y) {
        PhysicalPart<?> part=draggedPart; String from=draggedFromComponent; boolean moved=partDragging;
        cancelPartDrag();
        if (!moved && part!=null && from==null && !part.isInstalled() && isCurrentPhysicalActionable()) {
            // A plain click on a loose tray part offers its install targets directly.
            openComponentMenu(x,y);
            return;
        }
        if (!moved || part==null || !isCurrentPhysicalActionable()) return;
        WorkbenchRenderHit drop=renderHost.dropHit(x,y);
        String message="Drop the part on the tray or a compatible board footprint.";
        try {
            if (!sim.getBoardPowerController().isElectricallyUnpowered()) message="Switch off board power before moving parts.";
            else if (instance.getPhysicalBoardRuntime().getPart(part.getId())!=part) message="That part is no longer on this workbench.";
            else if (renderHost.accepts(drop) && from!=null && drop.kind==WorkbenchRenderHit.Kind.TRAY &&
                    instance.getPhysicalBoardRuntime().getInstalledPart(from)==part) {
                WorkbenchOperation remove=WorkbenchOperation.forPart(WorkbenchOperation.REMOVE,part);
                if(isOperationAvailable(part,remove) && dispatchOperation(part,remove)) {
                    renderer.setSelectedComponentId(null); renderer.setSelectedPartId(part.getId());
                    message="Part moved to tray.";
                } else message=modifications.isDetachmentReady() ? "This part cannot be removed in its current state." :
                    "Wait for stored energy to discharge before moving parts.";
            } else if(renderHost.accepts(drop) && from==null && !part.isInstalled() && drop.kind==WorkbenchRenderHit.Kind.SLOT) {
                WorkbenchOperation install=WorkbenchOperation.forPartAtSlot(WorkbenchOperation.INSTALL,part,drop.id);
                if(isOperationAvailable(part,install) && dispatchOperation(part,install)) {
                    renderer.setSelectedPartId(null); renderer.setSelectedComponentId(drop.id);
                    message="Part installed.";
                } else message="That footprint is occupied or incompatible with this part.";
            }
        } catch(BoardModificationRejectedException failure) { message="Switch off board power before moving parts."; }
        if (!isCurrentOwner()) return;
        refresh(); sim.repaint(); showInteractionNotice(message);
    }
    private void closeInteractionNotice() {
        if(noticeTimer!=null)noticeTimer.cancel(); noticeTimer=null;
        if(interactionNotice!=null)interactionNotice.hide(); interactionNotice=null;
    }
    void showReworkTrip() {
        refresh();
        showInteractionNotice("The board switched off: it could not be simulated as wired. " +
            "Remove your last jumper or resolder your last cut.", 9000);
    }
    private void showInteractionNotice(String message) { showInteractionNotice(message, 3500); }
    private void showInteractionNotice(String message, int milliseconds) {
        closeInteractionNotice();
        final PopupPanel notice=new PopupPanel(); interactionNotice=notice;
        notice.setStyleName("tsj-interaction-notice"); notice.getElement().setAttribute("role","status");
        notice.getElement().setAttribute("aria-live","polite"); notice.add(new Label(message));
        notice.show(); notice.setPopupPosition(Math.max(8,(Window.getClientWidth()-notice.getOffsetWidth())/2),sim.cv.getAbsoluteTop()+12);
        noticeTimer=new com.google.gwt.user.client.Timer() { public void run() { if(interactionNotice==notice)closeInteractionNotice(); } };
        noticeTimer.schedule(milliseconds);
    }
    void wheel(int delta, int x, int y) {
        if (!isCurrentPhysicalActionable() || sim.dialogIsShowing()) return;
        PartsTrayViewport tray = renderer.getTrayDrawer();
        if (tray != null && tray.contains(x, y)) { setTrayDrawer(true, tray.scroll() + delta * 60); return; }
        renderer.getViewport().zoom(Math.pow(1.12, Math.max(-3, Math.min(3, -delta))), x, y);
        renderer.updateProjection(); requestViewFrame();
    }
    boolean space(boolean down, int x, int y) {
        if (!down) { cancelViewGesture(); requestViewFrame(); return true; }
        if (!isCurrentPhysicalActionable() || sim.dialogIsShowing()) return false;
        boolean handled = renderer.getViewport().inspect(x, y);
        renderer.updateProjection(); requestViewFrame(); return handled;
    }
    boolean tabView(boolean down) {
        if (!down) {
            if (!tabViewHeld) return false;
            tabViewHeld = false;
            if (isCurrentOwner() && attachedToSidebar) {
                renderer.setViewingFace(faceBeforeTab);
                rebuildViewPanel(); viewChanged();
            }
            return true;
        }
        if (tabViewHeld) return true;
        if (!isCurrentPhysicalActionable() || !attachedToSidebar || sim.dialogIsShowing()) return false;
        tabViewHeld = true;
        faceBeforeTab = renderer.getViewingFace();
        renderer.setViewingFace(PcbBoardSide.BOTTOM);
        rebuildViewPanel(); viewChanged();
        return true;
    }
    private void viewChanged() {
        renderer.updateProjection();
        sim.instrumentController.onPhysicalProjectionChanged();
        requestViewFrame();
    }
    void auditViewEvent(NativeEvent event) {
        if (!sim.troubleshootU01Verification) return;
        if ("mousemove".equals(event.getType()) && !panning && !renderer.getViewport().isInspecting()) return;
        PcbViewport.Transform permanent=renderer.getViewport().permanent(), current=renderer.getViewport().current();
        publishViewEvent(event, permanent.scale, permanent.x, permanent.y, current.scale, current.x, current.y,
            current.flipped, renderer.getViewport().isInspecting());
    }
    /** Developer-only observation of the actual native input path; never drives the controller. */
    private static native void publishViewEvent(NativeEvent event, double scale, double x, double y,
            double currentScale, double currentX, double currentY, boolean flipped, boolean inspecting) /*-{
        var root=$doc.documentElement;
        var events=JSON.parse(root.getAttribute('data-tsj-u01-input-events') || '[]');
        events.push({type:event.type,key:event.key || '',trusted:event.isTrusted===true,
            clientX:event.clientX,clientY:event.clientY,permanent:[scale,x,y],
            current:[currentScale,currentX,currentY],flipped:flipped,loupe:inspecting});
        if(events.length>128) events.shift();
        root.setAttribute('data-tsj-u01-input-events',JSON.stringify(events));
    }-*/;
    private Button viewButton(String text, final Runnable action) {
        Button button = new Button(text);
        button.addClickHandler(new ClickHandler() { public void onClick(ClickEvent event) {
            if (!isCurrentOwner()) return;
            cancelViewGesture(); action.run(); viewChanged();
        }});
        return button;
    }
    private void rebuildViewPanel() {
        viewPanel.clear();
        viewPanel.add(new Label("BOARD VIEW"));
        VerticalPanel controls = new VerticalPanel();
        controls.add(viewButton("Fit bench", new Runnable() { public void run() { renderer.fitWorkbench(); }}));
        viewPanel.add(controls);
        VerticalPanel zoom = new VerticalPanel();
        zoom.add(viewButton("Zoom +", new Runnable() { public void run() { zoomFromButton(1.5); }}));
        zoom.add(viewButton("Zoom -", new Runnable() { public void run() { zoomFromButton(1 / 1.5); }}));
        zoom.add(viewButton(renderer.getViewingFace() == PcbBoardSide.TOP ? "View bottom copper" : "View top copper",
            new Runnable() { public void run() {
                renderer.setViewingFace(renderer.getViewingFace().opposite()); rebuildViewPanel();
            }}));
        viewPanel.add(zoom);
        viewPanel.add(new Label("Wheel: zoom. Shift-drag or middle-drag: pan. Hold Space: inspection loupe. Hold Tab on the board: bottom view while held."));
        viewPanel.add(new Label(renderer.getViewingFace() == PcbBoardSide.TOP ? "Top side / top copper" : "Bottom side / bottom copper"));
        final ListBox components = new ListBox();
        components.getElement().setAttribute("aria-label", "Select component");
        components.addItem("Select component", "");
        Vector<String> ids = instance.getBoard().getComponentIds(); java.util.Collections.sort(ids);
        for (String id : ids) components.addItem(instance.getBoard().getComponent(id).getDisplayName(), id);
        components.addChangeHandler(new ChangeHandler() { public void onChange(ChangeEvent event) {
            if (!isCurrentOwner()) return;
            String id = components.getValue(components.getSelectedIndex());
            PcbComponentPlacement part = renderer.getLayoutForProvider().getComponent(id);
            if (part == null) return;
            renderer.setSelectedComponentId(id);
            rebuildPanel(); viewChanged();
        }});
        viewPanel.add(components);
        final ListBox pads = new ListBox();
        pads.getElement().setAttribute("aria-label", "Probe terminal");
        pads.addItem("Probe terminal", "");
        for (String id : ids) {
            BoardComponent part = instance.getBoard().getComponent(id);
            for (String padId : part.getPadIds()) if (renderer.canProbePad(padId))
                pads.addItem(part.getDisplayName() + " terminal " + instance.getBoard().getPad(padId).getTerminalId(), padId);
        }
        viewPanel.add(pads);
        VerticalPanel probes = new VerticalPanel();
        probes.add(viewButton("Place red probe", new Runnable() { public void run() { probeSelected(pads, NativeEvent.BUTTON_LEFT); }}));
        probes.add(viewButton("Place black probe", new Runnable() { public void run() { probeSelected(pads, NativeEvent.BUTTON_RIGHT); }}));
        viewPanel.add(probes);
        if (modifications.getCopperRepair() != null) addJumperControls(ids);
        viewPanel.add(viewFeedback);
    }

    /** E08: solder or remove a repair jumper between two board terminals. */
    private void addJumperControls(Vector<String> ids) {
        viewPanel.add(styledLabel("Repair jumper", "tsj-component-title"));
        viewPanel.add(new Label("Solder a jumper wire between two terminals. Switch the board off first."));
        final ListBox from = jumperPadList("Jumper from terminal", ids);
        final ListBox to = jumperPadList("Jumper to terminal", ids);
        viewPanel.add(from); viewPanel.add(to);
        VerticalPanel actions = new VerticalPanel();
        actions.add(viewButton("Solder jumper", new Runnable() { public void run() { changeJumper(from, to, true); }}));
        actions.add(viewButton("Remove jumper", new Runnable() { public void run() { changeJumper(from, to, false); }}));
        viewPanel.add(actions);
        jumperStatus.getElement().setAttribute("role", "status");
        viewPanel.add(jumperStatus);
        refreshJumperStatus();
        viewPanel.add(styledLabel("Cut tool", "tsj-component-title"));
        viewPanel.add(new Label("Switch the board off first. Copper runs on both sides. With the tool on, click a trace " +
            "on the side you are viewing to cut it, or a cut mark to resolder it. Right-click " +
            "leaves the tool."));
        cutButton = viewButton(cutMode ? "Stop cutting" : "Cut trace tool", new Runnable() {
            public void run() { setCutMode(!cutMode); }});
        viewPanel.add(cutButton);
    }

    /** A copper change refused by its owner arrives wrapped by the transactional state. */
    private static String copperRefusal(IllegalStateException failure, String action, String fallback) {
        Throwable cause = failure instanceof BoardModificationRejectedException ? failure :
            failure.getCause() instanceof BoardModificationRejectedException ? failure.getCause() : null;
        if (cause == null || cause.getMessage() == null) return fallback;
        return cause.getMessage().startsWith("Board modification") ?
            "Switch the board off before " + action + "." : cause.getMessage();
    }

    private static native boolean isPopoverClosed(com.google.gwt.dom.client.Element panel) /*-{
        if (!panel.hasAttribute('popover') || !panel.matches) return false;
        try { return !panel.matches(':popover-open'); } catch (unsupported) { return false; }
    }-*/;
    private void setCutMode(boolean on) {
        cutMode = on;
        if (cutButton != null) cutButton.setText(on ? "Stop cutting" : "Cut trace tool");
        viewFeedback.setText(on ? "Cut tool on: click a trace to cut it, or a cut mark to resolder it." : "");
    }

    /**
     * With the cut tool on, the left button cuts the intact trace under the pointer or resolders
     * the cut under it, and the right button leaves the tool. Returns true when the click is used;
     * a click that hits no copper still reaches probes and parts.
     */
    boolean handleCutClick(int button, int x, int y) {
        if (!cutMode) return false;
        // A closed Board view hides the tool's state, so it must not stay armed.
        if (isPopoverClosed(viewPanel.getElement())) { setCutMode(false); return false; }
        if (!isCurrentPhysicalActionable()) return false;
        if (button == NativeEvent.BUTTON_RIGHT) { setCutMode(false); return true; }
        if (button != NativeEvent.BUTTON_LEFT) return false;
        CopperRepairController repair = modifications.getCopperRepair();
        if (repair == null) return false;
        renderer.updateProjection();
        String cutMark = renderer.findCutMarkAt(x, y);
        String edge = cutMark == null ? renderer.findTraceEdgeAt(x, y) : null;
        if (cutMark == null && edge == null) {
            viewFeedback.setText("No visible trace there. It may be on the other side of the board.");
            return false;
        }
        if (!sim.getBoardPowerController().isElectricallyUnpowered()) {
            viewFeedback.setText("Switch the board off before cutting."); return true;
        }
        try {
            if (cutMark != null)
                viewFeedback.setText(repair.restoreTrace(cutMark) ? "Cut resoldered." : "That trace is already joined.");
            else viewFeedback.setText(repair.cutTrace(edge) ? "Trace cut." : "That trace is already cut.");
        } catch (IllegalStateException failed) {
            viewFeedback.setText(copperRefusal(failed, "cutting", "That cut could not be made."));
        }
        sim.repaint(); viewChanged();
        return true;
    }

    private ListBox jumperPadList(String label, Vector<String> ids) {
        ListBox list = new ListBox();
        list.getElement().setAttribute("aria-label", label);
        list.addItem(label, "");
        for (String id : ids) {
            BoardComponent part = instance.getBoard().getComponent(id);
            for (String padId : part.getPadIds()) if (renderer.canProbePad(padId))
                list.addItem(padLabel(padId), padId);
        }
        return list;
    }

    private String padLabel(String padId) {
        BoardPad pad = instance.getBoard().getPad(padId);
        return instance.getBoard().getComponent(pad.getComponentId()).getDisplayName() +
            " terminal " + pad.getTerminalId();
    }

    private void refreshJumperStatus() {
        CopperRepairController repair = modifications.getCopperRepair();
        if (repair == null) { jumperStatus.setText(""); return; }
        StringBuilder text = new StringBuilder();
        for (PcbConductorGraph.Jumper jumper : instance.getCurrentConductorSnapshot().getJumpers()) {
            if (text.length() > 0) text.append("; ");
            text.append(padLabel(jumper.firstPad)).append(" to ").append(padLabel(jumper.secondPad));
        }
        jumperStatus.setText(text.length() == 0 ? "No jumpers soldered." : "Jumpers: " + text);
    }

    private void changeJumper(ListBox from, ListBox to, boolean solder) {
        CopperRepairController repair = modifications.getCopperRepair();
        if (repair == null || !isCurrentPhysicalActionable()) return;
        String first = from.getValue(from.getSelectedIndex()), second = to.getValue(to.getSelectedIndex());
        if (first.length() == 0 || second.length() == 0) { viewFeedback.setText("Choose both terminals first."); return; }
        if (first.equals(second)) { viewFeedback.setText("Choose two different terminals."); return; }
        if (!sim.getBoardPowerController().isElectricallyUnpowered()) {
            viewFeedback.setText("Switch the board off before soldering."); return;
        }
        try {
            boolean changed = solder ? repair.addJumper(first, second) : repair.removeJumper(first, second);
            viewFeedback.setText(changed ? (solder ? "Jumper soldered." : "Jumper removed.") :
                (solder ? "Those terminals already have a jumper." : "There is no jumper between those terminals."));
        } catch (IllegalStateException failed) {
            viewFeedback.setText(copperRefusal(failed, "soldering", "That jumper could not be changed."));
        }
        refreshJumperStatus();
        sim.repaint();
    }
    private void zoomFromButton(double factor) {
        Rectangle area = renderer.getViewport().getArea();
        renderer.getViewport().zoom(factor, area.x + area.width / 2, area.y + area.height / 2);
    }
    private void probeSelected(ListBox pads, int button) {
        if (!isCurrentPhysicalActionable() || !sim.instrumentController.isHandlingPointerInput()) {
            viewFeedback.setText("Select a meter mode first."); return;
        }
        renderer.updateProjection();
        String id = pads.getValue(pads.getSelectedIndex()); Point point = renderer.getPadPoint(id);
        ProbeTarget target = point == null ? null : findProbeTarget(point.x, point.y);
        if (!(target instanceof BoardPadProbeTarget) || !id.equals(((BoardPadProbeTarget)target).getPadId())) {
            viewFeedback.setText("That terminal is outside this view or covered. Pan or zoom to it."); return;
        }
        // A placed probe answers any earlier refusal, so clear it.
        viewFeedback.setText("");
        sim.instrumentController.handlePointerInput(button, target); sim.repaint();
    }
    private static native JavaScriptObject installViewListeners(PcbWorkbenchController owner,
            com.google.gwt.dom.client.Element canvas) /*-{
        var cancel = $entry(function(e) {
            owner.@com.lushprojects.circuitjs1.client.PcbWorkbenchController::tabView(Z)(false);
            owner.@com.lushprojects.circuitjs1.client.PcbWorkbenchController::cancelViewGesture()();
            if(e) owner.@com.lushprojects.circuitjs1.client.PcbWorkbenchController::auditViewEvent(Lcom/google/gwt/dom/client/NativeEvent;)(e);
        });
        var focus = $entry(function(e) { if (e.target !== canvas) cancel(); });
        $wnd.addEventListener('blur', cancel); $doc.addEventListener('visibilitychange', cancel);
        $doc.addEventListener('pointercancel', cancel); $doc.addEventListener('focusin', focus);
        return { cancel: cancel, focus: focus };
    }-*/;
    private static native void removeViewListeners(JavaScriptObject listeners) /*-{
        if (!listeners) return;
        $wnd.removeEventListener('blur', listeners.cancel); $doc.removeEventListener('visibilitychange', listeners.cancel);
        $doc.removeEventListener('pointercancel', listeners.cancel); $doc.removeEventListener('focusin', listeners.focus);
    }-*/;

    boolean selectComponentAt(int x, int y) {
        if (!isCurrentPhysicalActionable())
            return false;
        WorkbenchRenderHit hit = renderHost.hit(x, y, false);
        String partId = renderHost.selectedPart(hit);
        if (partId != null) {
            renderer.setSelectedPartId(partId);
            renderer.setSelectedComponentId(null);
            rebuildPanel();
            rebuildPartsPanel();
            sim.repaint();
            return true;
        }
        String componentId = renderHost.selectedComponent(hit);
        renderer.setSelectedPartId(null);
        renderer.setSelectedComponentId(componentId);
        rebuildPanel();
        sim.repaint();
        return componentId != null;
    }

    void refresh() {
        if (!isCurrentOwner())
            return;
        rebuildTicket();
        rebuildPanel();
        rebuildPartsPanel();
        renderHost.scene();
        if (benchPowerPanel != null) benchPowerPanel.refreshReadings();
        lastDetachmentReady = Boolean.valueOf(modifications.isDetachmentReady());
    }

    void refreshStoredEnergyControls() {
        if (!isCurrentPhysicalActionable() ||
                !sim.getBoardPowerController().isElectricallyUnpowered())
            return;
        boolean ready = modifications.isDetachmentReady();
        if (lastDetachmentReady == null) {
            lastDetachmentReady = Boolean.valueOf(ready);
        } else if (lastDetachmentReady.booleanValue() != ready) {
            // Live discharge can change remove/lift availability after the
            // power-off panel was built. Retire stale popup callbacks too.
            closeComponentMenu();
            refresh();
        }
    }

    void hide() { panel.setVisible(false); }

    String getPanelTextForDeveloperVerification() { return panel.getElement().getInnerText(); }

    String getPlayerFacingTextForDeveloperVerification() {
        return ticketPanel.getElement().getInnerText() + "\n" +
            panel.getElement().getInnerText() + "\n" +
            partsPanel.getElement().getInnerText();
    }

    PcbWorkbenchRenderer getRenderer() { return renderer; }
    WorkbenchRenderHost getRenderHostForDeveloperVerification() { return renderHost; }
    void replaceRendererForDeveloperVerification(WorkbenchRenderBackend backend) {
        if (!sim.troubleshootDebug || !isCurrentOwner()) throw new IllegalStateException("Renderer canary is developer-only");
        tabView(false);
        cancelViewGesture();
        if (backend == null) renderHost.restoreProduction(); else renderHost.replace(backend);
        sim.repaint();
    }

    private WorkbenchCapabilityStrategy getCapability(PhysicalPart part,
            WorkbenchOperation operation) {
        return WorkbenchCapabilityDiscovery.find(part, operation,
            instance.getPhysicalBoardRuntime().getWorkbenchCapabilityRegistry());
    }

    private boolean isOperationAvailable(PhysicalPart part, WorkbenchOperation operation) {
        if (!isCurrentPhysicalActionable() || !modifications.isDetachmentReadyFor(operation))
            return false;
        WorkbenchCapabilityStrategy capability = getCapability(part, operation);
        return capability != null && capability.isAvailable(operation, this);
    }

    private boolean dispatchOperation(PhysicalPart part, WorkbenchOperation operation) {
        if (!isCurrentPhysicalActionable() || !modifications.isDetachmentReadyFor(operation))
            return false;
        WorkbenchCapabilityStrategy capability = getCapability(part, operation);
        return capability != null && capability.invoke(operation, this);
    }

    void closeComponentMenu() {
        componentMenuLease = null;
        if (componentMenu != null) componentMenu.hide();
        componentMenu = null;
    }
    boolean openComponentMenu(int x, int y) {
        if (!isCurrentPhysicalActionable() || sim.dialogIsShowing()) return false;
        WorkbenchRenderHit hit = renderHost.hit(x,y,false);
        String component = renderHost.selectedComponent(hit), partId = renderHost.selectedPart(hit);
        if (component == null && partId == null) return false;
        selectComponentAt(x,y);
        closeComponentMenu();
        final PopupPanel popup = new PopupPanel(true);
        componentMenu = popup; componentMenuLease = new Object();
        popup.setStyleName("tsj-component-context-menu");
        popup.getElement().setAttribute("role", "dialog");
        popup.getElement().setAttribute("aria-label", "Component actions");
        VerticalPanel actions = new VerticalPanel();
        if (component != null) {
            actions.add(styledLabel(playerComponentName(component),"tsj-component-title"));
            addChipSchematicAction(actions, playerComponentName(component),
                instance.getPhysicalBoardRuntime().getInstalledPart(component), component);
            Vector<GeneratedComponentConnectionBinding> bindings = instance.getConnectionBindings().getForComponentOrEmpty(component);
            if (!sim.getBoardPowerController().isElectricallyUnpowered()) actions.add(new Label("Switch off board power to modify this part."));
            else if (!modifications.isDetachmentReady()) actions.add(new Label("Wait for stored energy to discharge before removing or lifting a part."));
            if (!bindings.isEmpty()) addActions(actions,component,bindings,!sim.getBoardPowerController().isElectricallyUnpowered());
        } else {
            WorkbenchPartsProvider provider = instance.getPhysicalBoardRuntime().getWorkbenchPartsProviderForPart(partId);
            if (provider != null) {
                PhysicalPart<?> loosePart = provider.getPart(partId);
                addChipSchematicAction(actions, playerPartLabel(provider, loosePart), loosePart, null);
                addSelectedPartControls(actions,provider,partId);
            }
        }
        popup.add(actions);
        popup.addCloseHandler(new CloseHandler<PopupPanel>() { public void onClose(CloseEvent<PopupPanel> event) {
            if (componentMenu == popup) { componentMenuLease = null; componentMenu = null; }
            if (isCurrentOwner()) sim.cv.getElement().focus();
        }});
        popup.setPopupPosition(sim.cv.getAbsoluteLeft()+x,sim.cv.getAbsoluteTop()+y);
        popup.show();
        popup.setPopupPosition(Math.max(8,Math.min(sim.cv.getAbsoluteLeft()+x,Window.getClientWidth()-popup.getOffsetWidth()-8)),
            Math.max(8,Math.min(sim.cv.getAbsoluteTop()+y,Window.getClientHeight()-popup.getOffsetHeight()-8)));
        for (int i = 0; i < actions.getWidgetCount(); i++) {
            if (actions.getWidget(i) instanceof Button) {
                ((Button)actions.getWidget(i)).setFocus(true); break;
            }
        }
        return true;
    }

    private void addChipSchematicAction(VerticalPanel actions, final String title,
            final PhysicalPart<?> part, final String component) {
        if (part == null || !ChipPinout.supports(part.getPackage())) return;
        final Object menuLease = componentMenuLease;
        Button schematic = new Button("View schematic");
        schematic.addClickHandler(new ClickHandler() {
            public void onClick(ClickEvent event) {
                PhysicalBoardRuntime runtime = instance.getPhysicalBoardRuntime();
                if (!isCurrentPhysicalActionable() || menuLease != componentMenuLease ||
                        runtime.getPart(part.getId()) != part ||
                        (component == null ? part.isInstalled() : runtime.getInstalledPart(component) != part)) return;
                showChipPinout(title, part.getPackage());
            }
        });
        actions.add(schematic);
    }

    private void showChipPinout(String title, PhysicalPackage physicalPackage) {
        closeComponentMenu();
        final PopupPanel popup = new PopupPanel(true);
        componentMenu = popup; componentMenuLease = new Object();
        popup.setStyleName("tsj-component-context-menu tsj-chip-pinout");
        popup.getElement().setAttribute("role", "dialog");
        popup.getElement().setAttribute("aria-label", title + " pinout schematic");
        VerticalPanel content = new VerticalPanel();
        content.add(styledLabel(title + " — Pinout schematic", "tsj-component-title"));
        content.add(new Label("Package top view. Match the pin arrangement; board orientation may differ."));
        PhysicalPackageGeometry geometry = ChipPinout.geometry(physicalPackage);
        content.add(new Label("Dot marks " + geometry.getTerminal(0).getTerminalId() +
            ", the first listed terminal."));
        Canvas diagram = Canvas.createIfSupported();
        if (diagram != null) {
            diagram.setCoordinateSpaceWidth(440); diagram.setCoordinateSpaceHeight(350);
            diagram.setStyleName("tsj-chip-pinout-diagram");
            diagram.getElement().setAttribute("role", "img");
            diagram.getElement().setAttribute("aria-label", "Package outline, first-terminal dot and named pins; pin list follows");
            content.add(diagram);
            drawChipPinout(diagram.getContext2d(), geometry);
        }
        // Text also makes the diagram usable without Canvas and by screen readers.
        content.add(new Label("Pins: " + joinPinNames(geometry)));
        Button close = new Button("Close schematic");
        close.addClickHandler(new ClickHandler() {
            public void onClick(ClickEvent event) { if (componentMenu == popup) closeComponentMenu(); }
        });
        content.add(close); popup.add(content);
        popup.addCloseHandler(new CloseHandler<PopupPanel>() {
            public void onClose(CloseEvent<PopupPanel> event) {
                if (componentMenu == popup) { componentMenuLease = null; componentMenu = null; }
                if (isCurrentOwner()) sim.cv.getElement().focus();
            }
        });
        popup.center(); close.setFocus(true);
    }

    private static String joinPinNames(PhysicalPackageGeometry geometry) {
        StringBuilder names = new StringBuilder();
        for (String name : geometry.getTerminalIds()) {
            if (names.length() > 0) names.append(", ");
            names.append(name);
        }
        return names.toString();
    }

    private static void drawChipPinout(Context2d g, PhysicalPackageGeometry geometry) {
        double scale = Math.min(280.0 / geometry.getWidth(), 220.0 / geometry.getHeight());
        double ox = (440 - geometry.getWidth() * scale) / 2, oy = 25;
        Rectangle body = geometry.getBodyBounds();
        g.setFillStyle("#f5f1df"); g.fillRect(0, 0, 440, 350);
        g.setFillStyle("#293739");
        g.fillRect(ox + body.x * scale, oy + body.y * scale, body.width * scale, body.height * scale);
        Rectangle mark = ChipPinout.referenceMark(geometry);
        g.setFillStyle(WorkbenchVisualTheme.SILK_SECONDARY);
        g.beginPath();
        g.arc(ox + (mark.x + mark.width / 2.0) * scale, oy + (mark.y + mark.height / 2.0) * scale,
            mark.width * scale / 2, 0, Math.PI * 2);
        g.fill();
        g.setStrokeStyle("#466368"); g.setLineWidth(2); g.setFont("13px sans-serif");
        for (PhysicalPackageGeometry.Terminal terminal : geometry.getTerminals()) {
            Point pad = terminal.getPadCenter(), start = terminal.getConnectedLead().getBodyPoint();
            double x = ox + pad.x * scale, y = oy + pad.y * scale;
            g.beginPath(); g.moveTo(ox + start.x * scale, oy + start.y * scale); g.lineTo(x, y); g.stroke();
            g.setFillStyle("#466368"); g.fillRect(x - 3, y - 3, 6, 6);
            g.setFillStyle("#243536");
            if (pad.y >= body.y + body.height) {
                g.save(); g.translate(x, y + 10); g.rotate(Math.PI / 2);
                g.fillText(terminal.getTerminalId(), 0, 4); g.restore();
            } else if (pad.y <= body.y) {
                // Upright like the bottom row, so long names do not run into each other.
                g.save(); g.translate(x, y - 8); g.rotate(-Math.PI / 2);
                g.fillText(terminal.getTerminalId(), 0, 4); g.restore();
            } else if (pad.x <= body.x) {
                g.setTextAlign(Context2d.TextAlign.RIGHT); g.fillText(terminal.getTerminalId(), x - 10, y + 4);
            } else {
                g.setTextAlign(Context2d.TextAlign.LEFT); g.fillText(terminal.getTerminalId(), x + 10, y + 4);
            }
            g.setTextAlign(Context2d.TextAlign.LEFT);
        }
    }

    private String operationLabel(PhysicalPart part, WorkbenchOperation operation,
            String fallback) {
        WorkbenchCapabilityStrategy capability = getCapability(part, operation);
        return capability == null ? fallback : capability.getOperationLabel(operation);
    }

    private void rebuildPanel() {
        panel.clear();
        String componentId = renderer.getSelectedComponentId();
        panel.setVisible(componentId != null);
        if (componentId == null)
            return;
        BoardComponent component = instance.getBoard().getComponent(componentId);
        panel.add(styledLabel(component.getDisplayName(), "tsj-component-title"));
        panel.add(new Label("Type: " + component.getType().toLowerCase().replace('_', ' ')));
        PhysicalBoardRuntime runtime = instance.getPhysicalBoardRuntime();
        WorkbenchPartsProvider partsProvider = runtime.getWorkbenchPartsProvider(componentId);
        PhysicalPart<?> installedPart = runtime.getInstalledPart(componentId);
        PhysicalNameplate nameplate = installedPart == null ?
            (partsProvider == null ? instance.getPhysicalSpecifications().getNameplate(componentId) :
                null) : installedPart.getPlayerVisibleNameplate();
        if (nameplate != null && nameplate.hasWorkbenchDetail())
            panel.add(new Label(nameplate.getWorkbenchDetailLabel() + ": " +
                nameplate.getWorkbenchDetailValue()));
        // Describe only the same physical color bands drawn for this installed part.
        PhysicalPartRenderMetadata renderMetadata = installedPart == null ? null :
            installedPart.getRenderMetadata();
        PhysicalSpecification visualMarkings = renderMetadata == null ? null :
            renderMetadata.getVisualSpecification();
        if (visualMarkings instanceof ResistorNameplate) {
            ResistorColorBand[] bands;
            try {
                bands = ResistorColorCode.getFourBandCode((ResistorNameplate)visualMarkings);
            } catch (IllegalArgumentException unsupportedMarkings) {
                bands = null;
            }
            if (bands != null)
                panel.add(new Label("Color bands: " + bands[0].name() + ", " + bands[1].name() +
                    ", " + bands[2].name() + ", " + bands[3].name()));
        }
        Vector<GeneratedComponentConnectionBinding> bindings =
            instance.getConnectionBindings().getForComponentOrEmpty(componentId);
        if (isManagedSlotEmpty(componentId))
            panel.add(new Label("State: " + component.getDisplayName() + " slot empty"));
        else if (!bindings.isEmpty())
            panel.add(new Label("State: " + formatState(modifications.getComponentState(componentId))));
        else if (nameplate != null && nameplate.hasWorkbenchDetail() && partsProvider == null)
            panel.add(new Label("State: Installed"));
        for (String padId : component.getPadIds()) {
            BoardPad pad = instance.getBoard().getPad(padId);
            panel.add(new Label("Lead " + pad.getTerminalId() + ": " +
                component.getDisplayName() + "." + pad.getTerminalId()));
        }
        feedback.setText("");
        feedback.setStyleName("tsj-inline-feedback");
        panel.add(feedback);
        if (bindings.isEmpty())
            return;
        boolean powered = !sim.getBoardPowerController().isElectricallyUnpowered();
        boolean preparationDisabled = !sim.isChallengeInteractionEnabled();
        if (powered)
            feedback.setText("Turn board power off before modifying components.");
        addActions(panel, componentId, bindings, powered || preparationDisabled);
    }

    private void rebuildPartsPanel() {
        partsPanel.clear();
        renderer.clampTrayPage();
        PhysicalBoardRuntime runtime = instance.getPhysicalBoardRuntime();
        Vector<WorkbenchPartsProvider> providers = runtime.getWorkbenchPartsProviders();
        if (providers.isEmpty())
            return;
        boolean powered = !sim.getBoardPowerController().isElectricallyUnpowered();
        boolean powerWarningAdded = false;
        if (sim.playerSessionController == null)
            for (WorkbenchPartsProvider provider : providers)
                powerWarningAdded = addCatalog(provider, powered, powerWarningAdded);

        partsPanel.add(styledLabel("Parts Tray", "tsj-component-title"));
        Vector<PhysicalPart<?>> looseParts = getLooseParts(providers);
        if (looseParts.isEmpty())
            partsPanel.add(new Label("No loose parts."));
        if (renderer.getTrayDrawer() != null) {
            partsPanel.add(new Label("Hover at the bottom edge for the physical tray. Scroll sideways for more parts."));
            for (PhysicalPart<?> part : looseParts) addLoosePartButton(part);
        } else {
            int pageSize = renderer.getPartsPerTrayPage();
            int start = renderer.getTrayPage() * pageSize;
            int end = Math.min(looseParts.size(), start + pageSize);
            for (int index = start; index < end; index++) addLoosePartButton(looseParts.get(index));
            addPaginationControls();
        }

        final String selectedPartId = renderer.getSelectedPartId();
        if (selectedPartId == null)
            return;
        WorkbenchPartsProvider selectedProvider =
            runtime.getWorkbenchPartsProviderForPart(selectedPartId);
        if (selectedProvider != null)
            addSelectedPartControls(partsPanel, selectedProvider, selectedPartId);
    }

    private boolean addCatalog(final WorkbenchPartsProvider provider, boolean powered,
            boolean powerWarningAdded) {
        final String componentId = provider.getComponentId();
        Vector<WorkbenchCatalogEntry> entries = provider.getCatalogEntries();
        if (entries.isEmpty())
            return powerWarningAdded;
        partsPanel.add(styledLabel(provider.getCatalogTitle(), "tsj-component-title"));
        final ListBox catalog = new ListBox();
        for (WorkbenchCatalogEntry entry : entries)
            catalog.addItem(entry.getDisplayName(), entry.getId());
        boolean anyCatalogAvailable = false;
        for (WorkbenchCatalogEntry entry : entries)
            anyCatalogAvailable = anyCatalogAvailable || isOperationAvailable(null,
                WorkbenchOperation.forCatalog(componentId, entry.getId()));
        catalog.setEnabled(anyCatalogAvailable);
        partsPanel.add(catalog);
        final Button installNew = new Button(provider.getInstallNewLabel());
        installNew.setStyleName("tsj-action-button");
        updateCatalogControls(provider, componentId, catalog, installNew);
        catalog.addChangeHandler(new ChangeHandler() {
            public void onChange(ChangeEvent event) {
                if (!isCurrentOwner())
                    return;
                updateCatalogControls(provider, componentId, catalog, installNew);
            }
        });
        ClickHandler installNewHandler = new ClickHandler() {
            public void onClick(ClickEvent event) {
                if (!isCurrentPhysicalActionable())
                    return;
                try {
                    if (dispatchOperation(null, WorkbenchOperation.forCatalog(componentId,
                            catalog.getValue(catalog.getSelectedIndex()))))
                        renderer.setSelectedPartId(null);
                } catch (BoardModificationRejectedException exception) {
                    feedback.setText("Turn board power off.");
                }
                if (!isCurrentOwner())
                    return;
                refresh();
                sim.repaint();
            }
        };
        lastPhysicalActionHandler = installNewHandler;
        installNew.addClickHandler(installNewHandler);
        partsPanel.add(installNew);
        if (powered && !powerWarningAdded) {
            partsPanel.add(new Label("Turn board power off."));
            powerWarningAdded = true;
        }
        PhysicalBoardSlot slot = instance.getPhysicalBoardRuntime().getSlot(componentId);
        if (slot != null && slot.isOccupied() && (!powered ||
                provider.showOccupiedMessageWhenPowered()))
            partsPanel.add(new Label("Remove " + playerComponentName(componentId) +
                " before installing a replacement."));
        return powerWarningAdded;
    }

    private void updateCatalogControls(WorkbenchPartsProvider provider, String componentId,
            ListBox catalog, Button installNew) {
        int selectedIndex = catalog.getSelectedIndex();
        if (selectedIndex < 0 || selectedIndex >= catalog.getItemCount()) {
            installNew.setText(provider.getInstallNewLabel());
            installNew.setEnabled(false);
            return;
        }
        WorkbenchOperation operation = WorkbenchOperation.forCatalog(componentId,
            catalog.getValue(selectedIndex));
        installNew.setText(operationLabel(null, operation, provider.getInstallNewLabel()));
        installNew.setEnabled(isOperationAvailable(null, operation));
    }

    private String playerPartLabel(WorkbenchPartsProvider provider, PhysicalPart<?> part) {
        if (sim.troubleshootDebug) return provider.getPartLabel(part);
        // Number loose parts by their inventory order among the parts in the tray, so the
        // numbers run 1..n without counting parts that are installed on the board.
        Vector<PhysicalPart> inventory = instance.getPhysicalBoardRuntime().getPhysicalParts();
        if (!inventory.contains(part))
            throw new IllegalArgumentException("Part is outside the current inventory");
        int index = 0;
        for (PhysicalPart other : inventory) {
            if (other == part) break;
            if (!other.isInstalled()) index++;
        }
        PhysicalNameplate markings = part.getPlayerVisibleNameplate();
        return "Part " + (index + 1) + " - " + (markings.hasWorkbenchDetail() ?
            markings.getWorkbenchDetailValue() : markings.getDisplayName());
    }

    private void addLoosePartButton(PhysicalPart<?> part) {
        WorkbenchPartsProvider provider = instance.getPhysicalBoardRuntime()
            .getWorkbenchPartsProviderForPart(part.getId());
        if (provider == null)
            throw new IllegalStateException("Loose part has no workbench provider: " + part.getId());
        Button select = new Button(playerPartLabel(provider, part));
        select.setStyleName("tsj-action-button");
        select.setEnabled(isCurrentPhysicalActionable());
        final String partId = part.getId();
        ClickHandler selectHandler = new ClickHandler() {
            public void onClick(ClickEvent event) {
                if (!isCurrentPhysicalActionable())
                    return;
                renderer.setSelectedPartId(partId);
                renderer.setSelectedComponentId(null);
                rebuildPanel();
                rebuildPartsPanel();
                sim.repaint();
            }
        };
        select.addClickHandler(selectHandler);
        partsPanel.add(select);
    }

    private void addSelectedPartControls(final VerticalPanel targetPanel, final WorkbenchPartsProvider provider,
            final String selectedPartId) {
        final Object menuLease = componentMenuLease;
        final PhysicalPart<?> part = provider.getPart(selectedPartId);
        targetPanel.add(new Label("Selected: " + playerPartLabel(provider, part)));
        targetPanel.add(new Label("State: Loose"));
        PhysicalBoardRuntime runtime = instance.getPhysicalBoardRuntime();
        Vector<PhysicalSlotMutationProvider> targets =
            runtime.getCompatibleMutationProviders(part);
        if (targets.isEmpty()) {
            targetPanel.add(new Label("No compatible empty target."));
        } else {
            targetPanel.add(new Label("Compatible targets:"));
            for (final PhysicalSlotMutationProvider target : targets) {
                final String targetComponentId = target.getComponentId();
                final WorkbenchOperation installOperation = WorkbenchOperation.forPartAtSlot(
                    WorkbenchOperation.INSTALL, part, targetComponentId);
                final String targetLabel = playerTargetLabel(targetComponentId);
                Button install = new Button("Install as " + targetLabel);
                install.setStyleName("tsj-action-button");
                install.setEnabled(getCapability(part, installOperation) != null &&
                    isOperationAvailable(part, installOperation));
                ClickHandler installHandler = new ClickHandler() {
                    public void onClick(ClickEvent event) {
                        if (!isCurrentPhysicalActionable() || (targetPanel != partsPanel && menuLease != componentMenuLease))
                            return;
                        try {
                            if (dispatchOperation(part, installOperation))
                                renderer.setSelectedPartId(null);
                        } catch (BoardModificationRejectedException exception) {
                            feedback.setText("Turn board power off before modifying components.");
                        }
                        if (!isCurrentOwner())
                            return;
                        closeComponentMenu();
                        refresh();
                        sim.repaint();
                    }
                };
                lastPhysicalActionHandler = installHandler;
                install.addClickHandler(installHandler);
                targetPanel.add(install);
            }
        }

    }

    private Vector<PhysicalPart<?>> getLooseParts(Vector<WorkbenchPartsProvider> providers) {
        Vector<PhysicalPart<?>> result = new Vector<PhysicalPart<?>>();
        for (WorkbenchPartsProvider provider : providers)
            result.addAll(provider.getLooseParts());
        return result;
    }

    private void addPaginationControls() {
        if (renderer.getTrayPageCount() <= 1)
            return;
        partsPanel.add(new Label("Page " + (renderer.getTrayPage() + 1) + " of " +
            renderer.getTrayPageCount()));
        Button previous = new Button("Previous");
        previous.setEnabled(isCurrentPhysicalActionable() && renderer.getTrayPage() > 0);
        previous.addClickHandler(new ClickHandler() {
            public void onClick(ClickEvent event) {
                if (!isCurrentPhysicalActionable())
                    return;
                renderer.setTrayPage(renderer.getTrayPage() - 1); refresh(); sim.repaint();
            }
        });
        Button next = new Button("Next");
        next.setEnabled(isCurrentPhysicalActionable() &&
            renderer.getTrayPage() + 1 < renderer.getTrayPageCount());
        next.addClickHandler(new ClickHandler() {
            public void onClick(ClickEvent event) {
                if (!isCurrentPhysicalActionable())
                    return;
                renderer.setTrayPage(renderer.getTrayPage() + 1); refresh(); sim.repaint();
            }
        });
        partsPanel.add(previous);
        partsPanel.add(next);
    }

    private void rebuildTicket() {
        ticketPanel.clear();
        boardControls.clear();
        boardControls.setVisible(false);
        final GeneratedChallengeController challenge = sim.getGeneratedChallengeController();
        ticketPanel.setVisible(challenge != null);
        if (challenge == null)
            return;
        if (challenge.getCustomerRetestResult() == null)
            customerRetestFeedbackText = "";
        ticketPanel.add(styledLabel("Service Ticket", "tsj-component-title"));
        ticketPanel.add(new Label(challenge.isReady() ? challenge.getComplaintText() :
            "Preparing challenge..."));
        if (challenge.isReady())
            addCustomerOperationControls(challenge);
        if (quickPlay && sim.playerSessionController == null) {
            final Button finish = new Button("Finish Job");
            finish.setStyleName("tsj-action-button");
            finish.setEnabled(isCurrentSemanticActionable(challenge) && !challenge.isCompleted() &&
                challenge.getCustomerRetestResult() != null &&
                challenge.getCustomerRetestResult().isPassed());
            ClickHandler finishHandler = new ClickHandler() {
                public void onClick(ClickEvent event) {
                    if (!isCurrentSemanticActionable(challenge) || challenge.isCompleted())
                        return;
                    if (sim.finishQuickPlayJob()) {
                        finishFeedbackText = "";
                        Window.Location.reload();
                    } else {
                        finishFeedbackText =
                            "Customer retest did not pass. Continue troubleshooting.";
                        rebuildTicket();
                    }
                }
            };
            lastFinishHandler = finishHandler;
            finish.addClickHandler(finishHandler);
            ticketPanel.add(finish);
            if (finishFeedbackText.length() != 0) {
                Label result = new Label(finishFeedbackText);
                result.setStyleName("tsj-inline-feedback");
                ticketPanel.add(result);
            }
        }
    }

    private void addCustomerOperationControls(final GeneratedChallengeController challenge) {
        GeneratedCustomerRetestProfile profile = challenge.getCustomerRetestProfile();
        ticketPanel.add(new Label("Customer retest: " + profile.getPlayerInstruction()));
        GeneratedActiveInputOperations activeInputs =
            instance.getFamilyState() instanceof GeneratedActiveInputOperations ?
                (GeneratedActiveInputOperations) instance.getFamilyState() : null;
        for (final GeneratedBoardOperation operation : instance.getOperationCatalog().getAll()) {
            if (GeneratedBoardOperationIds.CUSTOMER_RETEST.equals(operation.getStableId()))
                continue;
            boolean active = activeInputs != null &&
                activeInputs.isInputOperationActive(operation.getStableId());
            Button command = new Button(operation.getPlayerLabel());
            command.setStyleName("tsj-action-button");
            markActiveInput(command, activeInputs, active);
            command.setEnabled(isCurrentSemanticActionable(challenge));
            final String operationId = operation.getStableId();
            ClickHandler commandHandler = new ClickHandler() {
                public void onClick(ClickEvent event) {
                    if (!isCurrentSemanticActionable(challenge))
                        return;
                    if (sim.invokeGeneratedPlayerOperation(operationId)) {
                        customerRetestFeedbackText = "";
                        refresh();
                    }
                    if (isCurrentOwner())
                        sim.repaint();
                }
            };
            semanticOperationHandlers.put(operationId, commandHandler);
            lastSemanticOperationHandler = commandHandler;
            command.addClickHandler(commandHandler);
            ticketPanel.add(command);
            Button direct = new Button(operation.getPlayerLabel());
            direct.setStyleName("tsj-product-button tsj-board-control");
            markActiveInput(direct, activeInputs, active);
            direct.setEnabled(command.isEnabled());
            direct.addClickHandler(commandHandler);
            boardControls.add(direct);
            boardControls.setVisible(true);
        }
        final GeneratedBoardOperation retestOperation = instance.getOperationCatalog().find(
            GeneratedBoardOperationIds.CUSTOMER_RETEST);
        if (retestOperation != null && sim.playerSessionController == null) {
            Button retest = new Button(retestOperation.getPlayerLabel());
            retest.setStyleName("tsj-action-button");
            retest.setEnabled(isCurrentSemanticActionable(challenge) && !challenge.isCompleted());
            ClickHandler retestHandler = new ClickHandler() {
                public void onClick(ClickEvent event) {
                    if (!isCurrentSemanticActionable(challenge) || challenge.isCompleted())
                        return;
                    GeneratedCustomerRetestResult result = sim.performCustomerRetest();
                    customerRetestFeedbackText = result.getPlayerMessage();
                    if (!isCurrentOwner())
                        return;
                    refresh();
                    sim.repaint();
                }
            };
            lastCustomerRetestHandler = retestHandler;
            retest.addClickHandler(retestHandler);
            ticketPanel.add(retest);
        }
        if (customerRetestFeedbackText.length() != 0) {
            Label result = new Label(customerRetestFeedbackText);
            result.setStyleName("tsj-inline-feedback");
            ticketPanel.add(result);
        }
    }

    private void addActions(final VerticalPanel targetPanel, final String componentId,
            Vector<GeneratedComponentConnectionBinding> bindings, boolean disabled) {
        if (isManagedSlotEmpty(componentId))
            return;
        final PhysicalPart part = getInstalledPhysicalPart(componentId);
        if (part != null && !hasComponentCapability(part, componentId))
            return;
        ComponentPhysicalState state = modifications.getComponentState(componentId);
        if (state == ComponentPhysicalState.INSTALLED) {
            for (final GeneratedComponentConnectionBinding binding : bindings) {
                BoardPad pad = instance.getBoard().getPad(binding.getPadId());
                final WorkbenchOperation operation = part == null ?
                    WorkbenchOperation.forComponentLead(WorkbenchOperation.LIFT_LEAD, componentId,
                        binding.getPadId()) :
                    WorkbenchOperation.forPartLead(WorkbenchOperation.LIFT_LEAD, part,
                        componentId, binding.getPadId());
                addAction(targetPanel, operationLabel(part, operation, "Lift lead " + pad.getTerminalId()),
                    disabled || !isOperationAvailable(part, operation), new ComponentAction() {
                    public void execute() {
                        dispatchOperation(part, operation);
                    }
                });
            }
            addRemoveAction(targetPanel, componentId, part, disabled);
        } else if (state == ComponentPhysicalState.LEAD_LIFTED) {
            for (final GeneratedComponentConnectionBinding binding : bindings) {
                final BoardPad pad = instance.getBoard().getPad(binding.getPadId());
                if (modifications.isLeadConnected(componentId, binding.getPadId())) {
                    final WorkbenchOperation operation = part == null ?
                        WorkbenchOperation.forComponentLead(WorkbenchOperation.LIFT_LEAD,
                            componentId, binding.getPadId()) :
                        WorkbenchOperation.forPartLead(WorkbenchOperation.LIFT_LEAD, part,
                            componentId, binding.getPadId());
                    addAction(targetPanel, operationLabel(part, operation, "Lift lead " + pad.getTerminalId()),
                        disabled || !isOperationAvailable(part, operation), new ComponentAction() {
                        public void execute() {
                            dispatchOperation(part, operation);
                        }
                    });
                } else {
                    final WorkbenchOperation operation = part == null ?
                        WorkbenchOperation.forComponentLead(WorkbenchOperation.RECONNECT_LEAD,
                            componentId, binding.getPadId()) :
                        WorkbenchOperation.forPartLead(WorkbenchOperation.RECONNECT_LEAD, part,
                            componentId, binding.getPadId());
                    addAction(targetPanel, operationLabel(part, operation,
                            "Reconnect lead " + pad.getTerminalId()),
                        disabled || !isOperationAvailable(part, operation),
                        new ComponentAction() {
                            public void execute() {
                                dispatchOperation(part, operation);
                            }
                        });
                }
            }
            addRemoveAction(targetPanel, componentId, part, disabled);
            addRestoreAction(targetPanel, componentId, part, disabled);
        } else {
            addRestoreAction(targetPanel, componentId, part, disabled);
        }
    }

    private void addRemoveAction(final VerticalPanel targetPanel, final String componentId, final PhysicalPart part,
            boolean disabled) {
        final WorkbenchOperation operation = part == null ?
            WorkbenchOperation.forComponent(WorkbenchOperation.REMOVE, componentId) :
            WorkbenchOperation.forPart(WorkbenchOperation.REMOVE, part);
        addAction(targetPanel, operationLabel(part, operation, "Remove component"),
            disabled || !isOperationAvailable(part, operation),
            new ComponentAction() {
            public void execute() {
                dispatchOperation(part, operation);
            }
        });
    }

    private void addRestoreAction(final VerticalPanel targetPanel, final String componentId, final PhysicalPart part,
            boolean disabled) {
        final WorkbenchOperation operation = part == null ?
            WorkbenchOperation.forComponent(WorkbenchOperation.RESTORE, componentId) :
            WorkbenchOperation.forPart(WorkbenchOperation.RESTORE, part);
        addAction(targetPanel, operationLabel(part, operation, "Restore component"),
            disabled || !isOperationAvailable(part, operation),
            new ComponentAction() {
            public void execute() {
                dispatchOperation(part, operation);
            }
        });
    }

    private void addAction(final VerticalPanel targetPanel, final String text, boolean disabled, final ComponentAction action) {
        final Object menuLease = componentMenuLease;
        Button button = new Button(text);
        button.setStyleName("tsj-action-button");
        button.setEnabled(!disabled);
        ClickHandler actionHandler = new ClickHandler() {
            public void onClick(ClickEvent event) {
                if (!isCurrentPhysicalActionable() || (targetPanel != panel && menuLease != componentMenuLease))
                    return;
                try {
                    action.execute();
                    closeComponentMenu();
                    feedback.setText("");
                } catch (BoardModificationRejectedException exception) {
                    feedback.setText("Turn board power off before modifying components.");
                }
                if (!isCurrentOwner())
                    return;
                refresh();
                sim.repaint();
            }
        };
        lastPhysicalActionHandler = actionHandler;
        button.addClickHandler(actionHandler);
        targetPanel.add(button);
    }

    private Label styledLabel(String text, String style) {
        Label label = new Label(text);
        label.setStyleName(style);
        return label;
    }

    private String formatState(ComponentPhysicalState state) {
        if (state == ComponentPhysicalState.LEAD_LIFTED)
            return "Lead Lifted";
        if (state == ComponentPhysicalState.REMOVED)
            return "Removed";
        return "Installed";
    }

    PhysicalPart getInstalledPhysicalPart(String componentId) {
        return instance.getPhysicalBoardRuntime().getInstalledPart(componentId);
    }

    private static boolean isJumper(WorkbenchOperation operation) {
        return operation != null && WorkbenchOperation.SOLDER_JUMPER.equals(operation.getId());
    }

    /** A jumper needs the board's copper repair, unpowered and with storage discharged. */
    private boolean isJumperAvailable() {
        return isCurrentPhysicalActionable() && modifications.getCopperRepair() != null &&
            sim.getBoardPowerController().isElectricallyUnpowered() &&
            modifications.isDetachmentReady();
    }

    public boolean isAvailable(WorkbenchOperation operation) {
        if (isJumper(operation)) return isJumperAvailable();
        if (!isCurrentPhysicalActionable() || !modifications.isDetachmentReadyFor(operation))
            return false;
        WorkbenchCapabilityStrategy capability = getCapability(operation == null ? null :
            operation.getPart(), operation);
        return capability != null && capability.isAvailable(operation, this);
    }

    public boolean dispatch(WorkbenchOperation operation) {
        if (isJumper(operation)) {
            if (!isJumperAvailable()) return false;
            try {
                return modifications.getCopperRepair().addJumper(operation.getPadId(),
                    operation.getSecondPadId());
            } catch (BoardModificationRejectedException refused) {
                return false;
            }
        }
        if (!isCurrentPhysicalActionable() || !modifications.isDetachmentReadyFor(operation))
            return false;
        WorkbenchCapabilityStrategy capability = getCapability(operation == null ? null :
            operation.getPart(), operation);
        return capability != null && capability.isAvailable(operation, this) &&
            capability.invoke(operation, this);
    }

    private boolean hasComponentCapability(PhysicalPart part, String componentId) {
        WorkbenchOperation remove = part == null ?
            WorkbenchOperation.forComponent(WorkbenchOperation.REMOVE, componentId) :
            WorkbenchOperation.forPart(WorkbenchOperation.REMOVE, part);
        WorkbenchOperation lift = part == null ?
            WorkbenchOperation.forComponentLead(WorkbenchOperation.LIFT_LEAD, componentId,
                instance.getBoard().getComponent(componentId).getPadIds().firstElement()) :
            WorkbenchOperation.forPartLead(WorkbenchOperation.LIFT_LEAD, part, componentId,
                instance.getBoard().getComponent(componentId).getPadIds().firstElement());
        return getCapability(part, remove) != null || getCapability(part, lift) != null;
    }

    private boolean isManagedSlotEmpty(String componentId) {
        PhysicalSlotMutationProvider provider = instance.getPhysicalBoardRuntime()
            .getMutationProvider(componentId);
        PhysicalBoardSlot slot = instance.getPhysicalBoardRuntime().getSlot(componentId);
        return provider != null && slot != null && !slot.isOccupied();
    }

    private String playerComponentName(String componentId) {
        return instance.getBoard().getComponent(componentId).getDisplayName();
    }

    private String playerTargetLabel(String componentId) {
        String componentLabel = playerComponentName(componentId);
        // A single default region ("Circuit") adds nothing to the target name.
        if (renderer.getLayoutForProvider().getRegions().size() <= 1)
            return componentLabel;
        for (PcbLayoutRegion region : renderer.getLayoutForProvider().getRegions())
            for (String member : region.getComponentIds())
                if (componentId.equals(member))
                    return region.label + " / " + componentLabel;
        return componentLabel;
    }

    /** Latched inputs read as toggle buttons; momentary operations stay plain buttons. */
    private static void markActiveInput(Button button, GeneratedActiveInputOperations inputs,
            boolean active) {
        if (inputs == null)
            return;
        button.addStyleName("tsj-input-option");
        if (active)
            button.addStyleName("is-active");
        button.getElement().setAttribute("aria-pressed", Boolean.toString(active));
    }

    private interface ComponentAction { void execute(); }
}
