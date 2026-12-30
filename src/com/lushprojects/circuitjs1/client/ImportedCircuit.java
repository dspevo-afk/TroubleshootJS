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

    enum Kind { RESISTOR, LED, SWITCH, SUPPLY, RAIL, WIRE, GROUND, NOTE, OTHER }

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
        /** Ohms for a resistor, volts for a source. */
        final double value;
        final boolean closed;
        /** Why the line cannot be used, or empty. */
        final String problem;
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
        case LED: return Disposition.PACKAGE_CHOICE;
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
        String[] lines = source.split("\n");
        if (lines.length > MAX_LINES) throw new IllegalArgumentException("The circuit has too many lines");
        int resistors = 0, leds = 0, switches = 0, supplies = 0;
        for (int number = 1; number <= lines.length; number++) {
            String line = lines[number - 1].trim();
            if (line.length() == 0) continue;
            String[] field = line.split("[ \t]+");
            String code = field[0];
            if ("$".equals(code) || "o".equals(code) || "h".equals(code) || "38".equals(code) ||
                    "%".equals(code) || "?".equals(code) || "&".equals(code)) {
                note(number, "Simulator view setting");
                continue;
            }
            if ("x".equals(code) || "b".equals(code)) { note(number, "Text or box on the schematic"); continue; }
            if ("34".equals(code) || "32".equals(code) || ".".equals(code) || "!".equals(code)) {
                note(number, "Model definition"); continue;
            }
            int posts = "g".equals(code) || "R".equals(code) ? 1 : 2;
            if (field.length < 6 || !integers(field, 1, 5)) {
                unsupported(number, "Line " + number, "This line is not a circuit element");
                continue;
            }
            String first = Integer.parseInt(field[1]) + "," + Integer.parseInt(field[2]);
            String second = Integer.parseInt(field[3]) + "," + Integer.parseInt(field[4]);
            if ("w".equals(code)) {
                elements.add(new Element(number, Kind.WIRE, "", "Wire", 0, false, "", first, second));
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
                elements.add(new Element(number, Kind.LED, id, "LED", 0, false,
                    ledProblem(field), first, second));
            } else if ("s".equals(code)) {
                String id = "S" + ++switches;
                String position = field.length > 6 ? field[6] : "";
                boolean momentary = field.length > 7 && "true".equals(field[7]);
                boolean known = "0".equals(position) || "1".equals(position) ||
                    "true".equals(position) || "false".equals(position);
                elements.add(new Element(number, Kind.SWITCH, id, "Switch", 0,
                    "0".equals(position) || "false".equals(position),
                    !known ? "This switch setting is not understood" : momentary ?
                        "Push buttons that spring back are not supported yet" : "", first, second));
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
            } else unsupported(number, nameOf(code), nameOf(code) + " is not supported yet");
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

    private static String nameOf(String code) {
        if ("c".equals(code) || "209".equals(code)) return "Capacitor";
        if ("l".equals(code)) return "Inductor";
        if ("d".equals(code)) return "Diode";
        if ("z".equals(code)) return "Zener diode";
        if ("t".equals(code)) return "Transistor";
        if ("f".equals(code)) return "MOSFET";
        if ("S".equals(code)) return "Changeover switch";
        if ("i".equals(code)) return "Current source";
        if ("181".equals(code)) return "Lamp";
        if ("174".equals(code)) return "Potentiometer";
        if ("178".equals(code)) return "Relay";
        if ("a".equals(code)) return "Op-amp";
        return "Element " + (code.length() > 8 ? code.substring(0, 8) : code);
    }

    /** The board stocks one LED: the red one CircuitJS calls default-led. */
    private static String ledProblem(String[] field) {
        double flags = number(field, 5);
        boolean named = !Double.isNaN(flags) && (((int) flags) & DiodeElm.FLAG_MODEL) != 0;
        if (named) return field.length > 6 && "default-led".equals(field[6]) ? "" :
            "Only the default LED model can be fitted";
        return (((int) flags) & DiodeElm.FLAG_FWDROP) != 0 ? "Only the default LED model can be fitted" : "";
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
