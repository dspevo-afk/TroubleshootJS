package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** The E09 powered chips as serviceable parts: one package owns both units and the supply pins. */
final class PoweredChipSpecification implements PhysicalSpecification {
    static final PoweredChipSpecification LM393 =
        new PoweredChipSpecification(PoweredDualChipElm.Kind.LM393_COMPARATOR);

    private final PoweredDualChipElm.Kind kind;

    private PoweredChipSpecification(PoweredDualChipElm.Kind kind) { this.kind = kind; }

    public String getSpecificationId() { return "E09_" + kind.name() + "_V1"; }
    public Vector<PhysicalRating> getRatings() { return new Vector<PhysicalRating>(); }

    String partName() { return "LM393 comparator IC"; }
    String catalogLabel() { return "LM393 dual comparator (DIP-8)"; }
    PhysicalPackage physicalPackage() { return PhysicalPackages.COMPARATOR_DIP_8; }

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
