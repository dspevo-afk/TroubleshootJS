package com.lushprojects.circuitjs1.client;

import java.util.Collections;
import java.util.Vector;

/** Admission boundary for physical ownership and reachable service actions. */
final class GeneratedFaultServiceabilityAdmission {
    private GeneratedFaultServiceabilityAdmission() { }

    static boolean isAdmitted(GeneratedFaultCandidate candidate) {
        return candidate != null && candidate.isAdmitted();
    }

    /**
     * Returns the one normal candidate population used by selection, metric
     * calculation, and diagnostic proof.  A duplicate semantic key is an
     * invalid catalog: rejecting it keeps collection order from deciding
     * which physical/electrical record is silently proved.
     */
    static Vector<GeneratedFaultCandidate> getAdmittedCandidates(
            Vector<GeneratedFaultCandidate> candidates) {
        Vector<GeneratedFaultCandidate> result = new Vector<GeneratedFaultCandidate>();
        if (candidates == null) return result;
        Vector<String> keys = new Vector<String>();
        for (GeneratedFaultCandidate candidate : candidates) {
            if (!isAdmitted(candidate)) continue;
            String key = candidate.getHypothesisKey();
            if (keys.contains(key))
                throw new IllegalArgumentException("Duplicate admitted hypothesis key: " + key);
            keys.add(key);
            result.add(candidate);
        }
        return result;
    }

    static int getAdmittedCandidateCount(Vector<GeneratedFaultCandidate> candidates) {
        return getAdmittedCandidates(candidates).size();
    }

    static Vector<String> getHypothesisKeys(Vector<GeneratedFaultCandidate> candidates) {
        Vector<String> result = new Vector<String>();
        for (GeneratedFaultCandidate candidate : getAdmittedCandidates(candidates))
            result.add(candidate.getHypothesisKey());
        Collections.sort(result);
        return result;
    }

    /**
     * Checks that a proof receipt covers precisely the canonical admitted
     * hypothesis population.  Proof callers must use this boundary instead
     * of comparing only a count, since a same-size population can still have
     * silently substituted a different fault.
     */
    static void validateHypothesisPopulation(Vector<GeneratedFaultCandidate> candidates,
            Vector<String> provedHypothesisKeys) {
        if (provedHypothesisKeys == null)
            throw new IllegalArgumentException("Missing proved hypothesis population");
        Vector<String> actual = new Vector<String>();
        for (String key : provedHypothesisKeys) {
            if (key == null || key.length() == 0)
                throw new IllegalArgumentException("Proof has a missing hypothesis key");
            if (actual.contains(key))
                throw new IllegalArgumentException("Proof has a duplicate hypothesis key: " + key);
            actual.add(key);
        }
        Collections.sort(actual);
        Vector<String> expected = getHypothesisKeys(candidates);
        if (!expected.equals(actual))
            throw new IllegalStateException("Candidate/proof hypothesis population diverged");
    }

    static void validateCandidate(GeneratedFaultCandidate candidate) {
        if (candidate == null || candidate.getServiceability() == null)
            throw new IllegalArgumentException("Fault candidate has no physical serviceability contract");
        GeneratedFaultServiceability serviceability = candidate.getServiceability();
        if (!serviceability.isAdmissible())
            throw new IllegalArgumentException("Fault candidate has no reachable repair primitive: " +
                candidate.getFault().getId());
        if (!serviceability.hasOnlyKnownActionIds())
            throw new IllegalArgumentException("Fault candidate contains a reserved or unknown action: " +
                candidate.getFault().getId());
        validateLocusIdentity(serviceability.getLocus());
    }

    static void validate(GeneratedBoardInstance instance, GeneratedFaultBinding binding) {
        if (instance == null || binding == null)
            throw new IllegalArgumentException("Missing physical fault admission context");
        GeneratedFaultCandidate selectedCandidate = null;
        for (GeneratedFaultCandidate candidate : instance.getFaultCandidates())
            if (candidate != null && candidate.getBinding() == binding) {
                selectedCandidate = candidate;
                break;
            }
        if (selectedCandidate == null || !isAdmitted(selectedCandidate))
            throw new IllegalArgumentException(
                "Selected fault is not an admitted candidate owned by the board");
        // Validate the actual catalog record.  Wrapping the binding in a new
        // compatible candidate would let an incompatible/developer-only
        // record cross this normal challenge boundary.
        validateCandidate(selectedCandidate);
        GeneratedFaultServiceability serviceability = binding.getServiceability();
        if (serviceability == null)
            throw new IllegalArgumentException("Selected fault has no physical serviceability contract");
        GeneratedFaultLocus locus = serviceability.getLocus();
        validateLocusIdentity(locus);
        if (locus.getType() == GeneratedFaultLocusType.TRACE_SEGMENT) {
            validateTraceFault(instance, binding, serviceability);
            return;
        }
        BoardComponent component = instance.getBoard().getComponent(locus.getComponentId());
        PhysicalBoardSlot slot = instance.getPhysicalBoardRuntime().getSlot(locus.getComponentId());
        if (component == null || slot == null || slot.getInstalledPart() == null)
            throw new IllegalArgumentException("Fault physical owner is not installed: " +
                locus.getOwnerId());
        PhysicalPart<?> installed = slot.getInstalledPart();
        if (!(installed instanceof GeneratedFaultOwningPart) ||
                !((GeneratedFaultOwningPart) installed).ownsGeneratedFault(binding))
            throw new IllegalArgumentException("Fault physical owner is not the original bound part: " +
                locus.getOwnerId());
        if (locus.getType() == GeneratedFaultLocusType.TERMINAL_ATTACHMENT ||
                locus.getType() == GeneratedFaultLocusType.CONNECTOR_CONTACT) {
            if (!slot.getTerminalIds().contains(locus.getTerminalId()) ||
                    instance.getConnectionBindings().getForComponentOrEmpty(
                        locus.getComponentId()).isEmpty())
                throw new IllegalArgumentException("Fault terminal has no physical connection binding: " +
                    locus.getOwnerId());
        }
        if (locus.getType() == GeneratedFaultLocusType.CONNECTOR_CONTACT &&
                !slot.getPhysicalPackage().isConnector())
            throw new IllegalArgumentException("Connector fault owner is not a connector: " +
                locus.getComponentId());
        if (serviceability.getRepairActionIds().contains(WorkbenchOperation.CATALOG_INSTALL) &&
                instance.getPhysicalBoardRuntime().getWorkbenchPartsProvider(
                    locus.getComponentId()) == null)
            throw new IllegalArgumentException("Fault owner has no replacement provider: " +
                locus.getComponentId());
        if (!GeneratedBoardOperationIds.CUSTOMER_RETEST.equals(
                serviceability.getCustomerRetestOperationId()) ||
                instance.getOperationCatalog().find(GeneratedBoardOperationIds.CUSTOMER_RETEST) == null)
            throw new IllegalArgumentException("Fault has no Task 39 customer retest operation");
        validateExecutableRuntimeContracts(instance, binding, serviceability);
    }

    /**
     * E08: a trace fault is admitted only as a real solver crack on a board whose family has
     * copper repair, with exactly one repair: a jumper between two pads of this board. A
     * metadata-only trace locus (an unowned path with no solver effect) stays rejected.
     */
    private static void validateTraceFault(GeneratedBoardInstance instance,
            GeneratedFaultBinding binding, GeneratedFaultServiceability serviceability) {
        GeneratedFaultLocus locus = serviceability.getLocus();
        GeneratedFaultEffect effect = binding.getEffect();
        if (!(effect instanceof TraceCrackFaultEffect) || !instance.isCopperRepairEnabled())
            throw new IllegalArgumentException("Trace fault has no admitted physical path owner: " +
                locus.getPathId());
        TraceCrackFaultEffect crack = (TraceCrackFaultEffect) effect;
        if (instance.getBoard().getPad(crack.getFirstPadId()) == null ||
                instance.getBoard().getPad(crack.getSecondPadId()) == null)
            throw new IllegalArgumentException("Trace crack names a pad this board does not have: " +
                locus.getPathId());
        Vector<String> repairs = serviceability.getRepairActionIds();
        if (repairs.size() != 1 || !WorkbenchOperation.SOLDER_JUMPER.equals(repairs.firstElement()))
            throw new IllegalArgumentException("Trace crack must be repairable by a jumper alone: " +
                locus.getPathId());
        if (!GeneratedBoardOperationIds.CUSTOMER_RETEST.equals(
                serviceability.getCustomerRetestOperationId()) ||
                instance.getOperationCatalog().find(GeneratedBoardOperationIds.CUSTOMER_RETEST) == null)
            throw new IllegalArgumentException("Fault has no Task 39 customer retest operation");
    }

    /**
     * Admission is allowed to inspect the installed runtime registry, but it
     * must never treat a provider/catalog name as an executable operation.
     * The Task 40 verifier additionally invokes these operations through the
     * real PcbWorkbenchController once the challenge is ready.
     */
    private static void validateExecutableRuntimeContracts(GeneratedBoardInstance instance,
            GeneratedFaultBinding binding, GeneratedFaultServiceability serviceability) {
        PhysicalBoardRuntime runtime = instance.getPhysicalBoardRuntime();
        if (runtime.getWorkbenchCapabilityRegistry().getRuntimeCapabilities().isEmpty())
            throw new IllegalArgumentException("Fault owner has no installed runtime capability");
        GeneratedFaultLocus locus = serviceability.getLocus();
        String componentId = locus.getComponentId();
        PhysicalBoardSlot slot = runtime.getSlot(componentId);
        PhysicalPart<?> installed = slot == null ? null : slot.getInstalledPart();
        validateObservationActions(instance, binding, serviceability, installed);
        validateWorkbenchActions(instance, serviceability, installed);
    }

    private static void validateObservationActions(GeneratedBoardInstance instance,
            GeneratedFaultBinding binding, GeneratedFaultServiceability serviceability,
            PhysicalPart<?> installed) {
        String componentId = serviceability.getLocus().getComponentId();
        Vector<GeneratedComponentConnectionBinding> connections =
            instance.getConnectionBindings().getForComponentOrEmpty(componentId);
        if (connections.isEmpty())
            throw new IllegalArgumentException("Fault observation has no physical terminals: " +
                componentId);
        for (String actionId : serviceability.getObservationActionIds()) {
            if (GeneratedFaultServiceability.OBSERVE_COMPONENT_TERMINALS.equals(actionId))
                continue;
            if (!GeneratedFaultServiceability.OBSERVE_PUBLIC_TERMINALS.equals(actionId))
                throw new IllegalArgumentException("Unknown fault observation action: " + actionId);
            if (installed == null)
                throw new IllegalArgumentException("Public fault observation has no installed part: " +
                    componentId);
            CircuitElm backing = instance.getComponentBindings().getSingleElement(componentId);
            for (GeneratedComponentConnectionBinding connection : connections) {
                if (!(connection.getComponentEndpoint() instanceof CircuitPostMeasurementEndpoint))
                    throw new IllegalArgumentException("Fault observation endpoint is not a public post: " +
                        connection.getPadId());
                CircuitPostMeasurementEndpoint endpoint =
                    (CircuitPostMeasurementEndpoint) connection.getComponentEndpoint();
                boolean publicTerminal = false;
                for (int terminal = 0; terminal < backing.getPostCount(); terminal++)
                    if (binding.isPublicTerminal(backing, endpoint, terminal)) {
                        publicTerminal = true;
                        break;
                    }
                if (!publicTerminal)
                    throw new IllegalArgumentException("Fault observation is not public at: " +
                        connection.getPadId());
            }
        }
    }

    private static void validateWorkbenchActions(GeneratedBoardInstance instance,
            GeneratedFaultServiceability serviceability, PhysicalPart<?> installed) {
        String componentId = serviceability.getLocus().getComponentId();
        WorkbenchCapabilityRegistry registry = instance.getPhysicalBoardRuntime()
            .getWorkbenchCapabilityRegistry();
        for (String actionId : serviceability.getIsolationActionIds())
            requireWorkbenchSupport(instance, registry, installed, componentId, actionId);
        for (String actionId : serviceability.getFaultClearingRepairActionIds())
            requireWorkbenchSupport(instance, registry, installed, componentId, actionId);
        for (String actionId : serviceability.getWorkflowActionIds())
            requireWorkbenchSupport(instance, registry, installed, componentId, actionId);
    }

    private static void requireWorkbenchSupport(GeneratedBoardInstance instance,
            WorkbenchCapabilityRegistry registry, PhysicalPart<?> installed, String componentId,
            String actionId) {
        WorkbenchOperation operation;
        if (WorkbenchOperation.CATALOG_INSTALL.equals(actionId)) {
            WorkbenchPartsProvider provider = instance.getPhysicalBoardRuntime()
                .getWorkbenchPartsProvider(componentId);
            if (provider == null || provider.getCatalogEntries().isEmpty())
                throw new IllegalArgumentException("No executable catalog replacement action: " +
                    componentId);
            operation = WorkbenchOperation.forCatalog(componentId,
                provider.getCatalogEntries().firstElement().getId());
        } else if (WorkbenchOperation.INSTALL.equals(actionId)) {
            operation = WorkbenchOperation.forPartAtSlot(actionId, installed, componentId);
        } else if (WorkbenchOperation.REMOVE.equals(actionId)) {
            operation = WorkbenchOperation.forPart(actionId, installed);
        } else if (WorkbenchOperation.LIFT_LEAD.equals(actionId) ||
                WorkbenchOperation.RECONNECT_LEAD.equals(actionId)) {
            String terminalId = instance.getFaultLocus().getTerminalId();
            if (terminalId == null)
                throw new IllegalArgumentException("Lead action has no stable terminal: " +
                    actionId);
            operation = WorkbenchOperation.forPartLead(actionId, installed, componentId,
                componentId + "." + terminalId);
        } else {
            throw new IllegalArgumentException("Reserved fault workbench action is not executable: " +
                actionId);
        }
        WorkbenchCapabilityStrategy capability = WorkbenchCapabilityDiscovery.find(installed,
            operation, registry);
        if (capability == null || !capability.supports(operation))
            throw new IllegalArgumentException("Fault action has no executable provider: " +
                componentId + "/" + actionId);
    }

    static void validateExecutableRuntime(CirSim sim, GeneratedBoardInstance instance,
            GeneratedFaultBinding binding) {
        if (sim == null || instance == null || sim.getGeneratedBoardInstance() != instance ||
                sim.pcbWorkbenchController == null)
            throw new IllegalArgumentException("Task 40 runtime workbench is not installed");
        validate(instance, binding);
        GeneratedFaultServiceability serviceability = binding.getServiceability();
        if (serviceability.getLocus().getType() == GeneratedFaultLocusType.TRACE_SEGMENT) {
            BoardModificationController modifications = sim.getBoardModificationController();
            if (modifications == null || modifications.getCopperRepair() == null)
                throw new IllegalArgumentException("Trace fault has no executable copper repair");
            return;
        }
        requireControllerObservationSupport(sim, sim.pcbWorkbenchController, instance,
            serviceability);
        for (String actionId : serviceability.getIsolationActionIds())
            requireControllerSupport(sim.pcbWorkbenchController, instance, actionId);
        for (String actionId : serviceability.getFaultClearingRepairActionIds())
            requireControllerSupport(sim.pcbWorkbenchController, instance, actionId);
        for (String actionId : serviceability.getWorkflowActionIds())
            requireControllerSupport(sim.pcbWorkbenchController, instance, actionId);
    }

    private static void requireControllerObservationSupport(CirSim sim,
            PcbWorkbenchController controller, GeneratedBoardInstance instance,
            GeneratedFaultServiceability serviceability) {
        if (sim == null || controller == null || sim.pcbWorkbenchController != controller ||
                sim.getGeneratedBoardInstance() != instance)
            throw new IllegalArgumentException("Task 40 runtime workbench is not installed");
        requireRendererObservationSupport(sim, controller.getRenderer(), instance,
            serviceability);
    }

    /**
     * Current camera scale is not an observation requirement: the player can
     * use the renderer's supported pad-fit/face path. Keep the stable pad and
     * board-endpoint mapping checks before asking that path to prove an exact,
     * real PCB probe target.
     */
    static void requireRendererObservationSupport(CirSim sim, PcbWorkbenchRenderer renderer,
            GeneratedBoardInstance instance, GeneratedFaultServiceability serviceability) {
        if (sim == null || renderer == null || instance == null || serviceability == null ||
                sim.getGeneratedBoardInstance() != instance ||
                renderer.getInstanceForProvider() != instance)
            throw new IllegalArgumentException("Task 40 runtime workbench is not installed");
        String componentId = serviceability.getLocus().getComponentId();
        Vector<GeneratedComponentConnectionBinding> connections = instance.getConnectionBindings()
            .getForComponentOrEmpty(componentId);
        if (connections.isEmpty())
            throw new IllegalArgumentException("Fault observation has no physical terminals: " +
                componentId);
        for (GeneratedComponentConnectionBinding connection : connections) {
            String padId = connection.getPadId();
            BoardPad boardPad = instance.getBoard().getPad(padId);
            CircuitMeasurementEndpoint expectedEndpoint = instance.getSimulationBindings()
                .getEndpoint(padId);
            if (!componentId.equals(connection.getComponentId()) || boardPad == null ||
                    !componentId.equals(boardPad.getComponentId()) || !renderer.hasPad(padId) ||
                    expectedEndpoint == null ||
                    !GeneratedComponentConnectionBindings.sameEndpoint(
                        connection.getBoardEndpoint(), expectedEndpoint) ||
                    !renderer.canInspectPad(sim, padId))
                throw new IllegalArgumentException(
                    "Fault observation has no executable PCB probe: " + padId);
        }
    }

    private static void requireControllerSupport(PcbWorkbenchController controller,
            GeneratedBoardInstance instance, String actionId) {
        GeneratedFaultLocus locus = instance.getFaultLocus();
        PhysicalPart<?> installed = instance.getPhysicalBoardRuntime()
            .getInstalledPart(locus.getComponentId());
        WorkbenchOperation operation;
        if (WorkbenchOperation.CATALOG_INSTALL.equals(actionId)) {
            WorkbenchPartsProvider provider = instance.getPhysicalBoardRuntime()
                .getWorkbenchPartsProvider(locus.getComponentId());
            operation = WorkbenchOperation.forCatalog(locus.getComponentId(),
                provider.getCatalogEntries().firstElement().getId());
        } else if (WorkbenchOperation.INSTALL.equals(actionId)) {
            operation = WorkbenchOperation.forPartAtSlot(actionId, installed,
                locus.getComponentId());
        } else if (WorkbenchOperation.REMOVE.equals(actionId)) {
            operation = WorkbenchOperation.forPart(actionId, installed);
        } else if (WorkbenchOperation.LIFT_LEAD.equals(actionId) ||
                WorkbenchOperation.RECONNECT_LEAD.equals(actionId)) {
            operation = WorkbenchOperation.forPartLead(actionId, installed,
                locus.getComponentId(), locus.getComponentId() + "." + locus.getTerminalId());
        } else {
            throw new IllegalArgumentException("Reserved fault workbench action is not executable: " +
                actionId);
        }
        WorkbenchCapabilityStrategy capability = WorkbenchCapabilityDiscovery.find(installed,
            operation, instance.getPhysicalBoardRuntime().getWorkbenchCapabilityRegistry());
        if (capability == null || !capability.supports(operation))
            throw new IllegalArgumentException("Controller has no fault action provider: " +
                actionId);
    }

    static Vector<String> getPhysicalOwnerIds(Vector<GeneratedFaultCandidate> candidates) {
        Vector<String> result = new Vector<String>();
        for (GeneratedFaultCandidate candidate : getAdmittedCandidates(candidates)) {
            String ownerId = candidate.getServiceability().getLocus().getOwnerId();
            if (!result.contains(ownerId)) result.add(ownerId);
        }
        Collections.sort(result);
        return result;
    }

    static int getPhysicalOwnerCount(Vector<GeneratedFaultCandidate> candidates) {
        return getPhysicalOwnerIds(candidates).size();
    }

    private static void validateLocusIdentity(GeneratedFaultLocus locus) {
        if (locus == null || locus.getOwnerId() == null || locus.getOwnerId().length() == 0)
            throw new IllegalArgumentException("Fault locus has no stable physical owner");
        if (locus.getType() == GeneratedFaultLocusType.TRACE_SEGMENT &&
                locus.getPathId() == null)
            throw new IllegalArgumentException("Trace locus has no stable path ID");
        if ((locus.getType() == GeneratedFaultLocusType.TERMINAL_ATTACHMENT ||
                locus.getType() == GeneratedFaultLocusType.CONNECTOR_CONTACT) &&
                locus.getTerminalId() == null)
            throw new IllegalArgumentException("Terminal locus has no stable terminal ID");
    }
}
