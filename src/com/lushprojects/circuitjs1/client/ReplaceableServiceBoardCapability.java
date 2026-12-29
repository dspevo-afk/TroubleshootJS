package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** Catalog and service ownership for declared finite service packages. */
final class ReplaceableServiceBoardCapability implements PhysicalBoardRuntimeCapability,
        PhysicalBoardInstallationProvider.Scoped, WorkbenchPartsProvider {
    private final ServiceComponentSlot slot;
    private final PhysicalPartInventory<PhysicalServicePart> inventory;
    private final PhysicalServicePart original;

    ReplaceableServiceBoardCapability(ServiceComponentSlot slot,
            PhysicalPartInventory<PhysicalServicePart> inventory, PhysicalServicePart original) {
        this.slot = slot; this.inventory = inventory; this.original = original;
    }
    public String getCapabilityId() { return "SERVICE_" + getComponentId(); }
    public String getComponentId() { return slot.getComponentId(); }
    public PhysicalMutationSlot getMutationSlot() { return slot; }
    public PhysicalPartInventory<?> getMutationInventory() { return inventory; }
    PhysicalPartInventory<PhysicalServicePart> inventory() { return inventory; }
    PhysicalServicePart original() { return original; }
    String catalogId() {
        return (original.hasTypedPowerRecipe() || original.getSpecification() instanceof FuseSpecification ?
            original.getSpecification().getSpecificationId() :
            original.getPackage().getId()) + "_STANDARD";
    }
    /** A display is also sold in the other polarity, which fits the footprint and stays dark. */
    PhysicalSpecification catalogSpecification(String catalogId) {
        if (original.getSpecification() instanceof ServiceChipSpecification) {
            for (ServiceChipSpecification spec :
                    ((ServiceChipSpecification)original.getSpecification()).alternatives())
                if (spec.catalogId().equals(catalogId)) return spec;
            return null;
        }
        if (original.getSpecification() instanceof SevenSegmentSpecification) {
            for (SevenSegmentSpecification spec : displays())
                if (spec.catalogId().equals(catalogId)) return spec;
            return null;
        }
        return catalogId().equals(catalogId) ? original.getSpecification() : null;
    }
    private static SevenSegmentSpecification[] displays() {
        return new SevenSegmentSpecification[] {
            SevenSegmentSpecification.COMMON_CATHODE, SevenSegmentSpecification.COMMON_ANODE };
    }
    String catalogLabel(PhysicalSpecification spec) {
        if (spec instanceof ServiceChipSpecification) return ((ServiceChipSpecification)spec).catalogLabel();
        return spec instanceof SevenSegmentSpecification ?
            ((SevenSegmentSpecification)spec).catalogLabel() : catalogLabel();
    }
    String catalogLabel() {
        if (original.getSpecification() instanceof ServiceChipSpecification)
            return ((ServiceChipSpecification)original.getSpecification()).catalogLabel();
        if (original.getSpecification() instanceof SevenSegmentSpecification)
            return ((SevenSegmentSpecification)original.getSpecification()).catalogLabel();
        if (original.getSpecification() instanceof InductorSpecification)
            return ((InductorSpecification)original.getSpecification()).catalogLabel();
        if (original.getSpecification() instanceof ZenerSpecification)
            return ((ZenerSpecification)original.getSpecification()).catalogLabel();
        if (original.getSpecification() instanceof OptocouplerSpecification)
            return ((OptocouplerSpecification)original.getSpecification()).catalogLabel();
        if (original.getSpecification() instanceof Timer555Specification)
            return ((Timer555Specification)original.getSpecification()).catalogLabel();
        if (original.getSpecification() instanceof PoweredChipSpecification)
            return ((PoweredChipSpecification)original.getSpecification()).catalogLabel();
        if (original.getSpecification() instanceof FuseSpecification)
            return ((FuseSpecification)original.getSpecification()).catalogLabel();
        if (original.isFactoryLink()) return "Raised insulated factory link (50 mOhm)";
        if (!original.isConnector()) return "250 mA fuse";
        return original.getPackage().isEquivalentTo(PhysicalPackages.THROUGH_HOLE_OUTPUT_HEADER_2) ?
            "2-pin output header" : "2-pin terminal connector";
    }
    public PhysicalSlotMutationProvider install(CirSim sim, GeneratedBoardInstance instance,
            BoardModificationController modifications, double initialSimulationTime) {
        return new ServiceSlotController(sim, instance, modifications, this);
    }
    public String getCatalogTitle() { return "Replacement Catalog"; }
    public String getInstallNewLabel() {
        String kind = original.getSpecification() instanceof InductorSpecification ? "inductor" :
            original.getSpecification() instanceof ZenerSpecification ? "zener diode" :
            original.getSpecification() instanceof OptocouplerSpecification ? "optocoupler" :
            original.getSpecification() instanceof Timer555Specification ? "555 timer IC" :
            original.getSpecification() instanceof PoweredChipSpecification ?
                ((PoweredChipSpecification)original.getSpecification()).partName() :
            original.getSpecification() instanceof SevenSegmentSpecification ? "display" :
            original.getSpecification() instanceof ServiceChipSpecification ?
                ((ServiceChipSpecification)original.getSpecification()).partName() :
            original.isFactoryLink() ? "factory link" : original.isConnector() ? "connector" : "fuse";
        return "Install new " + kind;
    }
    public boolean showOccupiedMessageWhenPowered() { return false; }
    public Vector<WorkbenchCatalogEntry> getCatalogEntries() {
        Vector<WorkbenchCatalogEntry> result = new Vector<WorkbenchCatalogEntry>();
        if (original.getSpecification() instanceof SevenSegmentSpecification) {
            for (SevenSegmentSpecification spec : displays())
                result.add(new WorkbenchCatalogEntry(spec.catalogId(), spec.catalogLabel()));
        } else if (original.getSpecification() instanceof ServiceChipSpecification) {
            for (ServiceChipSpecification spec :
                    ((ServiceChipSpecification)original.getSpecification()).alternatives())
                result.add(new WorkbenchCatalogEntry(spec.catalogId(), spec.catalogLabel()));
        } else result.add(new WorkbenchCatalogEntry(catalogId(), catalogLabel()));
        return result;
    }
    public Vector<PhysicalPart<?>> getLooseParts() {
        Vector<PhysicalPart<?>> result = new Vector<PhysicalPart<?>>();
        result.addAll(inventory.getLooseParts()); return result;
    }
    public String getPartLabel(PhysicalPart<?> part) {
        if (part == null || inventory.get(part.getId()) != part)
            throw new IllegalArgumentException("Foreign service inventory part");
        return part.getPlayerVisibleNameplate().getDisplayName();
    }
    public PhysicalPart<?> getPart(String id) { return inventory.get(id); }
    public boolean ownsPart(String id) { return inventory.contains(id); }
}
