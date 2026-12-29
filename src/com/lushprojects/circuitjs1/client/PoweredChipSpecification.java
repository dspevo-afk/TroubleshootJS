package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** The E09 powered chips as serviceable parts: one package owns both units and the supply pins. */
final class PoweredChipSpecification implements PhysicalSpecification {
    static final PoweredChipSpecification LM393 =
        new PoweredChipSpecification(PoweredDualChipElm.Kind.LM393_COMPARATOR);
    static final PoweredChipSpecification HC2G00 =
        new PoweredChipSpecification(PoweredDualChipElm.Kind.HC2G00_NAND);
    static final PoweredChipSpecification LVC1G74 =
        new PoweredChipSpecification(PoweredDualChipElm.Kind.LVC1G74_FLIPFLOP);
    static final PoweredChipSpecification HC393 =
        new PoweredChipSpecification(PoweredDualChipElm.Kind.HC393_COUNTER);

    private final PoweredDualChipElm.Kind kind;

    private PoweredChipSpecification(PoweredDualChipElm.Kind kind) { this.kind = kind; }

    public String getSpecificationId() { return "E09_" + kind.name() + "_V1"; }
    public Vector<PhysicalRating> getRatings() { return new Vector<PhysicalRating>(); }

    String partName() {
        switch (kind) {
        case HC2G00_NAND: return "74HC2G00 dual NAND IC";
        case LVC1G74_FLIPFLOP: return "74LVC1G74 flip-flop IC";
        case HC393_COUNTER: return "74HC393 counter IC";
        default: return "LM393 comparator IC";
        }
    }
    /** The number printed on the package. */
    String marking() {
        switch (kind) {
        case HC2G00_NAND: return "74HC2G00";
        case LVC1G74_FLIPFLOP: return "74LVC1G74";
        case HC393_COUNTER: return "74HC393";
        default: return "LM393";
        }
    }
    String catalogLabel() {
        switch (kind) {
        case HC2G00_NAND: return "74HC2G00 dual NAND gate (DIP-8 adapter)";
        case LVC1G74_FLIPFLOP: return "74LVC1G74 D flip-flop (DIP-8 adapter)";
        case HC393_COUNTER: return "74HC393 dual 4-bit counter (DIP-14)";
        default: return "LM393 dual comparator (DIP-8)";
        }
    }
    PhysicalPackage physicalPackage() {
        switch (kind) {
        case HC2G00_NAND: return PhysicalPackages.LOGIC_DIP_8;
        case LVC1G74_FLIPFLOP: return PhysicalPackages.FLIPFLOP_DIP_8;
        case HC393_COUNTER: return PhysicalPackages.COUNTER_DIP_14;
        default: return PhysicalPackages.COMPARATOR_DIP_8;
        }
    }

    Vector<CircuitElm> createBacking(int x, int y) {
        Vector<CircuitElm> elements = new Vector<CircuitElm>();
        elements.add(new PoweredDualChipElm(x, y, kind));
        return elements;
    }

    static void requireBacking(PhysicalSpecification spec, PhysicalPackage pkg, Vector<CircuitElm> elements) {
        if (!(spec instanceof PoweredChipSpecification) ||
                pkg != ((PoweredChipSpecification)spec).physicalPackage() || elements == null ||
                elements.size() != 1 || !(elements.get(0) instanceof PoweredDualChipElm) ||
                ((PoweredDualChipElm)elements.get(0)).getKind() != ((PoweredChipSpecification)spec).kind)
            throw new IllegalArgumentException("Powered chip requires its declared single backing");
    }
}
