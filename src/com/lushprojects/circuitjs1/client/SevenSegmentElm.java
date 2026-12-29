package com.lushprojects.circuitjs1.client;

/**
 * E11 single-digit seven-segment display: segments a to g and the decimal point are
 * eight light-emitting diodes sharing one common node, cathodes together or anodes
 * together. The package's two common pins are the same node. Each diode uses the
 * same model as a discrete LED, so segment current is whatever the board's resistors
 * and supply allow, and nothing lights without it.
 *
 * Bounded model: all eight diodes are identical, with no series resistance, reverse
 * breakdown, overcurrent damage or light output beyond what the forward current says.
 */
final class SevenSegmentElm extends CircuitElm {
    static final int DUMP_TYPE = 425;
    /** Package pin order: 1 e, 2 d, 3 COM, 4 c, 5 DP, 6 b, 7 a, 8 COM, 9 f, 10 g. */
    static final String[] PINS = { "E", "D", "COM1", "C", "DP", "B", "A", "COM2", "F", "G" };
    static final int SEGMENT_A = 0, SEGMENT_B = 1, SEGMENT_C = 2, SEGMENT_D = 3, SEGMENT_E = 4,
        SEGMENT_F = 5, SEGMENT_G = 6, SEGMENT_DP = 7, SEGMENTS = 8;
    /** A failed common bond, which no segment index reaches. */
    static final int COMMON = SEGMENTS;
    /** Segment index to package pin, in the order a b c d e f g DP. */
    private static final int[] SEGMENT_PIN = { 6, 5, 3, 1, 0, 8, 9, 4 };
    private static final int COMMON_PIN_1 = 2, COMMON_PIN_2 = 7, COMMON_NODE = 10, POSTS = 10;
    private static final double BOND_OHMS = .05, RELEASED = 1e-9;

    private final boolean commonAnode;
    private Point[] pins;
    private Diode[] diodes;
    /** Failed bonds inside the package, bit per segment plus {@link #COMMON}. */
    private int dead;

    SevenSegmentElm(int x, int y, boolean commonAnode) {
        super(x, y);
        this.commonAnode = commonAnode;
        pins = new Point[POSTS];
        diodes = new Diode[SEGMENTS];
        for (int i = 0; i < SEGMENTS; i++) {
            diodes[i] = new Diode(sim);
            diodes[i].setup(DiodeModel.getModelWithName("default-led"));
        }
        noDiagonal = true;
        setPoints();
    }

    boolean isCommonAnode() { return commonAnode; }

    void setDead(int bond, boolean value) {
        requireBond(bond);
        dead = value ? dead | 1 << bond : dead & ~(1 << bond);
    }

    boolean isDead(int bond) {
        requireBond(bond);
        return (dead & 1 << bond) != 0;
    }

    private static void requireBond(int bond) {
        if (bond < 0 || bond > COMMON)
            throw new IllegalArgumentException("Display has no such internal bond");
    }

    static int pinOf(int segment) { return SEGMENT_PIN[segment]; }

    /** Forward current through one segment, which is all that lights it. */
    double getSegmentCurrent(int segment) {
        if (isDead(segment)) return 0;
        return Math.max(0, diodes[segment].calculateCurrent(forwardVoltage(segment)));
    }

    /** The solver constants behind every segment, for the generation dependency record. */
    static String canonical() {
        DiodeModel model = DiodeModel.getModelWithName("default-led");
        return "E11_DISPLAY;saturation=" + model.saturationCurrent + ";emission=" +
            model.emissionCoefficient + ";bond=" + BOND_OHMS + ";released=" + RELEASED;
    }

    /** The current at which a segment shows full brightness, as for a discrete LED. */
    static double fullBrightnessCurrent() { return .01; }

    private int anode(int segment) { return commonAnode ? COMMON_NODE : SEGMENT_PIN[segment]; }
    private int cathode(int segment) { return commonAnode ? SEGMENT_PIN[segment] : COMMON_NODE; }

    private double forwardVoltage(int segment) {
        return volts[anode(segment)] - volts[cathode(segment)];
    }

    @Override int getPostCount() { return POSTS; }
    @Override int getInternalNodeCount() { return 1; }
    @Override Point getPost(int n) { return pins[n]; }
    @Override int getDumpType() { return DUMP_TYPE; }
    @Override String dump() { return super.dump() + " " + commonAnode + " " + dead; }
    @Override boolean nonLinear() { return true; }
    @Override boolean getConnection(int first, int second) { return true; }

    @Override void setPoints() {
        // Two columns of posts on the solver grid; the board draws the package.
        if (pins == null) return;
        int rows = POSTS / 2;
        for (int i = 0; i < POSTS; i++)
            pins[i] = new Point(x + (i < rows ? 0 : 64), y + 16 * (i % rows));
        setBbox(x, y, x + 64, y + 16 * (rows - 1));
    }

    @Override void reset() {
        super.reset();
        for (int i = 0; i < SEGMENTS; i++) diodes[i].reset();
    }

    @Override void stamp() {
        for (int i = 0; i < POSTS; i++) sim.stampNonLinear(nodes[i]);
        sim.stampNonLinear(nodes[COMMON_NODE]);
        for (int i = 0; i < SEGMENTS; i++) diodes[i].stamp(nodes[anode(i)], nodes[cathode(i)]);
    }

    private double commonConductance() { return isDead(COMMON) ? RELEASED : 1 / BOND_OHMS; }

    @Override void doStep() {
        sim.stampConductance(nodes[COMMON_PIN_1], nodes[COMMON_PIN_2], 1 / BOND_OHMS);
        sim.stampConductance(nodes[COMMON_PIN_1], nodes[COMMON_NODE], commonConductance());
        for (int i = 0; i < SEGMENTS; i++) {
            // Keeps a segment pin with nothing on it, or a failed one, out of a singular matrix.
            sim.stampConductance(nodes[anode(i)], nodes[cathode(i)], RELEASED);
            if (!isDead(i)) diodes[i].doStep(forwardVoltage(i));
        }
    }

    @Override double getCurrentIntoNode(int n) {
        double current = 0;
        for (int i = 0; i < SEGMENTS; i++) {
            double forward = forwardVoltage(i);
            double through = forward * RELEASED + (isDead(i) ? 0 : diodes[i].calculateCurrent(forward));
            if (n == anode(i)) current -= through;
            if (n == cathode(i)) current += through;
        }
        double link = (volts[COMMON_PIN_2] - volts[COMMON_PIN_1]) / BOND_OHMS;
        double bond = (volts[COMMON_NODE] - volts[COMMON_PIN_1]) * commonConductance();
        if (n == COMMON_PIN_1) current += link + bond;
        if (n == COMMON_PIN_2) current -= link;
        return current;
    }

    @Override void draw(Graphics g) {
        for (int i = 0; i < pins.length; i++) drawPost(g, pins[i]);
    }

    @Override void getInfo(String[] arr) {
        arr[0] = "seven-segment display";
        arr[1] = commonAnode ? "common anode" : "common cathode";
    }
}
