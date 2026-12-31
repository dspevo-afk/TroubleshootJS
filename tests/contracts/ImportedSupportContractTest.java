package com.lushprojects.circuitjs1.client;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * IMPORT-5: every element CircuitJS can write is either used or refused by name, nothing is
 * changed without saying so, the published support list matches the importer, and an
 * imported board can be passed on as a file that carries its circuit and no answer.
 */
public final class ImportedSupportContractTest {
    private static int assertions;

    /** A 9 V supply and S1 light LED1 through R1, with R2 as an outside load. */
    private static final String SWITCHED = "$ 1 0.000005 10.2 50 5 43 5e-11\n" +
        "v 96 256 96 96 0 0 40 9 0 0 0.5\n" +
        "s 96 96 192 96 0 0 false\n" +
        "w 192 96 288 96 0\n" +
        "r 288 96 288 160 0 1000\n" +
        "162 288 160 288 256 2 default-led 1 0 0 0.01\n" +
        "r 192 96 192 256 0 470\n" +
        "w 96 256 192 256 0\n" +
        "w 192 256 288 256 0\n" +
        "g 96 256 96 288 0\n";

    public static void main(String[] args) throws Exception {
        CirSim prior = CircuitElm.sim;
        try {
            ImportedCircuitContractTest.configure(new Q30ServiceFlowContractTest.NativeServiceCirSim());
            everyElementIsNamed();
            nothingChangesQuietly();
            circuitFiles();
            publishedList();
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: imported support contracts assertions=" + assertions);
    }

    /** The table covers every element CircuitJS can create, and the reader does what it says. */
    private static void everyElementIsNamed() throws Exception {
        String simulator = read("src/com/lushprojects/circuitjs1/client/CirSim.java");
        String created = simulator.substring(simulator.indexOf("public static CircuitElm createCe("));
        Matcher codes = Pattern.compile("case (?:'(.)'|(\\d+)): return new").matcher(created);
        HashSet<String> known = new HashSet<String>();
        while (codes.find()) known.add(codes.group(1) != null ? codes.group(1) : codes.group(2));
        check(known.size() > 100, "the simulator's element list was read: " + known.size());
        HashSet<String> listed = new HashSet<String>();
        for (ImportSupport.Entry entry : ImportSupport.entries())
            check(listed.add(entry.code), "listed once: " + entry.code);
        for (String code : known)
            check(listed.contains(code), "CircuitJS element " + code + " has no entry");
        for (ImportSupport.Entry entry : ImportSupport.entries()) {
            ImportedCircuit circuit = ImportedCircuit.read(entry.code + " 96 96 160 96 0 0 0\n");
            check(circuit.elements().size() == 1, "one line, one result: " + entry.code);
            ImportedCircuit.Element element = circuit.elements().get(0);
            ImportedCircuit.Disposition treatment = ImportedCircuit.disposition(element, false);
            if (entry.use == ImportSupport.Use.REFUSED)
                check(treatment == ImportedCircuit.Disposition.UNSUPPORTED &&
                    element.problem.equals(entry.name + " is not supported yet"),
                    "refused by name: " + entry.code + " " + element.problem);
            else if (entry.use == ImportSupport.Use.LEFT_OFF)
                check(treatment == ImportedCircuit.Disposition.NOT_CIRCUIT &&
                    element.name.startsWith(entry.name), "left off by name: " + entry.code);
            else check(element.name.length() > 0 && !element.problem.endsWith("not supported yet"),
                    "used, or refused for a stated reason: " + entry.code);
        }
        String file = SWITCHED + "o 3 64 0 4099 10 0.1 0 2 3 0\nnonsense\n38 0 0 1 2 Voltage\n";
        check(ImportedCircuit.read(file).elements().size() == file.split("\n").length,
            "every line is accounted for");
        check(!ImportedCircuit.read(file).problems().isEmpty(), "an unreadable line stops the import");
    }

    /** Whatever the board will not reproduce is refused or said out loud. */
    private static void nothingChangesQuietly() {
        ImportedCircuitContractTest.rejected(SWITCHED + "c 288 96 288 256 0 1e-7 0 5\n", "",
            "starting voltage");
        ImportedCircuitContractTest.rejected(SWITCHED +
            "34 default-led 0 1e-12 0.042 3.73 0\n", "", "changes a stock");
        ImportedCircuitContractTest.rejected(SWITCHED + "32 default 0 1e-15\n", "", "changes a stock");
        ImportedDesign.of(ImportedCircuit.read(SWITCHED + "34 default-led 0 9.32E-11 0.042 3.73 0\n" +
            "32 default 0 1.0E-13\n34 mine 0 1e-12 0 2 0\np 288 96 288 256 0\nx 16 16 80 16 4 24 Hi\n"),
            "R2");
        ImportedCircuitContractTest.rejected("https://www.falstad.com/circuit/circuitjs.html?ctz=CQAg",
            "", "a link, not circuit text");
        ImportedCircuitContractTest.rejected("<cir f=\"1\"></cir>", "", "text export");
        check(note(SWITCHED.replace("default-led 1 0 0", "default-led 0 1 0"), "LED1")
            .indexOf("red LED") >= 0, "a green LED is said to become red");
        check(note(SWITCHED, "LED1").length() == 0, "a red LED needs no note");
        check(note(SWITCHED + "178 256 128 320 128 0 1 0.2 0 0.05 1000000 0.02 720\n", "K1")
            .indexOf("stock relay") >= 0, "a relay's replacement is said");
        check(note(SWITCHED + "151 256 128 320 128 0 2 0 5\n", "U1A").indexOf("chip") >= 0,
            "a gate's package is said");
        ImportedCircuit meter = ImportedCircuit.read(SWITCHED.replace("w 192 96 288 96 0\n",
            "370 192 96 288 96 1 0\n"));
        check(meter.problems().isEmpty(), "an ammeter is a connection");
        ImportedDesign.of(meter, "R2");
    }

    private static String note(String text, String id) {
        return ImportedCircuit.read(text).element(id).note;
    }

    private static void circuitFiles() {
        ImportedAnalysis result = ImportedCircuitContractTest.analysis(SWITCHED, "R2", "11/00");
        String source = SWITCHED + "x 16 16 80 16 4 24 caf\u00e9:\\s\n\n";
        ImportedShare share = new ImportedShare("replay", result.design.loadList(),
            result.design.expectation(), source, "saved: work\n12:x\n");
        ImportedShare again = ImportedShare.decode(share.encode());
        check(again.source.equals(source) && again.loads.equals("R2") &&
            again.expect.equals("11/00") && again.replay.equals("replay") &&
            again.session.equals(share.session), "a file gives back exactly what went in");
        String file = new ImportedShare("replay", "R2", "11/00", SWITCHED, "").encode();
        check(file.indexOf("OPEN") < 0 && file.indexOf("SHORT") < 0 && file.indexOf("FAULT") < 0,
            "the file does not name the failure");
        ImportedDesign rebuilt = ImportedDesign.of(ImportedCircuit.read(
            ImportedShare.decode(file).source), ImportedShare.decode(file).loads);
        rebuilt.expect(ImportedShare.decode(file).expect);
        check(rebuilt.identity().equals(result.design.identity()), "the file makes the same design");
        refused("tsj-session/1", "not an imported-circuit file");
        refused(file.replace("0 1000\n", "0 1200\n"), "changed or damaged");
        refused(file.substring(0, file.length() - 20), "changed or damaged");
        refused(file + "x", "changed or damaged");
        refused(file.replace("tsj-import-reader/1", "tsj-import-reader/9"), "different version");
        // A checksum without the circuit it describes is not a way to make a board.
        try {
            new ImportedShare("replay", "", "1", "", "");
            throw new AssertionError("a file without a circuit was accepted");
        } catch (IllegalArgumentException refusal) {
            check(refusal.getMessage().indexOf("circuit itself") >= 0, refusal.getMessage());
        }
    }

    private static void refused(String text, String reason) {
        try { ImportedShare.decode(text); }
        catch (IllegalArgumentException refusal) {
            check(refusal.getMessage().indexOf(reason) >= 0, reason + ": " + refusal.getMessage());
            return;
        }
        throw new AssertionError("opened although expected: " + reason);
    }

    /** docs/IMPORT-SUPPORT.md is this text, so it cannot promise what the importer refuses. */
    private static String list() {
        StringBuilder out = new StringBuilder();
        out.append("# What circuit import accepts\n\n")
            .append("Generated from the importer by `ImportedSupportContractTest`; do not edit by hand.\n")
            .append("Paste CircuitJS's text export (File, then Export As Text).\n\n")
            .append("## Limits of one board\n\n")
            .append("| Part | Most |\n|---|---|\n");
        limit(out, "Resistors on the board", ImportedDesign.MAX_RESISTORS);
        limit(out, "LEDs", ImportedDesign.MAX_LEDS);
        limit(out, "Diodes", ImportedDesign.MAX_DIODES);
        limit(out, "Transistors", ImportedDesign.MAX_TRANSISTORS);
        limit(out, "Capacitors", ImportedDesign.MAX_CAPACITORS);
        limit(out, "NAND gates or comparators, one kind", ImportedDesign.MAX_CHIP_UNITS);
        limit(out, "Relays", ImportedDesign.MAX_RELAYS);
        limit(out, "Switches or push buttons", ImportedDesign.MAX_SWITCHES);
        limit(out, "Resistors marked as outside loads", ImportedDesign.MAX_LOADS);
        limit(out, "Switches and outside loads together", ImportedDesign.MAX_OFF_BOARD);
        limit(out, "DC sources", ImportedDesign.MAX_SUPPLIES);
        limit(out, "Separate connections", ImportedDesign.MAX_NETS);
        limit(out, "Parts meeting at one point", ImportedDesign.MAX_NET_DEGREE);
        out.append("\nBoards of up to ").append(ImportedDesign.TESTED_PARTS)
            .append(" parts have been built and checked. A larger circuit within these limits\n")
            .append("may be refused when its board is laid out.\n");
        out.append("\nNot accepted together: a relay with a capacitor, a chip with a second source,\n")
            .append("or push buttons with switches, capacitors or chips.\n\n")
            .append("Fitting within these limits does not promise a board. The circuit must also do ")
            .append("what you say it does,\nbe laid out on one copper side and be small enough to ")
            .append("check. See the size record in\n[IMPORT-5](task-evidence/IMPORT-5/README.md).\n\n")
            .append("## Every CircuitJS element\n\n")
            .append("| Code | Element | What happens | Conditions |\n|---|---|---|---|\n");
        for (ImportSupport.Entry entry : ImportSupport.entries())
            if (entry.use != ImportSupport.Use.REFUSED)
                out.append("| `").append(entry.code).append("` | ").append(entry.name).append(" | ")
                    .append(entry.use.words).append(" | ").append(entry.condition).append(" |\n");
        // Lines are kept short so the verifier's log carries them unbroken.
        StringBuilder line = new StringBuilder("Refused by name:");
        out.append('\n');
        for (ImportSupport.Entry entry : ImportSupport.entries())
            if (entry.use == ImportSupport.Use.REFUSED) {
                String item = " " + entry.name + " (`" + entry.code + "`),";
                if (line.length() + item.length() > 100) {
                    out.append(line).append('\n');
                    line = new StringBuilder(item.substring(1));
                } else line.append(item);
            }
        line.setCharAt(line.length() - 1, '.');
        return out.append(line).append('\n').toString();
    }

    private static void limit(StringBuilder out, String name, int most) {
        out.append("| ").append(name).append(" | ").append(most).append(" |\n");
    }

    private static void publishedList() throws Exception {
        String expected = list(), published = "";
        try { published = read("docs/IMPORT-SUPPORT.md"); }
        catch (java.io.IOException missing) { published = ""; }
        if (!expected.equals(published))
            System.out.println("<<<IMPORT-SUPPORT\n" + expected + "IMPORT-SUPPORT>>>");
        check(expected.equals(published), "docs/IMPORT-SUPPORT.md matches the importer");
    }

    /** UTF-8 text with line endings made plain, from the repository's root. */
    private static String read(String path) throws java.io.IOException {
        BufferedReader reader = new BufferedReader(
            new InputStreamReader(new FileInputStream(path), "UTF-8"));
        StringBuilder text = new StringBuilder();
        try {
            for (String line = reader.readLine(); line != null; line = reader.readLine())
                text.append(line).append('\n');
        } finally { reader.close(); }
        return text.toString();
    }

    private static void check(boolean condition, String what) {
        assertions++;
        if (!condition) throw new AssertionError(what);
    }
}
