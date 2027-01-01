package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** Built-in physical render providers keyed by typed package definitions. */
final class StandardPhysicalPartRenderProviders {
    private StandardPhysicalPartRenderProviders() { }

    /** Explicit fixed renderer used by developer surface fixtures without a provider probe. */
    static PhysicalPartRenderer createMultiTerminalRenderer() { return new MultiTerminalRenderer(); }

    static PhysicalPartRenderRegistry createRegistry() {
        PhysicalPartRenderRegistry registry = new PhysicalPartRenderRegistry();
        registry.register(P06FactoryLinkFixtures.TEST_POINT, new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.RELAY_SPDT, new FixedProvider(new RelayRenderer()));
        registry.register(PhysicalPackages.THROUGH_HOLE_CONNECTOR_2,
            new FixedProvider(new ConnectorRenderer()));
        registry.register(PhysicalPackages.THROUGH_HOLE_OUTPUT_HEADER_2,
            new FixedProvider(new ConnectorRenderer()));
        registry.register(PhysicalPackages.AXIAL_RESISTOR,
            new FixedProvider(new ResistorRenderer()));
        registry.register(PhysicalPackages.AXIAL_FUSE, new FixedProvider(new FuseRenderer()));
        registry.register(PhysicalPackages.RAISED_FACTORY_LINK, new FixedProvider(new FactoryLinkRenderer()));
        registry.register(PhysicalPackages.AXIAL_DIODE,
            new FixedProvider(new DiodeRenderer()));
        registry.register(PhysicalPackages.RADIAL_INDUCTOR_2,
            new FixedProvider(new InductorRenderer()));
        registry.register(PhysicalPackages.OPTOCOUPLER_4,
            new FixedProvider(new OptocouplerRenderer()));
        registry.register(PhysicalPackages.THROUGH_HOLE_LED,
            new FixedProvider(new LedRenderer()));
        registry.register(PhysicalPackages.TO92_NPN,
            new FixedProvider(new NpnRenderer()));
        registry.register(PhysicalPackages.TO92_NMOS,
            new FixedProvider(new NmosRenderer()));
        registry.register(PhysicalPackages.E05_ISOLATION_TRANSFORMER_4,
            new FixedProvider(new TransformerRenderer()));
        registry.register(PhysicalPackages.ISOLATED_CONVERTER_7,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.TO220_REGULATOR_4,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.E04_DECISION_CONTROL_5,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.TIMER_SIP_8,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.COMPARATOR_DIP_8,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.LOGIC_DIP_8,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.FLIPFLOP_DIP_8,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.COUNTER_DIP_14,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.SUPERVISOR_TO92,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.REFERENCE_TO92,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.OPTOTRIAC_DIP_6,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.TRIAC_TO220_3,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.LATCH_DIP_8,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.JK_DIP_8,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.SHIFT_DIP_14,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.MCU_DIP_8,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.MOTOR_DIP_8,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.SWITCH_DIP_8,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.DRIVER_DIP_16,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.SEVEN_SEGMENT_10,
            new FixedProvider(new SevenSegmentRenderer()));
        registry.register(PhysicalPackages.RADIAL_ELECTROLYTIC_CAPACITOR,
            new FixedProvider(new ElectrolyticCapacitorRenderer()));
        registry.register(PhysicalPackages.RADIAL_CERAMIC_CAPACITOR,
            new FixedProvider(new CeramicCapacitorRenderer()));
        registry.register(PhysicalPackages.MULTI_TERMINAL,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.DEV_CANARY_3,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.DEV_CANARY_3_ORDERED,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.DEV_CANARY_4,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.DEV_CANARY_5,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.DEV_CANARY_6,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.DEV_CANARY_CONNECTOR_3,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.DEV_CANARY_CONNECTOR_4,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.DEV_CANARY_CONNECTOR_5,
            new FixedProvider(new MultiTerminalRenderer()));
        registry.register(PhysicalPackages.DEV_CANARY_CONNECTOR_6,
            new FixedProvider(new MultiTerminalRenderer()));
        return registry;
    }

    private static final class FixedProvider implements PhysicalPartRenderProvider {
        private final PhysicalPartRenderer renderer;

        FixedProvider(PhysicalPartRenderer renderer) { this.renderer = renderer; }

        public PhysicalPartRenderer getRenderer(PhysicalPart<?> part) { return renderer; }
    }

    private static abstract class BaseRenderer implements PhysicalPartRenderer {
        public ProbeTarget createInstalledProbeTarget(CirSim sim,
                PhysicalPartRenderContext context, int terminal) {
            return context.getRenderer().createInstalledProbeTargetForProvider(sim, context,
                terminal);
        }

        public ProbeTarget createLooseProbeTarget(CirSim sim,
                PhysicalPartRenderContext context, int terminal) {
            PhysicalPartRenderMetadata metadata = context.getPart() == null ? null :
                context.getPart().getRenderMetadata();
            if (metadata != null && metadata.getLooseProbeProvider() != null)
                return metadata.getLooseProbeProvider().createLooseProbeTarget(sim,
                    context.getInstance(), context.getPart(), terminal, context.getRenderer());
            return new PhysicalPartProbeTarget(sim, context.getInstance(),
                context.getPart().getId(), terminal, context.getRenderer());
        }

        protected PhysicalPartRenderGeometry installedGeometry(PhysicalPartRenderContext context,
                Vector<PhysicalPartRenderTerminal> terminals) {
            Rectangle bounds = context.getInstalledSelectionBounds();
            Vector<PhysicalPartRenderHitRegion> hits = new Vector<PhysicalPartRenderHitRegion>();
            hits.add(new PhysicalPartRenderHitRegion(bounds));
            hits.add(new PhysicalPartRenderHitRegion(context.getInstalledBodyBounds()));
            Vector<Rectangle> leads = new Vector<Rectangle>();
            for (PhysicalPartRenderTerminal terminal : terminals) {
                leads.add(terminal.getLeadBounds());
                for (Rectangle segment : context.getInstalledLeadSegmentBounds(terminal.getTerminalIndex()))
                    hits.add(new PhysicalPartRenderHitRegion(segment));
                if (terminal.getBoardPadProbeBounds() != null)
                    hits.add(new PhysicalPartRenderHitRegion(
                        terminal.getBoardPadProbeBounds()));
                hits.add(new PhysicalPartRenderHitRegion(
                    terminal.getComponentLeadProbeBounds()));
            }
            return new PhysicalPartRenderGeometry(terminals, hits, bounds,
                context.getInstalledBodyBounds(), leads, context.getInstalledDragBounds());
        }

        protected PhysicalPartRenderGeometry looseGeometry(PhysicalPartRenderContext context,
                Vector<PhysicalPartRenderTerminal> terminals, boolean reversed) {
            Rectangle bounds = context.getLooseSelectionBounds(reversed);
            Vector<PhysicalPartRenderHitRegion> hits = new Vector<PhysicalPartRenderHitRegion>();
            hits.add(new PhysicalPartRenderHitRegion(context.getLooseBodyBounds(reversed)));
            Vector<Rectangle> leads = new Vector<Rectangle>();
            for (PhysicalPartRenderTerminal terminal : terminals) {
                int index = terminal.getTerminalIndex();
                leads.add(terminal.getLeadBounds());
                hits.add(new PhysicalPartRenderHitRegion(terminal.getLeadBounds()));
                hits.add(new PhysicalPartRenderHitRegion(terminal.getPadBounds()));
                hits.add(new PhysicalPartRenderHitRegion(
                    terminal.getComponentLeadProbeBounds()));
                for (Rectangle surface : terminal.getProbeSurfaces())
                    hits.add(new PhysicalPartRenderHitRegion(surface));
            }
            return new PhysicalPartRenderGeometry(terminals, hits, bounds,
                context.getLooseBodyBounds(reversed), leads,
                context.getLooseDragBounds(reversed));
        }

        protected Vector<PhysicalPartRenderTerminal> installedTerminals(
                PhysicalPartRenderContext context) {
            Vector<PhysicalPartRenderTerminal> result = new Vector<PhysicalPartRenderTerminal>();
            for (int index = 0; index < context.getTerminalCount(); index++) {
                result.add(new PhysicalPartRenderTerminal(index, context.getTerminalName(index),
                    context.getBoardPadId(index), context.getComponentProbePoint(index),
                    context.getInstalledProbeBounds(index), context.getInstalledBoardPadPoint(index),
                    context.getInstalledBoardPadProbeBounds(index),
                    context.getInstalledPadBounds(index), context.getInstalledComponentLeadPoint(index),
                    context.getInstalledComponentLeadProbeBounds(index),
                    context.getInstalledLeadBodyPoint(index), context.getInstalledLeadEndPoint(index),
                    context.getInstalledLeadBounds(index)));
            }
            return result;
        }

        protected PhysicalPartRenderTerminal installedTerminal(
                PhysicalPartRenderGeometry geometry, int terminal) {
            PhysicalPartRenderTerminal result = geometry.getTerminal(terminal);
            if (result == null)
                throw new IllegalArgumentException("Unknown installed terminal: " + terminal);
            return result;
        }

        protected void drawInstalledLead(Graphics graphics, PhysicalPartRenderContext context, PhysicalPartRenderGeometry geometry,
                int terminal) {
            drawInstalledLead(graphics, context, geometry, terminal, Math.max(2, context.scale(3)));
        }

        protected void drawInstalledLead(Graphics graphics, PhysicalPartRenderContext context, PhysicalPartRenderGeometry geometry,
                int terminal, int width) {
            Vector<Point> path = context.getInstalledLeadPath(terminal);
            for (int i = 1; i < path.size(); i++) drawLead(graphics, path.get(i-1), path.get(i), width);
            if (!context.isLeadConnected(terminal)) {
                Rectangle tip = context.getInstalledComponentLeadProbeBounds(terminal);
                WorkbenchVisualTheme.ellipse(graphics, tip.x, tip.y, tip.width, tip.height, WorkbenchVisualTheme.METAL_LIGHT);
            }
        }

        protected Vector<PhysicalPartRenderTerminal> looseTerminals(
                PhysicalPartRenderContext context, boolean reversed) {
            Vector<PhysicalPartRenderTerminal> result = new Vector<PhysicalPartRenderTerminal>();
            for (int index = 0; index < context.getTerminalCount(); index++)
                result.add(new PhysicalPartRenderTerminal(index, context.getTerminalName(index),
                    null, context.getLooseTerminalPoint(index, reversed),
                    context.getLooseProbeBounds(index, reversed),
                    null, null, context.getLoosePadBounds(index, reversed),
                    context.getLooseComponentLeadPoint(index),
                    context.getLooseComponentLeadProbeBounds(index),
                    context.getLooseLeadBodyPoint(index), context.getLooseLeadEndPoint(index),
                    context.getLooseLeadBounds(index, reversed),
                    context.getLooseProbeSurfaces(index)));
            return result;
        }

        protected void drawLooseLeads(Graphics graphics, PhysicalPartRenderGeometry geometry,
                PhysicalPartRenderContext context) {
            for (PhysicalPartRenderTerminal terminal : geometry.getTerminals())
                drawLead(graphics, terminal.getLeadBodyPoint(), terminal.getLeadEndPoint(),
                    context.getLooseLeadStrokeWidth(terminal.getLeadBounds()));
        }

        protected void drawSelection(Graphics graphics, PhysicalPartRenderGeometry geometry) {
            Rectangle bounds = geometry.getSelectionBounds();
            graphics.setColor(WorkbenchVisualTheme.SELECTION);
            graphics.setLineWidth(2);
            graphics.drawRect(bounds.x - 4, bounds.y - 4, bounds.width + 8, bounds.height + 8);
            graphics.setLineWidth(1);
        }

        protected void drawLead(Graphics graphics, Point start, Point end) {
            WorkbenchVisualTheme.lead(graphics, start, end, 3);
        }

        protected void drawLead(Graphics graphics, Point start, Point end, int width) {
            WorkbenchVisualTheme.lead(graphics, start, end, width);
        }

    }

    /**
     * The package provider owns the component-specific metadata cast.  Body
     * rendering never depends on the concrete installed-part implementation;
     * fixed generated parts and inventory parts expose the same typed seam.
     */
    private static final class ResistorMetadataAdapter {
        ResistorNameplate require(PhysicalPart<?> part) {
            PhysicalPartRenderMetadata metadata = requireMetadata(part, "resistor");
            if (!(metadata.getVisualSpecification() instanceof ResistorNameplate))
                throw new IllegalStateException("Resistor package has non-resistor metadata: " +
                    part.getId());
            return (ResistorNameplate) metadata.getVisualSpecification();
        }
    }

    private static final class DiodeMetadataAdapter {
        void require(PhysicalPart<?> part) {
            PhysicalPartRenderMetadata metadata = requireMetadata(part, "diode");
            if (metadata.getVisualSpecification() instanceof DiodeNameplate)
                return;
            // The fixed zener keeps its technical recipe and immutable player markings.
            // Its normal A/K projection uses the same axial body and cathode band.
            if (metadata.getVisualSpecification() == ZenerSpecification.STANDARD &&
                    part.getSpecification() == ZenerSpecification.STANDARD &&
                    part.getPackage() == PhysicalPackages.AXIAL_DIODE)
                return;
            throw new IllegalStateException("Diode package has non-diode metadata: " +
                part.getId());
        }

        boolean isReversed(PhysicalPart<?> part) {
            require(part);
            return part.getRenderMetadata().isReversedInstallation();
        }
    }

    private static final class LedMetadataAdapter {
        LedNameplate require(PhysicalPart<?> part) {
            PhysicalPartRenderMetadata metadata = requireMetadata(part, "LED");
            if (!(metadata.getVisualSpecification() instanceof LedNameplate))
                throw new IllegalStateException("LED package has non-LED metadata: " +
                    part.getId());
            return (LedNameplate) metadata.getVisualSpecification();
        }

        boolean isReversed(PhysicalPart<?> part) {
            require(part);
            return part.getRenderMetadata().isReversedInstallation();
        }
    }

    private static final class CapacitorMetadataAdapter {
        CapacitorSpecification require(PhysicalPart<?> part) {
            PhysicalPartRenderMetadata metadata = requireMetadata(part, "capacitor");
            if (!(metadata.getVisualSpecification() instanceof CapacitorSpecification))
                throw new IllegalStateException("Capacitor package has non-capacitor metadata: " +
                    part.getId());
            return (CapacitorSpecification) metadata.getVisualSpecification();
        }
    }

    private static final ResistorMetadataAdapter RESISTOR_METADATA =
        new ResistorMetadataAdapter();
    private static final DiodeMetadataAdapter DIODE_METADATA =
        new DiodeMetadataAdapter();
    private static final LedMetadataAdapter LED_METADATA =
        new LedMetadataAdapter();
    private static final CapacitorMetadataAdapter CAPACITOR_METADATA =
        new CapacitorMetadataAdapter();

    private static PhysicalPartRenderMetadata requireMetadata(PhysicalPart<?> part,
            String packageName) {
        if (part == null || part.getRenderMetadata() == null)
            throw new IllegalStateException("Missing " + packageName + " render metadata");
        return part.getRenderMetadata();
    }

    private static final class ResistorRenderer extends BaseRenderer {
        public PhysicalPartRenderGeometry getInstalledGeometry(PhysicalPartRenderContext context) {
            return installedGeometry(context, installedTerminals(context));
        }

        public PhysicalPartRenderGeometry getLooseGeometry(PhysicalPartRenderContext context) {
            return looseGeometry(context, looseTerminals(context, false), false);
        }

        public void drawInstalled(Graphics graphics, PhysicalPartRenderContext context,
                PhysicalPartRenderGeometry geometry, boolean selected) {
            if (!context.isInstalledPartMounted())
                return;
            ResistorNameplate nameplate = RESISTOR_METADATA.require(context.getPart());
            Rectangle body = geometry.getBodyBounds();
            int leadWidth = Math.max(3, context.scale(4));
            PhysicalPartRenderTerminal lead1 = installedTerminal(geometry, 0);
            PhysicalPartRenderTerminal lead2 = installedTerminal(geometry, 1);
            drawInstalledLead(graphics, context, geometry, 0, leadWidth);
            drawInstalledLead(graphics, context, geometry, 1, leadWidth);
            drawResistorBody(graphics, context, nameplate, body);
            context.markBodyDrawn();
        }

        public void drawLoose(Graphics graphics, PhysicalPartRenderContext context,
                PhysicalPartRenderGeometry geometry, boolean selected) {
            if (context.getPart() == null)
                return;
            ResistorNameplate nameplate = RESISTOR_METADATA.require(context.getPart());
            Rectangle body = geometry.getBodyBounds();
            drawLooseLeads(graphics, geometry, context);
            drawResistorBody(graphics, context, nameplate, body);
            drawPartLabel(graphics, context, context.getPart().getId().equals(
                context.getRenderer().getSelectedPartForProvider()) ? "SELECTED" : "RESISTOR",
                body.x, body.y - context.scale(8));
            context.markBodyDrawn();
        }

        private void drawResistorBody(Graphics graphics, PhysicalPartRenderContext context,
                ResistorNameplate nameplate, Rectangle body) {
            boolean horizontal = body.width >= body.height;
            int length = horizontal ? body.width : body.height;
            int thickness = horizontal ? body.height : body.width;
            WorkbenchVisualTheme.softShadow(graphics, body.x, body.y, body.width, body.height,
                thickness * .4);
            graphics.setColor(WorkbenchVisualTheme.RESISTOR);
            resistorPath(graphics, body, horizontal);
            graphics.context.fill();
            int bandWidth = Math.max(1, Math.min(context.scale(6), length / 9));
            ResistorColorBand[] bands = ResistorColorCode.getFourBandCode(nameplate);
            graphics.context.save();
            resistorPath(graphics, body, horizontal);
            graphics.context.clip();
            for (int index = 0; index < bands.length; index++) {
                int position = length * (index == 3 ? 80 : 20 + index * 17) / 100;
                graphics.setColor(bandColor(bands[index]));
                if (horizontal)
                    graphics.fillRect(body.x + position - bandWidth / 2, body.y, bandWidth, body.height);
                else
                    graphics.fillRect(body.x, body.y + position - bandWidth / 2, body.width, bandWidth);
            }
            graphics.context.restore();
            resistorPath(graphics, body, horizontal);
            WorkbenchVisualTheme.cylinder(graphics, body);
            graphics.setColor("#8a7650");
            graphics.setLineWidth(1);
            resistorPath(graphics, body, horizontal);
            graphics.context.stroke();
        }

        /** Dog-bone outline along the longer axis of the body. */
        private void resistorPath(Graphics graphics, Rectangle b, boolean horizontal) {
            double length = horizontal ? b.width : b.height;
            double across = horizontal ? b.height : b.width;
            double cap = Math.min(length * .22, across * .85), slope = across * .22;
            double waist = across * .09, corner = across * .36;
            graphics.context.beginPath();
            move(graphics, b, horizontal, corner, 0, true);
            move(graphics, b, horizontal, cap, 0, false);
            curve(graphics, b, horizontal, cap + slope * .5, 0, cap + slope, waist);
            move(graphics, b, horizontal, length - cap - slope, waist, false);
            curve(graphics, b, horizontal, length - cap - slope * .5, 0, length - cap, 0);
            move(graphics, b, horizontal, length - corner, 0, false);
            curve(graphics, b, horizontal, length, 0, length, corner);
            move(graphics, b, horizontal, length, across - corner, false);
            curve(graphics, b, horizontal, length, across, length - corner, across);
            move(graphics, b, horizontal, length - cap, across, false);
            curve(graphics, b, horizontal, length - cap - slope * .5, across,
                length - cap - slope, across - waist);
            move(graphics, b, horizontal, cap + slope, across - waist, false);
            curve(graphics, b, horizontal, cap + slope * .5, across, cap, across);
            move(graphics, b, horizontal, corner, across, false);
            curve(graphics, b, horizontal, 0, across, 0, across - corner);
            move(graphics, b, horizontal, 0, corner, false);
            curve(graphics, b, horizontal, 0, 0, corner, 0);
            graphics.context.closePath();
        }

        private void move(Graphics graphics, Rectangle b, boolean horizontal, double along,
                double across, boolean start) {
            double x = horizontal ? b.x + along : b.x + across;
            double y = horizontal ? b.y + across : b.y + along;
            if (start) graphics.context.moveTo(x, y); else graphics.context.lineTo(x, y);
        }

        private void curve(Graphics graphics, Rectangle b, boolean horizontal, double controlAlong,
                double controlAcross, double along, double across) {
            if (horizontal) graphics.context.quadraticCurveTo(b.x + controlAlong, b.y + controlAcross,
                b.x + along, b.y + across);
            else graphics.context.quadraticCurveTo(b.x + controlAcross, b.y + controlAlong,
                b.x + across, b.y + along);
        }
    }

    private static final class DiodeRenderer extends BaseRenderer {
        public PhysicalPartRenderGeometry getInstalledGeometry(PhysicalPartRenderContext context) {
            if (context.getPart() != null) DIODE_METADATA.require(context.getPart());
            return installedGeometry(context, installedTerminals(context));
        }

        public PhysicalPartRenderGeometry getLooseGeometry(PhysicalPartRenderContext context) {
            boolean reversed = isReversed(context);
            return looseGeometry(context, looseTerminals(context, reversed), reversed);
        }

        public void drawInstalled(Graphics graphics, PhysicalPartRenderContext context,
                PhysicalPartRenderGeometry geometry, boolean selected) {
            if (!context.isInstalledPartMounted()) return;
            DIODE_METADATA.require(context.getPart());
            boolean reversed = DIODE_METADATA.isReversed(context.getPart());
            Point first = installedTerminal(geometry, 0).getBoardPadPoint();
            Point second = installedTerminal(geometry, 1).getBoardPadPoint();
            if (first == null || second == null) return;
            drawInstalledLead(graphics, context, geometry, 0, Math.max(3, context.scale(4)));
            drawInstalledLead(graphics, context, geometry, 1, Math.max(3, context.scale(4)));
            Point cathode = reversed ? first : second;
            drawBody(graphics, context, geometry.getBodyBounds(), reversed ? second : first, cathode);
            graphics.setColor(WorkbenchVisualTheme.SILK);
            graphics.setFont(new Font(WorkbenchVisualTheme.FONT, 0, Math.max(10, context.scale(11))));
            int cathodeIndex=reversed?0:1;
            graphics.drawProviderLabel(context.getComponentId()+"/provider/"+cathodeIndex,
                "K",cathode.x,cathode.y,cathode.x-context.scale(4),cathode.y+context.scale(26));
            context.markBodyDrawn();
        }

        public void drawLoose(Graphics graphics, PhysicalPartRenderContext context,
                PhysicalPartRenderGeometry geometry, boolean selected) {
            if (context.getPart() == null) return;
            DIODE_METADATA.require(context.getPart());
            drawLooseLeads(graphics, geometry, context);
            Rectangle body = geometry.getBodyBounds();
            drawBody(graphics, context, body, geometry.getTerminal(0).getPoint(),
                geometry.getTerminal(1).getPoint());
            String label = context.getPart().getSpecification() == ZenerSpecification.STANDARD ?
                context.getPart().getPlayerVisibleNameplate().getDisplayName() : "DIODE";
            drawPartLabel(graphics, context, selected ? "SELECTED" : label,
                body.x, body.y - context.scale(8));
            context.markBodyDrawn();
        }

        private boolean isReversed(PhysicalPartRenderContext context) {
            return context.getPart() != null && DIODE_METADATA.isReversed(context.getPart());
        }

        private void drawBody(Graphics graphics, PhysicalPartRenderContext context,
                Rectangle body, Point anode, Point cathode) {
            WorkbenchVisualTheme.body(graphics, body, WorkbenchVisualTheme.BODY,
                WorkbenchVisualTheme.BODY_LIGHT, true);
            WorkbenchVisualTheme.polarityStripe(graphics, body, anode, cathode,
                Math.max(3, context.scale(7)), WorkbenchVisualTheme.METAL_LIGHT);
            // The band wraps the same cylinder as the case.
            double radius = Math.min(body.width, body.height) * .38;
            WorkbenchVisualTheme.roundedPath(graphics, body.x, body.y, body.width, body.height, radius);
            WorkbenchVisualTheme.cylinder(graphics, body);
        }
    }

    private static final class LedRenderer extends BaseRenderer {
        public PhysicalPartRenderGeometry getInstalledGeometry(PhysicalPartRenderContext context) {
            return installedGeometry(context, installedTerminals(context));
        }

        public PhysicalPartRenderGeometry getLooseGeometry(PhysicalPartRenderContext context) {
            boolean reversed = isReversed(context);
            return looseGeometry(context, looseTerminals(context, reversed), reversed);
        }

        public void drawInstalled(Graphics graphics, PhysicalPartRenderContext context,
                PhysicalPartRenderGeometry geometry, boolean selected) {
            if (!context.isInstalledPartMounted()) return;
            LedNameplate nameplate = LED_METADATA.require(context.getPart());
            Point first = installedTerminal(geometry, 0).getBoardPadPoint();
            Point second = installedTerminal(geometry, 1).getBoardPadPoint();
            if (first == null || second == null) return;
            drawInstalledLead(graphics, context, geometry, 0);
            drawInstalledLead(graphics, context, geometry, 1);
            boolean reversed = LED_METADATA.isReversed(context.getPart());
            Point cathode = reversed ? first : second;
            drawLens(graphics, context, nameplate, geometry.getBodyBounds(),
                reversed ? second : first, cathode, context.getGlow());
            graphics.setColor(WorkbenchVisualTheme.SILK);
            graphics.setFont(new Font(WorkbenchVisualTheme.FONT, 0, Math.max(10, context.scale(11))));
            int cathodeIndex=reversed?0:1;
            graphics.drawProviderLabel(context.getComponentId()+"/provider/"+cathodeIndex,
                "K",cathode.x,cathode.y,cathode.x-context.scale(4),cathode.y+context.scale(26));
            context.markBodyDrawn();
        }

        public void drawLoose(Graphics graphics, PhysicalPartRenderContext context,
                PhysicalPartRenderGeometry geometry, boolean selected) {
            if (context.getPart() == null) return;
            LedNameplate nameplate = LED_METADATA.require(context.getPart());
            drawLooseLeads(graphics, geometry, context);
            Rectangle body = geometry.getBodyBounds();
            drawLens(graphics, context, nameplate, body, geometry.getTerminal(0).getPoint(),
                geometry.getTerminal(1).getPoint(), 0);
            drawPartLabel(graphics, context, selected ? "SELECTED" : "LED",
                body.x, body.y - context.scale(8));
            context.markBodyDrawn();
        }

        private boolean isReversed(PhysicalPartRenderContext context) {
            return context.getPart() != null && LED_METADATA.isReversed(context.getPart());
        }

        private void drawLens(Graphics graphics, PhysicalPartRenderContext context,
                LedNameplate nameplate, Rectangle b, Point anode, Point cathode, double glow) {
            double cx = b.x + b.width / 2.0, cy = b.y + b.height / 2.0;
            double reach = Math.max(b.width, b.height) / 2.0;
            if (glow > 0) {
                // Light spilling onto the board, in the lamp's own colour.
                String tint = "rgba(" + (int) Math.round(130 + nameplate.getRed() * 125) + "," +
                    (int) Math.round(60 + nameplate.getGreen() * 125) + "," +
                    (int) Math.round(60 + nameplate.getBlue() * 125) + ",";
                double spill = reach * 1.9;
                graphics.context.save();
                graphics.context.setGlobalAlpha(Math.min(1, glow));
                WorkbenchVisualTheme.ellipsePath(graphics, cx - spill, cy - spill, spill * 2, spill * 2);
                WorkbenchVisualTheme.halo(graphics, cx, cy, spill, tint + ".6)", tint + "0)");
                graphics.context.restore();
            }
            WorkbenchVisualTheme.ellipse(graphics, b.x + 1, b.y + b.height * .08 + 1, b.width, b.height,
                WorkbenchVisualTheme.SHADOW);
            // Flange.
            WorkbenchVisualTheme.ellipse(graphics, b.x, b.y, b.width, b.height,
                lensColor(nameplate, 14, 92));
            int rim = Math.max(1, Math.min(b.width, b.height) / 10);
            int lift = (int) Math.round(90 * glow);
            WorkbenchVisualTheme.ellipse(graphics, b.x + rim, b.y + rim,
                b.width - rim * 2, b.height - rim * 2,
                lensColor(nameplate, 24, 128 + lift));
            WorkbenchVisualTheme.ellipsePath(graphics, b.x + rim, b.y + rim,
                b.width - rim * 2, b.height - rim * 2);
            WorkbenchVisualTheme.dome(graphics, cx, cy, reach - rim, new double[] { 0, .35, .75, 1 },
                new String[] { glow > 0 ? "rgba(255,255,255,.8)" : "rgba(255,255,255,.36)",
                    "rgba(255,255,255,.04)", "rgba(0,0,0,.05)", "rgba(0,0,0,.42)" });
            WorkbenchVisualTheme.ellipse(graphics, b.x + b.width * .27, b.y + b.height * .2,
                b.width * .22, b.height * .15, "rgba(255,255,255,0.65)");
            graphics.context.save();
            WorkbenchVisualTheme.ellipsePath(graphics, b.x, b.y, b.width, b.height);
            graphics.context.clip();
            WorkbenchVisualTheme.polarityStripe(graphics, b, anode, cathode,
                Math.max(2, context.scale(4)), WorkbenchVisualTheme.SILK);
            graphics.context.restore();
        }

        private String lensColor(LedNameplate nameplate, int base, int range) {
            return "rgb(" + (base + Math.round(nameplate.getRed() * range)) + "," +
                (base + Math.round(nameplate.getGreen() * range)) + "," +
                (base + Math.round(nameplate.getBlue() * range)) + ")";
        }
    }

    /** TO-92 package renderer; B/C/E geometry and loose targets stay here. */
    private static final class NpnRenderer extends BaseRenderer {
        public PhysicalPartRenderGeometry getInstalledGeometry(PhysicalPartRenderContext context) {
            return installedGeometry(context, installedTerminals(context));
        }

        public PhysicalPartRenderGeometry getLooseGeometry(PhysicalPartRenderContext context) {
            return looseGeometry(context, looseTerminals(context, false), false);
        }

        public void drawInstalled(Graphics graphics, PhysicalPartRenderContext context,
                PhysicalPartRenderGeometry geometry, boolean selected) {
            if (!context.isInstalledPartMounted())
                return;
            Point base = installedTerminal(geometry, 0).getBoardPadPoint();
            Point collector = installedTerminal(geometry, 1).getBoardPadPoint();
            Point emitter = installedTerminal(geometry, 2).getBoardPadPoint();
            if (base == null || collector == null || emitter == null)
                return;
            Rectangle body = geometry.getBodyBounds();
            int centerX = body.x + body.width / 2;
            int centerY = body.y + body.height / 2;
            int radius = Math.min(body.width, body.height) / 2;
            drawInstalledLead(graphics, context, geometry, 0);
            drawInstalledLead(graphics, context, geometry, 1);
            drawInstalledLead(graphics, context, geometry, 2);
            drawTransistorBody(graphics, body, geometry.getTerminal(1).getLeadBodyPoint());
            graphics.setColor(WorkbenchVisualTheme.SILK);
            graphics.setFont(new Font(WorkbenchVisualTheme.FONT, Font.BOLD, Math.max(10, context.scale(11))));
            WorkbenchVisualTheme.marking(graphics, "NPN", body, Math.max(9, context.scale(11)),
                WorkbenchVisualTheme.SILK);
            graphics.drawProviderLabel(context.getComponentId()+"/provider/0","B",base.x,base.y,
                base.x-context.scale(5),base.y+context.scale(22));
            graphics.drawProviderLabel(context.getComponentId()+"/provider/1","C",collector.x,collector.y,
                collector.x-context.scale(5),collector.y+context.scale(22));
            graphics.drawProviderLabel(context.getComponentId()+"/provider/2","E",emitter.x,emitter.y,
                emitter.x-context.scale(5),emitter.y+context.scale(22));
            context.markBodyDrawn();
        }

        public void drawLoose(Graphics graphics, PhysicalPartRenderContext context,
                PhysicalPartRenderGeometry geometry, boolean selected) {
            if (context.getPart() == null)
                return;
            Rectangle body = geometry.getBodyBounds();
            int centerX = body.x + body.width / 2;
            int centerY = body.y + body.height / 2;
            int radius = Math.max(1, Math.min(body.width, body.height) / 2);
            drawLooseLeads(graphics, geometry, context);
            drawTransistorBody(graphics, body, geometry.getTerminal(1).getLeadBodyPoint());
            drawPartLabel(graphics, context, context.getPart().getId().equals(
                context.getRenderer().getSelectedPartForProvider()) ? "SELECTED" : "NPN",
                body.x, body.y - context.scale(8));
            context.markBodyDrawn();
        }
    }

    /** TO-92-like NMOS renderer; physical terminals are G/D/S, never fault markings. */
    private static final class NmosRenderer extends BaseRenderer {
        public PhysicalPartRenderGeometry getInstalledGeometry(PhysicalPartRenderContext context) {
            return installedGeometry(context, installedTerminals(context));
        }

        public PhysicalPartRenderGeometry getLooseGeometry(PhysicalPartRenderContext context) {
            return looseGeometry(context, looseTerminals(context, false), false);
        }

        public void drawInstalled(Graphics graphics, PhysicalPartRenderContext context,
                PhysicalPartRenderGeometry geometry, boolean selected) {
            if (!context.isInstalledPartMounted()) return;
            Point gate = installedTerminal(geometry, 0).getBoardPadPoint();
            Point drain = installedTerminal(geometry, 1).getBoardPadPoint();
            Point source = installedTerminal(geometry, 2).getBoardPadPoint();
            if (gate == null || drain == null || source == null) return;
            Rectangle body = geometry.getBodyBounds();
            int centerX = body.x + body.width / 2;
            int centerY = body.y + body.height / 2;
            int radius = Math.min(body.width, body.height) / 2;
            drawInstalledLead(graphics, context, geometry, 0);
            drawInstalledLead(graphics, context, geometry, 1);
            drawInstalledLead(graphics, context, geometry, 2);
            drawTransistorBody(graphics, body, geometry.getTerminal(1).getLeadBodyPoint());
            graphics.setColor(WorkbenchVisualTheme.SILK);
            graphics.setFont(new Font(WorkbenchVisualTheme.FONT, Font.BOLD, Math.max(10, context.scale(11))));
            WorkbenchVisualTheme.marking(graphics, "NMOS", body, Math.max(9, context.scale(11)),
                WorkbenchVisualTheme.SILK);
            graphics.drawProviderLabel(context.getComponentId()+"/provider/0","G",gate.x,gate.y,
                gate.x-context.scale(5),gate.y+context.scale(22));
            graphics.drawProviderLabel(context.getComponentId()+"/provider/1","D",drain.x,drain.y,
                drain.x-context.scale(5),drain.y+context.scale(22));
            graphics.drawProviderLabel(context.getComponentId()+"/provider/2","S",source.x,source.y,
                source.x-context.scale(5),source.y+context.scale(22));
            context.markBodyDrawn();
        }

        public void drawLoose(Graphics graphics, PhysicalPartRenderContext context,
                PhysicalPartRenderGeometry geometry, boolean selected) {
            if (context.getPart() == null) return;
            Rectangle body = geometry.getBodyBounds();
            drawLooseLeads(graphics, geometry, context);
            drawTransistorBody(graphics, body, geometry.getTerminal(1).getLeadBodyPoint());
            drawPartLabel(graphics, context, context.getPart().getId().equals(
                context.getRenderer().getSelectedPartForProvider()) ? "SELECTED" : "NMOS",
                body.x, body.y - context.scale(8));
            context.markBodyDrawn();
        }
    }

    /** Radial, polarized package provider. Its plus/minus geometry stays package-owned. */
    private static final class ElectrolyticCapacitorRenderer extends BaseRenderer {
        public PhysicalPartRenderGeometry getInstalledGeometry(PhysicalPartRenderContext context) {
            return installedGeometry(context, installedTerminals(context));
        }

        public PhysicalPartRenderGeometry getLooseGeometry(PhysicalPartRenderContext context) {
            return looseGeometry(context, looseTerminals(context, false), false);
        }

        public void drawInstalled(Graphics graphics, PhysicalPartRenderContext context,
                PhysicalPartRenderGeometry geometry, boolean selected) {
            if (!context.isInstalledPartMounted())
                return;
            CapacitorSpecification specification = CAPACITOR_METADATA.require(context.getPart());
            Point plus = installedTerminal(geometry, 0).getBoardPadPoint();
            Point minus = installedTerminal(geometry, 1).getBoardPadPoint();
            if (plus == null || minus == null)
                return;
            Rectangle body = geometry.getBodyBounds();
            int centerX = body.x + body.width / 2;
            int centerY = body.y + body.height / 2;
            int radius = Math.min(body.width, body.height) / 2;
            int leadWidth = Math.max(3, context.scale(4));
            drawInstalledLead(graphics, context, geometry, 0, leadWidth);
            drawInstalledLead(graphics, context, geometry, 1, leadWidth);
            drawElectrolyticBody(graphics, context, specification, body, plus, minus);
            graphics.setColor("#f7f5e8");
            graphics.setFont(new Font(WorkbenchVisualTheme.FONT,0,Math.max(10,context.scale(10))));
            graphics.drawProviderLabel(context.getComponentId()+"/provider/0","+",plus.x,plus.y,
                plus.x-context.scale(5),plus.y-context.scale(10));
            graphics.drawProviderLabel(context.getComponentId()+"/provider/1","-",minus.x,minus.y,
                minus.x-context.scale(4),minus.y-context.scale(10));
            context.markBodyDrawn();
        }

        public void drawLoose(Graphics graphics, PhysicalPartRenderContext context,
                PhysicalPartRenderGeometry geometry, boolean selected) {
            if (context.getPart() == null)
                return;
            CapacitorSpecification specification = CAPACITOR_METADATA.require(context.getPart());
            Point plus = geometry.getTerminal(0).getPoint();
            Point minus = geometry.getTerminal(1).getPoint();
            Rectangle body = geometry.getBodyBounds();
            int centerX = body.x + body.width / 2;
            int centerY = body.y + body.height / 2;
            int radius = Math.max(1, Math.min(body.width, body.height) / 2);
            drawLooseLeads(graphics, geometry, context);
            drawElectrolyticBody(graphics, context, specification, body, plus, minus);
            graphics.setColor("#f7f5e8");
            graphics.drawString("+", plus.x + context.scale(4), plus.y - context.scale(8));
            drawPartLabel(graphics, context, context.getPart().getId().equals(
                context.getRenderer().getSelectedPartForProvider()) ? "SELECTED" : "CAPACITOR",
                body.x, body.y - context.scale(8));
            context.markBodyDrawn();
        }

        private void drawElectrolyticBody(Graphics graphics, PhysicalPartRenderContext context,
                CapacitorSpecification specification, Rectangle b, Point plus, Point minus) {
            double cx = b.x + b.width / 2.0, cy = b.y + b.height / 2.0;
            double reach = Math.max(b.width, b.height) / 2.0;
            WorkbenchVisualTheme.ellipse(graphics, b.x + 2, b.y + 3, b.width, b.height,
                WorkbenchVisualTheme.SHADOW);
            WorkbenchVisualTheme.ellipse(graphics, b.x, b.y, b.width, b.height, "#0d1526");
            int rim = Math.max(1, Math.min(b.width, b.height) / 14);
            WorkbenchVisualTheme.ellipse(graphics, b.x + rim, b.y + rim,
                b.width - rim * 2, b.height - rim * 2, "#2b3f68");
            WorkbenchVisualTheme.ellipsePath(graphics, b.x + rim, b.y + rim,
                b.width - rim * 2, b.height - rim * 2);
            WorkbenchVisualTheme.dome(graphics, cx, cy, reach, new double[] { 0, .6, 1 },
                new String[] { "rgba(160,190,240,.35)", "rgba(0,0,0,0)", "rgba(0,0,0,.45)" });
            graphics.context.save();
            WorkbenchVisualTheme.ellipsePath(graphics, b.x + rim, b.y + rim,
                b.width - rim * 2, b.height - rim * 2);
            graphics.context.clip();
            WorkbenchVisualTheme.polarityStripe(graphics, b, plus, minus,
                Math.max(2, Math.min(b.width, b.height) / 5), "#d7dde6");
            graphics.context.restore();
            int inset = Math.max(2, Math.min(b.width, b.height) / 6);
            int lidWidth = b.width - inset * 2, lidHeight = b.height - inset * 2;
            WorkbenchVisualTheme.ellipse(graphics, b.x + inset, b.y + inset, lidWidth, lidHeight,
                WorkbenchVisualTheme.METAL);
            WorkbenchVisualTheme.ellipsePath(graphics, b.x + inset, b.y + inset, lidWidth, lidHeight);
            WorkbenchVisualTheme.dome(graphics, cx, cy, reach - inset, new double[] { 0, .55, 1 },
                new String[] { "#f3f6f7", "#bcc5c8", "#7d8a8e" });
            if (lidWidth >= 16 && lidHeight >= 16) {
                // The pressure-vent score pressed into the lid.
                graphics.context.save();
                WorkbenchVisualTheme.ellipsePath(graphics, b.x + inset, b.y + inset,
                    lidWidth, lidHeight);
                graphics.context.clip();
                graphics.setLineWidth(Math.max(1, context.scale(1)));
                int left = b.x + inset + lidWidth / 5, right = b.x + inset + lidWidth * 4 / 5;
                int top = b.y + inset + lidHeight / 5, bottom = b.y + inset + lidHeight * 4 / 5;
                graphics.setColor("rgba(255,255,255,.75)");
                graphics.drawLine(left + 1, top + 1, right + 1, bottom + 1);
                graphics.drawLine(left + 1, bottom + 1, right + 1, top + 1);
                graphics.setColor("rgba(70,84,90,.5)");
                graphics.drawLine(left, top, right, bottom);
                graphics.drawLine(left, bottom, right, top);
                graphics.setLineWidth(1);
                graphics.context.restore();
            }
            Rectangle markingBounds = WorkbenchVisualTheme.electrolyticMarkingBounds(b);
            if (markingBounds != null)
                WorkbenchVisualTheme.marking(graphics, specification.getNameplate().getMarking(),
                    markingBounds, Math.max(8, context.scale(10)), "#14202b");
        }
    }

    /** Compact non-polarized ceramic provider with its code marking rendered on the body. */
    private static final class CeramicCapacitorRenderer extends BaseRenderer {
        public PhysicalPartRenderGeometry getInstalledGeometry(PhysicalPartRenderContext context) {
            return installedGeometry(context, installedTerminals(context));
        }

        public PhysicalPartRenderGeometry getLooseGeometry(PhysicalPartRenderContext context) {
            return looseGeometry(context, looseTerminals(context, false), false);
        }

        public void drawInstalled(Graphics graphics, PhysicalPartRenderContext context,
                PhysicalPartRenderGeometry geometry, boolean selected) {
            if (!context.isInstalledPartMounted())
                return;
            CapacitorSpecification specification = CAPACITOR_METADATA.require(context.getPart());
            Point first = installedTerminal(geometry, 0).getBoardPadPoint();
            Point second = installedTerminal(geometry, 1).getBoardPadPoint();
            if (first == null || second == null)
                return;
            Rectangle body = geometry.getBodyBounds();
            int centerX = body.x + body.width / 2;
            int centerY = body.y + body.height / 2;
            drawInstalledLead(graphics, context, geometry, 0);
            drawInstalledLead(graphics, context, geometry, 1);
            drawCeramicBody(graphics, context, specification, centerX, centerY,
                body.width / 2, body.height / 2, geometry);
            context.markBodyDrawn();
        }

        public void drawLoose(Graphics graphics, PhysicalPartRenderContext context,
                PhysicalPartRenderGeometry geometry, boolean selected) {
            if (context.getPart() == null)
                return;
            CapacitorSpecification specification = CAPACITOR_METADATA.require(context.getPart());
            Rectangle body = geometry.getBodyBounds();
            drawLooseLeads(graphics, geometry, context);
            drawCeramicBody(graphics, context, specification, body.x + body.width / 2,
                body.y + body.height / 2, body.width / 2, body.height / 2, geometry);
            drawPartLabel(graphics, context, context.getPart().getId().equals(
                context.getRenderer().getSelectedPartForProvider()) ? "SELECTED" : "CERAMIC",
                body.x, body.y - context.scale(8));
            context.markBodyDrawn();
        }

        private void drawCeramicBody(Graphics graphics, PhysicalPartRenderContext context,
                CapacitorSpecification specification, int centerX, int centerY, int halfWidth,
                int halfHeight, PhysicalPartRenderGeometry geometry) {
            Rectangle body = new Rectangle(centerX - halfWidth, centerY - halfHeight,
                halfWidth * 2, halfHeight * 2);
            WorkbenchVisualTheme.ellipse(graphics, body.x + 1, body.y + 2, body.width, body.height,
                WorkbenchVisualTheme.SHADOW);
            WorkbenchVisualTheme.ellipse(graphics, body.x, body.y, body.width, body.height,
                "#8e5938");
            WorkbenchVisualTheme.ellipse(graphics, body.x + 1, body.y + 1,
                Math.max(1, body.width - 2), Math.max(1, body.height - 3), WorkbenchVisualTheme.CERAMIC);
            WorkbenchVisualTheme.ellipsePath(graphics, body.x + 1, body.y + 1,
                Math.max(1, body.width - 2), Math.max(1, body.height - 3));
            WorkbenchVisualTheme.dome(graphics, centerX, centerY, Math.max(halfWidth, halfHeight),
                new double[] { 0, .5, 1 },
                new String[] { "rgba(255,235,190,.5)", "rgba(255,220,170,0)", "rgba(60,25,5,.45)" });
            WorkbenchVisualTheme.ellipse(graphics, body.x + body.width * .24, body.y + body.height * .14,
                body.width * .24, body.height * .14, "rgba(255,248,225,0.5)");
            Rectangle markingBounds = WorkbenchVisualTheme.ceramicMarkingBounds(body,
                geometry.getTerminal(0).getPadBounds(), geometry.getTerminal(1).getPadBounds());
            if (markingBounds != null)
                WorkbenchVisualTheme.marking(graphics, specification.getNameplate().getMarking(),
                    markingBounds, Math.max(8, context.scale(10)), "#362919");
        }
    }

    private static final class ConnectorRenderer extends BaseRenderer {
        public PhysicalPartRenderGeometry getInstalledGeometry(PhysicalPartRenderContext context) {
            return installedGeometry(context, installedTerminals(context));
        }

        public PhysicalPartRenderGeometry getLooseGeometry(PhysicalPartRenderContext context) {
            return looseGeometry(context, looseTerminals(context, false), false);
        }

        public void drawInstalled(Graphics graphics, PhysicalPartRenderContext context,
                PhysicalPartRenderGeometry geometry, boolean selected) {
            if (!context.isInstalledPartMounted()) return;
            for (PhysicalPartRenderTerminal terminal : geometry.getTerminals())
                drawInstalledLead(graphics, context, geometry, terminal.getTerminalIndex());
            WorkbenchVisualTheme.body(graphics, geometry.getBodyBounds(), WorkbenchVisualTheme.CONNECTOR,
                WorkbenchVisualTheme.CONNECTOR_LIGHT, false);
            drawHousingDivider(graphics, geometry);
            for (PhysicalPartRenderTerminal terminal : geometry.getTerminals()) {
                Point point = terminal.getBoardPadPoint();
                if (point != null) drawScrew(graphics, point, terminal.getPadBounds());
            }
            context.markBodyDrawn();
        }

        public void drawLoose(Graphics graphics, PhysicalPartRenderContext context,
                PhysicalPartRenderGeometry geometry, boolean selected) {
            drawLooseLeads(graphics, geometry, context);
            WorkbenchVisualTheme.body(graphics, geometry.getBodyBounds(), WorkbenchVisualTheme.CONNECTOR,
                WorkbenchVisualTheme.CONNECTOR_LIGHT, false);
            drawHousingDivider(graphics, geometry);
            for (PhysicalPartRenderTerminal terminal : geometry.getTerminals())
                drawScrew(graphics, terminal.getPoint(), terminal.getPadBounds());
            context.markBodyDrawn();
        }

        private void drawHousingDivider(Graphics graphics, PhysicalPartRenderGeometry geometry) {
            if (geometry.getTerminals().size() != 2) return;
            Rectangle divider = WorkbenchVisualTheme.connectorDividerBounds(geometry.getBodyBounds(),
                geometry.getTerminal(0).getPadBounds(), geometry.getTerminal(1).getPadBounds());
            if (divider == null) return;
            for (PhysicalPartRenderTerminal terminal : geometry.getTerminals()) {
                if (divider.intersects(terminal.getLeadBounds()) ||
                        divider.intersects(terminal.getComponentLeadProbeBounds())) return;
                Rectangle boardProbe = terminal.getBoardPadProbeBounds();
                if (boardProbe != null && divider.intersects(boardProbe)) return;
                for (Rectangle surface : terminal.getProbeSurfaces())
                    if (divider.intersects(surface)) return;
            }
            WorkbenchVisualTheme.connectorDivider(graphics, divider);
        }

        private void drawScrew(Graphics graphics, Point point, Rectangle bounds) {
            int radius = Math.max(1, Math.min(bounds.width, bounds.height) / 2);
            WorkbenchVisualTheme.ellipse(graphics, point.x - radius, point.y - radius,
                radius * 2, radius * 2, WorkbenchVisualTheme.BODY_EDGE);
            WorkbenchVisualTheme.ellipse(graphics, point.x - radius + 1, point.y - radius + 1,
                Math.max(1, radius * 2 - 2), Math.max(1, radius * 2 - 2), WorkbenchVisualTheme.METAL_LIGHT);
            WorkbenchVisualTheme.ellipsePath(graphics, point.x - radius + 1, point.y - radius + 1,
                Math.max(1, radius * 2 - 2), Math.max(1, radius * 2 - 2));
            WorkbenchVisualTheme.dome(graphics, point.x, point.y, radius, new double[] { 0, .6, 1 },
                new String[] { "#ffffff", "#c3ccc9", "#758480" });
            graphics.setColor("#47534f");
            graphics.setLineWidth(Math.max(1, radius / 3));
            graphics.drawLine(point.x - radius / 2, point.y + radius / 2,
                point.x + radius / 2, point.y - radius / 2);
            graphics.setLineWidth(1);
        }
    }

    private static class MultiTerminalRenderer extends BaseRenderer {
        public PhysicalPartRenderGeometry getInstalledGeometry(PhysicalPartRenderContext context) {
            return installedGeometry(context, installedTerminals(context));
        }

        public PhysicalPartRenderGeometry getLooseGeometry(PhysicalPartRenderContext context) {
            return looseGeometry(context, looseTerminals(context, false), false);
        }

        public void drawInstalled(Graphics graphics, PhysicalPartRenderContext context,
                PhysicalPartRenderGeometry geometry, boolean selected) {
            if (!context.isInstalledPartMounted()) return;
            for (PhysicalPartRenderTerminal terminal : geometry.getTerminals())
                drawInstalledLead(graphics, context, geometry, terminal.getTerminalIndex());
            drawPackageBody(graphics, context, geometry.getBodyBounds());
            drawReferenceMark(graphics, context);
            graphics.setFont(new Font(WorkbenchVisualTheme.FONT, 0, Math.max(10, context.scale(10))));
            graphics.setColor(WorkbenchVisualTheme.SILK_SECONDARY);
            for (PhysicalPartRenderTerminal terminal : geometry.getTerminals()) {
                if (ChipPinout.supports(context.getPart().getPackage())) continue;
                Point point = terminal.getBoardPadPoint();
                if (point != null)
                    graphics.drawProviderLabel(context.getComponentId()+"/provider/"+
                        terminal.getTerminalIndex(),terminal.getTerminalId(),
                        context.getComponentId()+"/terminal-bank",
                        terminal.getTerminalIndex(),point.x,point.y,
                        point.x+context.scale(9),point.y-context.scale(9));
            }
            context.markBodyDrawn();
        }

        public void drawLoose(Graphics graphics, PhysicalPartRenderContext context,
                PhysicalPartRenderGeometry geometry, boolean selected) {
            drawLooseLeads(graphics, geometry, context);
            drawPackageBody(graphics, context, geometry.getBodyBounds());
            drawReferenceMark(graphics, context);
            for (PhysicalPartRenderTerminal terminal : geometry.getTerminals()) {
                Rectangle pad = terminal.getPadBounds();
                WorkbenchVisualTheme.ellipse(graphics, pad.x, pad.y, pad.width, pad.height,
                    WorkbenchVisualTheme.METAL_LIGHT);
                graphics.setColor(WorkbenchVisualTheme.TEXT);
                graphics.setFont(new Font(WorkbenchVisualTheme.FONT, 0, Math.max(8, context.scale(10))));
                Point point = terminal.getPoint();
                if (!ChipPinout.supports(context.getPart().getPackage()))
                    graphics.drawString(terminal.getTerminalId(), point.x + context.scale(7),
                        point.y - context.scale(7));
            }
            context.markBodyDrawn();
        }

        private void drawReferenceMark(Graphics graphics, PhysicalPartRenderContext context) {
            if (!ChipPinout.supports(context.getPhysicalPackage())) return;
            Rectangle mark = context.getPackageDetailBounds(ChipPinout.referenceMark(context.getPhysicalGeometry()));
            WorkbenchVisualTheme.ellipse(graphics, mark.x, mark.y, mark.width, mark.height,
                WorkbenchVisualTheme.SILK_SECONDARY);
        }

        protected void drawPackageBody(Graphics graphics, PhysicalPartRenderContext context, Rectangle bounds) {
            WorkbenchVisualTheme.body(graphics, bounds, WorkbenchVisualTheme.BODY,
                WorkbenchVisualTheme.BODY_LIGHT, false);
            String marking = chipMarking(context.getPart());
            if (marking != null)
                WorkbenchVisualTheme.marking(graphics, marking, bounds,
                    Math.max(7, Math.min(context.scale(20), bounds.width / 5)), "#d8d8d8");
        }

        /** The part number printed on a chip, as the shop and its nameplate already name it. */
        private static String chipMarking(PhysicalPart<?> part) {
            if (part == null) return null;
            if (part.getSpecification() instanceof PoweredChipSpecification)
                return ((PoweredChipSpecification) part.getSpecification()).marking();
            return part.getSpecification() instanceof ServiceChipSpecification ?
                ((ServiceChipSpecification) part.getSpecification()).marking() : null;
        }
    }

    /** The digit is painted only from each segment's solved current; unlit bars stay dim. */
    private static final class SevenSegmentRenderer extends MultiTerminalRenderer {
        /** Each bar a to g as x, y, width and height on a 10 by 18 digit, in half units. */
        private static final int[][] BARS = {
            { 3, 0, 14, 3 }, { 17, 2, 3, 15 }, { 17, 19, 3, 15 }, { 3, 33, 14, 3 },
            { 0, 19, 3, 15 }, { 0, 2, 3, 15 }, { 3, 16, 14, 3 } };

        protected void drawPackageBody(Graphics graphics, PhysicalPartRenderContext context, Rectangle bounds) {
            WorkbenchVisualTheme.body(graphics, bounds, "#1b1b1f", "#34343b", false);
            double unit = bounds.height * .8 / 36;
            double left = bounds.x + (bounds.width - 20 * unit) / 2;
            double top = bounds.y + bounds.height * .1;
            for (int segment = 0; segment < BARS.length; segment++) {
                int[] bar = BARS[segment];
                Rectangle area = new Rectangle((int) Math.round(left + bar[0] * unit),
                    (int) Math.round(top + bar[1] * unit), Math.max(1, (int) Math.round(bar[2] * unit)),
                    Math.max(1, (int) Math.round(bar[3] * unit)));
                graphics.setColor("#47262a");
                graphics.fillRect(area.x, area.y, area.width, area.height);
                double glow = context.getSegmentGlow(segment);
                if (glow > 0) {
                    graphics.context.save();
                    graphics.context.setGlobalAlpha(glow);
                    graphics.setColor("#ff3b30");
                    graphics.fillRect(area.x, area.y, area.width, area.height);
                    graphics.context.restore();
                }
            }
            WorkbenchVisualTheme.ellipse(graphics, left + 22 * unit, top + 33 * unit, 3 * unit, 3 * unit,
                context.getSegmentGlow(SevenSegmentElm.SEGMENT_DP) > 0 ? "#ff3b30" : "#47262a");
            SevenSegmentSpecification spec =
                (SevenSegmentSpecification) context.getPart().getSpecification();
            WorkbenchVisualTheme.marking(graphics, spec.isCommonAnode() ? "CA" : "CC",
                new Rectangle(bounds.x, bounds.y, bounds.width / 4, bounds.height / 4),
                Math.max(8, context.scale(12)), "#c9c9d2");
        }
    }

    private static final class InductorRenderer extends MultiTerminalRenderer {
        protected void drawPackageBody(Graphics graphics, PhysicalPartRenderContext context, Rectangle bounds) {
            WorkbenchVisualTheme.body(graphics, bounds, "#51412c", "#a88753", true);
            graphics.setColor("rgba(214,141,66,.55)");
            graphics.setLineWidth(Math.max(1, context.scale(2)));
            for (int turn = 1; turn < 8; turn++) {
                int x = bounds.x + bounds.width * turn / 8;
                graphics.drawLine(x, bounds.y + bounds.height / 10, x, bounds.y + bounds.height * 9 / 10);
            }
            graphics.setLineWidth(1);
            WorkbenchVisualTheme.marking(graphics, "20 mH", bounds, Math.max(8, context.scale(10)), "#f4e9ce");
        }
    }

    private static final class OptocouplerRenderer extends MultiTerminalRenderer {
        protected void drawPackageBody(Graphics graphics, PhysicalPartRenderContext context, Rectangle bounds) {
            WorkbenchVisualTheme.body(graphics, bounds, "#242b2e", "#455058", false);
            WorkbenchVisualTheme.marking(graphics, "OPTO", bounds, Math.max(8, context.scale(10)), "#edf0e8");
        }
    }

    private static final class TransformerRenderer extends MultiTerminalRenderer {
        protected void drawPackageBody(Graphics graphics, PhysicalPartRenderContext context, Rectangle bounds) {
            WorkbenchVisualTheme.body(graphics,bounds,"#76644c","#bbaa8a",false);
            graphics.setColor("rgba(40,32,22,.35)");
            for (int plate = bounds.x + bounds.width / 6; plate < bounds.x + bounds.width * 5 / 6;
                    plate += Math.max(3, context.scale(5)))
                graphics.fillRect(plate, bounds.y + 2, 1, Math.max(0, bounds.height - 4));
            WorkbenchVisualTheme.marking(graphics,"T",bounds,Math.max(9,context.scale(12)),
                WorkbenchVisualTheme.TEXT);
        }
    }

    private static final class RelayRenderer extends MultiTerminalRenderer {
        protected void drawPackageBody(Graphics graphics, PhysicalPartRenderContext context, Rectangle bounds) {
            WorkbenchVisualTheme.body(graphics, bounds, "#2d66a8", "#5b93cf", false);
            Rectangle label = new Rectangle(bounds.x + bounds.width / 8, bounds.y + bounds.height / 4,
                bounds.width * 3 / 4, bounds.height / 2);
            WorkbenchVisualTheme.marking(graphics, "SPDT", label, Math.max(9, context.scale(12)),
                "#f2f7fc");
            graphics.setColor("#cfe0f2");
            graphics.fillRect(bounds.x + Math.max(2, bounds.width / 10),
                bounds.y + bounds.height - Math.max(3, bounds.height / 7),
                Math.max(2, bounds.width / 7), Math.max(1, bounds.height / 18));
        }
    }

    private static final class FactoryLinkRenderer extends MultiTerminalRenderer {
        protected void drawPackageBody(Graphics graphics, PhysicalPartRenderContext context, Rectangle bounds) {
            // The blue sleeve is insulated: only the separately projected endpoint metal is probeable.
            WorkbenchVisualTheme.body(graphics, bounds, "#3e7491", "#80b6cf", true);
            WorkbenchVisualTheme.marking(graphics, "LINK", bounds, Math.max(8, context.scale(10)), "#eff8ff");
        }
    }

    private static final class FuseRenderer extends MultiTerminalRenderer {
        protected void drawPackageBody(Graphics graphics, PhysicalPartRenderContext context, Rectangle bounds) {
            WorkbenchVisualTheme.body(graphics, bounds, "#cfe0da", "#eef7f4", true);
            boolean horizontal = bounds.width >= bounds.height;
            int cap = Math.max(1, (horizontal ? bounds.width : bounds.height) / 6);
            graphics.setColor("#6d7c78");
            if (horizontal)
                graphics.drawLine(bounds.x + cap, bounds.y + bounds.height / 2,
                    bounds.x + bounds.width - cap, bounds.y + bounds.height / 2);
            else
                graphics.drawLine(bounds.x + bounds.width / 2, bounds.y + cap,
                    bounds.x + bounds.width / 2, bounds.y + bounds.height - cap);
            double radius = Math.min(bounds.width, bounds.height) * .38;
            graphics.context.save();
            WorkbenchVisualTheme.roundedPath(graphics, bounds.x, bounds.y, bounds.width,
                bounds.height, radius);
            graphics.context.clip();
            graphics.setColor(WorkbenchVisualTheme.METAL_LIGHT);
            if (horizontal) {
                graphics.fillRect(bounds.x, bounds.y, cap, bounds.height);
                graphics.fillRect(bounds.x + bounds.width - cap, bounds.y, cap, bounds.height);
            } else {
                graphics.fillRect(bounds.x, bounds.y, bounds.width, cap);
                graphics.fillRect(bounds.x, bounds.y + bounds.height - cap, bounds.width, cap);
            }
            graphics.context.restore();
            WorkbenchVisualTheme.roundedPath(graphics, bounds.x, bounds.y, bounds.width,
                bounds.height, radius);
            WorkbenchVisualTheme.cylinder(graphics, bounds);
            WorkbenchVisualTheme.marking(graphics, "FUSE", bounds, Math.max(8, context.scale(10)),
                WorkbenchVisualTheme.TEXT);
        }
    }

    private static void drawTransistorBody(Graphics graphics, Rectangle b, Point leadRoot) {
        // The flat face follows the already transformed lead-root geometry.
        int dx = leadRoot.x - b.x - b.width / 2;
        int dy = leadRoot.y - b.y - b.height / 2;
        graphics.context.save();
        if (Math.abs(dx) > Math.abs(dy))
            graphics.clipRect(b.x + (dx < 0 ? b.width / 5 : 0), b.y,
                b.width * 4 / 5, b.height);
        else
            graphics.clipRect(b.x, b.y + (dy < 0 ? b.height / 5 : 0),
                b.width, b.height * 4 / 5);
        WorkbenchVisualTheme.ellipse(graphics, b.x, b.y, b.width, b.height, WorkbenchVisualTheme.BODY_EDGE);
        WorkbenchVisualTheme.ellipse(graphics, b.x + 1, b.y + 1,
            Math.max(1, b.width - 2), Math.max(1, b.height - 2), WorkbenchVisualTheme.BODY);
        WorkbenchVisualTheme.ellipsePath(graphics, b.x + 1, b.y + 1,
            Math.max(1, b.width - 2), Math.max(1, b.height - 2));
        WorkbenchVisualTheme.dome(graphics, b.x + b.width / 2.0, b.y + b.height / 2.0,
            Math.max(b.width, b.height) / 2.0, new double[] { 0, .55, 1 },
            new String[] { "rgba(190,205,210,.4)", "rgba(255,255,255,0)", "rgba(0,0,0,.45)" });
        if (b.width >= 32 && b.height >= 32) {
            graphics.context.save();
            WorkbenchVisualTheme.ellipsePath(graphics, b.x + 1, b.y + 1,
                b.width - 2, b.height - 2);
            graphics.context.clip();
            int inset = Math.max(5, Math.min(b.width, b.height) / 6);
            graphics.setLineWidth(Math.max(1, Math.min(b.width, b.height) / 48));
            graphics.setColor(WorkbenchVisualTheme.BODY_LIGHT);
            if (Math.abs(dx) > Math.abs(dy)) {
                int edge = b.x + (dx < 0 ? b.width / 5 + inset : b.width * 4 / 5 - inset);
                graphics.drawLine(edge, b.y + b.height / 4, edge, b.y + b.height * 3 / 4);
            } else {
                int edge = b.y + (dy < 0 ? b.height / 5 + inset : b.height * 4 / 5 - inset);
                graphics.drawLine(b.x + b.width / 4, edge, b.x + b.width * 3 / 4, edge);
            }
            graphics.context.restore();
        }
        graphics.context.restore();
    }

    private static void drawPartLabel(Graphics graphics, PhysicalPartRenderContext context,
            String text, int x, int y) {
        graphics.setFont(new Font(WorkbenchVisualTheme.FONT, Font.BOLD, Math.max(11, context.scale(13))));
        graphics.setColor(WorkbenchVisualTheme.TEXT);
        graphics.drawString(text, x, y);
    }

    private static String bandColor(ResistorColorBand band) {
        if (band == ResistorColorBand.BLACK) return "#222222";
        if (band == ResistorColorBand.BROWN) return "#7d4a2d";
        if (band == ResistorColorBand.RED) return "#b5232d";
        if (band == ResistorColorBand.ORANGE) return "#cc6c2b";
        if (band == ResistorColorBand.YELLOW) return "#e0ba36";
        if (band == ResistorColorBand.GREEN) return "#278456";
        if (band == ResistorColorBand.BLUE) return "#355caa";
        if (band == ResistorColorBand.VIOLET) return "#7754a1";
        if (band == ResistorColorBand.GRAY) return "#73777b";
        if (band == ResistorColorBand.WHITE) return "#e8e8e4";
        if (band == ResistorColorBand.GOLD) return "#c7a33b";
        throw new IllegalArgumentException("Unsupported resistor band: " + band);
    }
}
