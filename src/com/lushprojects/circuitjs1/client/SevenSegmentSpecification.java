package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * The E11 displays as serviceable parts. Both polarities share one package and pinout,
 * so either fits the footprint and only the right one lights.
 */
final class SevenSegmentSpecification implements PhysicalSpecification {
    static final SevenSegmentSpecification COMMON_CATHODE = new SevenSegmentSpecification(false);
    static final SevenSegmentSpecification COMMON_ANODE = new SevenSegmentSpecification(true);

    private final boolean commonAnode;

    private SevenSegmentSpecification(boolean commonAnode) { this.commonAnode = commonAnode; }

    public String getSpecificationId() { return commonAnode ? "E11_DISPLAY_CA_V1" : "E11_DISPLAY_CC_V1"; }
    public Vector<PhysicalRating> getRatings() { return new Vector<PhysicalRating>(); }

    boolean isCommonAnode() { return commonAnode; }
    String catalogId() { return getSpecificationId() + "_STANDARD"; }
    String partName() {
        return commonAnode ? "common-anode display" : "common-cathode display";
    }
    String catalogLabel() {
        return "Seven-segment display, " + (commonAnode ? "common anode" : "common cathode") +
            " (10-pin)";
    }

    Vector<CircuitElm> createBacking(int x, int y) {
        Vector<CircuitElm> elements = new Vector<CircuitElm>();
        elements.add(new SevenSegmentElm(x, y, commonAnode));
        return elements;
    }

    static void requireBacking(PhysicalSpecification spec, PhysicalPackage pkg, Vector<CircuitElm> elements) {
        if (!(spec instanceof SevenSegmentSpecification) || pkg != PhysicalPackages.SEVEN_SEGMENT_10 ||
                elements == null || elements.size() != 1 || !(elements.get(0) instanceof SevenSegmentElm) ||
                ((SevenSegmentElm) elements.get(0)).isCommonAnode() !=
                    ((SevenSegmentSpecification) spec).commonAnode)
            throw new IllegalArgumentException("Seven-segment display requires its declared single backing");
    }
}
