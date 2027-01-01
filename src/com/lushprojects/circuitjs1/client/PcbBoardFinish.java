package com.lushprojects.circuitjs1.client;

import java.util.Collections;
import java.util.Comparator;
import java.util.Vector;

/**
 * What a board looks like beyond its parts and copper: mask colour, outline shape, mounting
 * holes and maker's markings. Paint only. Everything it adds sits in a rim outside the layout
 * outline, so no part, trace, label or probe target moves. The look comes from the visible
 * layout alone, so it cannot say anything about the fault, and it draws on no random stream.
 */
final class PcbBoardFinish {
    enum Shape { ROUNDED, CHAMFERED, NOTCHED, WAISTED, KEYED }

    static final class Palette {
        final String name, board, edge, bevel, copper, copperLight, jumper, jumperEdge;
        private Palette(String name, String board, String edge, String bevel, String copper,
                String copperLight, String jumper, String jumperEdge) {
            this.name = name; this.board = board; this.edge = edge; this.bevel = bevel;
            this.copper = copper; this.copperLight = copperLight;
            this.jumper = jumper; this.jumperEdge = jumperEdge;
        }
    }

    private static final String BLUE_WIRE = "#3a76d6", BLUE_WIRE_EDGE = "#142854";
    private static final String YELLOW_WIRE = "#e8c33a", YELLOW_WIRE_EDGE = "#5c4708";
    private static final Palette GREEN = new Palette("green", WorkbenchVisualTheme.BOARD,
        WorkbenchVisualTheme.BOARD_EDGE, WorkbenchVisualTheme.BOARD_BEVEL,
        WorkbenchVisualTheme.COPPER, WorkbenchVisualTheme.COPPER_LIGHT, BLUE_WIRE, BLUE_WIRE_EDGE);
    private static final Palette BLUE = new Palette("blue", "#1f4d7d", "#102c4a", "#5f87ad",
        "#5587b4", "#7aaad2", YELLOW_WIRE, YELLOW_WIRE_EDGE);
    private static final Palette BLACK = new Palette("black", "#30343a", "#16181c", "#626872",
        "#565d68", "#79818d", BLUE_WIRE, BLUE_WIRE_EDGE);
    private static final Palette RED = new Palette("red", "#852c2a", "#4c1514", "#b3625c",
        "#b65a51", "#d57f73", BLUE_WIRE, BLUE_WIRE_EDGE);
    private static final Palette PURPLE = new Palette("purple", "#48296a", "#27143d", "#7d5fa0",
        "#7955a6", "#9c79c6", YELLOW_WIRE, YELLOW_WIRE_EDGE);
    private static final Palette BROWN = new Palette("brown", "#6b4a26", "#3d2912", "#9c7a4e",
        "#9b7442", "#bd965f", BLUE_WIRE, BLUE_WIRE_EDGE);
    /** Green stays the common colour. */
    private static final Palette[] PALETTES = { GREEN, GREEN, GREEN, BLUE, BLUE, BLACK, BLACK,
        RED, PURPLE, BROWN };

    final Palette palette;
    final Shape shape;
    final int rim, holeRadius, ringRadius;
    /** Board coordinates, clockwise. */
    final Vector<Point> outlinePoints = new Vector<Point>();
    final Vector<Point> holes = new Vector<Point>();
    /** Everything painted, in board coordinates. */
    final Rectangle bounds;
    final Rectangle partNumberArea, dateArea, codeArea;
    final String partNumber, dateCode;
    private final boolean[] codeCells = new boolean[100];
    private long state;

    static PcbBoardFinish of(PcbBoardLayout layout) {
        Vector<PcbComponentPlacement> components = layout.getComponents();
        Collections.sort(components, new Comparator<PcbComponentPlacement>() {
            public int compare(PcbComponentPlacement a, PcbComponentPlacement b) {
                return a.getComponentId().compareTo(b.getComponentId());
            }
        });
        Rectangle outline = layout.getBoardOutline();
        long hash = mix(mix(0xcbf29ce484222325L, outline.width), outline.height);
        for (PcbComponentPlacement component : components) {
            String id = component.getComponentId();
            for (int i = 0; i < id.length(); i++) hash = mix(hash, id.charAt(i));
            hash = mix(mix(hash, component.getX()), component.getY());
        }
        return new PcbBoardFinish(outline, hash);
    }

    private static long mix(long hash, int value) { return (hash ^ value) * 0x100000001b3L; }

    private int next(int bound) {
        state = state * 6364136223846793005L + 1442695040888963407L;
        return (int) ((state >>> 33) % bound);
    }

    PcbBoardFinish(Rectangle outline, long identity) {
        state = identity;
        next(2);
        palette = PALETTES[next(PALETTES.length)];
        shape = Shape.values()[next(Shape.values().length)];
        // The rim must stop short of the meter, which stands to the left of the board.
        Rectangle meter = BenchInstrumentLayout.meterHome(outline);
        int wanted = (int) Math.round(Math.min(outline.width, outline.height) * .07);
        rim = Math.min(Math.max(24, Math.min(52, wanted)), outline.x - meter.x - meter.width - 6);
        holeRadius = (int) Math.round(rim * .26);
        ringRadius = (int) Math.round(rim * .42);

        int left = outline.x - rim, top = outline.y - rim;
        int right = outline.x + outline.width + rim, bottom = outline.y + outline.height + rim;
        bounds = new Rectangle(left, top, right - left, bottom - top);
        buildOutline(outline, left, top, right, bottom);

        int inset = (int) Math.round(Math.max(rim,
            Math.min(outline.height * .12, outline.height * .3 - rim)));
        int holeLeft = left + rim / 2, holeRight = right - rim / 2;
        holes.add(new Point(holeLeft, outline.y + inset));
        holes.add(new Point(holeRight, outline.y + inset));
        holes.add(new Point(holeRight, outline.y + outline.height - inset));
        holes.add(new Point(holeLeft, outline.y + outline.height - inset));

        int textHeight = (int) Math.round(rim * .64);
        int textTop = outline.y + outline.height + (int) Math.round(rim * .18);
        partNumberArea = new Rectangle(outline.x + 4, textTop,
            (int) Math.round(rim * 4.6), textHeight);
        dateArea = new Rectangle(outline.x + outline.width - (int) Math.round(rim * 2.6), textTop,
            (int) Math.round(rim * 1.6), textHeight);
        int codeSize = (int) Math.round(rim * .7);
        codeArea = new Rectangle(outline.x + outline.width - rim - codeSize,
            top + (rim - codeSize) / 2, codeSize, codeSize);

        partNumber = "TSJ-" + (1000 + next(9000)) + "  REV " + "ABCDEF".charAt(next(6));
        int week = 1 + next(52);
        dateCode = "" + (19 + next(8)) + (week < 10 ? "0" : "") + week;
        // A mock two-dimensional code: solid left and bottom edges, noise inside.
        for (int row = 0; row < 10; row++)
            for (int column = 0; column < 10; column++)
                codeCells[row * 10 + column] = column == 0 || row == 9 ||
                    (row == 0 && column % 2 == 0) || (column == 9 && row % 2 == 1) ||
                    (row > 0 && column < 9 && next(2) == 0);
    }

    private void buildOutline(Rectangle outline, int left, int top, int right, int bottom) {
        double soft = shape == Shape.KEYED ? .5 : .8;
        int radius = (int) Math.round(rim * soft);
        int cut = (int) Math.round(rim * 1.2);
        int depth = (int) Math.round(rim * .55);
        int half = (int) Math.round(Math.max(rim, Math.min(60, outline.width * .07)));
        // Top edge, left to right.
        corner(left, top, 0, radius, shape == Shape.CHAMFERED ? cut : 0);
        if (shape == Shape.NOTCHED) {
            int centre = outline.x + (int) Math.round(outline.width * (.38 + .12 * next(3)));
            add(centre - half, top);
            add(centre - half + depth, top + depth);
            add(centre + half - depth, top + depth);
            add(centre + half, top);
        }
        corner(right, top, 1, radius, shape == Shape.CHAMFERED ? cut :
            shape == Shape.KEYED ? (int) Math.round(rim * 1.7) : 0);
        int waistTop = outline.y + (int) Math.round(outline.height * .3);
        int waistBottom = outline.y + outline.height - (int) Math.round(outline.height * .3);
        int waist = rim / 2;
        if (shape == Shape.WAISTED) {
            add(right, waistTop);
            add(right - waist, waistTop + waist);
            add(right - waist, waistBottom - waist);
            add(right, waistBottom);
        }
        corner(right, bottom, 2, radius, shape == Shape.CHAMFERED ? cut : 0);
        // Bottom edge, right to left.
        if (shape == Shape.NOTCHED || shape == Shape.KEYED) {
            int centre = outline.x + (int) Math.round(outline.width * (.62 + .04 * next(3)));
            for (int step = 0; step <= 10; step++) {
                double angle = Math.PI * step / 10;
                add(centre + (int) Math.round(half * Math.cos(angle)),
                    bottom - (int) Math.round(depth * Math.sin(angle)));
            }
        }
        corner(left, bottom, 3, radius, shape == Shape.CHAMFERED ? cut : 0);
        if (shape == Shape.WAISTED) {
            add(left, waistBottom);
            add(left + waist, waistBottom - waist);
            add(left + waist, waistTop + waist);
            add(left, waistTop);
        }
    }

    /** Corners in clockwise order from the top left: a chamfer when cut is set, else rounded. */
    private void corner(int x, int y, int index, int radius, int cut) {
        int inwardX = index == 0 || index == 3 ? 1 : -1;
        int inwardY = index < 2 ? 1 : -1;
        if (cut > 0) {
            if (index % 2 == 0) { add(x, y + inwardY * cut); add(x + inwardX * cut, y); }
            else { add(x + inwardX * cut, y); add(x, y + inwardY * cut); }
            return;
        }
        int centreX = x + inwardX * radius, centreY = y + inwardY * radius;
        double start = Math.PI * (1 + index * .5);
        for (int step = 0; step <= 6; step++) {
            double angle = start + Math.PI / 2 * step / 6;
            add(centreX + (int) Math.round(radius * Math.cos(angle)),
                centreY + (int) Math.round(radius * Math.sin(angle)));
        }
    }

    private void add(int x, int y) { outlinePoints.add(new Point(x, y)); }

    /** The outline and its holes as one path; holes wind the other way, so they stay open. */
    private void path(Graphics g, PcbViewport.Transform view, double dx, double dy) {
        g.context.beginPath();
        for (int i = 0; i < outlinePoints.size(); i++) {
            Point point = outlinePoints.get(i);
            double x = view.screenX(point.x) + dx, y = view.screenY(point.y) + dy;
            if (i == 0) g.context.moveTo(x, y); else g.context.lineTo(x, y);
        }
        g.context.closePath();
        for (Point hole : holes) circle(g, view, hole, holeRadius, dx, dy, false);
    }

    private static void circle(Graphics g, PcbViewport.Transform view, Point centre, double radius,
            double dx, double dy, boolean begin) {
        if (begin) g.context.beginPath();
        for (int step = 0; step <= 20; step++) {
            double angle = -2 * Math.PI * step / 20;
            double x = view.screenX(centre.x + radius * Math.cos(angle)) + dx;
            double y = view.screenY(centre.y + radius * Math.sin(angle)) + dy;
            if (step == 0) g.context.moveTo(x, y); else g.context.lineTo(x, y);
        }
        g.context.closePath();
    }

    /** The bare board: shadow, cut edge, mask, bevel and hole rings. Copper goes on top. */
    void paintBoard(Graphics g, PcbViewport.Transform view) {
        g.context.save();
        try {
            g.context.setLineJoin("round");
            path(g, view, 0, 8);
            g.context.setStrokeStyle("rgba(30,16,4,.07)");
            g.context.setLineWidth(7);
            g.context.stroke();
            g.context.setFillStyle("rgba(30,16,4,.12)");
            g.context.fill();
            path(g, view, 0, 5);
            g.context.fill();
            path(g, view, 0, 3);
            g.context.setFillStyle(palette.edge);
            g.context.fill();
            path(g, view, 0, 0);
            g.context.setFillStyle(palette.board);
            g.context.fill();
            double x0 = view.screenX(bounds.x), x1 = view.screenX(bounds.x + bounds.width);
            WorkbenchVisualTheme.shade(g, Math.min(x0, x1), view.screenY(bounds.y),
                Math.max(x0, x1), view.screenY(bounds.y + bounds.height),
                new double[] { 0, .45, 1 }, new String[] { "rgba(255,255,255,.09)",
                    "rgba(255,255,255,0)", "rgba(0,0,0,.16)" });
            g.context.setStrokeStyle(palette.bevel);
            g.context.setLineWidth(1);
            g.context.stroke();
            g.context.setStrokeStyle(WorkbenchVisualTheme.SILK_SECONDARY);
            g.context.setLineWidth(Math.max(1, 1.6 * view.scale));
            for (Point hole : holes) {
                circle(g, view, hole, ringRadius, 0, 0, true);
                g.context.stroke();
            }
        } finally {
            g.context.restore();
        }
    }

    /** Printed markings. The copper side carries its own, reading the right way round. */
    void paintMarkings(Graphics g, PcbViewport.Transform view, boolean componentSide) {
        double size = rim * .56 * view.scale;
        if (size < 5) return;
        g.context.save();
        try {
            g.context.setFillStyle(WorkbenchVisualTheme.SILK_SECONDARY);
            g.context.setFont("600 " + size + "px " + WorkbenchVisualTheme.FONT);
            g.context.setTextBaseline("middle");
            if (!componentSide) {
                // Mirrored, the corner is on the right, so the longer line runs leftwards.
                g.context.setTextAlign("right");
                g.context.fillText(partNumber + "  SOLDER SIDE", view.screenX(partNumberArea.x),
                    view.screenY(partNumberArea.y + partNumberArea.height / 2.0),
                    rim * 9 * view.scale);
                return;
            }
            g.context.setTextAlign("left");
            text(g, view, partNumberArea, partNumber);
            text(g, view, dateArea, dateCode);
            double cell = codeArea.width / 10.0;
            for (int i = 0; i < codeCells.length; i++)
                if (codeCells[i])
                    g.context.fillRect(view.screenX(codeArea.x + i % 10 * cell),
                        view.screenY(codeArea.y + i / 10 * cell), cell * view.scale + .4,
                        cell * view.scale + .4);
        } finally {
            g.context.restore();
        }
    }

    private static void text(Graphics g, PcbViewport.Transform view, Rectangle area, String value) {
        double left = Math.min(view.screenX(area.x), view.screenX(area.x + area.width));
        g.context.fillText(value, left, view.screenY(area.y + area.height / 2.0),
            area.width * view.scale);
    }
}
