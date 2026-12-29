package com.lushprojects.circuitjs1.client;

import java.util.HashMap;
import java.util.Vector;

/**
 * Narrow rendering context. Providers use it for board identity and transforms;
 * they do not reach into the renderer's canvas orchestration.
 */
final class PhysicalPartRenderContext {
    private final PcbWorkbenchRenderer renderer;
    private final PcbComponentPlacement placement;
    private final PhysicalPart<?> part;
    private final PhysicalPackage physicalPackage;
    private final int trayIndex;
    private final boolean loose;
    private final LoosePartPose loosePose;
    private final TroubleshootBoard developerCanaryBoard;
    private final HashMap<String, Point> developerCanaryPadPoints;
    private boolean bodyDrawn;
    private final HashMap<Integer, WorkbenchLiftedLeadAppearance> liftedAppearance =
        new HashMap<Integer, WorkbenchLiftedLeadAppearance>();

    PhysicalPartRenderContext(PcbWorkbenchRenderer renderer, PcbComponentPlacement placement,
            PhysicalPart<?> part, PhysicalPackage physicalPackage, int trayIndex, boolean loose) {
        this(renderer, placement, part, physicalPackage, trayIndex, loose, null, null);
    }

    PhysicalPartRenderContext(PcbWorkbenchRenderer renderer, PcbComponentPlacement placement,
            PhysicalPart<?> part, PhysicalPackage physicalPackage, int trayIndex, boolean loose,
            TroubleshootBoard developerCanaryBoard,
            HashMap<String, Point> developerCanaryPadPoints) {
        if (renderer == null || physicalPackage == null)
            throw new IllegalArgumentException("Invalid physical render context");
        if ((developerCanaryBoard == null) != (developerCanaryPadPoints == null))
            throw new IllegalArgumentException("Incomplete developer render canary context");
        this.renderer = renderer;
        this.placement = placement;
        this.part = part;
        this.physicalPackage = physicalPackage;
        this.trayIndex = trayIndex;
        this.loose = loose;
        this.loosePose = loose ? renderer.getLoosePoseForProvider(physicalPackage, part, trayIndex) : null;
        this.developerCanaryBoard = developerCanaryBoard;
        this.developerCanaryPadPoints = developerCanaryPadPoints == null ? null :
            new HashMap<String, Point>(developerCanaryPadPoints);
        if (placement != null && developerCanaryBoard == null)
            renderer.observeInstalledProjection(getComponentId());
    }

    PcbWorkbenchRenderer getRenderer() { return renderer; }
    GeneratedBoardInstance getInstance() { return renderer.getInstanceForProvider(); }
    BoardModificationController getModifications() { return renderer.getModificationsForProvider(); }
    PcbComponentPlacement getPlacement() { return placement; }
    PhysicalPart<?> getPart() { return part; }
    PhysicalPackage getPhysicalPackage() { return physicalPackage; }
    PhysicalPackageGeometry getPhysicalGeometry() {
        return loose ? loosePose.getSourceGeometry() : installedPhysicalGeometry();
    }
    int getTrayIndex() { return trayIndex; }
    boolean isLoose() { return loose; }
    LoosePartPose getLoosePose() {
        if (!loose || loosePose == null)
            throw new IllegalStateException("Installed context has no loose pose");
        return loosePose;
    }
    boolean isDeveloperCanary() { return developerCanaryBoard != null; }
    /** Physical visibility is owned by slot occupancy, not electrical graph state. */
    boolean isInstalledPartMounted() {
        if (developerCanaryBoard != null)
            return true;
        if (placement == null || part == null || !part.isInstalled())
            return false;
        PhysicalBoardSlot slot = getInstance().getPhysicalBoardRuntime()
            .getSlot(getComponentId());
        return slot != null && slot.getInstalledPart() == part && part.getBoardSlot() == slot;
    }
    void markBodyDrawn() { bodyDrawn = true; }
    boolean wasBodyDrawn() { return bodyDrawn; }

    ComponentPhysicalState getComponentState() {
        if (developerCanaryBoard != null || placement == null)
            return ComponentPhysicalState.INSTALLED;
        if (getInstance().getConnectionBindings().getForComponentOrEmpty(getComponentId()).isEmpty())
            return ComponentPhysicalState.INSTALLED;
        return getModifications().getComponentState(getComponentId());
    }

    String getComponentId() {
        return placement == null ? null : placement.getComponentId();
    }

    int getTerminalCount() {
        return part == null ? physicalPackage.getTerminalCount() : part.getTerminalCount();
    }

    String getTerminalName(int terminal) {
        if (part != null)
            return part.getTerminal(terminal).getTerminalName();
        return physicalPackage.getTerminalIds().get(terminal);
    }

    Point getBoardPadPoint(int terminal) {
        String padId = getBoardPadId(terminal);
        if (padId == null)
            return null;
        if (developerCanaryBoard != null)
            return renderer.getProviderCanaryPadPoint(padId, developerCanaryPadPoints);
        if (placement != null)
            return getInstalledBoardPadPoint(terminal);
        return renderer.getPadPoint(padId);
    }

    String getBoardPadId(int terminal) {
        if (placement == null || terminal < 0 || terminal >= getTerminalCount())
            return null;
        BoardComponent component = getBoardForProvider().getComponent(getComponentId());
        if (component == null)
            return null;
        String terminalName = getTerminalName(terminal);
        for (String padId : component.getPadIds()) {
            BoardPad pad = getBoardForProvider().getPad(padId);
            if (pad != null && terminalName.equals(pad.getTerminalId()))
                return padId;
        }
        return null;
    }

    Point getComponentProbePoint(int terminal) {
        if (placement == null || getBoardForProvider().getComponent(getComponentId()) == null)
            return getSyntheticTerminalPoint(terminal);
        // The active installed probe surface is the board pad while connected
        // and the exact detached component lead while lifted.  Electrical
        // removal alone does not move the physically mounted part to the tray.
        if (developerCanaryBoard != null)
            return getBoardPadPoint(terminal);
        return isLeadConnected(terminal) ? getInstalledBoardPadPoint(terminal) :
            getInstalledComponentLeadPoint(terminal);
    }

    Point getMountedLeadEnd(int terminal) {
        if (placement != null)
            return getInstalledLeadEndPoint(terminal);
        return getComponentProbePoint(terminal);
    }

    Point getProviderTerminalPoint(int terminal) {
        if (placement != null && developerCanaryBoard == null) {
            Point point = getInstalledBoardPadPoint(terminal);
            if (point != null)
                return point;
        }
        Point pad = getBoardPadPoint(terminal);
        return pad == null ? getSyntheticTerminalPoint(terminal) : pad;
    }

    Rectangle getInstalledBodyBounds() {
        if (placement == null)
            return new Rectangle(0, 0, 1, 1);
        return renderer.screenRectForProvider(installedPhysicalGeometry().placedAt(
            placement.getPose()).getBodyBounds());
    }

    /** Project nonconductive package detail through the same pose as its body. */
    Rectangle getPackageDetailBounds(Rectangle localBounds) {
        if (loose)
            return renderer.screenWorkbenchRectForProvider(getLoosePose().transformRectangle(localBounds));
        if (placement == null)
            throw new IllegalStateException("Installed package detail has no placement");
        PhysicalPackageGeometry geometry = installedPhysicalGeometry();
        return renderer.screenRectForProvider(placement.getPose().toBoardRectangle(localBounds,
            geometry.getWidth(), geometry.getHeight()));
    }

    Point getInstalledLeadBodyPoint(int terminal) {
        if (placement == null)
            return new Point(0, 0);
        WorkbenchLiftedLeadAppearance lifted = getInstalledLiftedLeadAppearance(terminal);
        Point point = lifted == null ? getInstalledPlacedGeometry().getLeadBodyPoint(terminal,
            !isLeadConnected(terminal)) : lifted.getBodyPoint();
        return point == null ? getSyntheticTerminalPoint(terminal) :
            new Point(screenX(point.x), screenY(point.y));
    }

    Point getInstalledLeadEndPoint(int terminal) {
        if (placement == null)
            return new Point(0, 0);
        WorkbenchLiftedLeadAppearance lifted = getInstalledLiftedLeadAppearance(terminal);
        Point point = lifted == null ? getInstalledPlacedGeometry().getLeadEndPoint(terminal,
            !isLeadConnected(terminal)) : lifted.getTipPoint();
        return point == null ? getSyntheticTerminalPoint(terminal) :
            new Point(screenX(point.x), screenY(point.y));
    }

    Point getInstalledBoardPadPoint(int terminal) {
        if (placement == null)
            return null;
        if (developerCanaryBoard != null)
            return getBoardPadPoint(terminal);
        Point point = getInstalledPlacedGeometry().getBoardPadProbeCenter(terminal);
        return point == null ? null : new Point(screenX(point.x), screenY(point.y));
    }

    Rectangle getInstalledBoardPadProbeBounds(int terminal) {
        if (placement == null)
            return new Rectangle(0, 0, 1, 1);
        return renderer.screenRectForProvider(getInstalledPlacedGeometry()
            .getBoardPadProbeBounds(terminal));
    }

    Point getInstalledComponentLeadPoint(int terminal) {
        if (placement == null)
            return getSyntheticTerminalPoint(terminal);
        WorkbenchLiftedLeadAppearance lifted = getInstalledLiftedLeadAppearance(terminal);
        Point point = lifted == null ? getInstalledPlacedGeometry().getComponentLeadProbeCenter(terminal,
            !isLeadConnected(terminal)) : lifted.getTipPoint();
        return point == null ? getSyntheticTerminalPoint(terminal) :
            new Point(screenX(point.x), screenY(point.y));
    }

    Rectangle getInstalledComponentLeadProbeBounds(int terminal) {
        if (placement == null)
            return new Rectangle(0, 0, 1, 1);
        WorkbenchLiftedLeadAppearance lifted = getInstalledLiftedLeadAppearance(terminal);
        return renderer.screenRectForProvider(lifted == null ? getInstalledPlacedGeometry()
            .getComponentLeadProbeBounds(terminal, !isLeadConnected(terminal)) : lifted.getProbeBounds());
    }

    Rectangle getInstalledSelectionBounds() {
        if (placement == null)
            return new Rectangle(0, 0, 1, 1);
        return renderer.screenRectForProvider(withLiftedLeads(installedPhysicalGeometry().placedAt(
            placement.getPose()).getSelectionEnvelope()));
    }

    Rectangle getInstalledDragBounds() {
        if (placement == null)
            return new Rectangle(0, 0, 1, 1);
        return renderer.screenRectForProvider(withLiftedLeads(installedPhysicalGeometry().placedAt(
            placement.getPose()).getDragEnvelope()));
    }

    private Rectangle withLiftedLeads(Rectangle envelope) {
        Rectangle result = new Rectangle(envelope);
        for (int i = 0; i < physicalPackage.getTerminalCount(); i++) {
            WorkbenchLiftedLeadAppearance lifted = getInstalledLiftedLeadAppearance(i);
            if (lifted != null) result = result.union(lifted.getLeadBounds()).union(lifted.getProbeBounds());
        }
        return result;
    }

    Rectangle getInstalledProbeBounds(int terminal) {
        if (placement == null)
            return new Rectangle(0, 0, 1, 1);
        return isLeadConnected(terminal) ? getInstalledBoardPadProbeBounds(terminal) :
            getInstalledComponentLeadProbeBounds(terminal);
    }

    Rectangle getInstalledPadBounds(int terminal) {
        if (placement == null)
            return new Rectangle(0, 0, 1, 1);
        return renderer.screenRectForProvider(getInstalledPlacedGeometry()
            .getPadBounds(terminal));
    }

    Rectangle getInstalledLeadBounds(int terminal) {
        if (placement == null)
            return new Rectangle(0, 0, 1, 1);
        WorkbenchLiftedLeadAppearance lifted = getInstalledLiftedLeadAppearance(terminal);
        return renderer.screenRectForProvider(lifted == null ? getInstalledPlacedGeometry().getLeadBounds(terminal,
            !isLeadConnected(terminal)) : lifted.getLeadBounds());
    }

    /** The visible lead polyline and its terminal probe share one physical pose. */
    Vector<Point> getInstalledLeadPath(int terminal) {
        WorkbenchLiftedLeadAppearance lifted = getInstalledLiftedLeadAppearance(terminal);
        Vector<Point> result = new Vector<Point>();
        if (lifted == null) {
            result.add(getInstalledLeadBodyPoint(terminal)); result.add(getInstalledLeadEndPoint(terminal));
        } else for (Point point : lifted.getPath()) result.add(new Point(screenX(point.x), screenY(point.y)));
        return result;
    }

    Vector<Rectangle> getInstalledLeadSegmentBounds(int terminal) {
        WorkbenchLiftedLeadAppearance lifted = getInstalledLiftedLeadAppearance(terminal);
        Vector<Rectangle> result = new Vector<Rectangle>();
        if (lifted == null) result.add(getInstalledLeadBounds(terminal));
        else for (Rectangle segment : lifted.getLeadSegments()) result.add(renderer.screenRectForProvider(segment));
        return result;
    }

    WorkbenchLiftedLeadAppearance getInstalledLiftedLeadAppearance(int terminal) {
        if (placement == null || developerCanaryBoard != null || isLeadConnected(terminal)) return null;
        WorkbenchLiftedLeadAppearance result = liftedAppearance.get(Integer.valueOf(terminal));
        if (result != null) return result;
        Vector<Rectangle> pads = new Vector<Rectangle>(), traces = new Vector<Rectangle>(),
            bodies = new Vector<Rectangle>();
        PcbBoardLayout layout = renderer.getLayoutForProvider();
        for (PcbPadPlacement pad : layout.getPads()) pads.add(pad.getProbeBounds());
        PcbConductorGraph.Snapshot copper = getInstance().getCurrentConductorSnapshot();
        for (PcbConductorGraph.Surface surface : copper.getGraph().getSurfaces())
            if (surface.edgeId != null && copper.hasEdge(surface.edgeId)) traces.add(surface.getBounds());
        for (PcbComponentPlacement other : layout.getComponents())
            if (!other.getComponentId().equals(getComponentId()) &&
                    getInstance().getPhysicalBoardRuntime().getInstalledPart(other.getComponentId()) != null)
                bodies.add(other.getPhysicalGeometry().placedAt(other.getPose()).getBodyBounds());
        result = WorkbenchLiftedLeadAppearance.project(installedPhysicalGeometry(), placement.getPose(),
            terminal, pads, traces, bodies);
        liftedAppearance.put(Integer.valueOf(terminal), result);
        return result;
    }

    Point getLooseTerminalPoint(int terminal, boolean reversed) {
        return renderer.screenWorkbenchPointForProvider(getLoosePose().getTerminalPoint(terminal));
    }

    Rectangle getComponentBounds() {
        return placement == null ? new Rectangle(0, 0, 1, 1) : renderer.screenRectForProvider(placement);
    }

    Rectangle getRemovedComponentBounds() {
        Point first = getComponentProbePoint(0);
        Point last = getComponentProbePoint(Math.max(0, getTerminalCount() - 1));
        int left = Math.min(first.x, last.x) - renderer.scaleIntForProvider(8);
        int top = first.y - renderer.scaleIntForProvider(35);
        return new Rectangle(left, top, renderer.scaleIntForProvider(145),
            renderer.scaleIntForProvider(70));
    }

    Rectangle getLooseBounds(boolean reversed) {
        return getLooseSelectionBounds(reversed);
    }

    Rectangle getLooseSelectionBounds(boolean reversed) {
        return renderer.screenWorkbenchRectForProvider(getLoosePose().getSelectionEnvelope());
    }

    Rectangle getLooseBodyBounds(boolean reversed) {
        return renderer.screenWorkbenchRectForProvider(getLoosePose().getBodyBounds());
    }

    Rectangle getLooseDragBounds(boolean reversed) {
        return renderer.screenWorkbenchRectForProvider(getLoosePose().getDragEnvelope());
    }

    Rectangle getLooseProbeBounds(int terminal, boolean reversed) {
        return renderer.screenWorkbenchRectForProvider(getLoosePose().getProbeBounds(terminal));
    }

    Rectangle getLoosePadBounds(int terminal, boolean reversed) {
        return renderer.screenWorkbenchRectForProvider(getLoosePose().getPadBounds(terminal));
    }

    Rectangle getLooseLeadBounds(int terminal, boolean reversed) {
        return renderer.screenWorkbenchRectForProvider(getLoosePose().getLeadBounds(terminal));
    }

    Point getLooseComponentLeadPoint(int terminal) {
        return renderer.screenWorkbenchPointForProvider(getLoosePose().getComponentLeadPoint(terminal));
    }

    Rectangle getLooseComponentLeadProbeBounds(int terminal) {
        return renderer.screenWorkbenchRectForProvider(getLoosePose()
            .getComponentLeadProbeBounds(terminal));
    }

    Point getLooseLeadBodyPoint(int terminal) {
        return renderer.screenWorkbenchPointForProvider(getLoosePose().getLeadBodyPoint(terminal));
    }

    Point getLooseLeadEndPoint(int terminal) {
        return renderer.screenWorkbenchPointForProvider(getLoosePose().getLeadEndPoint(terminal));
    }

    Vector<Rectangle> getLooseProbeSurfaces(int terminal) {
        Vector<Rectangle> result = new Vector<Rectangle>();
        for (Rectangle surface : getLoosePose().getProbeSurfaces(terminal))
            result.add(renderer.screenWorkbenchRectForProvider(surface));
        return result;
    }

    int getLooseLeadStrokeWidth(Rectangle transformedLeadBounds) {
        if (!loose || loosePose == null || transformedLeadBounds == null ||
                transformedLeadBounds.width <= 0 || transformedLeadBounds.height <= 0)
            throw new IllegalArgumentException("Loose lead stroke requires a positive pose");
        int poseWidth = renderer.scaleLengthForProvider(4.0 * loosePose.getScale());
        int containedWidth = Math.min(transformedLeadBounds.width, transformedLeadBounds.height);
        return Math.max(1, Math.min(Math.max(1, poseWidth), containedWidth));
    }

    boolean isComponentRemoved() {
        if (placement == null)
            return false;
        if (developerCanaryBoard != null)
            return false;
        Vector<GeneratedComponentConnectionBinding> bindings = getInstance()
            .getConnectionBindings().getForComponentOrEmpty(getComponentId());
        return !bindings.isEmpty() && getModifications().getComponentState(getComponentId()) ==
            ComponentPhysicalState.REMOVED;
    }

    boolean isLeadConnected(int terminal) {
        String padId = getBoardPadId(terminal);
        if (padId == null)
            return false;
        if (developerCanaryBoard != null)
            return true;
        if (getInstance().getConnectionBindings().getForComponentOrEmpty(getComponentId()).isEmpty())
            return true;
        if (isComponentRemoved())
            return false;
        return getModifications().isLeadConnected(getComponentId(), padId);
    }

    /** Existing modeled physical contact, independent of current or hidden part health. */
    PcbPadPlacement getConnectedThroughHoleLand(int terminal, PcbBoardSide viewedSide) {
        if (loose || isDeveloperCanary() || !isInstalledPartMounted() ||
                placement.getMountingSide() != viewedSide)
            return null;
        String padId = getBoardPadId(terminal);
        GeneratedComponentConnectionBinding binding = getInstance().getConnectionBindings().getOrNull(padId);
        if (binding == null || !getComponentId().equals(binding.getComponentId()) || !isLeadConnected(terminal))
            return null;
        PcbPadPlacement pad = renderer.getLayoutForProvider().getPad(padId);
        return pad != null && pad.getAttachment() == PcbTerminalAttachment.PLATED_THROUGH_HOLE &&
            PcbCopperAccess.canProbe(pad, viewedSide) ? pad : null;
    }

    /** Installed LED brightness, 0 to 1; a loose part is unpowered. */
    double getGlow() {
        return placement == null ? 0 : getInstance().getOperationalStates().getLedGlow(getComponentId()) /
            (double) GeneratedComponentOperationalStates.LED_GLOW_LEVELS;
    }

    /** Installed display segment brightness, 0 to 1, from that segment's solved current. */
    double getSegmentGlow(int segment) {
        if (placement == null || !(getPart() instanceof PhysicalServicePart) ||
                !(((PhysicalServicePart) getPart()).primary() instanceof SevenSegmentElm))
            return 0;
        SevenSegmentElm display = (SevenSegmentElm) ((PhysicalServicePart) getPart()).primary();
        return GeneratedComponentOperationalStates.glowLevel(display.getSegmentCurrent(segment),
            SevenSegmentElm.fullBrightnessCurrent()) /
            (double) GeneratedComponentOperationalStates.LED_GLOW_LEVELS;
    }

    int screenX(int value) { return loose ? renderer.screenWorkbenchXForProvider(value) : renderer.screenXForProvider(value); }
    int screenY(int value) { return loose ? renderer.screenWorkbenchYForProvider(value) : renderer.screenYForProvider(value); }
    int scale(int value) { return loose ? renderer.scaleWorkbenchIntForProvider(value) : renderer.scaleIntForProvider(value); }

    private Point getSyntheticTerminalPoint(int terminal) {
        if (placement == null)
            return new Point(0, 0);
        int count = Math.max(1, getTerminalCount());
        int y = placement.getY() + 30 + terminal *
            Math.max(24, placement.getHeight() / count);
        int x = placement.getX() + placement.getWidth() - 30;
        return new Point(screenX(x), screenY(y));
    }

    private PhysicalPackageGeometry installedPhysicalGeometry() {
        return placement != null && placement.getPhysicalGeometry() != null ?
            placement.getPhysicalGeometry() : physicalPackage.getGeometry();
    }

    private PhysicalPackageGeometry.Placement getInstalledPlacedGeometry() {
        if (placement == null)
            return physicalPackage.getGeometry().placedAt(0, 0);
        return installedPhysicalGeometry().placedAt(placement.getPose());
    }

    private TroubleshootBoard getBoardForProvider() {
        return developerCanaryBoard == null ? getInstance().getBoard() : developerCanaryBoard;
    }
}
