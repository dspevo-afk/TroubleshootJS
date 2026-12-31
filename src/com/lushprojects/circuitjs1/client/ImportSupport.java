package com.lushprojects.circuitjs1.client;

/**
 * What the importer does with every kind of element CircuitJS can write. The importer names
 * refusals from this table, and the published support list is generated from it, so the two
 * cannot drift apart.
 */
final class ImportSupport {
    enum Use {
        BOARD("Fitted on the board"),
        OUTSIDE("Wired to the board from outside"),
        COPPER("Becomes copper"),
        LEFT_OFF("Left off; it carries no current"),
        REFUSED("Refused");

        final String words;
        Use(String words) { this.words = words; }
    }

    static final class Entry {
        final String code, name, condition;
        final Use use;
        private Entry(String code, String name, Use use, String condition) {
            this.code = code; this.name = name; this.use = use; this.condition = condition;
        }
    }

    private static final Entry[] ENTRIES = {
        board("r", "Resistor", "Standard E12 value, 10 ohm to 1 Mohm; may be marked as an outside load"),
        board("c", "Capacitor", "10 nF, 100 nF or 1 uF, with no starting voltage"),
        board("209", "Electrolytic capacitor", "1, 33 or 220 uF, with no starting voltage; rated 16 V, more for a higher supply"),
        board("d", "Diode", "The default silicon diode model"),
        board("162", "LED", "The default LED model; fitted as a red LED"),
        board("t", "Transistor", "NPN, default model, gain 100"),
        board("178", "Relay", "One pole, 125 or 720 ohm coil, diode across it; fitted as the stock relay"),
        board("151", "NAND gate", "Two inputs, no Schmitt trigger; two gates share one chip on your supply"),
        board("401", "Comparator", "Two share one open-collector chip on your supply"),
        new Entry("s", "Switch or push button", Use.OUTSIDE, "Up to two"),
        new Entry("v", "Voltage source", Use.OUTSIDE, "Steady DC, 1 V to 24 V; up to two"),
        new Entry("R", "Supply rail", Use.OUTSIDE, "Positive steady DC, with a ground symbol"),
        new Entry("w", "Wire", Use.COPPER, ""),
        new Entry("g", "Ground", Use.COPPER, "On a supply's negative side"),
        new Entry("370", "Ammeter", Use.COPPER, "Read as a plain connection"),
        leftOff("x", "Text"), leftOff("b", "Box"), leftOff("p", "Voltage probe"),
        leftOff("O", "Output probe"), leftOff("368", "Test point"), leftOff("403", "Scope on the schematic"),
        refused("A", "Antenna"), refused("I", "Inverter"), refused("L", "Logic input"),
        refused("M", "Logic output"), refused("S", "Changeover switch"), refused("T", "Transformer"),
        refused("a", "Op-amp"), refused("f", "MOSFET"), refused("i", "Current source"),
        refused("j", "JFET"), refused("l", "Inductor"), refused("m", "Memristor"),
        refused("n", "Noise source"), refused("z", "Zener diode"), refused("150", "AND gate"),
        refused("152", "OR gate"), refused("153", "NOR gate"), refused("154", "XOR gate"),
        refused("155", "D flip-flop"), refused("156", "JK flip-flop"),
        refused("157", "Seven-segment display"), refused("158", "VCO"), refused("159", "Analog switch"),
        refused("160", "Analog changeover switch"), refused("161", "Phase comparator"),
        refused("163", "Ring counter"), refused("164", "Counter"), refused("165", "555 timer"),
        refused("166", "Digital-to-analog converter"), refused("167", "Analog-to-digital converter"),
        refused("168", "Latch"), refused("169", "Tapped transformer"), refused("170", "Sweep generator"),
        refused("171", "Transmission line"), refused("172", "Variable supply rail"),
        refused("173", "Triode"), refused("174", "Potentiometer"), refused("175", "Tunnel diode"),
        refused("176", "Varactor"), refused("177", "Thyristor"), refused("179", "Current conveyor"),
        refused("180", "Tri-state buffer"), refused("181", "Lamp"), refused("182", "Schmitt buffer"),
        refused("183", "Schmitt inverter"), refused("184", "Multiplexer"),
        refused("185", "Demultiplexer"), refused("186", "Parallel-in shift register"),
        refused("187", "Spark gap"), refused("188", "Sequence generator"),
        refused("189", "Serial-in shift register"), refused("193", "T flip-flop"),
        refused("194", "Monostable"), refused("195", "Half adder"), refused("196", "Full adder"),
        refused("197", "Seven-segment decoder"), refused("200", "AM source"),
        refused("201", "FM source"), refused("203", "Diac"), refused("206", "Triac"),
        refused("207", "Labelled node"), refused("208", "Custom logic"), refused("210", "Data recorder"),
        refused("211", "Audio output"), refused("212", "Voltage-controlled voltage source"),
        refused("213", "Voltage-controlled current source"),
        refused("214", "Current-controlled voltage source"),
        refused("215", "Current-controlled current source"), refused("216", "Ohm meter"),
        refused("350", "Thermistor"), refused("374", "Light-dependent resistor"),
        refused("400", "Darlington pair"), refused("402", "Transconductance amplifier"),
        refused("404", "Fuse"), refused("405", "LED array"), refused("406", "Custom transformer"),
        refused("407", "Optocoupler"), refused("408", "Stop trigger"), refused("409", "Real op-amp"),
        refused("410", "Subcircuit"), refused("411", "Audio input"), refused("412", "Crystal"),
        refused("413", "Static RAM"), refused("414", "Time-delay relay"), refused("415", "DC motor"),
        refused("416", "Make-before-break switch"), refused("450", "Game supply model"),
        refused("451", "Game fuse model"), refused("452", "Game relay model"),
        refused("453", "Game load model"), refused("454", "Game linear regulator"),
        refused("455", "Game switching regulator"), refused("456", "Game source model"),
        refused("457", "Game sensor model"),
        refused("458", "Game converter model"), refused("459", "Game controller model"),
        refused("460", "Game cracked resistor model")
    };

    private ImportSupport() { }

    static Entry[] entries() {
        Entry[] result = new Entry[ENTRIES.length];
        for (int i = 0; i < result.length; i++) result[i] = ENTRIES[i];
        return result;
    }

    /** The entry for a CircuitJS dump code, or null for one CircuitJS does not write. */
    static Entry of(String code) {
        for (Entry entry : ENTRIES)
            if (entry.code.equals(code)) return entry;
        return null;
    }

    private static Entry board(String code, String name, String condition) {
        return new Entry(code, name, Use.BOARD, condition);
    }

    private static Entry leftOff(String code, String name) {
        return new Entry(code, name, Use.LEFT_OFF, "");
    }

    private static Entry refused(String code, String name) {
        return new Entry(code, name, Use.REFUSED, "");
    }
}
