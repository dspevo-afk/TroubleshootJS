package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** Built-in typed package definitions used by the current generated families. */
final class PhysicalPackages {
    static final PhysicalPackage RELAY_SPDT = fixedPackage("RELAY_SPDT",
        RelaySpecification.TERMINALS, false, relaySpdt());

    private static PhysicalPackageGeometry relaySpdt() {
        Vector<PhysicalPackageGeometry.Terminal> pins = new Vector<PhysicalPackageGeometry.Terminal>();
        pins.add(terminal("A1",30,120,90,120,70,140,-1,0,50));
        pins.add(terminal("A2",270,120,210,120,230,140,1,0,50));
        pins.add(terminal("COM",70,30,100,70,100,54,0,-1,40));
        pins.add(terminal("NC",150,30,150,70,150,54,0,-1,40));
        pins.add(terminal("NO",230,30,200,70,200,54,0,-1,40));
        return geometry(300,210,pins,new Rectangle(90,70,120,100),
            new Rectangle(85,65,130,110),new Rectangle(10,10,280,180));
    }
    static final PhysicalPackage AXIAL_RESISTOR = packageWithCatalog("AXIAL_RESISTOR",
        new String[] { "1", "2" }, false, axialResistorVariants(), "SPAN_220",
        PhysicalPackage.GeometryVariantSelection.SEEDED_CATALOG);
    static final PhysicalPackage AXIAL_FUSE = packageWithCatalog("AXIAL_FUSE",
        new String[] { "1", "2" }, false, axialResistorVariants(), "SPAN_220",
        PhysicalPackage.GeometryVariantSelection.FIXED_DEFAULT);
    static final PhysicalPackage AXIAL_DIODE = packageWithCatalog("AXIAL_DIODE",
        new String[] { "A", "K" }, false, axialDiodeVariants(), "SPAN_230",
        PhysicalPackage.GeometryVariantSelection.SEEDED_CATALOG);
    static final PhysicalPackage RADIAL_INDUCTOR_2 = fixedPackage("RADIAL_INDUCTOR_2",
        new String[] { "1", "2" }, false, radialInductor());
    /** Standard optocoupler: A/K are secondary, C/E are primary in the Q60 recipe. */
    static final PhysicalPackage OPTOCOUPLER_4 = optocouplerPackage();

    private static PhysicalPackage optocouplerPackage() {
        PhysicalPackageGeometry geometry = optocoupler();
        Vector<PhysicalPackage.GeometryVariant> variants = new Vector<PhysicalPackage.GeometryVariant>();
        variants.add(new PhysicalPackage.GeometryVariant("DEFAULT", "IDENTITY", geometry));
        Vector<PcbRotation> rotations = new Vector<PcbRotation>();
        rotations.add(PcbRotation.DEG_0); rotations.add(PcbRotation.DEG_180);
        Vector<PcbBoardSide> sides = new Vector<PcbBoardSide>(); sides.add(PcbBoardSide.TOP);
        return new PhysicalPackage("OPTOCOUPLER_4", toVector(new String[] {"A", "K", "C", "E"}),
            new Vector<String>(), false, geometry, variants, "DEFAULT",
            PhysicalPackage.GeometryVariantSelection.FIXED_DEFAULT, rotations, sides);
    }

    private static PhysicalPackageGeometry radialInductor() {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        terminals.add(terminal("1", 30, 120, 50, 80, 50, 96, 0, 1, 40));
        terminals.add(terminal("2", 110, 120, 90, 80, 90, 96, 0, 1, 40));
        return geometry(150, 170, terminals, new Rectangle(30, 20, 80, 70),
            new Rectangle(20, 10, 100, 85), new Rectangle(10, 5, 130, 150));
    }

    private static PhysicalPackageGeometry optocoupler() {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        terminals.add(terminal("A", 30, 50, 90, 50, 70, 50, -1, 0, 40));
        terminals.add(terminal("K", 30, 130, 90, 130, 70, 130, -1, 0, 40));
        terminals.add(terminal("C", 310, 50, 250, 50, 270, 50, 1, 0, 40));
        terminals.add(terminal("E", 310, 130, 250, 130, 270, 130, 1, 0, 40));
        return geometry(340, 200, terminals, new Rectangle(90, 25, 160, 140),
            new Rectangle(85, 20, 170, 150), new Rectangle(10, 10, 320, 180))
            .withIsolationBody(new PhysicalPackageGeometry.IsolationBody(
                toVector(new String[] { "A", "K" }), toVector(new String[] { "C", "E" }),
                new Rectangle(10, 10, 105, 180), new Rectangle(225, 10, 105, 180),
                new Rectangle(90, 25, 160, 140)));
    }

    static final PhysicalPackage THROUGH_HOLE_LED = fixedPackage("THROUGH_HOLE_LED",
        new String[] { "A", "K" }, false, led());
    static final PhysicalPackage TO92_NPN = fixedPackage("TO92_NPN",
        new String[] { "B", "C", "E" }, false, to92(new String[] { "B", "C", "E" }));
    /** E12 MCP120 reset supervisor in TO-92. */
    static final PhysicalPackage SUPERVISOR_TO92 = fixedPackage("SUPERVISOR_TO92",
        new String[] { "RST", "VCC", "GND" }, false, to92(new String[] { "RST", "VCC", "GND" }));
    /** E12 TL431 shunt reference in TO-92. */
    static final PhysicalPackage REFERENCE_TO92 = fixedPackage("REFERENCE_TO92",
        new String[] { "REF", "A", "K" }, false, to92(new String[] { "REF", "A", "K" }));
    /** E12 74LVC1G3157 analog switch on a DIP-8 adapter. */
    static final PhysicalPackage SWITCH_DIP_8 = fixedPackage("SWITCH_DIP_8",
        new String[] { "B2", "GND", "B1", "NC1", "A", "NC2", "VCC", "S" },
        false, dip8("B2", "GND", "B1", "NC1", "A", "NC2", "VCC", "S"));
    /** E14 L9110 motor driver in DIP-8, pins in the part's own order. */
    static final PhysicalPackage MOTOR_DIP_8 = fixedPackage("MOTOR_DIP_8",
        new String[] { "OA", "VCC", "VCC2", "OB", "GND", "IA", "IB", "GND2" },
        false, dip8("OA", "VCC", "VCC2", "OB", "GND", "IA", "IB", "GND2"));
    /** E10 set-reset latch on a DIP-8 adapter. */
    static final PhysicalPackage LATCH_DIP_8 = fixedPackage("LATCH_DIP_8",
        new String[] { "S", "R", "NC1", "GND", "Q", "NQ", "NC2", "VCC" },
        false, dip8("S", "R", "NC1", "GND", "Q", "NQ", "NC2", "VCC"));
    /** E10 JK flip-flop on a DIP-8 adapter; a leading N marks an active-low pin. */
    static final PhysicalPackage JK_DIP_8 = fixedPackage("JK_DIP_8",
        new String[] { "CLK", "J", "K", "GND", "Q", "NQ", "NRST", "VCC" },
        false, dip8("CLK", "J", "K", "GND", "Q", "NQ", "NRST", "VCC"));
    /** E10 74HC164 shift register in DIP-14, pins in the part's own order. */
    static final PhysicalPackage SHIFT_DIP_14 = fixedPackage("SHIFT_DIP_14",
        new String[] { "A", "B", "QA", "QB", "QC", "QD", "GND", "CLK", "NCLR", "QE", "QF", "QG", "QH", "VCC" },
        false, dip14("A", "B", "QA", "QB", "QC", "QD", "GND", "CLK", "NCLR", "QE", "QF", "QG", "QH", "VCC"));
    /** E13 MOC3063 zero-cross optotriac in DIP-6; NC pins carry no connection. */
    static final PhysicalPackage OPTOTRIAC_DIP_6 = fixedPackage("OPTOTRIAC_DIP_6",
        new String[] { "A", "K", "NC1", "T1", "NC2", "T2" },
        false, dip6("A", "K", "NC1", "T1", "NC2", "T2"));
    /** E13 BT136 triac in TO-220. */
    static final PhysicalPackage TRIAC_TO220_3 = fixedPackage("TRIAC_TO220_3",
        new String[] { "MT1", "MT2", "G" }, false, to220Triac());
    /** MCU-2 programmed controller in DIP-8; TEST is tied low on the board. */
    static final PhysicalPackage MCU_DIP_8 = fixedPackage("MCU_DIP_8",
        new String[] { "VDD", "DOOR", "OUT", "RST", "SENSE", "LED", "TEST", "VSS" },
        false, dip8("VDD", "DOOR", "OUT", "RST", "SENSE", "LED", "TEST", "VSS"));
    static final PhysicalPackage TO92_NMOS = fixedPackage("TO92_NMOS",
        new String[] { "G", "D", "S" }, false, to92(new String[] { "G", "D", "S" }));
    /** E05 fixture package; no manufacturing or equipment safety rating is implied. */
    static final PhysicalPackage E05_ISOLATION_TRANSFORMER_4 = fixedPackage(
        "E05_ISOLATION_TRANSFORMER_4", new String[] { "P1", "P2", "S1", "S2" },
        false, e05IsolationTransformer());

    private static PhysicalPackageGeometry e05IsolationTransformer() {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        terminals.add(terminal("P1", 30, 60, 90, 60, 70, 60, -1, 0, 40));
        terminals.add(terminal("P2", 30, 150, 90, 150, 70, 150, -1, 0, 40));
        terminals.add(terminal("S1", 390, 60, 330, 60, 350, 60, 1, 0, 40));
        terminals.add(terminal("S2", 390, 150, 330, 150, 350, 150, 1, 0, 40));
        return geometry(420, 220, terminals, new Rectangle(90, 25, 240, 165),
            new Rectangle(85, 20, 250, 175), new Rectangle(10, 10, 400, 200))
            .withIsolationBody(new PhysicalPackageGeometry.IsolationBody(
                toVector(new String[] { "P1", "P2" }), toVector(new String[] { "S1", "S2" }),
                new Rectangle(10, 10, 105, 200), new Rectangle(305, 10, 105, 200),
                new Rectangle(90, 25, 240, 165)));
    }

    /** Opaque E06 module; only its inert body may span the declared isolation corridor. */
    static final PhysicalPackage ISOLATED_CONVERTER_7 = fixedPackage(
        "ISOLATED_CONVERTER_7", new String[] {"IN+", "IN-", "PRE_L+", "OUT-", "EN", "FB", "BIAS"},
        false, isolatedConverter());

    private static PhysicalPackageGeometry isolatedConverter() {
        Vector<PhysicalPackageGeometry.Terminal> terminals = new Vector<PhysicalPackageGeometry.Terminal>();
        terminals.add(terminal("IN+", 30, 50, 90, 50, 70, 50, -1, 0, 40));
        terminals.add(terminal("IN-", 30, 100, 90, 100, 70, 100, -1, 0, 40));
        terminals.add(terminal("PRE_L+", 390, 110, 330, 110, 350, 110, 1, 0, 40));
        terminals.add(terminal("OUT-", 390, 210, 330, 210, 350, 210, 1, 0, 40));
        terminals.add(terminal("EN", 30, 150, 90, 150, 70, 150, -1, 0, 40));
        terminals.add(terminal("FB", 30, 200, 90, 200, 70, 200, -1, 0, 40));
        terminals.add(terminal("BIAS", 30, 250, 90, 250, 70, 250, -1, 0, 40));
        return geometry(420, 330, terminals, new Rectangle(90, 25, 240, 270),
            new Rectangle(85, 20, 250, 280), new Rectangle(10, 10, 400, 310))
            .withIsolationBody(new PhysicalPackageGeometry.IsolationBody(
                toVector(new String[] {"IN+", "IN-", "EN", "FB", "BIAS"}),
                toVector(new String[] {"PRE_L+", "OUT-"}),
                new Rectangle(10, 10, 105, 310), new Rectangle(305, 10, 105, 310),
                new Rectangle(90, 25, 240, 270)));
    }

    /** Four-lead through-hole regulator package; the exposed pins remain separate. */
    static final PhysicalPackage TO220_REGULATOR_4 = fixedPackage(
        "TO220_REGULATOR_4", new String[] { "INPUT", "OUTPUT", "RETURN", "ENABLE" },
        false, to220Regulator());
    /** Five-terminal controller package used by the E04 decision component. */
    static final PhysicalPackage E04_DECISION_CONTROL_5 = fixedPackage(
        "E04_DECISION_CONTROL_5",
        new String[] { "SENSOR", "REFERENCE", "RAIL", "OUTPUT", "RETURN" },
        false, e04DecisionControl());
    /**
     * Eight-pin single-row timer IC used by the E07 timer family. The pin
     * order keeps the reset/supply, timing and output groups adjacent so a
     * single declared copper layer can reach every pin.
     */
    /** E09 LM393 as a two-row DIP: pins 1-4 along the bottom, 5-8 back along the top. */
    static final PhysicalPackage COMPARATOR_DIP_8 = fixedPackage(
        "COMPARATOR_DIP_8",
        new String[] { "OUT1", "IN1-", "IN1+", "GND", "IN2+", "IN2-", "OUT2", "VCC" },
        false, dip8("OUT1", "IN1-", "IN1+", "GND", "IN2+", "IN2-", "OUT2", "VCC"));
    /** E09 74HC2G00 on a DIP-8 adapter: the same two rows, with the gate chip's pin names. */
    static final PhysicalPackage LOGIC_DIP_8 = fixedPackage(
        "LOGIC_DIP_8",
        new String[] { "1A", "1B", "2Y", "GND", "2A", "2B", "1Y", "VCC" },
        false, dip8("1A", "1B", "2Y", "GND", "2A", "2B", "1Y", "VCC"));
    /** E10 74LVC1G74 on a DIP-8 adapter; a leading N marks an active-low pin. */
    static final PhysicalPackage FLIPFLOP_DIP_8 = fixedPackage(
        "FLIPFLOP_DIP_8",
        new String[] { "CLK", "D", "NQ", "GND", "Q", "NRST", "NSET", "VCC" },
        false, dip8("CLK", "D", "NQ", "GND", "Q", "NRST", "NSET", "VCC"));
    /** E10 74HC393 dual four-bit counter in DIP-14, pins in the part's own order. */
    static final PhysicalPackage COUNTER_DIP_14 = fixedPackage(
        "COUNTER_DIP_14",
        new String[] { "1CP", "1MR", "1Q0", "1Q1", "1Q2", "1Q3", "GND", "2Q3", "2Q2", "2Q1", "2Q0", "2MR", "2CP", "VCC" },
        false, dip14("1CP", "1MR", "1Q0", "1Q1", "1Q2", "1Q3", "GND", "2Q3", "2Q2", "2Q1", "2Q0", "2MR", "2CP", "VCC"));
    /** E11 single-digit seven-segment display: five pins along the bottom, five along the top. */
    static final PhysicalPackage SEVEN_SEGMENT_10 = fixedPackage(
        "SEVEN_SEGMENT_10",
        new String[] { "E", "D", "COM1", "C", "DP", "B", "A", "COM2", "F", "G" },
        false, sevenSegment("E", "D", "COM1", "C", "DP", "B", "A", "COM2", "F", "G"));
    /** E12 ULN2003 driver array in DIP-16, pins in the part's own order. */
    static final PhysicalPackage DRIVER_DIP_16 = fixedPackage(
        "DRIVER_DIP_16",
        new String[] { "1B", "2B", "3B", "4B", "5B", "6B", "7B", "E", "COM", "7C", "6C", "5C", "4C", "3C", "2C", "1C" },
        false, dip16("1B", "2B", "3B", "4B", "5B", "6B", "7B", "E", "COM", "7C", "6C", "5C", "4C", "3C", "2C", "1C"));
    static final PhysicalPackage TIMER_SIP_8 = fixedPackage(
        "TIMER_SIP_8",
        new String[] { "RESET", "VCC", "DIS", "THRES", "TRIG", "GND", "CTRL", "OUT" },
        false, timerSip8());
    static final PhysicalPackage RADIAL_ELECTROLYTIC_CAPACITOR = fixedPackage(
        "RADIAL_ELECTROLYTIC_CAPACITOR", new String[] { "+", "-" }, false, electrolytic());
    static final PhysicalPackage RADIAL_CERAMIC_CAPACITOR = fixedPackage(
        "RADIAL_CERAMIC_CAPACITOR", new String[] { "1", "2" }, false, ceramic());
    static final PhysicalPackage THROUGH_HOLE_CONNECTOR_2 = connectorPackage(
        "THROUGH_HOLE_CONNECTOR_2", new String[] { "1", "2" });
    /** A two-pin output header is physically a connector but not the power-input anchor. */
    static final PhysicalPackage THROUGH_HOLE_OUTPUT_HEADER_2 = fixedPackage(
        "THROUGH_HOLE_OUTPUT_HEADER_2", new String[] { "1", "2" }, false, outputHeader());

    /** P01/P02 developer-only architecture canaries; not part of generated gameplay. */
    static final PhysicalPackage DEV_SMD_0805 = smdPackage("DEV_SMD_0805",
        new String[] { "1", "2" }, smd0805());
    static final PhysicalPackage DEV_SMD_SOT23 = smdPackage("DEV_SMD_SOT23",
        new String[] { "1", "2", "3" }, smdSot23());

    static final PhysicalPackage MULTI_TERMINAL = developerCanaryPackageOf("MULTI_TERMINAL",
        new String[] { "1", "2", "3", "4", "5", "6" }, false);
    static final PhysicalPackage DEV_CANARY_3 = developerCanaryPackageOf("DEV_CANARY_3",
        new String[] { "1", "2", "3" }, new String[] { "1=2" }, false);
    static final PhysicalPackage DEV_CANARY_3_ORDERED = developerCanaryPackageOf(
        "DEV_CANARY_3_ORDERED", new String[] { "1", "2", "3" },
        new String[] { "1=2", "2=3" }, false);
    static final PhysicalPackage DEV_CANARY_4 = developerCanaryPackageOf("DEV_CANARY_4",
        new String[] { "1", "2", "3", "4" }, new String[] { "1=2" }, false);
    static final PhysicalPackage DEV_CANARY_5 = developerCanaryPackageOf("DEV_CANARY_5",
        new String[] { "1", "2", "3", "4", "5" }, false);
    static final PhysicalPackage DEV_CANARY_6 = developerCanaryPackageOf("DEV_CANARY_6",
        new String[] { "1", "2", "3", "4", "5", "6" }, false);
    static final PhysicalPackage DEV_CANARY_CONNECTOR_3 = developerCanaryPackageOf(
        "DEV_CANARY_CONNECTOR_3", new String[] { "1", "2", "3" }, true);
    static final PhysicalPackage DEV_CANARY_CONNECTOR_4 = developerCanaryPackageOf(
        "DEV_CANARY_CONNECTOR_4", new String[] { "1", "2", "3", "4" }, true);
    static final PhysicalPackage DEV_CANARY_CONNECTOR_5 = developerCanaryPackageOf(
        "DEV_CANARY_CONNECTOR_5", new String[] { "1", "2", "3", "4", "5" }, true);
    static final PhysicalPackage DEV_CANARY_CONNECTOR_6 = developerCanaryPackageOf(
        "DEV_CANARY_CONNECTOR_6", new String[] { "1", "2", "3", "4", "5", "6" }, true);

    /** P06 explicit prototype package. Not an axial resistor and not board copper. */
    static final PhysicalPackage RAISED_FACTORY_LINK = raisedFactoryLink();

    private static PhysicalPackage raisedFactoryLink() {
        PhysicalPackageGeometry geometry = axialResistorVariant(220).withRaisedCrossover(
            new RaisedCrossoverGeometry(new Rectangle(92, 5, 36, 60), 16, 2, 2));
        Vector<PhysicalPackage.GeometryVariant> variants = new Vector<PhysicalPackage.GeometryVariant>();
        variants.add(new PhysicalPackage.GeometryVariant("RAISED_220", "IDENTITY", geometry));
        return new PhysicalPackage("RAISED_FACTORY_LINK", toVector(new String[] {"1", "2"}),
            new Vector<String>(), false, geometry, variants, "RAISED_220",
            PhysicalPackage.GeometryVariantSelection.FIXED_DEFAULT, allCardinalRotations(), bothBoardSides());
    }

    private PhysicalPackages() { }

    static PhysicalPackage developerConnectorForCount(int count) {
        if (count == 3) return DEV_CANARY_CONNECTOR_3;
        if (count == 4) return DEV_CANARY_CONNECTOR_4;
        if (count == 5) return DEV_CANARY_CONNECTOR_5;
        if (count == 6) return DEV_CANARY_CONNECTOR_6;
        throw new IllegalArgumentException("Unsupported developer connector count");
    }

    private static PhysicalPackage fixedPackage(String id, String[] terminalIds,
            boolean connector, PhysicalPackageGeometry geometry) {
        Vector<PhysicalPackage.GeometryVariant> variants = new Vector<PhysicalPackage.GeometryVariant>();
        variants.add(new PhysicalPackage.GeometryVariant("DEFAULT", "IDENTITY", geometry));
        return packageWithCatalog(id, terminalIds, connector, variants, "DEFAULT",
            PhysicalPackage.GeometryVariantSelection.FIXED_DEFAULT);
    }

    private static PhysicalPackage smdPackage(String id, String[] terminalIds,
            PhysicalPackageGeometry geometry) {
        Vector<PhysicalPackage.GeometryVariant> variants =
            new Vector<PhysicalPackage.GeometryVariant>();
        variants.add(new PhysicalPackage.GeometryVariant("DEFAULT", "IDENTITY", geometry));
        return new PhysicalPackage(id, toVector(terminalIds), new Vector<String>(), false, geometry,
            variants, "DEFAULT", PhysicalPackage.GeometryVariantSelection.FIXED_DEFAULT,
            allCardinalRotations(), bothBoardSides());
    }

    private static Vector<PcbRotation> allCardinalRotations() {
        Vector<PcbRotation> result = new Vector<PcbRotation>();
        result.add(PcbRotation.DEG_0); result.add(PcbRotation.DEG_90);
        result.add(PcbRotation.DEG_180); result.add(PcbRotation.DEG_270);
        return result;
    }

    private static Vector<PcbBoardSide> bothBoardSides() {
        Vector<PcbBoardSide> result = new Vector<PcbBoardSide>();
        result.add(PcbBoardSide.TOP); result.add(PcbBoardSide.BOTTOM);
        return result;
    }

    private static PhysicalPackage connectorPackage(String id, String[] terminalIds) {
        PhysicalPackageGeometry geometry = connector(toVector(terminalIds));
        Vector<PhysicalPackage.GeometryVariant> variants =
            new Vector<PhysicalPackage.GeometryVariant>();
        variants.add(new PhysicalPackage.GeometryVariant("DEFAULT", "IDENTITY", geometry));
        variants.add(new PhysicalPackage.GeometryVariant("DEFAULT_MIRRORED_X", "MIRROR_X",
            geometry.mirroredHorizontally()));
        return packageWithCatalog(id, terminalIds, true, variants, "DEFAULT",
            PhysicalPackage.GeometryVariantSelection.EDGE_ORIENTED);
    }

    private static PhysicalPackage packageWithCatalog(String id, String[] terminalIds,
            boolean connector, Vector<PhysicalPackage.GeometryVariant> variants,
            String defaultLooseVariantKey,
            PhysicalPackage.GeometryVariantSelection selection) {
        Vector<String> terminals = toVector(terminalIds);
        Vector<String> connections = new Vector<String>();
        return new PhysicalPackage(id, terminals, connections, connector,
            variants.get(0).getGeometry(), variants, defaultLooseVariantKey, selection);
    }

    private static PhysicalPackage developerCanaryPackageOf(String id, String[] terminalIds,
            boolean connector) {
        return developerCanaryPackageOf(id, terminalIds, new String[0], connector);
    }

    private static PhysicalPackage developerCanaryPackageOf(String id, String[] terminalIds,
            String[] internalConnections, boolean connector) {
        return PhysicalPackage.developerPackageWithGenericGeometry(id, toVector(terminalIds),
            toVector(internalConnections), connector);
    }

    private static Vector<PhysicalPackage.GeometryVariant> axialResistorVariants() {
        Vector<PhysicalPackage.GeometryVariant> result =
            new Vector<PhysicalPackage.GeometryVariant>();
        result.add(new PhysicalPackage.GeometryVariant("SPAN_220", "IDENTITY",
            axialResistorVariant(220)));
        result.add(new PhysicalPackage.GeometryVariant("SPAN_240", "IDENTITY",
            axialResistorVariant(240)));
        result.add(new PhysicalPackage.GeometryVariant("SPAN_260", "IDENTITY",
            axialResistorVariant(260)));
        return result;
    }

    private static Vector<PhysicalPackage.GeometryVariant> axialDiodeVariants() {
        Vector<PhysicalPackage.GeometryVariant> result =
            new Vector<PhysicalPackage.GeometryVariant>();
        result.add(new PhysicalPackage.GeometryVariant("SPAN_230", "IDENTITY",
            axialDiodeVariant(230)));
        result.add(new PhysicalPackage.GeometryVariant("SPAN_250", "IDENTITY",
            axialDiodeVariant(250)));
        return result;
    }

    static PhysicalPackageGeometry axialResistorVariant(int span) {
        if (span != 220 && span != 240 && span != 260)
            throw new IllegalArgumentException("Undeclared axial resistor span: " + span);
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        terminals.add(terminal("1", 30, 30, 75, 30, 82, 30, -1, 0, 50));
        terminals.add(terminal("2", span - 30, 30, span - 75, 30, span - 82, 30,
            1, 0, 50));
        int bodyInset = 70;
        return geometry(span, 70, terminals, new Rectangle(bodyInset, 18, span - 140, 34),
            new Rectangle(bodyInset, 18, span - 140, 34),
            new Rectangle(12, 5, span - 24, 60));
    }

    static PhysicalPackageGeometry axialDiodeVariant(int span) {
        if (span != 230 && span != 250)
            throw new IllegalArgumentException("Undeclared axial diode span: " + span);
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        terminals.add(terminal("A", 30, 30, 72, 30, 78, 30, -1, 0, 50));
        terminals.add(terminal("K", span - 30, 30, span - 72, 30, span - 78, 30,
            1, 0, 50));
        int bodyInset = 72;
        return geometry(span, 70, terminals, new Rectangle(bodyInset, 19, span - 144, 32),
            new Rectangle(bodyInset, 19, span - 144, 32),
            new Rectangle(12, 5, span - 24, 60));
    }

    private static PhysicalPackageGeometry led() {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        terminals.add(terminal("A", 20, 70, 30, 51, 30, 45, 0, 1, 35));
        terminals.add(terminal("K", 60, 70, 50, 51, 50, 45, 0, 1, 35));
        return geometry(90, 100, terminals, new Rectangle(15, 11, 50, 50),
            new Rectangle(12, 8, 66, 58), new Rectangle(6, 4, 78, 92));
    }

    private static PhysicalPackageGeometry to92(String[] terminalIds) {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        terminals.add(terminal(terminalIds[0], 20, 90, 44, 70, 44, 64, -1, 0, 30));
        terminals.add(terminal(terminalIds[1], 60, 90, 60, 70, 60, 64, 0, 1, 36));
        terminals.add(terminal(terminalIds[2], 100, 90, 76, 70, 76, 64, 0, 1, 36));
        return geometry(130, 125, terminals, new Rectangle(28, 26, 64, 56),
            new Rectangle(18, 12, 84, 78), new Rectangle(5, 4, 120, 118));
    }

    /**
     * A deterministic four-lead TO-220-like body for the bounded E02 models.
     * The pins are intentionally all independent: RETURN is not an implicit
     * ground and ENABLE is not hidden in the package body.
     */
    private static PhysicalPackageGeometry to220Regulator() {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        // The shared procedural router is a 10-unit grid, so the canonical
        // through-hole lands (not merely the package origin) must lie on it.
        // Terminal identity/order remains the electrical authority.
        // From pad y=150, escape through the courtyard at y=205 and the
        // full trace margin to the first free routing-grid point at y=210.
        terminals.add(terminal("INPUT", 50, 150, 50, 95, 50, 117, 0, 1, 60));
        terminals.add(terminal("OUTPUT", 90, 150, 90, 95, 90, 117, 0, 1, 60));
        terminals.add(terminal("RETURN", 130, 150, 130, 95, 130, 117, 0, 1, 60));
        terminals.add(terminal("ENABLE", 170, 150, 170, 95, 170, 117, 0, 1, 60));
        return geometry(220, 210, terminals, new Rectangle(25, 25, 170, 75),
            new Rectangle(18, 18, 184, 90), new Rectangle(5, 5, 210, 200));
    }

    /** Compact, authoritative five-lead through-hole control package. */
    private static PhysicalPackageGeometry timerSip8() {
        return sip8("RESET", "VCC", "DIS", "THRES", "TRIG", "GND", "CTRL", "OUT");
    }

    private static PhysicalPackageGeometry to220Triac() {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        terminals.add(terminal("MT1", 50, 150, 50, 95, 50, 117, 0, 1, 60));
        terminals.add(terminal("MT2", 90, 150, 90, 95, 90, 117, 0, 1, 60));
        terminals.add(terminal("G", 130, 150, 130, 95, 130, 117, 0, 1, 60));
        return geometry(180, 210, terminals, new Rectangle(25, 25, 130, 75),
            new Rectangle(18, 18, 144, 90), new Rectangle(5, 5, 170, 200));
    }

    private static PhysicalPackageGeometry dip6(String... ids) {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        for (int i = 0; i < ids.length; i++) {
            boolean bottom = i < 3;
            int x = 40 + 60 * (bottom ? i : 5 - i);
            terminals.add(terminal(ids[i], x, bottom ? 270 : 40, x, bottom ? 205 : 105,
                x, bottom ? 232 : 78, 0, bottom ? 1 : -1, 60));
        }
        return geometry(200, 310, terminals, new Rectangle(15, 105, 170, 100),
            new Rectangle(8, 98, 184, 114), new Rectangle(5, 5, 190, 300));
    }

    private static PhysicalPackageGeometry dip8(String... ids) {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        for (int i = 0; i < ids.length; i++) {
            boolean bottom = i < 4;
            int x = 40 + 60 * (bottom ? i : 7 - i);
            terminals.add(terminal(ids[i], x, bottom ? 270 : 40, x, bottom ? 205 : 105,
                x, bottom ? 232 : 78, 0, bottom ? 1 : -1, 60));
        }
        return geometry(260, 310, terminals, new Rectangle(15, 105, 230, 100),
            new Rectangle(8, 98, 244, 114), new Rectangle(5, 5, 250, 300));
    }

    private static PhysicalPackageGeometry dip14(String... ids) {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        for (int i = 0; i < ids.length; i++) {
            boolean bottom = i < 7;
            int x = 40 + 60 * (bottom ? i : 13 - i);
            terminals.add(terminal(ids[i], x, bottom ? 270 : 40, x, bottom ? 205 : 105,
                x, bottom ? 232 : 78, 0, bottom ? 1 : -1, 60));
        }
        return geometry(440, 310, terminals, new Rectangle(15, 105, 410, 100),
            new Rectangle(8, 98, 424, 114), new Rectangle(5, 5, 430, 300));
    }

    /** A display body tall enough to carry a digit between its two rows of pins. */
    private static PhysicalPackageGeometry sevenSegment(String... ids) {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        for (int i = 0; i < ids.length; i++) {
            boolean bottom = i < 5;
            int x = 40 + 60 * (bottom ? i : 9 - i);
            terminals.add(terminal(ids[i], x, bottom ? 400 : 40, x, bottom ? 335 : 105,
                x, bottom ? 362 : 78, 0, bottom ? 1 : -1, 60));
        }
        return geometry(320, 440, terminals, new Rectangle(15, 105, 290, 230),
            new Rectangle(8, 98, 304, 244), new Rectangle(5, 5, 310, 430));
    }

    private static PhysicalPackageGeometry dip16(String... ids) {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        for (int i = 0; i < ids.length; i++) {
            boolean bottom = i < 8;
            int x = 40 + 60 * (bottom ? i : 15 - i);
            terminals.add(terminal(ids[i], x, bottom ? 270 : 40, x, bottom ? 205 : 105,
                x, bottom ? 232 : 78, 0, bottom ? 1 : -1, 60));
        }
        return geometry(500, 310, terminals, new Rectangle(15, 105, 470, 100),
            new Rectangle(8, 98, 484, 114), new Rectangle(5, 5, 490, 300));
    }

    private static PhysicalPackageGeometry sip8(String... ids) {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        for (int i = 0; i < ids.length; i++) {
            int x = 30 + 50 * i;
            terminals.add(terminal(ids[i], x, 150, x, 95, x, 117, 0, 1, 60));
        }
        return geometry(410, 210, terminals, new Rectangle(25, 25, 360, 75),
            new Rectangle(18, 18, 374, 90), new Rectangle(5, 5, 400, 200));
    }

    private static PhysicalPackageGeometry e04DecisionControl() {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        // The five pins follow the same compact, edge-escaping arrangement
        // as the production multi-pin through-hole families.  Keeping the
        // escape channels on one side gives the shared router room to expose
        // every decision net without turning the control package decorative.
        terminals.add(terminal("SENSOR", 30, 150, 30, 95, 30, 117, 0, 1, 60));
        terminals.add(terminal("REFERENCE", 80, 150, 80, 95, 80, 117, 0, 1, 60));
        terminals.add(terminal("RAIL", 130, 150, 130, 95, 130, 117, 0, 1, 60));
        terminals.add(terminal("OUTPUT", 180, 150, 180, 95, 180, 117, 0, 1, 60));
        terminals.add(terminal("RETURN", 230, 150, 230, 95, 230, 117, 0, 1, 60));
        return geometry(260, 210, terminals, new Rectangle(25, 25, 210, 75),
            new Rectangle(18, 18, 224, 90), new Rectangle(5, 5, 250, 200));
    }

    private static PhysicalPackageGeometry electrolytic() {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        terminals.add(terminal("+", 30, 30, 48, 8, 48, 4, 0, -1, 38));
        terminals.add(terminal("-", 80, 30, 62, 8, 62, 4, 0, -1, 38));
        return geometry(120, 120, terminals, new Rectangle(20, 8, 70, 64),
            new Rectangle(12, 4, 96, 84), new Rectangle(5, 4, 110, 110));
    }

    private static PhysicalPackageGeometry ceramic() {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        terminals.add(terminal("1", 20, 30, 28, 10, 28, 6, 0, -1, 35));
        terminals.add(terminal("2", 60, 30, 52, 10, 52, 6, 0, -1, 35));
        return geometry(90, 90, terminals, new Rectangle(15, 8, 50, 53),
            new Rectangle(10, 4, 70, 65), new Rectangle(5, 0, 80, 90));
    }

    private static PhysicalPackageGeometry connector(Vector<String> terminalIds) {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        int pitch = terminalIds.size() == 2 ? 60 : 40;
        for (int index = 0; index < terminalIds.size(); index++) {
            int y = checkedInt(40L + (long) index * pitch);
            terminals.add(terminal(terminalIds.get(index), 90, y, 60, y, 54, y,
                1, 0, 30));
        }
        return geometry(100, 130, terminals, new Rectangle(8, 8, 84, 114),
            new Rectangle(0, 0, 100, 130), new Rectangle(-6, -6, 112, 142));
    }

    private static PhysicalPackageGeometry outputHeader() {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        terminals.add(terminal("1", 20, 30, 20, 10, 20, 6, 0, -1, 35));
        terminals.add(terminal("2", 70, 30, 70, 10, 70, 6, 0, -1, 35));
        return geometry(100, 70, terminals, new Rectangle(8, 8, 84, 54),
            new Rectangle(8, 8, 84, 54), new Rectangle(-6, 0, 112, 70));
    }

    private static PhysicalPackageGeometry smd0805() {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        terminals.add(smdTerminal("1", 15, 30, 35, 30, 35, 8, -1, 0, 24));
        terminals.add(smdTerminal("2", 85, 30, 65, 30, 65, 8, 1, 0, 24));
        return geometry(100, 60, terminals, new Rectangle(30, 15, 40, 30),
            new Rectangle(25, 10, 50, 40), new Rectangle(2, 4, 96, 52));
    }

    private static PhysicalPackageGeometry smdSot23() {
        Vector<PhysicalPackageGeometry.Terminal> terminals =
            new Vector<PhysicalPackageGeometry.Terminal>();
        terminals.add(smdTerminal("1", 20, 72, 40, 48, 10, 42, 0, 1, 22));
        terminals.add(smdTerminal("2", 80, 72, 60, 48, 90, 42, 0, 1, 22));
        terminals.add(smdTerminal("3", 50, 18, 50, 42, 50, 52, 0, -1, 22));
        return geometry(100, 90, terminals, new Rectangle(30, 30, 40, 32),
            new Rectangle(25, 25, 50, 42), new Rectangle(3, 2, 94, 86));
    }

    private static PhysicalPackageGeometry.Terminal smdTerminal(String id, int padX, int padY,
            int connectedBodyX, int connectedBodyY, int liftedEndX, int liftedEndY,
            int escapeDx, int escapeDy, int escapeLength) {
        Point pad = new Point(padX, padY);
        Rectangle padBounds = centered(pad, 24, 28);
        Point connectedBody = new Point(connectedBodyX, connectedBodyY);
        Point liftedEnd = new Point(liftedEndX, liftedEndY);
        PhysicalPackageGeometry.Lead connected = lead(pad, connectedBody, connectedBody);
        PhysicalPackageGeometry.Lead lifted = lead(liftedEnd, connectedBody, liftedEnd);
        return new PhysicalPackageGeometry.Terminal(id, pad, padBounds, pad,
            new Rectangle(padBounds), connected, lifted, escapeDx, escapeDy, escapeLength,
            PcbTerminalAttachment.SURFACE_PAD);
    }

    private static PhysicalPackageGeometry geometry(int width, int height,
            Vector<PhysicalPackageGeometry.Terminal> terminals, Rectangle body,
            Rectangle keepOut, Rectangle courtyard) {
        Rectangle selection = null;
        for (PhysicalPackageGeometry.Terminal terminal : terminals) {
            selection = union(selection, terminal.getPadBounds());
            selection = union(selection, terminal.getBoardPadProbeBounds());
            selection = union(selection, terminal.getConnectedLead().getBounds());
            selection = union(selection, terminal.getLiftedLead().getBounds());
            selection = union(selection, terminal.getComponentLeadProbeBounds());
            selection = union(selection, terminal.getComponentLeadProbeBounds(true));
        }
        selection = union(selection, body);
        selection = expand(selection, 4);
        Rectangle dragSource = union(selection, keepOut);
        Rectangle drag = expand(dragSource, 6);
        return new PhysicalPackageGeometry(width, height, terminals, body, keepOut, courtyard,
            selection, drag);
    }

    private static PhysicalPackageGeometry.Terminal terminal(String id, int padX, int padY,
            int connectedBodyX, int connectedBodyY, int liftedEndX, int liftedEndY,
            int escapeDx, int escapeDy, int escapeLength) {
        Point pad = new Point(padX, padY);
        Rectangle padBounds = centered(pad, 26, 26);
        Rectangle boardProbe = centered(pad, 30, 30);
        Point connectedBody = new Point(connectedBodyX, connectedBodyY);
        Point liftedEnd = new Point(liftedEndX, liftedEndY);
        PhysicalPackageGeometry.Lead connected = lead(pad, connectedBody, connectedBody);
        PhysicalPackageGeometry.Lead lifted = lead(liftedEnd, connectedBody, liftedEnd);
        return new PhysicalPackageGeometry.Terminal(id, pad, padBounds, pad, boardProbe,
            connected, lifted, escapeDx, escapeDy, escapeLength);
    }

    private static PhysicalPackageGeometry.Lead lead(Point endPoint, Point bodyPoint,
            Point componentProbeCenter) {
        int left = checkedInt(Math.min((long) endPoint.x, bodyPoint.x) - 3L);
        int top = checkedInt(Math.min((long) endPoint.y, bodyPoint.y) - 3L);
        int right = checkedInt(Math.max((long) endPoint.x, bodyPoint.x) + 3L);
        int bottom = checkedInt(Math.max((long) endPoint.y, bodyPoint.y) + 3L);
        return new PhysicalPackageGeometry.Lead(endPoint, bodyPoint,
            rectangleFromEdges(left, top, right, bottom), componentProbeCenter,
            centered(componentProbeCenter, 8, 8));
    }

    private static Rectangle centered(Point point, int width, int height) {
        return new Rectangle(checkedInt((long) point.x - width / 2L),
            checkedInt((long) point.y - height / 2L), width, height);
    }

    private static Rectangle expand(Rectangle value, int margin) {
        return new Rectangle(checkedInt((long) value.x - margin),
            checkedInt((long) value.y - margin), checkedInt((long) value.width + margin * 2L),
            checkedInt((long) value.height + margin * 2L));
    }

    private static Rectangle rectangleFromEdges(int left, int top, int right, int bottom) {
        if (right <= left || bottom <= top)
            throw new IllegalArgumentException("Invalid package lead bounds");
        return new Rectangle(left, top, checkedInt((long) right - left),
            checkedInt((long) bottom - top));
    }

    private static Rectangle union(Rectangle first, Rectangle second) {
        if (second == null)
            throw new IllegalArgumentException("Missing package geometry bounds");
        if (first == null)
            return new Rectangle(second);
        long left = Math.min((long) first.x, second.x);
        long top = Math.min((long) first.y, second.y);
        long right = Math.max((long) first.x + first.width,
            (long) second.x + second.width);
        long bottom = Math.max((long) first.y + first.height,
            (long) second.y + second.height);
        return new Rectangle(checkedInt(left), checkedInt(top), checkedInt(right - left),
            checkedInt(bottom - top));
    }

    private static Vector<String> toVector(String[] values) {
        Vector<String> result = new Vector<String>();
        if (values != null)
            for (String value : values)
                result.add(value);
        return result;
    }

    private static int checkedInt(long value) {
        if (value < Integer.MIN_VALUE || value > Integer.MAX_VALUE)
            throw new IllegalArgumentException("Package geometry integer overflow: " + value);
        return (int) value;
    }
}
