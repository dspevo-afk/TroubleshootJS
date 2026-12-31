package com.lushprojects.circuitjs1.client;

/** Family-neutral metadata mapping for the currently generated fault effects. */
final class GeneratedFaultServiceabilityCatalog {
    private static final String[] OBSERVE_COMPONENT = {
        GeneratedFaultServiceability.OBSERVE_COMPONENT_TERMINALS
    };
    private static final String[] OBSERVE_PUBLIC = {
        GeneratedFaultServiceability.OBSERVE_PUBLIC_TERMINALS
    };
    private static final String[] OBSERVE_CONNECTOR = {
        GeneratedFaultServiceability.OBSERVE_CONNECTOR_CONTACT
    };
    private static final String[] ISOLATE_REMOVE = { WorkbenchOperation.REMOVE };
    private static final String[] ISOLATE_LEAD = { WorkbenchOperation.LIFT_LEAD };
    private static final String[] REPAIR_REPLACE = {
        WorkbenchOperation.CATALOG_INSTALL
    };
    private static final String[] REPAIR_JUMPER = {
        WorkbenchOperation.SOLDER_JUMPER
    };
    private static final String[] WORKFLOW_LEAD = {
        WorkbenchOperation.RECONNECT_LEAD
    };

    private GeneratedFaultServiceabilityCatalog() { }

    static GeneratedFaultServiceability forFault(GeneratedFault fault) {
        if (fault == null)
            throw new IllegalArgumentException("Missing fault for serviceability metadata");
        String componentId = fault.getTargetComponentId();
        switch (fault.getType()) {
        case CAPACITOR_OPEN:
            return capacitorLeadOpen(componentId, "+");
        case NMOS_GATE_OPEN:
            return serviceable(GeneratedFaultLocus.terminalAttachment(componentId, "G"),
                OBSERVE_PUBLIC, ISOLATE_LEAD, REPAIR_REPLACE, WORKFLOW_LEAD);
        case CONNECTOR_OPEN_PATH:
            // The contact has a semantic identity, but there is deliberately no
            // repair primitive yet.  The candidate remains incompatible.
            return new GeneratedFaultServiceability(
                GeneratedFaultLocus.connectorContact(componentId, "1"),
                OBSERVE_CONNECTOR, ISOLATE_REMOVE, new String[0],
                GeneratedBoardOperationIds.CUSTOMER_RETEST);
        case TRACE_CRACK:
            // A copper crack has a stable trace path (the fault's target id) rather than a
            // part. The player isolates it with ordinary measurements and bypasses it.
            return new GeneratedFaultServiceability(
                GeneratedFaultLocus.traceSegment(componentId),
                OBSERVE_COMPONENT, new String[0], REPAIR_JUMPER,
                GeneratedBoardOperationIds.CUSTOMER_RETEST);
        case LOAD_PATH_OPEN:
            // Option B: preserve the solver effect for forced developer routes,
            // but do not claim a physical copper owner or player repair.
            return new GeneratedFaultServiceability(
                GeneratedFaultLocus.traceSegment("NPN_LOAD_PATH"),
                OBSERVE_COMPONENT, new String[0], new String[0],
                GeneratedBoardOperationIds.CUSTOMER_RETEST);
        case RESISTOR_OPEN:
        case RELAY_COIL_OPEN:
        case RELAY_CONTACT_OPEN:
        case RESISTOR_INCORRECT_VALUE:
        case LED_OPEN:
        case DIODE_OPEN:
        case DIODE_SHORT:
        case CAPACITOR_SHORT:
        case TRANSISTOR_CE_OPEN:
        case TRANSISTOR_CE_SHORT:
        case BASE_RESISTOR_OPEN:
        case NMOS_DS_OPEN:
        case NMOS_DS_SHORT:
        case IC_OUTPUT_OPEN:
        case DISPLAY_BOND_OPEN:
        case IC_INTERNAL_FAILURE:
        case RESISTOR_INTERMITTENT_OPEN:
        case RELAY_COIL_DROPOUT:
        case RELAY_CONTACT_INTERMITTENT:
        case DIODE_LEAK:
        case CAPACITOR_LEAK:
        case CAPACITOR_INCORRECT_VALUE:
            return serviceable(GeneratedFaultLocus.componentInternal(componentId),
                fault.getType() == GeneratedFaultType.TRANSISTOR_CE_OPEN ||
                fault.getType() == GeneratedFaultType.TRANSISTOR_CE_SHORT ||
                fault.getType() == GeneratedFaultType.NMOS_DS_OPEN ||
                fault.getType() == GeneratedFaultType.NMOS_DS_SHORT ||
                fault.getType() == GeneratedFaultType.IC_OUTPUT_OPEN ||
                fault.getType() == GeneratedFaultType.DISPLAY_BOND_OPEN ||
                fault.getType() == GeneratedFaultType.IC_INTERNAL_FAILURE ?
                    OBSERVE_PUBLIC : OBSERVE_COMPONENT,
                ISOLATE_REMOVE, REPAIR_REPLACE);
        default:
            return null;
        }
    }

    /** An open capacitor lead: "+" on a polarized part, "1" on a ceramic. */
    static GeneratedFaultServiceability capacitorLeadOpen(String componentId, String terminal) {
        return serviceable(GeneratedFaultLocus.terminalAttachment(componentId, terminal),
            OBSERVE_COMPONENT, ISOLATE_LEAD, REPAIR_REPLACE, WORKFLOW_LEAD);
    }

    private static GeneratedFaultServiceability serviceable(GeneratedFaultLocus locus,
            String[] observations, String[] isolations, String[] repairs) {
        return new GeneratedFaultServiceability(locus, observations, isolations, repairs,
            GeneratedBoardOperationIds.CUSTOMER_RETEST);
    }

    private static GeneratedFaultServiceability serviceable(GeneratedFaultLocus locus,
            String[] observations, String[] isolations, String[] repairs,
            String[] workflows) {
        return new GeneratedFaultServiceability(locus, observations, isolations, repairs,
            workflows, GeneratedBoardOperationIds.CUSTOMER_RETEST);
    }
}
