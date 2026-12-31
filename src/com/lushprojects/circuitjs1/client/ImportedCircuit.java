package com.lushprojects.circuitjs1.client;

import java.util.HashMap;
import java.util.Vector;

/**
 * Reads the text CircuitJS exports, without loading it into the simulator. Every line is
 * accounted for, and connectivity is worked out here, before anything is placed on a board.
 * Posts are joined only where their coordinates match or a wire links them, which is how
 * CircuitJS itself joins them. Nothing in the text is ever executed.
 */
final class ImportedCircuit {
    static final int MAX_CHARACTERS = 20000, MAX_LINES = 200;

    enum Kind { RESISTOR, LED, DIODE, TRANSISTOR, CAPACITOR, NAND, COMPARATOR, RELAY,
        SWITCH, SUPPLY, RAIL, WIRE, GROUND, NOTE, OTHER }

    /** How each source line is treated. */
    enum Disposition {
        PACKAGE_CHOICE("Board part"),
        EXTERNAL("Off the board"),
        NOT_SERVICEABLE("Copper, not a part"),
        NOT_CIRCUIT("Not part of the circuit"),
        UNSUPPORTED("Not supported");

        final String label;
        Disposition(String label) { this.label = label; }
    }

    static final class Element {
        final int line;
        final Kind kind;
        /** Import-local name such as R1 or S2; empty for lines that get none. */
        final String id;
        final String name;
        /**
         * Ohms for a resistor, farads for a capacitor, volts for a source, a gate's logic level or
         * a relay's coil.
         */
        final double value;
        /** Whether a switch is drawn closed. */
        final boolean closed;
        /** Whether a capacitor has a marked positive side, its first post. */
        boolean polarized;
        /** Whether a switch is a push button that springs back. */
        boolean momentary;
        /** Why the line cannot be used, or empty. */
        final String problem;
        /** What the board does differently from the drawing, or empty. */
        String note = "";
        private final String[] posts;
        /** Net index of each post, filled in once every line has been read. */
        final int[] nets;

        private Element(int line, Kind kind, String id, String name, double value, boolean closed,
                String problem, String... posts) {
            this.line = line; this.kind = kind; this.id = id; this.name = name; this.value = value;
            this.closed = closed; this.problem = problem; this.posts = posts;
            nets = new int[posts.length];
        }
    }

    /** What becomes of a line, given whether its author marked it as an outside load. */
    static Disposition disposition(Element element, boolean load) {
        if (element.problem.length() > 0) return Disposition.UNSUPPORTED;
        switch (element.kind) {
        case RESISTOR: return load ? Disposition.EXTERNAL : Disposition.PACKAGE_CHOICE;
        case LED: case DIODE: case TRANSISTOR: case CAPACITOR: case NAND: case COMPARATOR:
        case RELAY:
            return Disposition.PACKAGE_CHOICE;
        case SWITCH: case SUPPLY: case RAIL: return Disposition.EXTERNAL;
        case WIRE: case GROUND: return Disposition.NOT_SERVICEABLE;
        default: return Disposition.NOT_CIRCUIT;
        }
    }

    private final String source;
    private final Vector<Element> elements = new Vector<Element>();
    private final Vector<String> problems = new Vector<String>();
    private int netCount;

    private ImportedCircuit(String source) { this.source = source; }

    static ImportedCircuit read(String text) {
        if (text == null) throw new IllegalArgumentException("Paste a circuit first");
        if (text.length() > MAX_CHARACTERS)
            throw new IllegalArgumentException("The circuit text is too long to import");
        ImportedCircuit result = new ImportedCircuit(text);
        result.parse();
        result.connect();
        return result;
    }

    String source() { return source; }
    Vector<Element> elements() { return new Vector<Element>(elements); }
    /** Reasons this file cannot be imported at all, in reading order. */
    Vector<String> problems() { return new Vector<String>(problems); }
    int netCount() { return netCount; }

    Element element(String id) {
        for (Element element : elements)
            if (element.id.equals(id) && id.length() > 0) return element;
        return null;
    }

    Vector<Element> ofKind(Kind kind) {
        Vector<Element> result = new Vector<Element>();
        for (Element element : elements)
            if (element.kind == kind && element.problem.length() == 0) result.add(element);
        return result;
    }

    private void parse() {
        String text = source.trim();
        if (text.startsWith("http") || text.indexOf("ctz=") >= 0 || text.indexOf("cct=") >= 0) {
            problems.add("This is a link, not circuit text. Open it, choose File, then Export As " +
                "Text, and paste that");
            return;
        }
        if (text.startsWith("<")) {
            problems.add("Only CircuitJS's text export can be read, not this format");
            return;
        }
        String[] lines = source.split("\n");
        if (lines.length > MAX_LINES) throw new IllegalArgumentException("The circuit has too many lines");
        int resistors = 0, leds = 0, diodes = 0, transistors = 0, capacitors = 0, switches = 0,
            supplies = 0, gates = 0, comparators = 0, relays = 0;
        String gatePackage = null, comparatorPackage = null;
        for (int number = 1; number <= lines.length; number++) {
            String line = lines[number - 1].trim();
            if (line.length() == 0) continue;
            String[] field = line.split("[ \t]+");
            String code = field[0];
            if ("$".equals(code) || "o".equals(code) || "h".equals(code) || "38".equals(code) ||
                    "%".equals(code) || "?".equals(code) || "&".equals(code) || "B".equals(code)) {
                note(number, "Simulator view setting");
                continue;
            }
            if ("34".equals(code) || "32".equals(code) || ".".equals(code) || "!".equals(code)) {
                if (changesStockModel(field))
                    unsupported(number, "Model definition",
                        "This file changes a stock diode, LED or transistor model");
                else note(number, "Model definition");
                continue;
            }
            ImportSupport.Entry entry = ImportSupport.of(code);
            if (entry != null && entry.use == ImportSupport.Use.LEFT_OFF) {
                note(number, entry.name + " (not fitted)"); continue;
            }
            if (field.length < 6 || !integers(field, 1, 5)) {
                unsupported(number, "Line " + number, "This line is not a circuit element");
                continue;
            }
            String first = Integer.parseInt(field[1]) + "," + Integer.parseInt(field[2]);
            String second = Integer.parseInt(field[3]) + "," + Integer.parseInt(field[4]);
            if ("w".equals(code) || "370".equals(code)) {
                // An ammeter has no resistance, so electrically it is a piece of wire.
                elements.add(new Element(number, Kind.WIRE, "",
                    "w".equals(code) ? "Wire" : "Ammeter (read as a wire)", 0, false, "", first,
                    second));
            } else if ("g".equals(code)) {
                elements.add(new Element(number, Kind.GROUND, "", "Ground", 0, false, "", first));
            } else if ("r".equals(code)) {
                String id = "R" + ++resistors;
                double ohms = number(field, 6);
                elements.add(new Element(number, Kind.RESISTOR, id, "Resistor", ohms, false,
                    stocked(ohms) ? "" : "Only standard E12 values from 10 ohm to 1 Mohm can be fitted",
                    first, second));
            } else if ("162".equals(code)) {
                String id = "LED" + ++leds;
                Element element = new Element(number, Kind.LED, id, "LED", 0, false,
                    ledProblem(field), first, second);
                int color = (((int) number(field, 5)) & (DiodeElm.FLAG_MODEL | DiodeElm.FLAG_FWDROP))
                    != 0 ? 7 : 6;
                if (number(field, color + 1) > 0 || number(field, color + 2) > 0 ||
                        number(field, color) == 0)
                    element.note = "The drawn color is not kept: the board fits a red LED";
                elements.add(element);
            } else if ("d".equals(code)) {
                String id = "D" + ++diodes;
                elements.add(new Element(number, Kind.DIODE, id, "Diode", 0, false,
                    diodeProblem(field), first, second));
            } else if ("t".equals(code)) {
                String id = "Q" + ++transistors;
                String problem = transistorProblem(field);
                int[][] legs = problem.length() == 0 ? transistorLegs(field) : null;
                elements.add(new Element(number, Kind.TRANSISTOR, id, "NPN transistor", 0, false,
                    problem, first, legs == null ? second : legs[0][0] + "," + legs[0][1],
                    legs == null ? second : legs[1][0] + "," + legs[1][1]));
            } else if ("c".equals(code) || "209".equals(code)) {
                String id = "C" + ++capacitors;
                boolean polarized = "209".equals(code);
                double farads = number(field, 6);
                // CircuitJS gives a new capacitor a millivolt to start oscillators.
                double initial = number(field, 8);
                Element element = new Element(number, Kind.CAPACITOR, id,
                    polarized ? "Electrolytic capacitor" : "Capacitor", farads, false,
                    !stockedCapacitor(farads, polarized) ? polarized ?
                        "Only 1, 33 and 220 uF electrolytic capacitors can be fitted" :
                        "Only 10 nF, 100 nF and 1 uF capacitors can be fitted" :
                    Math.abs(initial) > .01 ?
                        "A capacitor cannot be given a starting voltage; the board starts it empty" :
                        "", first, second);
                element.polarized = polarized;
                element.note = "Starts with no charge";
                elements.add(element);
            } else if ("151".equals(code)) {
                // Two gates share one package; whichever kind of chip comes first is U1.
                if (gatePackage == null) gatePackage = comparatorPackage == null ? "U1" : "U2";
                String id = gatePackage + (char) ('A' + gates++);
                double high = field.length > 8 ? number(field, 8) : 5;
                String problem = gateProblem(field, high);
                int[][] inputs = problem.length() == 0 ? gateInputs(field) : null;
                Element element = new Element(number, Kind.NAND, id, "NAND gate", high, false,
                    problem, inputs == null ? first : at(inputs[0]),
                    inputs == null ? first : at(inputs[1]), second);
                element.note = "One gate of a two-gate chip powered from your supply";
                elements.add(element);
            } else if ("401".equals(code)) {
                if (comparatorPackage == null) comparatorPackage = gatePackage == null ? "U1" : "U2";
                String id = comparatorPackage + (char) ('A' + comparators++);
                String problem = comparatorProblem(field);
                int[][] inputs = problem.length() == 0 ? comparatorInputs(field) : null;
                // The minus input first, then the plus input, then the output.
                Element element = new Element(number, Kind.COMPARATOR, id, "Comparator", 0, false,
                    problem, inputs == null ? first : at(inputs[0]),
                    inputs == null ? first : at(inputs[1]), second);
                element.note = "One half of an open-collector chip powered from your supply";
                elements.add(element);
            } else if ("178".equals(code)) {
                String id = "K" + ++relays;
                String problem = relayProblem(field);
                String[] terminals = { first, first, first, second, second };
                double coil = 0;
                if (problem.length() == 0) {
                    int[][] posts = relayPosts(field);
                    for (int i = 0; i < terminals.length; i++) terminals[i] = at(posts[i]);
                    coil = number(field, 12) == 125 ? 5 : 12;
                }
                // Common, normally closed, normally open, then the two ends of the coil.
                Element element = new Element(number, Kind.RELAY, id, "Relay", coil, false, problem,
                    terminals);
                element.note = "Fitted as the stock relay: its pull-in current and contacts " +
                    "replace the drawn ones";
                elements.add(element);
            } else if ("s".equals(code)) {
                String id = "S" + ++switches;
                String position = field.length > 6 ? field[6] : "";
                boolean momentary = field.length > 7 && "true".equals(field[7]);
                boolean known = "0".equals(position) || "1".equals(position) ||
                    "true".equals(position) || "false".equals(position);
                Element element = new Element(number, Kind.SWITCH, id,
                    momentary ? "Push button" : "Switch", 0,
                    "0".equals(position) || "false".equals(position),
                    known ? "" : "This switch setting is not understood", first, second);
                element.momentary = momentary;
                elements.add(element);
            } else if ("v".equals(code) || "R".equals(code)) {
                supplies++;
                boolean rail = "R".equals(code);
                double waveform = number(field, 6), volts = number(field, 8), bias = number(field, 9);
                if (!Double.isNaN(bias)) volts += bias;
                double size = Math.abs(volts);
                String problem = waveform != 0 ? "Only a steady DC source can be the board's supply" :
                    !(size >= 1 && size <= 24) ? "The supply must be between 1 V and 24 V" : "";
                // The first post of a two-terminal source is its negative end.
                if (rail) elements.add(new Element(number, Kind.RAIL, "V" + supplies, "Supply rail", volts,
                    false, problem, first));
                else elements.add(new Element(number, Kind.SUPPLY, "V" + supplies, "Voltage source", size,
                    false, problem, volts < 0 ? second : first, volts < 0 ? first : second));
            } else {
                String name = entry != null ? entry.name :
                    "Element " + (code.length() > 8 ? code.substring(0, 8) : code);
                unsupported(number, name, name + " is not supported yet");
            }
        }
        if (elements.isEmpty()) problems.add("No circuit elements were found");
        for (Element element : elements)
            if (element.problem.length() > 0)
                problems.add("Line " + element.line + " (" + (element.id.length() > 0 ? element.id :
                    element.name) + "): " + element.problem);
    }

    private void note(int line, String name) {
        elements.add(new Element(line, Kind.NOTE, "", name, 0, false, ""));
    }

    private void unsupported(int line, String name, String problem) {
        elements.add(new Element(line, Kind.OTHER, "", name, 0, false, problem));
    }

    /** A file that redefines a model the board stocks would not behave as its board would. */
    private static boolean changesStockModel(String[] field) {
        if (field.length < 4) return false;
        if ("32".equals(field[0]))
            return "default".equals(field[1]) && !close(number(field, 3), 1e-13);
        if (!"34".equals(field[0]) || field.length < 7) return false;
        double[] stock = "default".equals(field[1]) ?
            new double[] { 1.7143528192808883e-7, 0, 2, 0 } :
            "default-led".equals(field[1]) ? new double[] { 93.2e-12, .042, 3.73, 0 } : null;
        if (stock == null) return false;
        for (int i = 0; i < stock.length; i++)
            if (!close(number(field, 3 + i), stock[i])) return true;
        return false;
    }

    private static boolean close(double value, double stock) {
        return Math.abs(value - stock) <= Math.abs(stock) * 1e-6;
    }

    /** The board stocks one LED: the red one CircuitJS calls default-led. */
    private static String ledProblem(String[] field) {
        double flags = number(field, 5);
        boolean named = !Double.isNaN(flags) && (((int) flags) & DiodeElm.FLAG_MODEL) != 0;
        if (named) return field.length > 6 && "default-led".equals(field[6]) ? "" :
            "Only the default LED model can be fitted";
        return (((int) flags) & DiodeElm.FLAG_FWDROP) != 0 ? "Only the default LED model can be fitted" : "";
    }

    /** The board stocks one silicon diode: the one CircuitJS calls default. */
    private static String diodeProblem(String[] field) {
        String only = "Only the default silicon diode model can be fitted";
        double flags = number(field, 5);
        if (Double.isNaN(flags)) return "This diode line is not understood";
        if ((((int) flags) & DiodeElm.FLAG_MODEL) != 0)
            return field.length > 6 && "default".equals(field[6]) ? "" : only;
        if ((((int) flags) & DiodeElm.FLAG_FWDROP) != 0)
            return Math.abs(number(field, 6) - .805904783) < 1e-6 ? "" : only;
        return "";
    }

    /** The board stocks one transistor: CircuitJS's default NPN with a gain of 100. */
    private static String transistorProblem(String[] field) {
        double type = number(field, 6);
        if (type == -1) return "PNP transistors are not supported yet";
        if (type != 1 || Double.isNaN(number(field, 5))) return "This transistor line is not understood";
        if (field.length > 9 && number(field, 9) != 100)
            return "Only a transistor with a gain of 100 can be fitted";
        if (field.length > 10 && !"default".equals(field[10]))
            return "Only the default transistor model can be fitted";
        if (field[1].equals(field[3]) && field[2].equals(field[4])) return "This transistor has no length";
        return "";
    }

    /** Where CircuitJS puts an NPN's collector and emitter posts, from the line's two ends. */
    private static int[][] transistorLegs(String[] field) {
        int x = Integer.parseInt(field[1]), y = Integer.parseInt(field[2]);
        int x2 = Integer.parseInt(field[3]), y2 = Integer.parseInt(field[4]);
        int dx = x2 - x, dy = y2 - y;
        int side = Integer.signum(dy == 0 ? dx : dy);
        // Flag 1 swaps the collector and emitter.
        if ((((int) number(field, 5)) & 1) != 0) side = -side;
        double across = 16 * side / Math.sqrt((double) dx * dx + (double) dy * dy);
        double gx = dy, gy = -dx;
        return new int[][] {
            { (int) Math.floor(x2 + across * gx + .48), (int) Math.floor(y2 + across * gy + .48) },
            { (int) Math.floor(x2 - across * gx + .48), (int) Math.floor(y2 - across * gy + .48) } };
    }

    /** The board stocks single-pole relays with a 125 ohm (5 V) or a 720 ohm (12 V) coil. */
    private static String relayProblem(String[] field) {
        if (field.length < 13 || Double.isNaN(number(field, 5))) return "This relay line is not understood";
        if (number(field, 6) != 1) return "Only a single-pole relay can be fitted";
        double coil = number(field, 12);
        if (coil != 125 && coil != 720)
            return "Only a 5 V relay (125 ohm coil) or a 12 V relay (720 ohm coil) can be fitted; " +
                "set the coil resistance";
        return flat(field) ? "" : "A relay must be drawn level or upright";
    }

    /** Where CircuitJS puts a single-pole relay's five posts, in its own order. */
    private static int[][] relayPosts(String[] field) {
        int dx = Integer.parseInt(field[3]) - Integer.parseInt(field[1]);
        int dy = Integer.parseInt(field[4]) - Integer.parseInt(field[2]);
        int open = -16 * Integer.signum(dy == 0 ? dx : dy);
        // Flag 1 moves the coil to the far end.
        int coilEnd = (((int) number(field, 5)) & 1) != 0 ? 1 : 0;
        return new int[][] { point(field, 0, 0), point(field, 1, -open), point(field, 1, open),
            point(field, coilEnd, open * 2), point(field, coilEnd, open * 3) };
    }

    /** The chip stocks plain two-input NAND gates. */
    private static String gateProblem(String[] field, double high) {
        double flags = number(field, 5);
        if (Double.isNaN(flags) || Double.isNaN(high) || field.length < 7)
            return "This gate line is not understood";
        if (number(field, 6) != 2) return "Only two-input NAND gates can be fitted";
        if ((((int) flags) & 2) != 0) return "Schmitt-trigger gates are not supported yet";
        return flat(field) ? "" : "A gate must be drawn level or upright";
    }

    private static String comparatorProblem(String[] field) {
        if (Double.isNaN(number(field, 5))) return "This comparator line is not understood";
        return flat(field) ? "" : "A comparator must be drawn level or upright";
    }

    /** One end to the other runs along the grid, and the two ends differ. */
    private static boolean flat(String[] field) {
        return field[1].equals(field[3]) != field[2].equals(field[4]);
    }

    /** Where CircuitJS puts a two-input gate's input posts. */
    private static int[][] gateInputs(String[] field) {
        int hs = (((int) number(field, 5)) & 1) != 0 ? 8 : 16;
        return new int[][] { beside(field, -hs), beside(field, hs) };
    }

    /** Where CircuitJS puts a comparator's minus and plus posts. */
    private static int[][] comparatorInputs(String[] field) {
        int dx = Integer.parseInt(field[3]) - Integer.parseInt(field[1]);
        int dy = Integer.parseInt(field[4]) - Integer.parseInt(field[2]);
        int hs = ((((int) number(field, 5)) & 2) != 0 ? 8 : 16) * Integer.signum(dy == 0 ? dx : dy);
        return new int[][] { beside(field, hs), beside(field, -hs) };
    }

    /** A point that far to one side of the element's first end. */
    private static int[] beside(String[] field, int across) { return point(field, 0, across); }

    /** A point that far to one side of the element's first end, or of its second. */
    private static int[] point(String[] field, int end, int across) {
        int x = Integer.parseInt(field[1]), y = Integer.parseInt(field[2]);
        int dx = Integer.parseInt(field[3]) - x, dy = Integer.parseInt(field[4]) - y;
        double g = across / Math.sqrt((double) dx * dx + (double) dy * dy);
        return new int[] { (int) Math.floor(x + end * dx + g * dy + .48),
            (int) Math.floor(y + end * dy - g * dx + .48) };
    }

    private static String at(int[] point) { return point[0] + "," + point[1]; }

    private static boolean stockedCapacitor(double farads, boolean polarized) {
        for (double value : polarized ? new double[] { 1e-6, 33e-6, 220e-6 } :
                new double[] { 1e-8, 1e-7, 1e-6 })
            if (Math.abs(farads - value) < value * 1e-6) return true;
        return false;
    }

    private static boolean stocked(double ohms) {
        if (!(ohms >= 10 && ohms <= 1000000) || ohms != Math.floor(ohms)) return false;
        double mantissa = ohms;
        while (mantissa >= 100) mantissa /= 10;
        for (int value : new int[] { 10, 12, 15, 18, 22, 27, 33, 39, 47, 56, 68, 82 })
            if (mantissa == value) return true;
        return false;
    }

    private static boolean integers(String[] field, int from, int to) {
        for (int i = from; i <= to; i++) {
            try {
                if (Math.abs(Integer.parseInt(field[i])) > 100000) return false;
            } catch (NumberFormatException invalid) { return false; }
        }
        return true;
    }

    private static double number(String[] field, int index) {
        if (index >= field.length) return Double.NaN;
        try {
            double value = Double.parseDouble(field[index]);
            return Double.isInfinite(value) ? Double.NaN : value;
        } catch (NumberFormatException invalid) { return Double.NaN; }
    }

    /** Joins posts at the same spot or linked by a wire, and every ground symbol together. */
    private void connect() {
        HashMap<String, Integer> points = new HashMap<String, Integer>();
        Vector<Integer> parent = new Vector<Integer>();
        for (Element element : elements)
            for (String post : element.posts)
                if (!points.containsKey(post)) { points.put(post, parent.size()); parent.add(parent.size()); }
        Integer ground = null;
        for (Element element : elements) {
            if (element.kind == Kind.WIRE)
                join(parent, points.get(element.posts[0]), points.get(element.posts[1]));
            if (element.kind == Kind.GROUND) {
                if (ground == null) ground = points.get(element.posts[0]);
                else join(parent, ground, points.get(element.posts[0]));
            }
        }
        HashMap<Integer, Integer> nets = new HashMap<Integer, Integer>();
        for (Element element : elements)
            for (int i = 0; i < element.posts.length; i++) {
                Integer root = root(parent, points.get(element.posts[i]));
                if (!nets.containsKey(root)) nets.put(root, nets.size());
                element.nets[i] = nets.get(root);
            }
        netCount = nets.size();
    }

    private static int root(Vector<Integer> parent, int at) {
        while (parent.get(at) != at) {
            parent.set(at, parent.get(parent.get(at)));
            at = parent.get(at);
        }
        return at;
    }

    private static void join(Vector<Integer> parent, int first, int second) {
        parent.set(root(parent, first), root(parent, second));
    }
}
