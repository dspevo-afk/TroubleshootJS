package com.lushprojects.circuitjs1.client;

/**
 * A small serviceable chip with its own solver behavior: two columns of posts, a
 * bit for each internal failure a generated fault can set, and outputs that follow
 * the previous accepted step. {@link ServiceChipSpecification} sells and fits them.
 */
abstract class ServiceChipElm extends CircuitElm {
    static final double RELEASED = 1e-9;

    private Point[] pins;
    private int failures;

    ServiceChipElm(int x, int y, int pinCount) {
        super(x, y);
        pins = new Point[pinCount];
        // The base constructor sized the nodes before the pin count was known.
        allocNodes();
        noDiagonal = true;
        setPoints();
    }

    /** Which part this element is, matched against the specification that fits it. */
    abstract String model();
    /** Every solver constant, for the generation dependency record. */
    abstract String canonical();
    abstract int failureModes();

    final void setFailed(int mode, boolean failed) {
        requireMode(mode);
        failures = failed ? failures | 1 << mode : failures & ~(1 << mode);
    }

    final boolean isFailed(int mode) {
        requireMode(mode);
        return (failures & 1 << mode) != 0;
    }

    private void requireMode(int mode) {
        if (mode < 0 || mode >= failureModes())
            throw new IllegalArgumentException("Chip has no such internal failure");
    }

    @Override int getPostCount() { return pins == null ? 2 : pins.length; }
    @Override Point getPost(int n) { return pins[n]; }
    @Override String dump() { return super.dump() + " " + failures; }
    @Override boolean nonLinear() { return true; }
    @Override boolean getConnection(int first, int second) { return true; }

    @Override void setPoints() {
        // Posts sit on the solver grid; the board draws the package.
        if (pins == null) return;
        int rows = (pins.length + 1) / 2;
        for (int i = 0; i < pins.length; i++)
            pins[i] = new Point(x + (i < rows ? 0 : 64), y + 16 * (i % rows));
        setBbox(x, y, x + 64, y + 16 * (rows - 1));
    }

    @Override void stamp() {
        for (int i = 0; i < getPostCount(); i++) sim.stampNonLinear(nodes[i]);
    }

    final void conductance(int first, int second, double siemens) {
        sim.stampConductance(nodes[first], nodes[second], siemens);
    }

    @Override void draw(Graphics g) {
        for (int i = 0; i < pins.length; i++) drawPost(g, pins[i]);
    }
}
