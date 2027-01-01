package com.lushprojects.circuitjs1.client;

import java.util.HashMap;
import java.util.Vector;

/** Common PCB canvas, transform, selection, and provider orchestration. */
class PcbWorkbenchRenderer implements PhysicalProbeProjection, CopperProbeProjection {
    private static final int DRILL_RADIUS = 5;
    private static final int PARTS_PER_TRAY_PAGE = 3;

    private final GeneratedBoardInstance instance;
    private final BoardModificationController modifications;
    private final PcbBoardLayout layout;
    private final PhysicalPartRenderRegistry renderRegistry;
    private PcbBoardSide viewingFace = PcbBoardSide.TOP;
    private PcbViewport viewport;
    private U01ViewportFixture viewportFixture;
    private PcbViewport.Transform projection;
    private final PcbCopperViewCache copperView=new PcbCopperViewCache();
    private PcbViewport.Transform trayProjection;
    private Rectangle trayArea = new Rectangle(0, 0, 1, 1);
    private boolean workbenchViewInitialized;
    private boolean ambiguousTarget;
    private String screenLabelCacheKey;
    private PcbScreenLabelLayout.Result screenLabelCacheResult;

    PcbBoardSide getViewingFace() { return viewingFace; }
    void setViewingFace(PcbBoardSide face) {
        if (face == null) throw new IllegalArgumentException("Missing viewing face");
        if (viewingFace != face) {
            viewingFace = face;
            viewport.setFace(face);
            updateProjection();
        }
    }
    public boolean canProbePad(String padId) { return PcbCopperAccess.canProbe(layout.getPad(padId), viewingFace); }
    boolean canProbeInstalledContext(PhysicalPartRenderContext context) {
        return context != null && context.getPlacement() != null &&
            context.getPlacement().getMountingSide() == viewingFace;
    }
    private Rectangle canvasArea = new Rectangle(0, 0, 1, 1);
    private String selectedComponentId;
    private String selectedPartId;
    private int trayPage;
    private PartsTrayViewport drawer;
    private Object observedDrawerProjection;
    private Object drawerProjection = new Object();
    private Object looseProjectionToken = new Object();
    private boolean looseProjectionInitialized;
    private int observedLooseProjectionPage;
    private Vector<PhysicalPart<?>> observedLooseProjection =
        new Vector<PhysicalPart<?>>();
    private LooseProjectionTransitionListener looseProjectionListener;
    private final HashMap<String, InstalledProjectionObservation> installedObservations =
        new HashMap<String, InstalledProjectionObservation>();

    interface LooseProjectionTransitionListener {
        void onLooseProjectionTransition();
    }

    /** Renderer-local identity for one observed installed projection epoch. */
    private static final class InstalledProjectionObservation {
        private final PhysicalPart<?> part;
        private final PhysicalBoardSlot slot;
        private final boolean partInstalled;
        private final ComponentPhysicalState state;
        private final String connectionSignature;
        private final Object token = new Object();

        InstalledProjectionObservation(PhysicalPart<?> part, PhysicalBoardSlot slot,
                boolean partInstalled, ComponentPhysicalState state, String connectionSignature) {
            this.part = part;
            this.slot = slot;
            this.partInstalled = partInstalled;
            this.state = state;
            this.connectionSignature = connectionSignature;
        }
    }

    PcbWorkbenchRenderer(GeneratedBoardInstance instance,
            BoardModificationController modifications, PcbBoardLayout layout) {
        this(instance, modifications, layout, StandardPhysicalPartRenderProviders.createRegistry());
    }

    PcbWorkbenchRenderer(GeneratedBoardInstance instance,
            BoardModificationController modifications, PcbBoardLayout layout,
            PhysicalPartRenderRegistry renderRegistry) {
        if (instance == null || modifications == null || layout == null || renderRegistry == null)
            throw new IllegalArgumentException("Missing PCB workbench renderer dependency");
        // The candidate already owns real parts. Reject an unusable provider
        // before its workbench can be attached or its generation published.
        for (PhysicalPart<?> part : instance.getPhysicalBoardRuntime().getPhysicalParts())
            renderRegistry.requireRenderer(part.getPackage(), part);
        this.instance = instance;
        this.modifications = modifications;
        this.layout = layout;
        this.viewport = new PcbViewport(layout.getBoardOutline());
        this.viewport.setWorkbenchBounds(getWorkbenchBounds());
        this.projection = viewport.current();
        this.trayProjection = new PcbViewport.Transform(1, 0, 0, 0, false);
        this.renderRegistry = renderRegistry;
    }

    void setLooseProjectionTransitionListener(LooseProjectionTransitionListener listener) {
        looseProjectionListener = listener;
    }

    void draw(Graphics graphics, Rectangle area) {
        updateTransform(area);
        WorkbenchVisualTheme.wood(graphics, area,
            new PcbViewport.Transform(projection.scale, projection.x, projection.y, 0, false));
        graphics.context.save();
        Rectangle boardArea = viewport.getArea();
        graphics.clipRect(boardArea.x, boardArea.y, boardArea.width, boardArea.height);
        if (viewportFixture == null) drawBoard(graphics); else viewportFixture.draw(graphics);
        drawTray(graphics);
        graphics.restore();
        if (viewport.isInspecting()) {
            graphics.setColor(WorkbenchVisualTheme.BODY); graphics.fillRect(0, 0, boardArea.width, 24);
            graphics.setColor(WorkbenchVisualTheme.SILK);
            graphics.setFont(new Font(WorkbenchVisualTheme.FONT, 0, 12));
            graphics.drawString("Inspection loupe " + Math.round(viewport.getMagnification() * 10) / 10.0 +
                "x - release Space to restore view", 12, 17);
        }
        if (CirSim.theSim != null && CirSim.theSim.isGeometryVerificationEnabled())
            publishDeveloperGeometry();
    }

    private void drawBoard(Graphics graphics) {
        Rectangle outline = screenRectForProvider(layout.getBoardOutline());
        // Rounded only as far as a real routed board is, so nothing near a corner is hidden.
        double corner = Math.max(1, Math.min(8, scaleInt(6)));
        WorkbenchVisualTheme.softShadow(graphics, outline.x, outline.y + 2, outline.width,
            outline.height, corner);
        // The laminate's cut edge shows below the solder mask.
        graphics.setColor(WorkbenchVisualTheme.BOARD_EDGE);
        WorkbenchVisualTheme.roundedPath(graphics, outline.x, outline.y + 3, outline.width,
            outline.height, corner);
        graphics.context.fill();
        graphics.setColor(WorkbenchVisualTheme.BOARD);
        WorkbenchVisualTheme.roundedPath(graphics, outline.x, outline.y, outline.width,
            outline.height, corner);
        graphics.context.fill();
        WorkbenchVisualTheme.shade(graphics, outline.x, outline.y, outline.x + outline.width,
            outline.y + outline.height, new double[] { 0, .45, 1 }, new String[] {
                "rgba(210,255,225,.09)", "rgba(210,255,225,0)", "rgba(0,18,8,.14)" });
        graphics.setColor(WorkbenchVisualTheme.BOARD_BEVEL);
        graphics.setLineWidth(1);
        WorkbenchVisualTheme.roundedPath(graphics, outline.x + .5, outline.y + .5,
            Math.max(0, outline.width - 1), Math.max(0, outline.height - 1), corner);
        graphics.context.stroke();
        PcbConductorGraph.Snapshot copper = instance.getCurrentConductorSnapshot();
        for (PcbCopperViewCache.Entry entry:copperView.entries(copper,projection,viewingFace,PcbCopperViewCache.POLICY_VERSION)) {
            if(entry.surface.edgeId==null)continue;
            int traceWidth = Math.max(1, scaleInt(entry.traceWidth));
            // Both material strokes stay centered on the exact current conductor.
            // The highlight is narrower; it adds no copper or probe surface.
            graphics.setColor(WorkbenchVisualTheme.COPPER);
            graphics.setLineWidth(traceWidth);
            graphics.drawLine(entry.firstX,entry.firstY,entry.secondX,entry.secondY);
            if (traceWidth >= 3) {
                graphics.setColor(WorkbenchVisualTheme.COPPER_LIGHT);
                graphics.setLineWidth(Math.max(1, traceWidth / 3));
                graphics.drawLine(entry.firstX,entry.firstY,entry.secondX,entry.secondY);
            }
        }
        drawCutTraces(graphics, copper);
        graphics.setLineWidth(1);
        for (PcbPadPlacement pad : layout.getPads())
            drawPad(graphics, pad);
        for (PcbBoardHole hole : layout.getHoles()) drawHole(graphics,hole);
        final Vector<Graphics.MeasuredText> deferredProviderText =
            new Vector<Graphics.MeasuredText>();
        Graphics.ProviderTextCollector previousCollector = graphics.swapProviderTextCollector(
            new Graphics.ProviderTextCollector() {
                public void capture(Graphics.MeasuredText text) { deferredProviderText.add(text); }
            });
        Vector<Rectangle> labelObstacles = new Vector<Rectangle>();
        try {
            for (PcbComponentPlacement component : layout.getComponents()) {
                Rectangle emptyFootprint = drawEmptyChipFootprint(graphics, component);
                if (emptyFootprint != null) labelObstacles.add(emptyFootprint);
                Rectangle emptyResistor = drawEmptyResistorFootprint(graphics, component);
                if (emptyResistor != null) labelObstacles.add(emptyResistor);
                PhysicalPartRenderGeometry geometry = drawComponent(graphics, component);
                if (geometry != null && component.getMountingSide() == viewingFace) {
                    labelObstacles.add(geometry.getBodyBounds());
                    labelObstacles.addAll(geometry.getLeadBounds());
                }
            }
        } finally {
            graphics.swapProviderTextCollector(previousCollector);
        }
        drawRequiredLabels(graphics, deferredProviderText, labelObstacles);
        drawJumpers(graphics, copper);
    }

    /** The copper surface of a cut edge, when the viewing side shows that copper. */
    private PcbConductorGraph.Surface visibleCutSurface(PcbConductorGraph graph, String edgeId) {
        for (PcbConductorGraph.Surface surface : graph.getSurfaces())
            if (edgeId.equals(surface.edgeId) && surface.canProbe(viewingFace)) return surface;
        return null;
    }

    private Point cutEnd(PcbConductorGraph.Edge edge, boolean first, PcbConductorGraph graph) {
        PcbConductorGraph.Junction junction = graph.getJunctions().get(first ? edge.first : edge.second);
        return new Point(screenX(junction.x), screenY(junction.y));
    }

    /**
     * A cut trace keeps a stub of copper at each end and a ring where the gap is, which is also
     * the target a player clicks to resolder it. Only copper visible from this side is drawn.
     */
    private void drawCutTraces(Graphics graphics, PcbConductorGraph.Snapshot copper) {
        for (String edgeId : copper.getCutEdgeIds()) {
            PcbConductorGraph.Surface surface = visibleCutSurface(copper.getGraph(), edgeId);
            if (surface == null) continue;
            PcbConductorGraph.Edge edge = copper.getGraph().getEdges().get(edgeId);
            Point a = cutEnd(edge, true, copper.getGraph()), b = cutEnd(edge, false, copper.getGraph());
            int width = Math.max(1, scaleInt(edge.getWidth()));
            double dx = b.x - a.x, dy = b.y - a.y;
            int ax = a.x + (int) Math.round(dx * .38), ay = a.y + (int) Math.round(dy * .38);
            int bx = b.x - (int) Math.round(dx * .38), by = b.y - (int) Math.round(dy * .38);
            graphics.setColor(WorkbenchVisualTheme.COPPER);
            graphics.setLineWidth(width);
            graphics.drawLine(a.x, a.y, ax, ay);
            graphics.drawLine(b.x, b.y, bx, by);
            int mx = (a.x + b.x) / 2, my = (a.y + b.y) / 2, radius = Math.max(5, width);
            graphics.setColor(new Color(240, 130, 60));
            graphics.fillOval(mx - radius, my - radius, radius * 2, radius * 2);
            graphics.setColor(WorkbenchVisualTheme.BOARD);
            graphics.fillOval(mx - radius + 2, my - radius + 2, radius * 2 - 4, radius * 2 - 4);
        }
        graphics.setLineWidth(1);
    }

    private static double distanceToSegment(int px, int py, int x1, int y1, int x2, int y2) {
        double dx = x2 - x1, dy = y2 - y1, lengthSquared = dx * dx + dy * dy;
        double t = lengthSquared == 0 ? 0 : Math.max(0, Math.min(1, ((px - x1) * dx + (py - y1) * dy) / lengthSquared));
        double cx = x1 + t * dx - px, cy = y1 + t * dy - py;
        return Math.sqrt(cx * cx + cy * cy);
    }

    /** The visible, intact trace edge under a screen point, or null (hidden copper cannot be hit). */
    String findTraceEdgeAt(int x, int y) {
        PcbConductorGraph.Snapshot copper = instance.getCurrentConductorSnapshot();
        String best = null; double bestDistance = Double.MAX_VALUE;
        for (PcbCopperViewCache.Entry entry : copperView.entries(copper, projection, viewingFace,
                PcbCopperViewCache.POLICY_VERSION)) {
            if (entry.surface.edgeId == null) continue;
            double distance = distanceToSegment(x, y, entry.firstX, entry.firstY, entry.secondX, entry.secondY);
            double tolerance = Math.max(6, scaleInt(entry.traceWidth) / 2 + 4);
            if (distance <= tolerance && distance < bestDistance) { best = entry.surface.edgeId; bestDistance = distance; }
        }
        return best;
    }

    /** The cut edge whose ring is under a screen point, or null. */
    String findCutMarkAt(int x, int y) {
        PcbConductorGraph.Snapshot copper = instance.getCurrentConductorSnapshot();
        for (String edgeId : copper.getCutEdgeIds()) {
            if (visibleCutSurface(copper.getGraph(), edgeId) == null) continue;
            PcbConductorGraph.Edge edge = copper.getGraph().getEdges().get(edgeId);
            Point a = cutEnd(edge, true, copper.getGraph()), b = cutEnd(edge, false, copper.getGraph());
            double dx = (a.x + b.x) / 2.0 - x, dy = (a.y + b.y) / 2.0 - y;
            if (Math.sqrt(dx * dx + dy * dy) <= Math.max(12, scaleInt(edge.getWidth()) + 6)) return edgeId;
        }
        return null;
    }

    /**
     * Player repair jumpers: an insulated wire arched between the two soldered pads, with a
     * solder blob at each end. Drawn from the current copper state, so it follows flips,
     * zoom and the loupe, and it adds no probe surface of its own.
     */
    private void drawJumpers(Graphics graphics, PcbConductorGraph.Snapshot copper) {
        if (copper == null) return;
        for (PcbConductorGraph.Jumper jumper : copper.getJumpers()) {
            Point first = getPadPoint(jumper.firstPad), second = getPadPoint(jumper.secondPad);
            if (first == null || second == null) continue;
            double dx = second.x - first.x, dy = second.y - first.y;
            double length = Math.max(1, Math.sqrt(dx * dx + dy * dy));
            // Bow the wire sideways so it reads as a wire and not as copper.
            double bow = Math.min(40, Math.max(10, length * .25));
            double cx = (first.x + second.x) / 2.0 - dy / length * bow;
            double cy = (first.y + second.y) / 2.0 + dx / length * bow;
            int width = Math.max(2, scaleInt(10));
            graphics.setLineWidth(width + 2);
            graphics.setColor(new Color(20, 40, 84));
            graphics.context.beginPath(); graphics.context.moveTo(first.x, first.y);
            graphics.context.quadraticCurveTo(cx, cy, second.x, second.y); graphics.context.stroke();
            graphics.setLineWidth(width);
            graphics.setColor(new Color(58, 118, 214));
            graphics.context.beginPath(); graphics.context.moveTo(first.x, first.y);
            graphics.context.quadraticCurveTo(cx, cy, second.x, second.y); graphics.context.stroke();
            graphics.setColor(WorkbenchVisualTheme.COPPER_LIGHT);
            int blob = Math.max(3, scaleInt(9));
            graphics.fillOval(first.x - blob / 2, first.y - blob / 2, blob, blob);
            graphics.fillOval(second.x - blob / 2, second.y - blob / 2, blob, blob);
        }
        graphics.setLineWidth(1);
    }

    /** Assembly ink remains in the existing body area when its physical slot is empty. */
    private Rectangle drawEmptyChipFootprint(Graphics graphics, PcbComponentPlacement placement) {
        Rectangle footprint = emptyChipFootprint(placement,
            instance.getPhysicalBoardRuntime().getSlot(placement.getComponentId()), viewingFace);
        if (footprint == null) return null;
        Rectangle body = screenRectForProvider(footprint);
        if (body.width < 3 || body.height < 3) return null;
        PhysicalPackageGeometry geometry = placement.getPhysicalGeometry();
        Rectangle mark = screenRectForProvider(placement.getPose().toBoardRectangle(
            ChipPinout.referenceMark(geometry), geometry.getWidth(), geometry.getHeight()));
        graphics.setColor(WorkbenchVisualTheme.SILK_SECONDARY);
        graphics.setLineWidth(1);
        graphics.context.save();
        try {
            // The inset and clip keep all raster ink inside the existing body envelope.
            graphics.clipRect(body.x, body.y, body.width, body.height);
            graphics.drawRect(body.x + 1, body.y + 1, body.width - 2, body.height - 2);
            graphics.fillOval(mark.x, mark.y, mark.width, mark.height);
        } finally {
            graphics.context.restore();
        }
        return body;
    }

    static Rectangle emptyChipFootprint(PcbComponentPlacement placement,
            PhysicalBoardSlot slot, PcbBoardSide face) {
        if (placement == null || slot == null || !shouldDrawPhysicalSilkscreen(face) ||
                placement.getMountingSide() != face || slot.getInstalledPart() != null ||
                !placement.getComponentId().equals(slot.getComponentId()) ||
                !ChipPinout.supports(placement.getPhysicalPackage()) ||
                !placement.getPhysicalPackage().isEquivalentTo(slot.getPhysicalPackage()) ||
                slot.getGeometryRealization() == null ||
                !slot.getGeometryRealization().isEquivalentTo(placement.getGeometryRealization()))
            return null;
        return placement.getBodyBounds();
    }

    /** Axial assembly ink uses its rounded body, without a chip's reference dot. */
    private Rectangle drawEmptyResistorFootprint(Graphics graphics, PcbComponentPlacement placement) {
        Rectangle footprint = emptyResistorFootprint(placement,
            instance.getPhysicalBoardRuntime().getSlot(placement.getComponentId()), viewingFace);
        if (footprint == null) return null;
        Rectangle body = screenRectForProvider(footprint);
        if (body.width < 3 || body.height < 3) return null;
        graphics.setColor(WorkbenchVisualTheme.SILK_SECONDARY);
        graphics.setLineWidth(1);
        graphics.context.save();
        try {
            graphics.clipRect(body.x, body.y, body.width, body.height);
            WorkbenchVisualTheme.roundedPath(graphics, body.x + 1, body.y + 1,
                body.width - 2, body.height - 2,
                Math.min(body.width - 2, body.height - 2) * .38);
            graphics.context.stroke();
        } finally {
            graphics.context.restore();
        }
        return body;
    }

    static Rectangle emptyResistorFootprint(PcbComponentPlacement placement,
            PhysicalBoardSlot slot, PcbBoardSide face) {
        if (placement == null || slot == null || !shouldDrawPhysicalSilkscreen(face) ||
                placement.getMountingSide() != face || slot.getInstalledPart() != null ||
                !placement.getComponentId().equals(slot.getComponentId()) ||
                !PhysicalPackages.AXIAL_RESISTOR.isEquivalentTo(placement.getPhysicalPackage()) ||
                !placement.getPhysicalPackage().isEquivalentTo(slot.getPhysicalPackage()) ||
                slot.getGeometryRealization() == null ||
                !slot.getGeometryRealization().isEquivalentTo(placement.getGeometryRealization()))
            return null;
        return placement.getBodyBounds();
    }

    private void drawHole(Graphics graphics, PcbBoardHole hole) {
        Point point = screenPointForProvider(new Point(hole.x,hole.y));
        int land = Math.max(1,scaleInt(hole.landRadius));
        if (hole.kind != PcbBoardHole.Kind.NON_PLATED && hole.exposure == PcbCopperAccess.Exposure.EXPOSED) {
            WorkbenchVisualTheme.platedLand(graphics, point.x, point.y, land);
        }
        int drill = Math.max(1,scaleInt(hole.drillRadius));
        graphics.setColor(WorkbenchVisualTheme.DRILL);
        graphics.fillOval(point.x-drill,point.y-drill,drill*2,drill*2);
    }

    private void drawPad(Graphics graphics, PcbPadPlacement pad) {
        if (!PcbCopperAccess.hasCopper(pad,PcbCopperLayer.forFace(viewingFace))) return;
        Point point = getPadPoint(pad.getPadId());
        Rectangle bounds = screenRectForProvider(pad.getPadBounds());
        if (pad.getExposure() == PcbCopperAccess.Exposure.EXPOSED) {
            if (pad.getAttachment() == PcbTerminalAttachment.SURFACE_PAD) {
                graphics.setColor(WorkbenchVisualTheme.PLATING);
                graphics.fillRect(bounds.x,bounds.y,bounds.width,bounds.height);
                graphics.setColor(WorkbenchVisualTheme.PLATING_LIGHT);
                graphics.fillRect(bounds.x + 1, bounds.y + 1,
                    Math.max(0, bounds.width - 2), Math.max(0, bounds.height - 2));
            } else {
                int radius = Math.max(1,Math.min(bounds.width,bounds.height)/2);
                WorkbenchVisualTheme.platedLand(graphics, point.x, point.y, radius);
            }
        }
        if (pad.getAttachment() == PcbTerminalAttachment.PLATED_THROUGH_HOLE) {
            int drill=Math.max(1,scaleInt(DRILL_RADIUS));
            graphics.setColor(WorkbenchVisualTheme.DRILL);
            graphics.fillOval(point.x-drill,point.y-drill,drill*2,drill*2);
        }
    }

    private PhysicalPartRenderGeometry drawComponent(Graphics graphics, PcbComponentPlacement placement) {
        BoardComponent component = instance.getBoard().getComponent(placement.getComponentId());
        if (component == null)
            return null;
        PhysicalPart<?> part = instance.getPhysicalBoardRuntime().getInstalledPart(
            placement.getComponentId());
        PhysicalPartRenderContext context = new PhysicalPartRenderContext(this, placement, part,
            component.getPhysicalPackage(), 0, false);
        return drawComponent(graphics, placement, component, part, context,
            placement.getComponentId().equals(selectedComponentId));
    }

    private PhysicalPartRenderGeometry drawComponent(Graphics graphics,
            PcbComponentPlacement placement, BoardComponent component, PhysicalPart<?> part,
            PhysicalPartRenderContext context, boolean selected) {
        if (!context.isInstalledPartMounted())
            return null;
        PhysicalPartRenderer renderer = requireRenderer(component.getPhysicalPackage(), part);
        PhysicalPartRenderGeometry geometry = renderer.getInstalledGeometry(context);
        if (placement.getMountingSide() != viewingFace) return geometry;
        if (selected)
            drawSelection(graphics, geometry);
        renderer.drawInstalled(graphics, context, geometry, selected);
        for (PhysicalPartRenderTerminal terminal : geometry.getTerminals()) {
            PcbPadPlacement land = context.getConnectedThroughHoleLand(terminal.getTerminalIndex(), viewingFace);
            if (land == null) continue;
            Rectangle bounds = screenRectForProvider(land.getPadBounds());
            Point point = getPadPoint(land.getPadId());
            int radius = Math.min(Math.min(point.x - bounds.x, bounds.x + bounds.width - point.x),
                Math.min(point.y - bounds.y, bounds.y + bounds.height - point.y));
            WorkbenchVisualTheme.contactCollar(graphics, point.x, point.y,
                radius);
        }
        return geometry;
    }

    private void drawSelection(Graphics graphics, PhysicalPartRenderGeometry geometry) {
        Rectangle bounds = geometry.getSelectionBounds();
        graphics.setColor(WorkbenchVisualTheme.SELECTION);
        graphics.setLineWidth(2);
        graphics.drawRect(bounds.x - 4, bounds.y - 4, bounds.width + 8, bounds.height + 8);
        graphics.setLineWidth(1);
    }

    void drawDraggedPart(Graphics graphics,PhysicalPart<?> part,String componentId,int dx,int dy) {
        PcbComponentPlacement placement=componentId==null?null:layout.getComponent(componentId);
        int trayIndex=0;
        if(componentId==null) {
            Vector<PhysicalPart<?>> visible=getVisibleLoosePhysicalParts();
            trayIndex=visible.indexOf(part); if(trayIndex<0)return;
        }
        PhysicalPartRenderContext context=new PhysicalPartRenderContext(this,placement,part,part.getPackage(),trayIndex,componentId==null);
        PhysicalPartRenderer painter=requireRenderer(part.getPackage(),part);
        graphics.context.save(); graphics.context.translate(dx,dy); graphics.context.setGlobalAlpha(.78);
        try {
            if(componentId==null)painter.drawLoose(graphics,context,painter.getLooseGeometry(context),true);
            else painter.drawInstalled(graphics,context,painter.getInstalledGeometry(context),true);
        } finally { graphics.context.restore(); }
    }

    private void drawRequiredLabels(Graphics graphics,
            Vector<Graphics.MeasuredText> deferredProviderText,
            Vector<Rectangle> renderedObstacles) {
        Vector<Rectangle> silkscreenObstacles = drawPhysicalSilkscreen(graphics);
        Vector<PcbScreenLabelLayout.Label> labels =
            new Vector<PcbScreenLabelLayout.Label>();
        for (Graphics.MeasuredText text : deferredProviderText)
            labels.add(new PcbScreenLabelLayout.Label(text,
                PcbScreenLabelLayout.Kind.PROVIDER));
        if(labels.size()==0)return;
        Vector<Rectangle> obstacles=new Vector<Rectangle>(renderedObstacles);
        obstacles.addAll(silkscreenObstacles);
        for(PcbPadPlacement pad:layout.getPads())
            obstacles.add(screenRectForProvider(pad.getPadBounds()));
        Graphics.MeasuredText frame=labels.elementAt(0).text;
        for(int i=0;i<obstacles.size();i++)
            obstacles.set(i,frame.transformRect(obstacles.elementAt(i)));
        Rectangle board=frame.transformRect(screenRectForProvider(layout.getBoardOutline()));
        Rectangle view=frame.transformRect(viewport.getArea());
        String key=screenLabelKey(labels,obstacles,board,view);
        if(!key.equals(screenLabelCacheKey)) {
            screenLabelCacheResult=PcbScreenLabelLayout.place(labels,obstacles,board,view);
            screenLabelCacheKey=key;
        }
        PcbScreenLabelLayout.Result result=screenLabelCacheResult;
        if(result==null)return;
        graphics.setLineWidth(1);
        graphics.setColor(WorkbenchVisualTheme.SILK_SECONDARY);
        for(PcbScreenLabelLayout.Placement p:result.placements) {
            if(p.leaderFrom==null||p.leaderTo==null)continue;
            Point from=p.label.userPoint(p.leaderFrom.x,p.leaderFrom.y);
            Point to=p.label.userPoint(p.leaderTo.x,p.leaderTo.y);
            if(from!=null&&to!=null)graphics.drawLine(from.x,from.y,to.x,to.y);
        }
        for(PcbScreenLabelLayout.Placement p:result.placements)
            graphics.drawMeasuredText(p.label.text,p.userX,p.userY);
        if(!result.allPlaced()) {
            graphics.setColor("#c02020");
            graphics.setFont(new Font(WorkbenchVisualTheme.FONT,Font.BOLD,10));
            Rectangle hintArea=viewport.getArea();
            graphics.drawString("Some labels overlap in this view. Zoom in to separate them.",
                hintArea.x+4,hintArea.y+14);
        }
    }

    /** Physical legend ink stays attached to the top copper face and follows board scale. */
    private Vector<Rectangle> drawPhysicalSilkscreen(Graphics graphics) {
        Vector<Rectangle> obstacles = new Vector<Rectangle>();
        if (!shouldDrawPhysicalSilkscreen(viewingFace))
            return obstacles;
        Vector<PcbSilkscreenLabel> silkLabels = layout.getSilkscreenLabels();
        if (silkLabels.isEmpty())
            return obstacles;

        Font previousFont = graphics.currentFont;
        int previousFontSize = graphics.currentFontSize;
        Color previousColor = graphics.lastColor;
        com.google.gwt.canvas.dom.client.Context2d context = graphics.context;
        context.save();
        try {
            Rectangle board = screenRectForProvider(layout.getBoardOutline());
            graphics.clipRect(board.x, board.y, board.width, board.height);
            context.setTextAlign("left");
            context.setTextBaseline("alphabetic");
            for (PcbSilkscreenLabel label : silkLabels) {
                String text = getPowerInputLabel(label.getTargetPadId(), label.getText());
                Font font = new Font(WorkbenchVisualTheme.FONT,
                    label.isBold() ? Font.BOLD : 0, label.getFontSize());
                graphics.setFont(font);
                graphics.setColor(label.getId().startsWith("net:") ?
                    WorkbenchVisualTheme.SILK : WorkbenchVisualTheme.SILK_SECONDARY);

                // Measure in the existing canvas frame before applying the PCB's
                // fractional scale. The obstacle is kept in that same frame so
                // drawRequiredLabels transforms it exactly once with its frame.
                Graphics.MeasuredText measured = graphics.measureText(label.getId(), text,
                    0, 0, 0, 0);
                SilkscreenProjection silk = projectSilkscreen(projection,
                    label.getBaselineX(), label.getBaselineY(), label.getFontSize(),
                    measured.left, measured.right, measured.ascent, measured.descent);
                Rectangle ink = clipSilkscreenInk(silk.inkBounds, board);
                if (ink != null)
                    obstacles.add(ink);

                context.save();
                try {
                    context.translate(silk.baselineX, silk.baselineY);
                    context.scale(silk.scale, silk.scale);
                    context.fillText(text, 0, 0);
                } finally {
                    context.restore();
                }
            }
        } finally {
            context.restore();
            graphics.currentFont = previousFont;
            graphics.currentFontSize = previousFontSize;
            graphics.lastColor = previousColor;
        }
        return obstacles;
    }

    static final class SilkscreenProjection {
        final double baselineX, baselineY, scale, projectedFontSize;
        final Rectangle inkBounds;
        SilkscreenProjection(double baselineX, double baselineY, double scale,
                double projectedFontSize, Rectangle inkBounds) {
            this.baselineX = baselineX;
            this.baselineY = baselineY;
            this.scale = scale;
            this.projectedFontSize = projectedFontSize;
            this.inkBounds = inkBounds;
        }
    }

    static SilkscreenProjection projectSilkscreen(PcbViewport.Transform view,
            double baselineX, double baselineY, int logicalFontSize,
            double left, double right, double ascent, double descent) {
        if (view == null || logicalFontSize <= 0 || !(view.scale > 0) ||
                !finite(view.scale) || !finite(baselineX) || !finite(baselineY) ||
                !finite(left) || !finite(right) || !finite(ascent) || !finite(descent))
            throw new IllegalArgumentException("Invalid physical silkscreen projection");
        double x = view.screenX(baselineX), y = view.screenY(baselineY);
        double scale = view.scale;
        double firstX = x - left * scale, secondX = x + right * scale;
        double firstY = y - ascent * scale, secondY = y + descent * scale;
        int minX = (int)Math.floor(Math.min(firstX, secondX)) - 1;
        int maxX = (int)Math.ceil(Math.max(firstX, secondX)) + 1;
        int minY = (int)Math.floor(Math.min(firstY, secondY)) - 1;
        int maxY = (int)Math.ceil(Math.max(firstY, secondY)) + 1;
        Rectangle ink = new Rectangle(minX, minY, Math.max(1, maxX - minX),
            Math.max(1, maxY - minY));
        return new SilkscreenProjection(x, y, scale, logicalFontSize * scale, ink);
    }

    static Rectangle clipSilkscreenInk(Rectangle ink, Rectangle board) {
        if (ink == null || board == null || ink.width <= 0 || ink.height <= 0 ||
                board.width <= 0 || board.height <= 0)
            return null;
        int left = Math.max(ink.x, board.x);
        int top = Math.max(ink.y, board.y);
        int right = Math.min(ink.x + ink.width, board.x + board.width);
        int bottom = Math.min(ink.y + ink.height, board.y + board.height);
        return right <= left || bottom <= top ? null :
            new Rectangle(left, top, right - left, bottom - top);
    }

    static boolean shouldDrawPhysicalSilkscreen(PcbBoardSide face) {
        return face == PcbBoardSide.TOP;
    }

    private static boolean finite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }

    private String screenLabelKey(Vector<PcbScreenLabelLayout.Label> labels,
            Vector<Rectangle> obstacles,Rectangle board,Rectangle view) {
        StringBuilder key=new StringBuilder();
        key.append(projection.scale).append('|').append(projection.x).append('|')
            .append(projection.y).append('|').append(projection.flipped).append('|')
            .append(viewingFace).append('|');
        appendRectKey(key,board);appendRectKey(key,view);
        for(Rectangle r:obstacles)appendRectKey(key,r);
        for(PcbScreenLabelLayout.Label l:labels) {
            Graphics.MeasuredText t=l.text;
            key.append(l.kind).append('|').append(t.id).append('|').append(t.text)
                .append('|').append(t.font).append('|').append(t.fillStyle).append('|')
                .append(t.fontSize).append('|').append(t.ownerX).append(',').append(t.ownerY)
                .append('|').append(t.originalX).append(',').append(t.originalY)
                .append('|').append(t.width).append(',').append(t.left).append(',')
                .append(t.right).append(',').append(t.ascent).append(',').append(t.descent)
                .append('|').append(t.metricKind).append('|').append(t.textAlign).append('|')
                .append(t.textBaseline).append('|').append(t.alpha)
                .append('|').append(t.annotationBankId).append('|')
                .append(t.annotationBankOrder)
                .append('|').append(t.a).append(',').append(t.b).append(',').append(t.c)
                .append(',').append(t.d).append(',').append(t.e).append(',').append(t.f).append(';');
        }
        return key.toString();
    }
    private static void appendRectKey(StringBuilder key,Rectangle r) {
        key.append(r.x).append(',').append(r.y).append(',').append(r.width).append(',')
            .append(r.height).append(';');
    }

    void enableTrayDrawer() {
        if (drawer != null) return;
        drawer = new PartsTrayViewport(); workbenchViewInitialized = false; updateProjection();
    }
    PartsTrayViewport getTrayDrawer() { return drawer; }
    int loosePartCount() { return getLoosePartCount(); }
    boolean trayContains(int x, int y) { return drawer == null ? trayArea.contains(x, y) : drawer.contains(x, y); }
    boolean setTrayDrawer(boolean open, int scroll) {
        if (drawer == null || !drawer.set(open, scroll)) return false;
        drawerProjection = new Object(); updateProjection();
        synchronizeLooseProjection(getAllLoosePhysicalParts());
        return true;
    }
    LoosePartPose getLoosePoseForProvider(PhysicalPackage physical, PhysicalPart<?> part, int index) {
        if (drawer == null) return LoosePartPose.forPart(physical, part, layout.getPartsTray(), index);
        int actual = getAllLoosePhysicalParts().indexOf(part);
        if (actual < 0) throw new IllegalArgumentException("Part is not in this drawer");
        return LoosePartPose.forCell(physical, part, drawer.cell(actual));
    }
    private void drawDrawer(Graphics graphics) {
        if (!drawer.isOpen()) return;
        Rectangle bounds = drawer.bounds();
        WorkbenchVisualTheme.metalTray(graphics, bounds, 1);
        graphics.context.save();
        graphics.clipRect(bounds.x, bounds.y + 34, bounds.width, Math.max(1, bounds.height - 54));
        Vector<PhysicalPart<?>> all = getAllLoosePhysicalParts();
        Vector<PhysicalPart<?>> parts = getVisibleLoosePhysicalParts();
        if (all.isEmpty()) {
            graphics.setFont(new Font(WorkbenchVisualTheme.FONT, 0, 14));
            graphics.setColor(WorkbenchVisualTheme.TEXT);
            graphics.drawString("Drop a removed part here. Shop replacements appear in this drawer.", 24, bounds.y + 86);
        }
        for (int index = 0; index < parts.size(); index++) {
            PhysicalPart<?> part = parts.get(index);
            PhysicalPartRenderContext context = new PhysicalPartRenderContext(this, null, part, part.getPackage(), index, true);
            PhysicalPartRenderer painter = requireRenderer(part.getPackage(), part);
            PhysicalPartRenderGeometry geometry = painter.getLooseGeometry(context);
            if (part.getId().equals(selectedPartId)) drawSelection(graphics, geometry);
            painter.drawLoose(graphics, context, geometry, part.getId().equals(selectedPartId));
            drawLooseCaption(graphics, part, drawer.cell(all.indexOf(part)));
        }
        graphics.restore();
    }

    /** Tells a removed board part apart from an identical shop replacement. */
    private void drawLooseCaption(Graphics graphics, PhysicalPart<?> part, Rectangle cell) {
        graphics.setFont(new Font(WorkbenchVisualTheme.FONT, Font.BOLD, 10));
        graphics.setColor(part.isOriginal() ? WorkbenchVisualTheme.MUTED_TEXT : WorkbenchVisualTheme.TEXT);
        graphics.drawString(part.isOriginal() ? "Removed part" : "New part", cell.x + 4, cell.y - 4);
    }

    private void drawTray(Graphics graphics) {
        if (drawer != null) { drawDrawer(graphics); return; }
        Rectangle tray = trayArea;
        if (!tray.intersects(viewport.getArea())) return;
        WorkbenchVisualTheme.metalTray(graphics, tray, trayProjection.scale);
        Rectangle source = layout.getPartsTray();
        graphics.setFont(new Font(WorkbenchVisualTheme.FONT, Font.BOLD, Math.max(7, scaleWorkbenchIntForProvider(11))));
        graphics.setColor(WorkbenchVisualTheme.TEXT);
        graphics.drawString("PARTS TRAY", screenWorkbenchXForProvider(source.x + 18),
            screenWorkbenchYForProvider(source.y + 28));
        Vector<PhysicalPart<?>> parts = getVisibleLoosePhysicalParts();
        for (int index = 0; index < parts.size(); index++) {
            PhysicalPart<?> part = parts.get(index);
            PhysicalPartRenderContext context = new PhysicalPartRenderContext(this, null, part,
                part.getPackage(), index, true);
            PhysicalPartRenderer renderer = requireRenderer(part.getPackage(), part);
            PhysicalPartRenderGeometry geometry = renderer.getLooseGeometry(context);
            if (part.getId().equals(selectedPartId)) drawSelection(graphics, geometry);
            renderer.drawLoose(graphics, context, geometry, part.getId().equals(selectedPartId));
        }
        if (getTrayPageCount() > 1) {
            graphics.setFont(new Font(WorkbenchVisualTheme.FONT, 0, Math.max(7, scaleWorkbenchIntForProvider(11))));
            graphics.setColor(WorkbenchVisualTheme.MUTED_TEXT);
            graphics.drawString("Page " + (trayPage + 1) + " of " + getTrayPageCount(),
                screenWorkbenchXForProvider(source.x + 18), screenWorkbenchYForProvider(source.y + source.height - 18));
        }
    }

    ProbeTarget findProbeTarget(CirSim sim, int screenX, int screenY) {
        ambiguousTarget = false;
        if (viewportFixture != null) return viewport.contains(screenX, screenY) ? viewportFixture.target(screenX, screenY) : null;
        if (!viewport.contains(screenX, screenY) && !trayArea.contains(screenX, screenY)) return null;
        if (viewport.contains(screenX, screenY) && !(drawer != null && trayContains(screenX, screenY))) {
        for (PcbBoardHole hole : layout.getHoles())
            if (PcbCopperAccess.blocksProbeAt(hole,screenRectForProvider(hole.getBounds()),screenX,screenY)) return null;
        // Board pads own the board-side probe envelope.  Resolve them before
        // any component-side or tray target so an overlap at a pad can never
        // be stolen by an installed-part renderer.
        String candidatePad = null;
        for (PcbPadPlacement pad : layout.getPads()) {
            if (!canProbePad(pad.getPadId())) continue;
            Rectangle probeBounds = screenRectForProvider(pad.getProbeBounds());
            if (probeBounds.contains(screenX, screenY) && !isOccluded(screenX, screenY,
                    instance.getBoard().getPad(pad.getPadId()).getComponentId())) {
                if (candidatePad != null) { ambiguousTarget = true; return null; }
                candidatePad = pad.getPadId();
            }
        }
        if (candidatePad != null) return new BoardPadProbeTarget(sim, instance, candidatePad, this);
        }
        if (trayContains(screenX, screenY)) {
        if (drawer != null && !drawer.contentContains(screenX, screenY)) return null;
        Vector<PhysicalPart<?>> looseParts = getVisibleLoosePhysicalParts();
        for (int index = 0; index < looseParts.size(); index++) {
            PhysicalPart<?> part = looseParts.get(index);
            PhysicalPartRenderContext context = new PhysicalPartRenderContext(this, null, part,
                part.getPackage(), index, true);
            PhysicalPartRenderer renderer = requireRenderer(part.getPackage(), part);
            PhysicalPartRenderGeometry geometry = renderer.getLooseGeometry(context);
            for (PhysicalPartRenderTerminal terminal : geometry.getTerminals()) {
                if (terminal.containsProbe(screenX, screenY))
                    return renderer.createLooseProbeTarget(sim, context,
                        terminal.getTerminalIndex());
            }
        }
        return null;
        }
        for (PcbComponentPlacement placement : layout.getComponents()) {
            BoardComponent component = instance.getBoard().getComponent(placement.getComponentId());
            if (component == null)
                continue;
            Vector<GeneratedComponentConnectionBinding> bindings = instance.getConnectionBindings()
                .getForComponentOrEmpty(placement.getComponentId());
            if (bindings.isEmpty() || modifications.getComponentState(placement.getComponentId()) ==
                    ComponentPhysicalState.INSTALLED)
                continue;
            PhysicalPart<?> part = instance.getPhysicalBoardRuntime().getInstalledPart(
                placement.getComponentId());
            if (part == null)
                continue;
            PhysicalPartRenderContext context = new PhysicalPartRenderContext(this, placement, part,
                component.getPhysicalPackage(), 0, false);
            ProbeTarget target = findInstalledProbeTarget(sim, placement, component, part,
                context, screenX, screenY);
            if (target != null)
                return target;
        }
        return findCopperProbeTarget(sim,screenX,screenY);
    }

    private ProbeTarget findCopperProbeTarget(CirSim sim,int x,int y) {
        if(!viewport.contains(x,y) || !instance.isDeveloperOnlyFaultRoute() || isOccluded(x,y,null)) return null;
        for(PcbBoardHole hole:layout.getHoles()) {
            Rectangle drill=screenRectForProvider(new Rectangle(hole.x-hole.drillRadius,hole.y-hole.drillRadius,
                2*hole.drillRadius,2*hole.drillRadius));
            if(drill.contains(x,y)) return null;
        }
        PcbConductorGraph.Snapshot copper=instance.getCurrentConductorSnapshot();
        PcbConductorGraph.Surface selected=null;
        for(PcbCopperViewCache.Entry entry:copperView.entries(copper,projection,viewingFace,PcbCopperViewCache.POLICY_VERSION)) {
            PcbConductorGraph.Surface surface=entry.surface;
            if(!canProbeCopper(surface.id) || !entry.contains(x,y)) continue;
            if(selected!=null && !copper.connected(selected.junctionId,surface.junctionId)) {
                ambiguousTarget=true; return null;
            }
            if(selected==null || surface.edgeId==null && selected.edgeId!=null) selected=surface;
        }
        if(selected==null) return null;
        ProbeTarget target=new BoardCopperProbeTarget(sim,instance,selected.id,this);
        return target.isValid()?target:null;
    }
    public boolean canProbeCopper(String id) {
        if(!instance.isDeveloperOnlyFaultRoute()) return false;
        PcbConductorGraph.Snapshot copper=instance.getCurrentConductorSnapshot();
        PcbCopperViewCache.Entry entry=copperView.get(copper,projection,viewingFace,PcbCopperViewCache.POLICY_VERSION,id);
        if(entry==null)return false;
        Point point=entry.marker();
        return !isOccluded(point.x,point.y,null);
    }
    public Point getCopperPoint(String id) {
        if(!canProbeCopper(id)) return null;
        return copperView.get(instance.getCurrentConductorSnapshot(),projection,viewingFace,
            PcbCopperViewCache.POLICY_VERSION,id).marker();
    }

    String findComponentId(int screenX, int screenY) {
        if (viewportFixture != null) return null;
        if (!viewport.contains(screenX, screenY) || (drawer != null && trayContains(screenX, screenY))) return null;
        for (PcbComponentPlacement placement : layout.getComponents()) {
            if (isReplaceableSlotEmpty(placement.getComponentId()))
                continue;
            BoardComponent component = instance.getBoard().getComponent(placement.getComponentId());
            if (component == null)
                continue;
            PhysicalPart<?> part = instance.getPhysicalBoardRuntime().getInstalledPart(
                placement.getComponentId());
            if (part == null || !part.isInstalled())
                continue;
            PhysicalPartRenderContext context = new PhysicalPartRenderContext(this, placement, part,
                component.getPhysicalPackage(), 0, false);
            if (findComponentIdForPlacement(placement, component, part, context, screenX, screenY))
                return placement.getComponentId();
        }
        return null;
    }

    String findPartId(int screenX, int screenY) {
        if (!trayContains(screenX, screenY) || (drawer != null && !drawer.contentContains(screenX, screenY))) return null;
        Vector<PhysicalPart<?>> parts = getVisibleLoosePhysicalParts();
        for (int index = 0; index < parts.size(); index++) {
            PhysicalPart<?> part = parts.get(index);
            PhysicalPartRenderContext context = new PhysicalPartRenderContext(this, null, part,
                part.getPackage(), index, true);
            PhysicalPartRenderer renderer = requireRenderer(part.getPackage(), part);
            if (renderer.getLooseGeometry(context).contains(screenX, screenY))
                return part.getId();
        }
        return null;
    }

    public Point getPadPoint(String padId) {
        PcbPadPlacement pad = layout.getPad(padId);
        return pad == null ? null : screenPointForProvider(new Point(pad.getX(),pad.getY()));
    }

    public Point getComponentLeadPoint(String componentId, String padId) {
        PcbComponentPlacement placement = layout.getComponent(componentId);
        BoardComponent component = instance.getBoard().getComponent(componentId);
        if (placement == null || component == null || placement.getMountingSide() != viewingFace)
            return null;
        PhysicalPart<?> part = instance.getPhysicalBoardRuntime().getInstalledPart(componentId);
        if (part == null || !part.isInstalled())
            return null;
        PhysicalPartRenderContext context = new PhysicalPartRenderContext(this, placement, part,
            component.getPhysicalPackage(), 0, false);
        if (!context.isInstalledPartMounted())
            return null;
        PhysicalPartRenderer renderer = requireRenderer(component.getPhysicalPackage(), part);
        PhysicalPartRenderGeometry geometry = renderer.getInstalledGeometry(context);
        for (PhysicalPartRenderTerminal terminal : geometry.getTerminals()) {
            if (!padId.equals(terminal.getBoardPadId()))
                continue;
            int terminalIndex = terminal.getTerminalIndex();
            if (!context.isDeveloperCanary() && context.isLeadConnected(terminalIndex))
                return null;
            return terminal.getComponentLeadPoint();
        }
        return null;
    }

    public boolean hasPad(String padId) { return layout.getPad(padId) != null; }

    public Point getLooseTerminalPoint(String partId, int terminal) {
        Vector<PhysicalPart<?>> parts = getVisibleLoosePhysicalParts();
        for (int index = 0; index < parts.size(); index++) {
            PhysicalPart<?> part = parts.get(index);
            if (!part.getId().equals(partId))
                continue;
            PhysicalPartRenderContext context = new PhysicalPartRenderContext(this, null, part,
                part.getPackage(), index, true);
            PhysicalPartRenderer renderer = requireRenderer(part.getPackage(), part);
            Point point = renderer.getLooseGeometry(context).getTerminalPoint(terminal);
            return drawer != null && (point == null || !drawer.contentContains(point.x, point.y)) ? null : point;
        }
        return null;
    }

    int getTrayPage() { return trayPage; }
    int getPartsPerTrayPage() { return PARTS_PER_TRAY_PAGE; }
    int getTrayPageCount() {
        int count = getLoosePartCount();
        return Math.max(1, (count + PARTS_PER_TRAY_PAGE - 1) / PARTS_PER_TRAY_PAGE);
    }
    void setTrayPage(int page) {
        Vector<PhysicalPart<?>> all = getAllLoosePhysicalParts();
        trayPage = clampTrayPageValue(page, all.size());
        synchronizeLooseProjection(all);
        clearSelectedPartIfHidden(all);
    }
    void clampTrayPage() {
        Vector<PhysicalPart<?>> all = getAllLoosePhysicalParts();
        trayPage = clampTrayPageValue(trayPage, all.size());
        synchronizeLooseProjection(all);
        clearSelectedPartIfHidden(all);
    }

    Vector<PhysicalPart<?>> getVisibleLoosePhysicalParts() {
        Vector<PhysicalPart<?>> all = getAllLoosePhysicalParts();
        trayPage = clampTrayPageValue(trayPage, all.size());
        Vector<PhysicalPart<?>> result = getVisibleLoosePhysicalParts(all);
        synchronizeLooseProjection(all, result);
        clearSelectedPartIfHidden(all);
        return result;
    }

    public Object captureLooseProjectionToken() { return looseProjectionToken; }

    public boolean isLooseProjectionTokenCurrent(Object token) {
        return token != null && token == looseProjectionToken;
    }

    /** Pure target-lifecycle predicate; it never clamps, clears, or advances projection state. */
    public boolean isLoosePartVisibleOnCurrentPage(String partId) {
        if (partId == null || trayPage < 0)
            return false;
        Vector<PhysicalPart<?>> all = getAllLoosePhysicalParts();
        if (drawer != null) {
            for (int index = 0; index < all.size(); index++)
                if (partId.equals(all.get(index).getId())) return drawer.visible(index);
            return false;
        }
        int start = trayPage * PARTS_PER_TRAY_PAGE;
        if (start < 0 || start >= all.size())
            return false;
        int end = Math.min(all.size(), start + PARTS_PER_TRAY_PAGE);
        for (int index = start; index < end; index++)
            if (partId.equals(all.get(index).getId()))
                return true;
        return false;
    }

    private Vector<PhysicalPart<?>> getVisibleLoosePhysicalParts(Vector<PhysicalPart<?>> all) {
        Vector<PhysicalPart<?>> result = new Vector<PhysicalPart<?>>();
        if (drawer != null) {
            drawer.resize(Math.max(1, canvasArea.width), Math.max(1, canvasArea.height), all.size());
            for (int index = 0; index < all.size(); index++) if (drawer.visible(index)) result.add(all.get(index));
            return result;
        }
        int start = trayPage * PARTS_PER_TRAY_PAGE;
        for (int index = start; index < all.size() && index < start + PARTS_PER_TRAY_PAGE; index++)
            result.add(all.get(index));
        return result;
    }

    String getPowerInputLabelForDeveloperVerification() { return getPowerInputLabel(); }

    String getRenderedSilkscreenLabelTextForDeveloperVerification(String labelId) {
        PcbSilkscreenLabel label = layout.getSilkscreenLabel(labelId);
        return label == null ? null : getPowerInputLabel(label.getTargetPadId(), label.getText());
    }
    void setSelectedComponentId(String componentId) { selectedComponentId = componentId; }
    String getSelectedComponentId() {
        if (selectedComponentId != null)
            observeInstalledProjection(selectedComponentId);
        if (selectedComponentId != null && !isInstalledComponentMounted(selectedComponentId))
            selectedComponentId = null;
        return selectedComponentId;
    }
    void setSelectedPartId(String partId) {
        selectedPartId = partId;
        clearSelectedPartIfHidden(getAllLoosePhysicalParts());
    }
    String getSelectedPartId() {
        clearSelectedPartIfHidden(getAllLoosePhysicalParts());
        return selectedPartId;
    }

    PhysicalPartRenderRegistry getRenderRegistryForDeveloperVerification() { return renderRegistry; }

    PhysicalPartRenderGeometry getInstalledGeometryForDeveloperVerification(String componentId) {
        PcbComponentPlacement placement = layout.getComponent(componentId);
        BoardComponent component = instance.getBoard().getComponent(componentId);
        if (placement == null || component == null)
            return null;
        PhysicalPart<?> part = instance.getPhysicalBoardRuntime().getInstalledPart(componentId);
        if (part == null) return null;
        PhysicalPartRenderContext context = new PhysicalPartRenderContext(this, placement, part,
            component.getPhysicalPackage(), 0, false);
        return requireRenderer(component.getPhysicalPackage(), part).getInstalledGeometry(context);
    }

    boolean drawInstalledForDeveloperVerification(CirSim sim, Graphics graphics,
            String componentId) {
        if (sim == null || graphics == null || sim.circuitArea == null)
            throw new IllegalArgumentException("Incomplete installed render verification request");
        PcbComponentPlacement placement = layout.getComponent(componentId);
        BoardComponent component = instance.getBoard().getComponent(componentId);
        if (placement == null || component == null)
            return false;
        PhysicalPart<?> part = instance.getPhysicalBoardRuntime().getInstalledPart(componentId);
        updateTransform(sim.circuitArea);
        PhysicalPartRenderContext context = new PhysicalPartRenderContext(this, placement, part,
            component.getPhysicalPackage(), 0, false);
        drawComponent(graphics, placement, component, part, context, false);
        return context.wasBodyDrawn();
    }

    PhysicalPartRenderCanaryResult renderProviderCanaryForDeveloperVerification(CirSim sim,
            Graphics graphics, TroubleshootBoard canaryBoard, PhysicalPart<?> part,
            PcbComponentPlacement placement, HashMap<String, Point> padPoints) {
        if (sim == null || graphics == null || canaryBoard == null || part == null ||
                placement == null || padPoints == null || sim.circuitArea == null)
            throw new IllegalArgumentException("Incomplete physical render canary request");
        BoardComponent component = canaryBoard.getComponent(placement.getComponentId());
        if (component == null || !component.getPhysicalPackage().isEquivalentTo(part.getPackage()))
            throw new IllegalArgumentException("Render canary board/part mismatch");
        updateTransform(sim.circuitArea);
        PhysicalPartRenderContext context = new PhysicalPartRenderContext(this, placement, part,
            component.getPhysicalPackage(), 0, false, canaryBoard, padPoints);
        PhysicalPartRenderGeometry geometry = drawComponent(graphics, placement, component, part,
            context, true);
        Rectangle selection = geometry.getSelectionBounds();
        String hit = findComponentIdForPlacement(placement, component, part, context,
            selection.x + selection.width / 2, selection.y + selection.height / 2) ?
            placement.getComponentId() : null;
        Vector<ProbeTarget> probeTargets = new Vector<ProbeTarget>();
        for (PhysicalPartRenderTerminal terminal : geometry.getTerminals()) {
            Point point = terminal.getPoint();
            probeTargets.add(findInstalledProbeTarget(sim, placement, component, part, context,
                point.x, point.y));
        }
        return new PhysicalPartRenderCanaryResult(geometry, hit, probeTargets,
            context.wasBodyDrawn());
    }

    private Vector<PhysicalPart<?>> getAllLoosePhysicalParts() {
        Vector<PhysicalPart<?>> result = new Vector<PhysicalPart<?>>();
        for (WorkbenchPartsProvider provider : instance.getPhysicalBoardRuntime()
                .getWorkbenchPartsProviders())
            result.addAll(provider.getLooseParts());
        return result;
    }

    private int clampTrayPageValue(int page) {
        return clampTrayPageValue(page, getLoosePartCount());
    }

    private int clampTrayPageValue(int page, int loosePartCount) {
        int pageCount = Math.max(1, (loosePartCount + PARTS_PER_TRAY_PAGE - 1) /
            PARTS_PER_TRAY_PAGE);
        return Math.max(0, Math.min(page, pageCount - 1));
    }

    private void synchronizeLooseProjection(Vector<PhysicalPart<?>> all) {
        synchronizeLooseProjection(all, getVisibleLoosePhysicalParts(all));
    }

    private void synchronizeLooseProjection(Vector<PhysicalPart<?>> all,
            Vector<PhysicalPart<?>> visible) {
        if (all == null || visible == null)
            return;
        boolean changed = !looseProjectionInitialized || observedDrawerProjection != drawerProjection ||
            observedLooseProjectionPage != trayPage ||
            !sameLooseProjection(observedLooseProjection, visible);
        if (!changed)
            return;
        observedLooseProjectionPage = trayPage; observedDrawerProjection = drawerProjection;
        observedLooseProjection = new Vector<PhysicalPart<?>>(visible);
        if (!looseProjectionInitialized) {
            looseProjectionInitialized = true;
            return;
        }
        looseProjectionToken = new Object();
        if (looseProjectionListener != null)
            looseProjectionListener.onLooseProjectionTransition();
    }

    private boolean sameLooseProjection(Vector<PhysicalPart<?>> first,
            Vector<PhysicalPart<?>> second) {
        if (first == null || second == null || first.size() != second.size())
            return false;
        for (int index = 0; index < first.size(); index++)
            if (first.get(index) != second.get(index))
                return false;
        return true;
    }

    private PhysicalPartRenderer requireRenderer(PhysicalPackage physicalPackage,
            PhysicalPart<?> part) {
        return renderRegistry.requireRenderer(physicalPackage, part);
    }

    private boolean findComponentIdForPlacement(PcbComponentPlacement placement,
            BoardComponent component, PhysicalPart<?> part, PhysicalPartRenderContext context,
            int screenX, int screenY) {
        return placement.getMountingSide() == viewingFace && requireRenderer(component.getPhysicalPackage(), part)
            .getInstalledGeometry(context).contains(screenX, screenY);
    }

    private ProbeTarget findInstalledProbeTarget(CirSim sim, PcbComponentPlacement placement,
            BoardComponent component, PhysicalPart<?> part, PhysicalPartRenderContext context,
            int screenX, int screenY) {
        if (part == null || !canProbeInstalledContext(context))
            return null;
        if (!context.isDeveloperCanary() && !context.isInstalledPartMounted())
            return null;
        PhysicalPartRenderer renderer = requireRenderer(component.getPhysicalPackage(), part);
        PhysicalPartRenderGeometry geometry = renderer.getInstalledGeometry(context);
        for (PhysicalPartRenderTerminal terminal : geometry.getTerminals()) {
            int terminalIndex = terminal.getTerminalIndex();
            if (!context.isDeveloperCanary() && context.isLeadConnected(terminalIndex))
                continue;
            Rectangle boardPadProbeBounds = terminal.getBoardPadProbeBounds();
            boolean hit = context.isDeveloperCanary() ?
                terminal.containsProbe(screenX, screenY) :
                terminal.containsComponentProbe(screenX, screenY, boardPadProbeBounds);
            if (hit)
                return renderer.createInstalledProbeTarget(sim, context,
                    terminalIndex);
        }
        return null;
    }

    private String getPowerInputLabel() {
        Vector<String> powerInputIds = instance.getBoard().getPowerInputIds();
        if (powerInputIds.size() != 1)
            return "VIN";
        return getPowerInputLabel(powerInputIds.get(0));
    }

    private String getPowerInputLabel(String powerInputId) {
        PowerInputNameplate nameplate = instance.getPhysicalSpecifications()
            .getPowerInputNameplate(powerInputId);
        return nameplate == null ? "VIN" : nameplate.getDisplayLabel();
    }

    private String getPowerInputLabel(String padId, String fallback) {
        if (padId == null)
            return fallback;
        for (String powerInputId : instance.getBoard().getPowerInputIds()) {
            ExternalBoardPowerInput input = instance.getBoard().getPowerInput(powerInputId);
            if (input.getPositivePadId().equals(padId))
                return getPowerInputLabel(input.getId());
            if (input.getReturnPadId().equals(padId)) {
                PowerInputNameplate nameplate = instance.getPhysicalSpecifications()
                    .getPowerInputNameplate(powerInputId);
                // An AC input's second wire is the neutral, not the board's ground.
                return nameplate != null &&
                    nameplate.getConvention() == PowerInputNameplate.Convention.AC_RMS ? "N" : "GND";
            }
        }
        return fallback;
    }

    private boolean isReplaceableSlotEmpty(String componentId) {
        PhysicalBoardRuntime runtime = instance.getPhysicalBoardRuntime();
        PhysicalBoardSlot slot = runtime.getSlot(componentId);
        return runtime.getMutationProvider(componentId) != null && slot != null &&
            !slot.isOccupied();
    }

    private int getLoosePartCount() { return getAllLoosePhysicalParts().size(); }
    private Point getLoosePartMarkerPoint(String partId) { return getLooseTerminalPoint(partId, 0); }

    private void clearSelectedPartIfHidden(Vector<PhysicalPart<?>> all) {
        if (selectedPartId == null || all == null)
            return;
        if (drawer != null) {
            for (PhysicalPart<?> part : all) if (part.getId().equals(selectedPartId)) return;
            selectedPartId = null; return;
        }
        int start = trayPage * PARTS_PER_TRAY_PAGE;
        int end = Math.min(all.size(), start + PARTS_PER_TRAY_PAGE);
        for (int index = start; index < end; index++)
            if (selectedPartId.equals(all.get(index).getId()))
                return;
        selectedPartId = null;
    }

    private void publishDeveloperGeometry() {
        StringBuilder json = new StringBuilder("{\"points\":{");
        boolean first = true;
        for (PcbComponentPlacement component : layout.getComponents()) {
            Rectangle bounds = screenRectForProvider(component);
            first = appendDeveloperPoint(json, first, "component:" + component.getComponentId(),
                bounds.x + bounds.width / 2, bounds.y + bounds.height / 2);
        }
        for (PcbPadPlacement pad : layout.getPads()) {
            Point point = getPadPoint(pad.getPadId());
            first = appendDeveloperPoint(json, first, "pad:" + pad.getPadId(), point.x, point.y);
        }
        Vector<PhysicalPart<?>> visibleParts = getVisibleLoosePhysicalParts();
        for (int index = 0; index < visibleParts.size(); index++) {
            PhysicalPart<?> part = visibleParts.get(index);
            PhysicalPartRenderContext context = new PhysicalPartRenderContext(this, null, part,
                part.getPackage(), index, true);
            PhysicalPartRenderGeometry geometry = requireRenderer(part.getPackage(), part)
                .getLooseGeometry(context);
            for (PhysicalPartRenderTerminal terminal : geometry.getTerminals()) {
                Point point = terminal.getPoint();
                first = appendDeveloperPoint(json, first, "loose:" + part.getId() + ":" +
                    terminal.getTerminalIndex(), point.x, point.y);
            }
        }
        json.append("}}");
        setDeveloperGeometry(json.toString());
    }

    private boolean appendDeveloperPoint(StringBuilder json, boolean first, String key, int x, int y) {
        if (!first)
            json.append(',');
        json.append('"').append(key).append("\":{\"x\":").append(x).append(",\"y\":")
            .append(y).append('}');
        return false;
    }

    private static native void setDeveloperGeometry(String json) /*-{
        $wnd.__tsjPcbGeometry = JSON.parse(json);
    }-*/;

    private PhysicalPart<?> getInstalledPhysicalPart(String componentId) {
        return instance.getPhysicalBoardRuntime().getInstalledPart(componentId);
    }

    PhysicalPart<?> getInstalledPhysicalPartForDeveloperVerification(String componentId) {
        return getInstalledPhysicalPart(componentId);
    }

    ProbeTarget createInstalledProbeTargetForProvider(CirSim sim,
            PhysicalPartRenderContext context, int terminal) {
        if (!canProbeInstalledContext(context)) return null;
        if (context.isDeveloperCanary())
            return new PhysicalPartRenderCanaryProbeTarget(sim, context, terminal);
        if (!context.isInstalledPartMounted() || context.isLeadConnected(terminal))
            return null;
        String padId = context.getBoardPadId(terminal);
        if (padId == null)
            return null;
        GeneratedComponentConnectionBinding binding = instance.getConnectionBindings()
            .get(context.getComponentId(), padId);
        if (binding == null)
            return null;
        PhysicalPart<?> part = context.getPart();
        return new ComponentLeadProbeTarget(sim, instance, context.getComponentId(), padId, this,
            part == null ? null : part.getId(), binding.getComponentEndpoint(),
            captureInstalledTargetIdentity(context.getComponentId(), padId));
    }

    GeneratedBoardInstance getInstanceForProvider() { return instance; }
    BoardModificationController getModificationsForProvider() { return modifications; }
    Rectangle getPartsTrayForProvider() { return layout.getPartsTray(); }
    PcbBoardLayout getLayoutForProvider() { return layout; }
    String getSelectedPartForProvider() { return selectedPartId; }
    Point getProviderTerminalPoint(PhysicalPartRenderContext context, int terminal) {
        return context.getProviderTerminalPoint(terminal);
    }
    int screenXForProvider(int value) { return screenX(value); }
    int screenWorkbenchXForProvider(int value) { return (int)Math.round(trayProjection.screenX(value)); }
    int screenWorkbenchYForProvider(int value) { return (int)Math.round(trayProjection.screenY(value)); }
    Point screenWorkbenchPointForProvider(Point value) {
        return trayProjection.project(value);
    }
    Rectangle screenWorkbenchRectForProvider(Rectangle value) { return trayProjection.project(value); }
    int screenYForProvider(int value) { return screenY(value); }
    int scaleIntForProvider(int value) { return scaleInt(value); }
    int scaleWorkbenchIntForProvider(int value) { return (int)Math.round(value * trayProjection.scale); }
    int scaleLengthForProvider(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0.0)
            throw new IllegalArgumentException("Invalid provider length: " + value);
        return (int) Math.round(value * trayProjection.scale);
    }
    Point screenPointForProvider(Point value) {
        return projection.project(value);
    }
    Rectangle screenRectForProvider(Rectangle value) { return projection.project(value); }
    Rectangle getPadProbeBoundsForDeveloperVerification(String padId) {
        return getPadProbeBounds(padId);
    }

    public Object captureInstalledTargetIdentity(String componentId, String padId) {
        InstalledProjectionObservation observation = observeInstalledProjection(componentId);
        return observation == null ? null : observation.token;
    }

    public boolean isInstalledTargetIdentityCurrent(String componentId, String padId, Object token) {
        InstalledProjectionObservation observation = observeInstalledProjection(componentId);
        return token != null && observation != null && token == observation.token;
    }

    InstalledProjectionObservation observeInstalledProjection(String componentId) {
        if (componentId == null)
            return null;
        PhysicalBoardRuntime runtime = instance.getPhysicalBoardRuntime();
        PhysicalPart<?> part = runtime.getInstalledPart(componentId);
        PhysicalBoardSlot slot = runtime.getSlot(componentId);
        boolean partInstalled = part != null && part.isInstalled() && slot != null &&
            slot.getInstalledPart() == part && part.getBoardSlot() == slot;
        StringBuilder connectionSignature = new StringBuilder();
        Vector<GeneratedComponentConnectionBinding> bindings = instance.getConnectionBindings()
            .getForComponentOrEmpty(componentId);
        ComponentPhysicalState state = bindings.isEmpty() ? ComponentPhysicalState.INSTALLED :
            modifications.getComponentState(componentId);
        for (GeneratedComponentConnectionBinding binding : bindings)
            connectionSignature.append(binding.getPadId()).append('=')
                .append(modifications.isLeadConnected(componentId, binding.getPadId()))
                .append(';');
        InstalledProjectionObservation prior = installedObservations.get(componentId);
        if (componentId.equals(selectedComponentId) &&
                (!partInstalled || (prior != null && prior.part != part)))
            selectedComponentId = null;
        if (prior == null || prior.part != part || prior.slot != slot ||
                prior.partInstalled != partInstalled ||
                prior.state != state || !prior.connectionSignature.equals(connectionSignature.toString()))
            installedObservations.put(componentId, new InstalledProjectionObservation(part, slot,
                partInstalled, state, connectionSignature.toString()));
        return installedObservations.get(componentId);
    }

    private boolean isInstalledComponentMounted(String componentId) {
        if (componentId == null)
            return false;
        PhysicalBoardRuntime runtime = instance.getPhysicalBoardRuntime();
        PhysicalPart<?> part = runtime.getInstalledPart(componentId);
        PhysicalBoardSlot slot = runtime.getSlot(componentId);
        return part != null && part.isInstalled() && slot != null &&
            slot.getInstalledPart() == part && part.getBoardSlot() == slot;
    }
    Rectangle screenRectForProvider(PcbComponentPlacement value) {
        return screenRectForProvider(new Rectangle(value.getX(),value.getY(),value.getWidth(),value.getHeight()));
    }

    Point getProviderCanaryPadPoint(String padId, HashMap<String, Point> padPoints) {
        Point logical = padPoints.get(padId);
        return screenPointForProvider(logical);
    }

    private void updateTransform(Rectangle area) {
        canvasArea = area;
        viewport.resize(new Rectangle(0, 0, Math.max(1, area.width), Math.max(1, area.height)));
        if (!workbenchViewInitialized && viewportFixture == null) {
            workbenchViewInitialized = true;
            fitWorkbench();
        }
        updateProjection();
    }

    // Furniture uses unmirrored bench coordinates, not the PCB face transform.
    Rectangle getMeterHome() {
        return BenchInstrumentLayout.meterHome(layout.getBoardOutline());
    }

    private Rectangle getWorkbenchBounds() {
        Rectangle bounds = layout.getBoardOutline().union(getMeterHome());
        return drawer == null ? bounds.union(layout.getPartsTray()) : bounds;
    }

    void fitWorkbench() {
        // The DOM tray overlays the canvas; fit into the usable bench above it.
        viewport.fitWorkbench(getWorkbenchBounds(), drawer == null ? 0 :
            (drawer.isOpen() ? drawer.height() : PartsTrayViewport.COLLAPSED_HEIGHT));
        updateProjection();
    }

    private int screenX(int x) { return (int)Math.round(projection.screenX(x)); }
    private int screenY(int y) { return (int)Math.round(projection.screenY(y)); }
    private int scaleInt(int value) { return (int)Math.round(value * projection.scale); }
    PcbViewport getViewport() { return viewport; }
    boolean hasViewportFixture() { return viewportFixture != null; }
    void showViewportFixture(CirSim sim, int count) {
        viewport.dismiss();
        viewportFixture = new U01ViewportFixture(sim, this, count);
        viewport = new PcbViewport(viewportFixture.outline);
        viewport.setFace(viewingFace); updateTransform(canvasArea);
    }
    void updateProjection() {
        projection = viewport.current();
        // The tray shares the bench camera. Only the PCB flips to its other face.
        trayProjection = new PcbViewport.Transform(projection.scale, projection.x,
            projection.y, 0, false);
        trayArea = trayProjection.project(layout.getPartsTray());
        if (drawer != null) {
            drawer.resize(Math.max(1, canvasArea.width), Math.max(1, canvasArea.height), getLoosePartCount());
            trayProjection = new PcbViewport.Transform(1, 0, 0, 0, false);
            trayArea = drawer.isOpen() ? drawer.bounds() : new Rectangle(0, 0, 0, 0);
        }
    }
    boolean wasTargetAmbiguous() { return ambiguousTarget; }
    public boolean isBoardPointVisible(Point point) {
        return point != null && viewport.contains(point.x, point.y) && !(drawer != null && drawer.contains(point.x, point.y));
    }
    private boolean isOccluded(int sx, int sy, String padOwner) {
        for (PcbComponentPlacement placement : layout.getComponents())
            if (!placement.getComponentId().equals(padOwner) && placement.getMountingSide() == viewingFace && isInstalledComponentMounted(placement.getComponentId()) &&
                    screenRectForProvider(placement.getPhysicalGeometry().placedAt(placement.getPose()).getBodyBounds()).contains(sx, sy))
                return true;
        return false;
    }
    /** Admission follows the supported fit/side path; overview scale is not a probeability requirement. */
    boolean canInspectPad(CirSim sim, String id) {
        Rectangle area = sim.circuitArea;
        if (area != null && area.width >= MIN_INSPECTION_WIDTH && area.height >= MIN_INSPECTION_HEIGHT) {
            updateTransform(area);
            return inspectPadAtSupportedFit(sim, id);
        }
        // A hidden or minimized canvas has no usable screen. Run the same fit and hit test on a
        // detached reference viewport so admission does not depend on whether the pane is visible.
        PcbViewport savedViewport = viewport; Rectangle savedArea = canvasArea;
        try {
            viewport = new PcbViewport(layout.getBoardOutline());
            viewport.setFace(viewingFace);
            canvasArea = new Rectangle(0, 0, REFERENCE_INSPECTION_WIDTH, REFERENCE_INSPECTION_HEIGHT);
            viewport.resize(canvasArea); updateProjection();
            return inspectPadAtSupportedFit(sim, id);
        } finally { viewport = savedViewport; canvasArea = savedArea; updateProjection(); }
    }

    private static final int MIN_INSPECTION_WIDTH = 64, MIN_INSPECTION_HEIGHT = 64;
    private static final int REFERENCE_INSPECTION_WIDTH = 1280, REFERENCE_INSPECTION_HEIGHT = 800;

    private boolean inspectPadAtSupportedFit(CirSim sim, String id) {
        PcbViewport.State saved = viewport.capture(); PcbBoardSide savedFace = viewingFace;
        try {
            PcbPadPlacement pad = layout.getPad(id);
            if (pad == null) return false;
            if (!canProbePad(id)) setViewingFace(viewingFace.opposite());
            viewport.fit(new Rectangle(pad.getX()-80, pad.getY()-80, 160, 160)); updateProjection();
            Point point = getPadPoint(id); ProbeTarget target = findProbeTarget(sim, point.x, point.y);
            return target instanceof BoardPadProbeTarget && id.equals(((BoardPadProbeTarget)target).getPadId()) &&
                target.isValid() && target.getMeasurementEndpoint() == instance.getSimulationBindings().getEndpoint(id);
        } finally { viewingFace = savedFace; viewport.restore(saved); updateProjection(); }
    }

    private Rectangle getPadProbeBounds(String padId) {
        PcbPadPlacement pad = layout.getPad(padId);
        return pad == null || !canProbePad(padId) ? null : screenRectForProvider(pad.getProbeBounds());
    }
}
