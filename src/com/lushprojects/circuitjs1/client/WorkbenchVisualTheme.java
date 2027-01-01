package com.lushprojects.circuitjs1.client;

import com.google.gwt.canvas.dom.client.CanvasGradient;

/** Shared paint palette and bounded material primitives; never owns geometry or electrical state. */
final class WorkbenchVisualTheme {
    static final String FONT = "'Segoe UI', sans-serif";
    static final String MAT = "#d9dfdb";
    static final String MAT_EDGE = "#c2cbc5";
    static final String BOARD = "#285d49";
    static final String BOARD_EDGE = "#163c30";
    static final String BOARD_BEVEL = "#61806b";
    // Covered trace appearance. Exposure/access remains owned by physical realization.
    static final String COPPER = "#689879";
    static final String COPPER_LIGHT = "#86b395";
    static final String SILK = "#f0efda";
    static final String SILK_SECONDARY = "#d0dfcf";
    static final String PLATING = "#bdab7d";
    static final String PLATING_LIGHT = "#e9d9a6";
    static final String DRILL = "#142721";
    static final String METAL = "#83938e";
    static final String METAL_LIGHT = "#dce3de";
    static final String BODY = "#252e30";
    static final String BODY_LIGHT = "#4d5959";
    static final String BODY_EDGE = "#162022";
    static final String RESISTOR = "#d8c8a1";
    static final String CERAMIC = "#c18b59";
    static final String CONNECTOR = "#527a6c";
    static final String CONNECTOR_LIGHT = "#80a18d";
    static final String TRAY = "#aeb7b5";
    static final String TRAY_INSET = "#c6ceca";
    static final String TEXT = "#31483f";
    static final String MUTED_TEXT = "#596e63";
    static final String SELECTION = "#eed9a2";
    static final String SHADOW = "rgba(9, 28, 22, 0.18)";

    private WorkbenchVisualTheme() { }

    /** Subtle, irregular maple fibres fixed in bench space as the camera moves. */
    static void wood(Graphics g, Rectangle area, PcbViewport.Transform camera) {
        g.setColor("#b99a74"); g.fillRect(0, 0, area.width, area.height);
        double scale = camera.scale, plank = 160;
        double left = -camera.x / scale, right = (area.width - camera.x) / scale;
        int first = (int)Math.floor(-camera.y / (plank * scale)) - 1;
        int last = (int)Math.ceil((area.height - camera.y) / (plank * scale));
        int fibres = Math.max(1, (int)Math.ceil(2.5 / (9 * scale)));
        g.setLineWidth(1);
        for (int board = first; board <= last; board++) {
            double top = board * plank, sy = camera.y + top * scale;
            double variation = Math.sin(board * 13.71);
            g.setColor(variation > 0 ? "rgba(255,230,183,.065)" : "rgba(86,54,30,.035)");
            g.fillRect(0, (int)sy, area.width, (int)Math.ceil(plank * scale));
            g.setColor("rgba(90,58,34,.16)"); g.drawLine(0, (int)sy, area.width, (int)sy);
            g.setColor("rgba(249,226,187,.16)"); g.drawLine(0, (int)sy + 1, area.width, (int)sy + 1);
            for (int fibre = 1; fibre < 18; fibre += fibres) {
                double row = top + fibre * 8.7 + Math.sin(fibre * 11.17 + board) * 1.4;
                g.setColor(fibre % 4 == 0 ? "rgba(250,226,183,.19)" : "rgba(91,56,29,.105)");
                g.context.beginPath();
                double step = 80;
                double start = Math.floor(left / step) * step;
                g.context.moveTo(camera.x + start * scale, camera.y + grainHeight(start, row, board) * scale);
                for (double wx = start; wx < right; wx += step) {
                    double end = wx + step;
                    g.context.bezierCurveTo(camera.x + (wx + step / 3) * scale,
                        camera.y + grainHeight(wx + step / 3, row, board) * scale,
                        camera.x + (wx + step * 2 / 3) * scale,
                        camera.y + grainHeight(wx + step * 2 / 3, row, board) * scale,
                        camera.x + end * scale, camera.y + grainHeight(end, row, board) * scale);
                }
                g.context.stroke();
            }
        }
    }

    private static double grainHeight(double x, double row, int board) {
        double center = board * 160 + 76;
        double knot = 420 + Math.sin(board * 7.31) * 260;
        double along = (x - knot) / 95, across = (row - center) / 34;
        double curl = (row < center ? -1 : 1) * 14 * Math.exp(-along * along - across * across);
        return row + curl + Math.sin(x * .005 + board * 3.1) * 2.3 +
            Math.sin(x * .018 + row * .08) * .6;
    }

    static void metalTray(Graphics g, Rectangle b, double scale) {
        int rim = Math.max(2, (int)Math.round(10 * scale));
        double radius = Math.max(2, 14 * scale);
        g.setColor("rgba(45, 31, 21, .22)");
        roundedPath(g, b.x + 3 * scale, b.y + 7 * scale, b.width, b.height, radius);
        g.context.fill();
        g.setColor(TRAY);
        roundedPath(g, b.x, b.y, b.width, b.height, radius);
        g.context.fill();
        g.setColor("#e3e7e2");
        g.setLineWidth(Math.max(1, 2 * scale));
        roundedPath(g, b.x + 1, b.y + 1, b.width - 2, b.height - 2, radius);
        g.context.stroke();
        g.setColor("#7f8c86");
        roundedPath(g, b.x + rim, b.y + rim, b.width - rim * 2, b.height - rim * 2, radius * .6);
        g.context.fill();
        g.setColor(TRAY_INSET);
        roundedPath(g, b.x + rim + 1, b.y + rim + Math.max(1, scale * 2),
            b.width - rim * 2 - 2, b.height - rim * 2 - Math.max(2, scale * 2), radius * .6);
        g.context.fill();
        g.setLineWidth(1);
    }

    static void roundedPath(Graphics g, double x, double y, double w, double h, double r) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        g.context.beginPath();
        g.context.moveTo(x + r, y);
        g.context.lineTo(x + w - r, y);
        g.context.quadraticCurveTo(x + w, y, x + w, y + r);
        g.context.lineTo(x + w, y + h - r);
        g.context.quadraticCurveTo(x + w, y + h, x + w - r, y + h);
        g.context.lineTo(x + r, y + h);
        g.context.quadraticCurveTo(x, y + h, x, y + h - r);
        g.context.lineTo(x, y + r);
        g.context.quadraticCurveTo(x, y, x + r, y);
        g.context.closePath();
    }

    // Unlike legacy Graphics.fillOval, this honors both supplied dimensions.
    static void ellipsePath(Graphics g, double x, double y, double w, double h) {
        double rx = w / 2, ry = h / 2, cx = x + rx, cy = y + ry;
        double k = 0.5522847498;
        g.context.beginPath();
        g.context.moveTo(cx + rx, cy);
        g.context.bezierCurveTo(cx + rx, cy + k * ry, cx + k * rx, cy + ry, cx, cy + ry);
        g.context.bezierCurveTo(cx - k * rx, cy + ry, cx - rx, cy + k * ry, cx - rx, cy);
        g.context.bezierCurveTo(cx - rx, cy - k * ry, cx - k * rx, cy - ry, cx, cy - ry);
        g.context.bezierCurveTo(cx + k * rx, cy - ry, cx + rx, cy - k * ry, cx + rx, cy);
        g.context.closePath();
    }

    static void ellipse(Graphics g, double x, double y, double w, double h, String color) {
        if (w <= 0 || h <= 0) return;
        g.setColor(color);
        ellipsePath(g, x, y, w, h);
        g.context.fill();
    }

    /** Fills the current path with a gradient running from (x0,y0) to (x1,y1). */
    static void shade(Graphics g, double x0, double y0, double x1, double y1,
            double[] stops, String[] colors) {
        if (x0 == x1 && y0 == y1) return;
        CanvasGradient gradient = g.context.createLinearGradient(x0, y0, x1, y1);
        for (int i = 0; i < stops.length; i++) gradient.addColorStop(stops[i], colors[i]);
        g.context.save();
        g.context.setFillStyle(gradient);
        g.context.fill();
        g.context.restore();
    }

    /** Fills the current path as a dome lit from the upper left of the given circle. */
    static void dome(Graphics g, double cx, double cy, double radius, double[] stops, String[] colors) {
        if (radius <= 0) return;
        CanvasGradient gradient = g.context.createRadialGradient(cx - radius * .35, cy - radius * .4,
            radius * .05, cx, cy, radius);
        for (int i = 0; i < stops.length; i++) gradient.addColorStop(stops[i], colors[i]);
        g.context.save();
        g.context.setFillStyle(gradient);
        g.context.fill();
        g.context.restore();
    }

    /** Fills the current path with light that fades evenly outward from a centre. */
    static void halo(Graphics g, double cx, double cy, double radius, String centre, String edge) {
        if (radius <= 0) return;
        CanvasGradient gradient = g.context.createRadialGradient(cx, cy, radius * .25, cx, cy, radius);
        gradient.addColorStop(0, centre);
        gradient.addColorStop(1, edge);
        g.context.save();
        g.context.setFillStyle(gradient);
        g.context.fill();
        g.context.restore();
    }

    private static final double[] ROUND_STOPS = { 0, .14, .24, .4, .6, .82, 1 };
    private static final String[] ROUND_COLORS = { "rgba(0,0,0,.26)", "rgba(255,255,255,.28)",
        "rgba(255,255,255,.42)", "rgba(255,255,255,0)", "rgba(0,0,0,0)", "rgba(0,0,0,.24)",
        "rgba(0,0,0,.46)" };

    /** Light and shade across a lying cylinder; the current path is the cylinder's outline. */
    static void cylinder(Graphics g, Rectangle b) {
        if (b.width >= b.height) shade(g, b.x, b.y, b.x, b.y + b.height, ROUND_STOPS, ROUND_COLORS);
        else shade(g, b.x, b.y, b.x + b.width, b.y, ROUND_STOPS, ROUND_COLORS);
    }

    /** A soft contact shadow under a part, falling down and to the right. */
    static void softShadow(Graphics g, double x, double y, double w, double h, double radius) {
        double spread = Math.max(1, Math.min(4, Math.min(w, h) * .07));
        g.setColor("rgba(5,20,15,.13)");
        roundedPath(g, x + spread * .6, y + spread * 1.4, w + spread, h + spread, radius + spread);
        g.context.fill();
        g.setColor(SHADOW);
        roundedPath(g, x + spread * .5, y + spread, w, h, radius);
        g.context.fill();
    }

    static void body(Graphics g, Rectangle b, String color, String light, boolean capsule) {
        if (b.width <= 0 || b.height <= 0) return;
        double radius = capsule ? Math.min(b.width, b.height) * .38
            : Math.min(b.width, b.height) * .08 + 1;
        softShadow(g, b.x, b.y, b.width, b.height, radius);
        g.setColor(color);
        roundedPath(g, b.x, b.y, b.width, b.height, radius);
        g.context.fill();
        if (capsule) cylinder(g, b);
        else {
            shade(g, b.x, b.y, b.x, b.y + b.height, new double[] { 0, .35, .65, 1 },
                new String[] { "rgba(255,255,255,.17)", "rgba(255,255,255,0)", "rgba(0,0,0,0)",
                    "rgba(0,0,0,.3)" });
            // The moulded top face sits inside a narrow chamfer.
            double chamfer = Math.max(1, Math.min(b.width, b.height) / 12.0);
            g.setColor(light);
            g.setLineWidth(1);
            roundedPath(g, b.x + chamfer, b.y + chamfer, b.width - chamfer * 2,
                b.height - chamfer * 2, radius);
            g.context.stroke();
        }
        g.setColor(BODY_EDGE);
        g.setLineWidth(1);
        roundedPath(g, b.x + .5, b.y + .5, Math.max(0, b.width - 1),
            Math.max(0, b.height - 1), radius);
        g.context.stroke();
    }

    static void lead(Graphics g, Point start, Point end, int width) {
        if (width > 1) {
            g.setColor("rgba(5,20,15,.24)");
            g.setLineWidth(width);
            g.drawLine(start.x + width / 2, start.y + width / 2 + 1, end.x + width / 2,
                end.y + width / 2 + 1);
        }
        g.setColor(METAL);
        g.setLineWidth(width);
        g.drawLine(start.x, start.y, end.x, end.y);
        if (width > 1) {
            g.setColor(METAL_LIGHT);
            g.setLineWidth(Math.max(1, width / 3));
            g.drawLine(start.x, start.y, end.x, end.y);
        }
        g.setLineWidth(1);
    }

    static void platedLand(Graphics g, int x, int y, int radius) {
        if (radius <= 2) { ellipse(g, x - radius, y - radius, radius * 2, radius * 2, PLATING); return; }
        ellipse(g, x - radius, y - radius, radius * 2, radius * 2, "#7d6c3f");
        g.setColor(PLATING_LIGHT);
        ellipsePath(g, x - radius + 1, y - radius + 1, radius * 2 - 2, radius * 2 - 2);
        g.context.fill();
        dome(g, x, y, radius - 1, new double[] { 0, .6, 1 },
            new String[] { "#fff4cf", "#dcc485", "#a58c52" });
    }

    /** Stylized modeled contact; all metal stays within the already exposed land. */
    static void contactCollar(Graphics g, int x, int y, int landRadius) {
        int radius = landRadius - 1;
        if (radius < 1) return;
        // A solder fillet: bright on the lit side, with the clipped lead end in the middle.
        g.setColor(METAL);
        ellipsePath(g, x - radius, y - radius, radius * 2, radius * 2);
        g.context.fill();
        dome(g, x, y, radius, new double[] { 0, .45, .85, 1 },
            new String[] { "#ffffff", "#cfd8d5", "#8f9e9a", "#6f7f7b" });
        ellipse(g, x - radius * .34, y - radius * .34, radius * .68, radius * .68, METAL);
        ellipse(g, x - radius * .3, y - radius * .32, radius * .4, radius * .4, METAL_LIGHT);
    }

    /** Stripe follows the physical terminal axis, including rotations and reversals. */
    static void polarityStripe(Graphics g, Rectangle b, Point first, Point marked,
            int thickness, String color) {
        g.setColor(color);
        boolean horizontal = Math.abs(marked.x - first.x) >= Math.abs(marked.y - first.y);
        int t = Math.max(1, Math.min(thickness, (horizontal ? b.width : b.height) / 4));
        if (horizontal)
            g.fillRect(marked.x < first.x ? b.x + 1 : b.x + b.width - t - 1,
                b.y + 1, t, Math.max(1, b.height - 2));
        else
            g.fillRect(b.x + 1, marked.y < first.y ? b.y + 1 : b.y + b.height - t - 1,
                Math.max(1, b.width - 2), t);
    }

    /** Central text band stays inside the electrolytic can's existing inner ellipse. */
    static Rectangle electrolyticMarkingBounds(Rectangle body) {
        if (body == null || body.width <= 0 || body.height <= 0) return null;
        int insetX = (int)Math.ceil(body.width / 3.0);
        int insetY = (int)Math.ceil(body.height * 3.0 / 8.0);
        int width = body.width - insetX * 2;
        int height = body.height - insetY * 2;
        if (width < 12 || height < 9) return null;
        return new Rectangle(body.x + insetX, body.y + insetY, width, height);
    }

    /** Keep ceramic ink inside its painted ellipse and clear of both contact pads. */
    static Rectangle ceramicMarkingBounds(Rectangle body, Rectangle first, Rectangle second) {
        if (body == null || first == null || second == null || body.width <= 2 ||
                body.height <= 3 || first.width <= 0 || first.height <= 0 ||
                second.width <= 0 || second.height <= 0) return null;
        int ix = body.x + (int)Math.ceil(body.width / 4.0);
        int iy = body.y + (int)Math.ceil(body.height / 10.0);
        int right = body.x + body.width - (ix - body.x);
        int bottom = body.y + body.height - (iy - body.y);
        Rectangle a = new Rectangle(first.x - 1, first.y - 1, first.width + 2, first.height + 2);
        Rectangle b = new Rectangle(second.x - 1, second.y - 1, second.width + 2, second.height + 2);
        int topPad = Math.min(a.y, b.y), bottomPad = Math.max(a.y+a.height, b.y+b.height);
        int leftPad = Math.min(a.x, b.x), rightPad = Math.max(a.x+a.width, b.x+b.width);
        int gapX = Math.max(ix, Math.min(a.x+a.width, b.x+b.width));
        int gapRight = Math.min(right, Math.max(a.x, b.x));
        int gapY = Math.max(iy, Math.min(a.y+a.height, b.y+b.height));
        int gapBottom = Math.min(bottom, Math.max(a.y, b.y));
        Rectangle[] candidates = {
            new Rectangle(ix, iy, right-ix, bottom-iy),
            new Rectangle(ix, iy, right-ix, topPad-iy),
            new Rectangle(ix, bottomPad, right-ix, bottom-bottomPad),
            new Rectangle(ix, iy, leftPad-ix, bottom-iy),
            new Rectangle(rightPad, iy, right-rightPad, bottom-iy),
            new Rectangle(gapX, iy, gapRight-gapX, bottom-iy),
            new Rectangle(ix, gapY, right-ix, gapBottom-gapY)
        };
        double radiusX = (body.width-2)/2.0, radiusY = (body.height-3)/2.0;
        double centerX = body.x+1+radiusX, centerY = body.y+1+radiusY;
        Rectangle best = null;
        for (Rectangle candidate : candidates) {
            if (candidate.width < 12 || candidate.height < 9 || candidate.x < ix || candidate.y < iy ||
                    candidate.x+candidate.width > right || candidate.y+candidate.height > bottom ||
                    candidate.intersects(a) || candidate.intersects(b)) continue;
            double dx = Math.max(Math.abs(candidate.x-centerX),
                Math.abs(candidate.x+candidate.width-centerX))/radiusX;
            double dy = Math.max(Math.abs(candidate.y-centerY),
                Math.abs(candidate.y+candidate.height-centerY))/radiusY;
            if (dx*dx+dy*dy >= 1.0) continue;
            if (best == null || candidate.width > best.width ||
                    candidate.width == best.width && candidate.height > best.height) best = candidate;
        }
        return best;
    }

    /** Molded plastic between the modeled contacts, wholly inside the existing housing. */
    static Rectangle connectorDividerBounds(Rectangle body, Rectangle first, Rectangle second) {
        if (body == null || first == null || second == null || body.width < 12 ||
                body.height < 12 || first.width <= 0 || first.height <= 0 ||
                second.width <= 0 || second.height <= 0) return null;
        double ax = first.x + first.width / 2.0, ay = first.y + first.height / 2.0;
        double bx = second.x + second.width / 2.0, by = second.y + second.height / 2.0;
        if (ax == bx && ay == by) return null;
        int smaller = Math.min(body.width, body.height);
        int inset = Math.max(2, smaller / 12), thickness = Math.max(2, smaller / 28);
        Rectangle divider;
        if (Math.abs(bx - ax) >= Math.abs(by - ay))
            divider = new Rectangle((int)Math.round((ax + bx) / 2) - thickness / 2,
                body.y + inset, thickness, body.height - inset * 2);
        else
            divider = new Rectangle(body.x + inset,
                (int)Math.round((ay + by) / 2) - thickness / 2,
                body.width - inset * 2, thickness);
        if (divider.x < body.x + inset || divider.y < body.y + inset ||
                divider.x + divider.width > body.x + body.width - inset ||
                divider.y + divider.height > body.y + body.height - inset) return null;
        for (Rectangle pad : new Rectangle[] {first, second})
            if (divider.intersects(new Rectangle(pad.x - 1, pad.y - 1,
                    pad.width + 2, pad.height + 2))) return null;
        return divider;
    }

    static void connectorDivider(Graphics g, Rectangle divider) {
        g.setColor("#436556");
        g.fillRect(divider.x, divider.y, divider.width, divider.height);
        g.setColor("#6b8e79");
        if (divider.width < divider.height) {
            int dark = divider.width / 2;
            g.fillRect(divider.x + dark, divider.y, divider.width - dark, divider.height);
        } else {
            int dark = divider.height / 2;
            g.fillRect(divider.x, divider.y + dark, divider.width, divider.height - dark);
        }
    }

    static void marking(Graphics g, String text, Rectangle b, int size, String color) {
        if (text == null || b.width < 12 || b.height < 9) return;
        Font previousFont = g.currentFont;
        int previousSize = g.currentFontSize;
        g.context.save();
        g.clipRect(b.x + 1, b.y + 1, Math.max(0, b.width - 2), Math.max(0, b.height - 2));
        g.setFont(new Font(FONT, Font.BOLD, Math.max(7, Math.min(size, b.height - 2))));
        double width = g.measureWidth(text);
        if (width > b.width - 4) {
            int fit = (int)Math.floor(g.currentFontSize * (b.width - 4) / width);
            // Small packages gain legible printed detail as the player zooms in.
            // Do not crop a value into a different apparent marking.
            if (fit < 7) {
                g.context.restore();
                g.currentFont = previousFont;
                g.currentFontSize = previousSize;
                return;
            }
            g.setFont(new Font(FONT, Font.BOLD, fit));
            width = g.measureWidth(text);
        }
        g.setColor(color);
        g.drawString(text, b.x + (int)Math.round((b.width - width) / 2),
            b.y + (b.height + g.currentFontSize) / 2 - 2);
        g.context.restore();
        g.currentFont = previousFont;
        g.currentFontSize = previousSize;
    }
}
