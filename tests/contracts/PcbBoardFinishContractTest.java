package com.lushprojects.circuitjs1.client;

import java.util.HashSet;

/** The board's shape, holes and markings stay outside the area where parts and copper live. */
public final class PcbBoardFinishContractTest {
    private static int assertions;

    private PcbBoardFinishContractTest() { }

    public static void main(String[] args) {
        int[][] sizes = { { 300, 300 }, { 520, 380 }, { 900, 1400 }, { 2400, 900 }, { 3800, 3000 } };
        HashSet<String> shapes = new HashSet<String>(), colours = new HashSet<String>();
        for (int[] size : sizes) {
            Rectangle outline = new Rectangle(20, 20, size[0], size[1]);
            for (int identity = 0; identity < 400; identity++) {
                PcbBoardFinish finish = new PcbBoardFinish(outline, identity * 7919L + 1);
                shapes.add(finish.shape.name());
                colours.add(finish.palette.name);
                check(finish, outline);
            }
        }
        require(shapes.size() == PcbBoardFinish.Shape.values().length, "every shape appears");
        require(colours.size() == 6, "every colour appears: " + colours);
        PcbBoardFinish first = new PcbBoardFinish(new Rectangle(20, 20, 640, 480), 12345L);
        PcbBoardFinish again = new PcbBoardFinish(new Rectangle(20, 20, 640, 480), 12345L);
        require(first.partNumber.equals(again.partNumber) && first.dateCode.equals(again.dateCode) &&
            first.shape == again.shape && first.palette == again.palette, "same board, same look");
        System.out.println("PASS: PCB board finish contracts: " + assertions + " assertions");
    }

    private static void check(PcbBoardFinish finish, Rectangle outline) {
        Rectangle meter = BenchInstrumentLayout.meterHome(outline);
        require(finish.rim >= 20, "rim is wide enough to hold a hole");
        require(finish.bounds.x > meter.x + meter.width, "rim stops short of the meter");
        int right = outline.x + outline.width, bottom = outline.y + outline.height;
        // The whole layout outline is still board.
        for (int step = 0; step <= 100; step++) {
            double x = outline.x + outline.width * step / 100.0;
            double y = outline.y + outline.height * step / 100.0;
            require(onBoard(finish, x, outline.y) && onBoard(finish, x, bottom) &&
                onBoard(finish, outline.x, y) && onBoard(finish, right, y),
                "outline edge is covered, " + finish.shape);
        }
        for (Point hole : finish.holes) {
            int r = finish.ringRadius;
            require(hole.x + r <= outline.x || hole.x - r >= right ||
                hole.y + r <= outline.y || hole.y - r >= bottom, "hole stays in the rim");
            for (int step = 0; step < 16; step++) {
                double angle = Math.PI * step / 8;
                require(onBoard(finish, hole.x + r * Math.cos(angle), hole.y + r * Math.sin(angle)),
                    "hole is inside the board, " + finish.shape);
            }
        }
        for (Rectangle area : new Rectangle[] { finish.partNumberArea, finish.dateArea,
                finish.codeArea }) {
            require(area.y >= bottom || area.y + area.height <= outline.y,
                "marking stays in the rim");
            require(onBoard(finish, area.x, area.y) && onBoard(finish, area.x + area.width, area.y) &&
                onBoard(finish, area.x, area.y + area.height) &&
                onBoard(finish, area.x + area.width, area.y + area.height),
                "marking is on the board, " + finish.shape);
        }
        require(finish.partNumberArea.x + finish.partNumberArea.width < finish.dateArea.x,
            "markings do not run into each other");
    }

    /** Even-odd ray test against the outer outline. */
    private static boolean onBoard(PcbBoardFinish finish, double x, double y) {
        boolean inside = false;
        int count = finish.outlinePoints.size();
        for (int i = 0, j = count - 1; i < count; j = i++) {
            Point a = finish.outlinePoints.get(i), b = finish.outlinePoints.get(j);
            if ((a.y > y) != (b.y > y) && x < (double) (b.x - a.x) * (y - a.y) / (b.y - a.y) + a.x)
                inside = !inside;
        }
        return inside;
    }

    private static void require(boolean condition, String message) {
        assertions++;
        if (!condition) throw new AssertionError(message);
    }
}
