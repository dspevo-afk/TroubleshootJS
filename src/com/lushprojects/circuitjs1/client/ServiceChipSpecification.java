package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * The E12 chips as serviceable parts. Parts of one group share a package and
 * pinout: any of them fits the footprint, the shop offers each, and only the right
 * one does the board's job.
 */
final class ServiceChipSpecification implements PhysicalSpecification {
    private interface Factory { ServiceChipElm create(int x, int y); }

    static final ServiceChipSpecification ULN2003 = new ServiceChipSpecification("E12_ULN2003_V1",
        "DRIVER", "ULN2003", "ULN2003", "ULN2003 driver IC", "ULN2003 seven-channel driver (DIP-16)",
        new Factory() { public ServiceChipElm create(int x, int y) { return new DarlingtonArrayElm(x, y); } });
    static final ServiceChipSpecification SUPERVISOR_450 = supervisor(4.5, "MCP120-450", "4.50 V");
    static final ServiceChipSpecification SUPERVISOR_290 = supervisor(2.9, "MCP120-300", "2.90 V");
    static final ServiceChipSpecification TL431 = new ServiceChipSpecification("E12_TL431_V1",
        "REFERENCE", "TL431", "TL431", "TL431 reference", "TL431 adjustable shunt reference (TO-92)",
        new Factory() { public ServiceChipElm create(int x, int y) { return new ShuntReferenceElm(x, y); } });
    static final ServiceChipSpecification ANALOG_SPDT = new ServiceChipSpecification("E12_LVC1G3157_V1",
        "SWITCH", "LVC1G3157", "1G3157", "74LVC1G3157 analog switch",
        "74LVC1G3157 analog switch (DIP-8 adapter)",
        new Factory() { public ServiceChipElm create(int x, int y) { return new AnalogSpdtElm(x, y); } });

    static final ServiceChipSpecification L9110 = new ServiceChipSpecification("E14_L9110_V1",
        "MOTOR", "L9110", "L9110", "L9110 motor driver", "L9110 motor driver (DIP-8)",
        new Factory() { public ServiceChipElm create(int x, int y) { return new MotorBridgeElm(x, y); } });

    static final ServiceChipSpecification SR_LATCH = new ServiceChipSpecification("E10_SR_LATCH_V1",
        "LATCH", "SR_LATCH", "SR", "SR latch IC", "Set-reset latch (DIP-8 adapter)",
        new Factory() { public ServiceChipElm create(int x, int y) { return new SrLatchElm(x, y); } });
    static final ServiceChipSpecification JK_FLIPFLOP = new ServiceChipSpecification("E10_JK_V1",
        "JK", "JK_FLIPFLOP", "JK", "JK flip-flop IC", "JK flip-flop (DIP-8 adapter)",
        new Factory() { public ServiceChipElm create(int x, int y) { return new JkFlipFlopChipElm(x, y); } });
    static final ServiceChipSpecification HC164 = new ServiceChipSpecification("E10_HC164_V1",
        "SHIFT", "HC164", "74HC164", "74HC164 shift register IC", "74HC164 8-bit shift register (DIP-14)",
        new Factory() { public ServiceChipElm create(int x, int y) { return new ShiftRegisterChipElm(x, y); } });

    static final ServiceChipSpecification MOC3063 = new ServiceChipSpecification("E13_MOC3063_V1",
        "OPTOTRIAC", "MOC3063", "MOC3063", "MOC3063 optotriac", "MOC3063 zero-cross optotriac (DIP-6)",
        new Factory() { public ServiceChipElm create(int x, int y) { return new ZeroCrossOptoTriacElm(x, y); } });
    static final ServiceChipSpecification BT136 = new ServiceChipSpecification("E13_BT136_V1",
        "TRIAC", "BT136", "BT136", "BT136 triac", "BT136 triac (TO-220)",
        new Factory() { public ServiceChipElm create(int x, int y) { return new TriacChipElm(x, y); } });

    static final ServiceChipSpecification MCU_FAN = controller(true, "MCU2_C8_FAN_V1", "C8-FAN1",
        "TSJ-C8 controller", "TSJ-C8 controller programmed for fan control (DIP-8)");
    static final ServiceChipSpecification MCU_BLANK = controller(false, "MCU2_C8_BLANK_V1", "C8-BLANK",
        "TSJ-C8 controller, blank", "TSJ-C8 controller, blank and unprogrammed (DIP-8)");

    private static ServiceChipSpecification controller(final boolean programmed, String id, String marking,
            String partName, String catalogLabel) {
        return new ServiceChipSpecification(id, "MCU", programmed ? "TSJ_C8_FAN1" : "TSJ_C8_BLANK", marking,
            partName, catalogLabel, new Factory() {
                public ServiceChipElm create(int x, int y) {
                    return new ApplianceControllerElm(x, y, programmed);
                }
            });
    }

    private static ServiceChipSpecification supervisor(final double threshold, String part, String volts) {
        return new ServiceChipSpecification("E12_" + VoltageSupervisorElm.modelFor(threshold) + "_V1",
            "SUPERVISOR", VoltageSupervisorElm.modelFor(threshold), part, part + " supervisor",
            part + " reset supervisor, " + volts + " (TO-92)",
            new Factory() {
                public ServiceChipElm create(int x, int y) {
                    return new VoltageSupervisorElm(x, y, threshold);
                }
            });
    }

    private final String id, group, model, marking, partName, catalogLabel;
    private final Factory factory;

    private ServiceChipSpecification(String id, String group, String model, String marking,
            String partName, String catalogLabel, Factory factory) {
        this.id = id;
        this.group = group;
        this.model = model;
        this.marking = marking;
        this.partName = partName;
        this.catalogLabel = catalogLabel;
        this.factory = factory;
    }

    public String getSpecificationId() { return id; }
    public Vector<PhysicalRating> getRatings() { return new Vector<PhysicalRating>(); }

    String catalogId() { return id + "_STANDARD"; }
    String marking() { return marking; }
    String partName() { return partName; }
    String catalogLabel() { return catalogLabel; }

    boolean fitsWith(ServiceChipSpecification other) { return group.equals(other.group); }

    /** Every part of this group, in the order the shop lists them. */
    Vector<ServiceChipSpecification> alternatives() {
        Vector<ServiceChipSpecification> result = new Vector<ServiceChipSpecification>();
        for (ServiceChipSpecification spec : new ServiceChipSpecification[] {
                ULN2003, SUPERVISOR_450, SUPERVISOR_290, TL431, ANALOG_SPDT, L9110, SR_LATCH, JK_FLIPFLOP, HC164,
                MOC3063, BT136, MCU_FAN, MCU_BLANK })
            if (fitsWith(spec)) result.add(spec);
        return result;
    }

    PhysicalPackage physicalPackage() {
        if ("DRIVER".equals(group)) return PhysicalPackages.DRIVER_DIP_16;
        if ("SUPERVISOR".equals(group)) return PhysicalPackages.SUPERVISOR_TO92;
        if ("REFERENCE".equals(group)) return PhysicalPackages.REFERENCE_TO92;
        if ("LATCH".equals(group)) return PhysicalPackages.LATCH_DIP_8;
        if ("JK".equals(group)) return PhysicalPackages.JK_DIP_8;
        if ("SHIFT".equals(group)) return PhysicalPackages.SHIFT_DIP_14;
        if ("OPTOTRIAC".equals(group)) return PhysicalPackages.OPTOTRIAC_DIP_6;
        if ("TRIAC".equals(group)) return PhysicalPackages.TRIAC_TO220_3;
        if ("MCU".equals(group)) return PhysicalPackages.MCU_DIP_8;
        return "MOTOR".equals(group) ? PhysicalPackages.MOTOR_DIP_8 : PhysicalPackages.SWITCH_DIP_8;
    }

    Vector<CircuitElm> createBacking(int x, int y) {
        Vector<CircuitElm> elements = new Vector<CircuitElm>();
        elements.add(factory.create(x, y));
        return elements;
    }

    static void requireBacking(PhysicalSpecification spec, PhysicalPackage pkg, Vector<CircuitElm> elements) {
        if (!(spec instanceof ServiceChipSpecification) ||
                pkg != ((ServiceChipSpecification) spec).physicalPackage() || elements == null ||
                elements.size() != 1 || !(elements.get(0) instanceof ServiceChipElm) ||
                !((ServiceChipElm) elements.get(0)).model().equals(((ServiceChipSpecification) spec).model))
            throw new IllegalArgumentException("Chip requires its declared single backing");
    }
}
