package com.lushprojects.circuitjs1.client;

import java.util.HashMap;
import java.util.Vector;

/**
 * A read circuit plus what its author says about it: which resistors are loads off the
 * board, and what each output should do in each switch position. Roles that the drawing
 * settles are taken from it; anything it does not settle must be said here, and is never
 * guessed from a measurement.
 */
final class ImportedDesign {
    static final int MAX_RESISTORS = 8, MAX_LEDS = 3, MAX_DIODES = 3, MAX_TRANSISTORS = 2,
        MAX_CAPACITORS = 2, MAX_CHIP_UNITS = 2, MAX_SWITCHES = 2, MAX_LOADS = 2, MAX_OFF_BOARD = 3, MAX_NETS = 16,
        MAX_NET_DEGREE = 9, MAX_RELAYS = 1, MAX_SUPPLIES = 2;
    /** The most board parts an imported circuit has been built and checked with. */
    static final int TESTED_PARTS = 12;

    /**
     * What an output does in one switch position, counted from switching the board on. The two
     * timed ones exist only for circuits with a capacitor.
     */
    enum Expect {
        OFF('0', "off"), ON('1', "on"), DELAYED('d', "on after a moment"),
        BRIEF('b', "on for a moment, then off");

        final char code;
        final String words;
        Expect(char code, String words) { this.code = code; this.words = words; }
    }

    final ImportedCircuit circuit;
    final double volts;
    final Vector<ImportedCircuit.Element> resistors = new Vector<ImportedCircuit.Element>(),
        loads = new Vector<ImportedCircuit.Element>(), leds = new Vector<ImportedCircuit.Element>(),
        switches = new Vector<ImportedCircuit.Element>(), diodes = new Vector<ImportedCircuit.Element>(),
        transistors = new Vector<ImportedCircuit.Element>(),
        capacitors = new Vector<ImportedCircuit.Element>(),
        gates = new Vector<ImportedCircuit.Element>(),
        comparators = new Vector<ImportedCircuit.Element>(),
        relays = new Vector<ImportedCircuit.Element>();
    private final ImportedCircuit.Element supply;
    /** A second source, or null. It is plugged into a connector of its own. */
    final ImportedCircuit.Element secondSupply;
    final double secondVolts;
    /** Whether the second source has a circuit of its own, sharing nothing with the first. */
    final boolean isolated;
    /** Whether each net belongs to an isolated second source, by the circuit's net numbers. */
    private final boolean[] secondSide;
    /** VCC, GND, VCC2, GND2, then N1 upward, indexed by the circuit's net numbers. */
    private final String[] netNames;
    private Expect[][] expected;
    /** With push buttons, which are held at each step from power-up; otherwise null. */
    private int[] sequence;

    private ImportedDesign(ImportedCircuit circuit, String loadIds) {
        this.circuit = circuit;
        if (!circuit.problems().isEmpty()) throw invalid(circuit.problems().get(0));
        Vector<ImportedCircuit.Element> sources = circuit.ofKind(ImportedCircuit.Kind.SUPPLY);
        sources.addAll(circuit.ofKind(ImportedCircuit.Kind.RAIL));
        java.util.Collections.sort(sources, new java.util.Comparator<ImportedCircuit.Element>() {
            public int compare(ImportedCircuit.Element a, ImportedCircuit.Element b) {
                return a.line - b.line;
            }
        });
        if (sources.isEmpty()) throw invalid("Add one DC voltage source to power the board");
        if (sources.size() > MAX_SUPPLIES) throw invalid("An imported board takes at most two DC sources");
        // The first source in the text powers the board; a second one plugs in beside it.
        supply = sources.get(0);
        secondSupply = sources.size() > 1 ? sources.get(1) : null;
        volts = supply.value;
        secondVolts = secondSupply == null ? 0 : secondSupply.value;

        Vector<ImportedCircuit.Element> grounds = circuit.ofKind(ImportedCircuit.Kind.GROUND);
        for (ImportedCircuit.Element source : sources)
            if (source.kind == ImportedCircuit.Kind.RAIL && (grounds.isEmpty() || source.value < 0))
                throw invalid("A supply rail needs a ground symbol and a positive voltage");
        int ground = grounds.isEmpty() ? -1 : grounds.get(0).nets[0];
        int positive = positive(supply), negative = negative(supply, ground);
        if (positive == negative) throw invalid("The supply is shorted");
        if (ground >= 0 && ground != negative &&
                (secondSupply == null || ground != negative(secondSupply, ground)))
            throw invalid("Put the ground symbol on the supply's negative side");
        int secondPositive = secondSupply == null ? -1 : positive(secondSupply);
        int secondNegative = secondSupply == null ? -1 : negative(secondSupply, ground);
        if (secondSupply != null) {
            if (secondPositive == secondNegative) throw invalid("The second supply is shorted");
            if (secondPositive == positive || secondPositive == negative || secondNegative == positive)
                throw invalid("Two sources cannot be connected straight to each other");
        }

        HashMap<String, Boolean> asLoad = new HashMap<String, Boolean>();
        for (String id : loadIds == null ? new String[0] : loadIds.split(",")) {
            if (id.length() == 0) continue;
            ImportedCircuit.Element element = circuit.element(id);
            if (element == null || element.kind != ImportedCircuit.Kind.RESISTOR)
                throw invalid("Only a resistor can be marked as an outside load");
            asLoad.put(id, Boolean.TRUE);
        }
        for (ImportedCircuit.Element element : circuit.ofKind(ImportedCircuit.Kind.RESISTOR))
            (asLoad.containsKey(element.id) ? loads : resistors).add(element);
        leds.addAll(circuit.ofKind(ImportedCircuit.Kind.LED));
        switches.addAll(circuit.ofKind(ImportedCircuit.Kind.SWITCH));
        diodes.addAll(circuit.ofKind(ImportedCircuit.Kind.DIODE));
        transistors.addAll(circuit.ofKind(ImportedCircuit.Kind.TRANSISTOR));
        capacitors.addAll(circuit.ofKind(ImportedCircuit.Kind.CAPACITOR));
        gates.addAll(circuit.ofKind(ImportedCircuit.Kind.NAND));
        comparators.addAll(circuit.ofKind(ImportedCircuit.Kind.COMPARATOR));
        relays.addAll(circuit.ofKind(ImportedCircuit.Kind.RELAY));
        limit(relays.size(), MAX_RELAYS, "relay");
        // Timing a relay needs more readings than one board can be checked with.
        if (!relays.isEmpty() && !capacitors.isEmpty())
            throw invalid("A relay and a capacitor together are not supported yet");
        if (secondSupply != null && hasChip())
            throw invalid("A chip and a second source together are not supported yet");
        if (!gates.isEmpty() && !comparators.isEmpty())
            throw invalid("An imported board takes one chip: NAND gates or comparators, not both");
        limit(gates.size(), MAX_CHIP_UNITS, "NAND gates");
        limit(comparators.size(), MAX_CHIP_UNITS, "comparators");
        checkChipSupply();
        sequence = sequence();
        limit(resistors.size(), MAX_RESISTORS, "resistors on the board");
        limit(leds.size(), MAX_LEDS, "LEDs");
        limit(diodes.size(), MAX_DIODES, "diodes");
        limit(transistors.size(), MAX_TRANSISTORS, "transistors");
        limit(capacitors.size(), MAX_CAPACITORS, "capacitors");
        limit(switches.size(), MAX_SWITCHES, "switches");
        limit(loads.size(), MAX_LOADS, "outside loads");
        limit(switches.size() + loads.size(), MAX_OFF_BOARD, "switches and outside loads together");
        if (leds.isEmpty() && loads.isEmpty())
            throw invalid("The circuit has no output: add an LED, or mark a resistor as an outside load");
        if (boardParts().isEmpty()) throw invalid("The board would have no parts to fail");

        netNames = new String[circuit.netCount()];
        int[] degree = new int[circuit.netCount()];
        degree[positive]++; degree[negative]++;
        if (secondSupply != null) { degree[secondPositive]++; degree[secondNegative]++; }
        // The chip's supply pins, which CircuitJS does not draw, join the board's supply.
        if (hasChip()) { degree[positive]++; degree[negative]++; }
        Vector<ImportedCircuit.Element> parts = new Vector<ImportedCircuit.Element>();
        parts.addAll(switches); parts.addAll(loads); parts.addAll(boardParts());
        for (ImportedCircuit.Element part : parts) {
            if (part.kind == ImportedCircuit.Kind.RELAY) {
                if (part.nets[3] == part.nets[4]) throw invalid(part.id + "'s coil is shorted by a wire");
                if (part.nets[0] == part.nets[1] || part.nets[0] == part.nets[2])
                    throw invalid(part.id + "'s contacts are shorted by a wire");
                for (int net : part.nets) degree[net]++;
                continue;
            }
            boolean joined = true;
            for (int net : part.nets) {
                joined &= net == part.nets[0];
                degree[net]++;
            }
            if (joined) throw invalid(part.id + " is shorted by a wire");
        }
        netNames[positive] = "VCC";
        netNames[negative] = "GND";

        // Which nets are joined through anything that could carry current. A relay's coil and its
        // contacts are not joined to each other.
        int[] group = new int[circuit.netCount()];
        for (int net = 0; net < group.length; net++) group[net] = net;
        join(group, positive, negative);
        if (secondSupply != null) join(group, secondPositive, secondNegative);
        for (ImportedCircuit.Element part : parts)
            if (part.kind == ImportedCircuit.Kind.RELAY) {
                join(group, part.nets[0], part.nets[1]);
                join(group, part.nets[0], part.nets[2]);
                join(group, part.nets[3], part.nets[4]);
            } else for (int net : part.nets) join(group, part.nets[0], net);
        isolated = secondSupply != null && secondNegative != negative;
        if (isolated && (root(group, secondNegative) == root(group, negative)))
            throw invalid("Give the second source the same ground as the first, or keep its circuit " +
                "completely separate");
        secondSide = new boolean[circuit.netCount()];
        for (int net = 0; net < group.length; net++) {
            secondSide[net] = isolated && root(group, net) == root(group, secondNegative);
            if (degree[net] > 0 && !secondSide[net] && root(group, net) != root(group, negative))
                throw invalid("Part of the circuit is not connected to a supply");
        }
        if (secondSupply != null) {
            netNames[secondPositive] = "VCC2";
            if (isolated) netNames[secondNegative] = "GND2";
        }

        int next = 1;
        for (ImportedCircuit.Element part : parts)
            for (int net : part.nets)
                if (netNames[net] == null) netNames[net] = "N" + next++;
        for (int net = 0; net < degree.length; net++) {
            if (degree[net] == 1 && !unusedContact(net)) throw invalid(net == positive ||
                net == negative || net == secondPositive || net == secondNegative ?
                "A supply is not connected to anything" : "Something in the circuit has a loose end");
            if (degree[net] > MAX_NET_DEGREE) throw invalid("Too many parts meet at one point");
        }
        if (next + 1 > MAX_NETS) throw invalid("The circuit has too many separate connections");
        for (ImportedCircuit.Element relay : relays) requireCoilDiode(relay);
    }

    private static int positive(ImportedCircuit.Element source) {
        return source.kind == ImportedCircuit.Kind.RAIL ? source.nets[0] : source.nets[1];
    }

    private static int negative(ImportedCircuit.Element source, int ground) {
        return source.kind == ImportedCircuit.Kind.RAIL ? ground : source.nets[0];
    }

    private static int root(int[] group, int net) {
        while (group[net] != net) net = group[net] = group[group[net]];
        return net;
    }

    private static void join(int[] group, int first, int second) {
        group[root(group, first)] = root(group, second);
    }

    /** A relay contact with nothing on it, which is ordinary. */
    private boolean unusedContact(int net) {
        for (ImportedCircuit.Element relay : relays)
            if (relay.nets[1] == net || relay.nets[2] == net) return true;
        return false;
    }

    /** A coil switched off with nowhere for its current to go is not something a board survives. */
    private void requireCoilDiode(ImportedCircuit.Element relay) {
        for (ImportedCircuit.Element diode : diodes)
            if (diode.nets[0] == relay.nets[3] && diode.nets[1] == relay.nets[4] ||
                    diode.nets[0] == relay.nets[4] && diode.nets[1] == relay.nets[3]) return;
        throw invalid("Add a diode across " + relay.id + "'s coil to absorb its switch-off pulse");
    }

    /** The voltage of the source that powers an output. */
    double supplyVolts(ImportedCircuit.Element output) {
        return secondSide[output.nets[0]] ? secondVolts : volts;
    }

    /** Whether a net belongs to the isolated second source's circuit. */
    boolean onSecondSide(String net) {
        for (int i = 0; i < netNames.length; i++)
            if (net.equals(netNames[i])) return secondSide[i];
        return false;
    }

    /** The connector the second source plugs into, after the switches and loads. */
    String secondConnector() { return "J" + (2 + switches.size() + loads.size()); }

    /** The pad a voltage reading on this net is taken against. */
    String referencePad(String net) { return onSecondSide(net) ? secondConnector() + ".2" : "J1.2"; }

    /**
     * Each button is held and let go in turn. With two, the first is then used again, so whatever
     * the second one stopped is seen to start afresh.
     */
    private int[] sequence() {
        int buttons = 0;
        for (ImportedCircuit.Element element : switches) if (element.momentary) buttons++;
        if (buttons == 0) return null;
        if (buttons != switches.size())
            throw invalid("Push buttons and switches together are not supported yet");
        if (timed()) throw invalid("Push buttons and capacitors together are not supported yet");
        if (hasChip()) throw invalid("Push buttons and a chip together are not supported yet");
        if (buttons > MAX_SWITCHES) return new int[] { 0 };
        return buttons == 1 ? new int[] { 0, 1, 0 } : new int[] { 0, 1, 0, 2, 0, 1, 0 };
    }

    /** Whether outputs are declared step by step rather than for each switch position. */
    boolean sequenced() { return sequence != null; }

    static ImportedDesign of(ImportedCircuit circuit, String loadIds) {
        return new ImportedDesign(circuit, loadIds);
    }

    /** The serviceable parts, in the order the board numbers them. */
    Vector<ImportedCircuit.Element> boardParts() {
        Vector<ImportedCircuit.Element> result = new Vector<ImportedCircuit.Element>(resistors);
        result.addAll(leds); result.addAll(diodes); result.addAll(transistors); result.addAll(capacitors);
        result.addAll(relays); result.addAll(chipUnits());
        return result;
    }

    private void checkChipSupply() {
        for (ImportedCircuit.Element gate : gates) {
            if (Math.abs(gate.value - volts) > .05)
                throw invalid(gate.id + " is set for " + gate.value + " V logic but the supply is " +
                    volts + " V; set the gate's High Voltage to the supply voltage");
        }
        if (!gates.isEmpty() && (volts < chipKind().minimumSupply || volts > chipKind().maximumSupply))
            throw invalid("The NAND gate chip needs a supply between 2 V and 6 V");
        if (!comparators.isEmpty() && volts < chipKind().minimumSupply)
            throw invalid("The comparator chip needs a supply of at least 2 V");
    }

    boolean hasChip() { return !gates.isEmpty() || !comparators.isEmpty(); }

    /** The gates or comparators, in unit order: the two halves of the one chip. */
    Vector<ImportedCircuit.Element> chipUnits() { return gates.isEmpty() ? comparators : gates; }

    PoweredChipSpecification chipSpecification() {
        return gates.isEmpty() ? PoweredChipSpecification.LM393 : PoweredChipSpecification.HC2G00;
    }

    PoweredDualChipElm.Kind chipKind() {
        return gates.isEmpty() ? PoweredDualChipElm.Kind.LM393_COMPARATOR :
            PoweredDualChipElm.Kind.HC2G00_NAND;
    }

    /** Which package pin each of a unit's posts is: its two inputs, then its output. */
    int[] unitPins(int unit) {
        if (!gates.isEmpty()) return unit == 0 ? new int[] { 0, 1, 6 } : new int[] { 4, 5, 2 };
        return unit == 0 ? new int[] { 1, 2, 0 } : new int[] { 5, 4, 6 };
    }

    /**
     * The net on each pin of the chip. An unused half has its inputs tied to ground, and its
     * output is left on a pad of its own.
     */
    String[] chipNets() {
        String[] result = new String[chipKind().pinCount];
        result[chipKind().vccPin] = "VCC";
        result[chipKind().gndPin] = "GND";
        Vector<ImportedCircuit.Element> units = chipUnits();
        for (int unit = 0; unit < MAX_CHIP_UNITS; unit++) {
            int[] pins = unitPins(unit);
            for (int post = 0; post < 3; post++)
                result[pins[post]] = unit < units.size() ? net(units.get(unit), post) :
                    post < 2 ? "GND" : UNUSED_NET;
        }
        return result;
    }

    static final String UNUSED_NET = "NC1";

    /** A circuit with a capacitor is watched from switch-on, not only once it has settled. */
    boolean timed() { return !capacitors.isEmpty(); }

    /** A capacitor or a relay coil takes time to answer a switch, so time has to be run. */
    boolean dynamic() { return timed() || !relays.isEmpty(); }

    private static void limit(int count, int most, String what) {
        if (count > most) throw invalid("An imported board takes at most " + most + " " + what);
    }

    private static IllegalArgumentException invalid(String message) {
        return new IllegalArgumentException(message);
    }

    String net(ImportedCircuit.Element element, int post) { return netNames[element.nets[post]]; }

    /** Every net but the board's own VCC and GND: a second source's, then the signal nets. */
    Vector<String> innerNets() {
        Vector<String> result = new Vector<String>();
        if (secondSupply != null) result.add("VCC2");
        if (isolated) result.add("GND2");
        for (int i = 1; ; i++) {
            boolean found = false;
            for (String name : netNames)
                if (("N" + i).equals(name)) found = true;
            if (!found) return result;
            result.add("N" + i);
        }
    }

    /** LEDs first, then outside loads. */
    Vector<ImportedCircuit.Element> outputs() {
        Vector<ImportedCircuit.Element> result = new Vector<ImportedCircuit.Element>(leds);
        result.addAll(loads);
        return result;
    }

    /** How many situations are declared: switch positions, or steps of the button sequence. */
    int stateCount() { return sequence != null ? sequence.length : 1 << switches.size(); }

    /**
     * State 0 is the circuit as drawn. For switches each bit of the state flips one; for buttons
     * the state is a step, and says which of them is held.
     */
    boolean closed(int state, int index) {
        int flipped = sequence != null ? sequence[state] : state;
        return switches.get(index).closed ^ (((flipped >> index) & 1) != 0);
    }

    /** How a situation is introduced to the player, as the start of a sentence. */
    String when(int state) {
        if (switches.isEmpty()) return "When powered";
        if (sequence == null) return "With " + stateLabel(state);
        if (state == 0) return "At first";
        String again = state > 2 * switches.size() ? " again" : "";
        int held = sequence[state] != 0 ? sequence[state] : sequence[state - 1];
        String id = switches.get(held == 1 ? 0 : 1).id;
        return sequence[state] != 0 ? "While " + id + " is held" + again :
            "After " + id + " is released" + again;
    }

    String stateLabel(int state) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < switches.size(); i++)
            result.append(i == 0 ? "" : ", ").append(switches.get(i).id)
                .append(closed(state, i) ? " closed" : " open");
        return result.toString();
    }

    /** The connector an off-board switch or load plugs into. J1 is the supply. */
    String connector(ImportedCircuit.Element element) {
        if (element == secondSupply) return secondConnector();
        int at = switches.indexOf(element);
        if (at >= 0) return "J" + (2 + at);
        at = loads.indexOf(element);
        if (at < 0) throw invalid("Not an off-board part: " + element.id);
        return "J" + (2 + switches.size() + at);
    }

    /** How the player is told about an output. */
    String outputName(ImportedCircuit.Element output) {
        return output.kind == ImportedCircuit.Kind.LED ? output.id : "the load on " + connector(output);
    }

    /** One group of codes for each state, groups separated by slashes, outputs in order. */
    void expect(String text) {
        String[] states = text == null ? new String[0] : text.split("/", -1);
        int outputs = outputs().size();
        if (states.length != stateCount())
            throw invalid("Say what every output should do in every switch position");
        Expect[][] result = new Expect[stateCount()][outputs];
        boolean anything = false;
        for (int state = 0; state < states.length; state++) {
            if (states[state].length() != outputs)
                throw invalid("Say what every output should do in every switch position");
            for (int output = 0; output < outputs; output++) {
                char code = states[state].charAt(output);
                for (Expect expect : Expect.values())
                    if (expect.code == code) result[state][output] = expect;
                if (result[state][output] == null)
                    throw invalid("Say for each output whether it is on or off");
                if (!timed() && code != '0' && code != '1')
                    throw invalid("Only a circuit with a capacitor can switch after a moment");
                anything |= result[state][output] != Expect.OFF;
            }
        }
        if (!anything) throw invalid("At least one output must come on somewhere");
        expected = result;
    }

    Expect expected(int state, int output) {
        if (expected == null) throw new IllegalStateException("The expected behavior was not declared");
        return expected[state][output];
    }

    String source() { return circuit.source(); }

    /** The resistors marked as outside loads, as of() reads them. */
    String loadList() {
        StringBuilder text = new StringBuilder();
        for (ImportedCircuit.Element load : loads)
            text.append(text.length() > 0 ? "," : "").append(load.id);
        return text.toString();
    }

    /** The declared behavior, as expect() reads it. */
    String expectation() {
        StringBuilder text = new StringBuilder();
        for (int state = 0; state < stateCount(); state++) {
            if (state > 0) text.append('/');
            for (int output = 0; output < outputs().size(); output++)
                text.append(expected(state, output).code);
        }
        return text.toString();
    }

    /** Names this source text and these declarations, so nothing is reused across designs. */
    String identity() {
        StringBuilder text = new StringBuilder(circuit.source()).append("|loads=");
        for (ImportedCircuit.Element load : loads) text.append(load.id).append(',');
        text.append("|expect=");
        for (int state = 0; state < stateCount(); state++)
            for (int output = 0; output < outputs().size(); output++)
                text.append(expected(state, output).code);
        long hash = 0xcbf29ce484222325L;
        for (int i = 0; i < text.length(); i++) hash = (hash ^ text.charAt(i)) * 0x100000001b3L;
        return "imported-circuit@1;chars=" + text.length() + ";fnv1a=" + Long.toHexString(hash);
    }
}
