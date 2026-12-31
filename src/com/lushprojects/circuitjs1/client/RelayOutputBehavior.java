package com.lushprojects.circuitjs1.client;

import java.util.TreeMap;
import java.util.Vector;

/** Electrical observations and input recipe; RelayElm owns the actual RL/contact dynamics. */
final class RelayOutputBehavior implements GeneratedBoardFamilyState, GeneratedActiveInputOperations,
        GeneratedChallengeBehaviorContract, GeneratedTemporalBehavior, GeneratedLiveTemporalSimulation {
    static final double SAMPLE_SECONDS = .025;
    static final double DISCHARGED_AMPS = 1e-6;
    /** X01: how long the retest rests and holds an intermittent board, and the step it runs at. */
    static final double REST_SECONDS = .25, HOLD_SECONDS = 1.2, RECHECK_SECONDS = .2;
    private static final double INTERMITTENT_STEP_SECONDS = .00005;
    private final boolean intermittent;
    private final SwitchElm command;
    private final CircuitPostMeasurementEndpoint output, reference;
    private final GeneratedBoardOperationCatalog operations = new GeneratedBoardOperationCatalog();
    private final GeneratedCustomerRetestProfile retest;
    private GeneratedObservedBehavior observed;
    private final Rb15Plan plan;
    private final LEDElm indicator;

    RelayOutputBehavior(SwitchElm command, CircuitPostMeasurementEndpoint output,
            CircuitPostMeasurementEndpoint reference) {
        this(command, output, reference, null, null);
    }
    /** X01: the same board with defects that only show while it runs. */
    static RelayOutputBehavior intermittent(SwitchElm command, CircuitPostMeasurementEndpoint output,
            CircuitPostMeasurementEndpoint reference) {
        return new RelayOutputBehavior(command, output, reference, null, null, true);
    }
    RelayOutputBehavior(SwitchElm command, CircuitPostMeasurementEndpoint output,
            CircuitPostMeasurementEndpoint reference, Rb15Plan plan, LEDElm indicator) {
        this(command, output, reference, plan, indicator, false);
    }
    private RelayOutputBehavior(SwitchElm command, CircuitPostMeasurementEndpoint output,
            CircuitPostMeasurementEndpoint reference, Rb15Plan plan, LEDElm indicator,
            final boolean intermittent) {
        this.intermittent = intermittent;
        this.command = command; this.output = output; this.reference = reference;
        this.plan=plan; this.indicator=indicator;
        operations.add(new GeneratedBoardOperation(GeneratedBoardOperationIds.CONTROL_INPUT_HIGH,
            "Set control HIGH", new GeneratedBoardOperation.Executor() {
                public GeneratedCustomerRetestResult execute(CirSim sim, GeneratedBoardInstance owner) {
                    requireOwnedBy(owner); setCommand(sim, true); return null;
                }
            }));
        operations.add(new GeneratedBoardOperation(GeneratedBoardOperationIds.CONTROL_INPUT_LOW,
            "Set control LOW", new GeneratedBoardOperation.Executor() {
                public GeneratedCustomerRetestResult execute(CirSim sim, GeneratedBoardInstance owner) {
                    requireOwnedBy(owner); setCommand(sim, false); return null;
                }
            }));
        retest = new GeneratedCustomerRetestProfile("RELAY_OUTPUT_RETEST",
            intermittent ? "Check that the external load turns on every time, stays on while " +
                "control is HIGH, and turns off with control LOW." :
                "Check that the external load turns on with control HIGH and off with control LOW.",
            plan == null ? "Connect the 5 V control supplies and the isolated 12 V load supply." :
                "Connect the 12 V board supply and 5 V command input; check the power indicator.",
            intermittent ? "Control LOW, HIGH held, LOW, HIGH again; restore the previous command." :
                "Control HIGH, then LOW; restore the previous command.",
            "Measure the load across J4 terminals 1 and 2.",
            intermittent ? "Hold HIGH for 1.2 s of simulated time and switch on a second time." :
                "Allow 25 ms of simulated time after each command.",
            "Low-voltage DC only: 180 Ohm external load, no contact arcing or bounce model.",
            new GeneratedCustomerRetestProfile.Executor() {
                public GeneratedCustomerRetestResult execute(CirSim sim, GeneratedBoardInstance owner) {
                    if (!GeneratedCustomerRetestSupport.isReadyForPoweredObservation(sim, owner))
                        return GeneratedCustomerRetestSupport.failure();
                    boolean prior = isCommandedOn();
                    try {
                        boolean switching;
                        if (intermittent) switching = staysReliable(sim, owner);
                        else {
                            setCommand(sim, true); boolean on = healthyOn(owner);
                            setCommand(sim, false); switching = on && healthyOff(owner);
                        }
                        return switching && installedRatings(owner) ? GeneratedCustomerRetestSupport.success() :
                            GeneratedCustomerRetestSupport.failure();
                    } finally {
                        // Synchronous input recipe never connects a source or restores a foreign owner.
                        if (sim.getGeneratedBoardInstance() == owner) setCommand(sim, prior);
                    }
                }
            });
        operations.add(new GeneratedBoardOperation(GeneratedBoardOperationIds.CUSTOMER_RETEST,
            "Retest Customer", new GeneratedBoardOperation.Executor() {
                public GeneratedCustomerRetestResult execute(CirSim sim, GeneratedBoardInstance owner) {
                    return retest.execute(sim, owner);
                }
            }));
    }

    public void requireOwnedBy(GeneratedBoardInstance owner) {
        CircuitPostMeasurementEndpoint[] harness = owner == null ? null : owner.getConnectionBindings().getConnectorHarness("J4");
        if (owner == null || !owner.getSimulationElements().contains(command) ||
                (plan != null && (indicator == null || !owner.getSimulationElements().contains(indicator))) ||
                !owner.getSimulationElements().contains(output.getElement()) ||
                !owner.getSimulationElements().contains(reference.getElement()) ||
                harness == null || !same(harness[0], output) || !same(harness[1], reference))
            throw new IllegalArgumentException("Foreign relay behavior endpoints");
    }
    private boolean same(CircuitMeasurementEndpoint actual, CircuitPostMeasurementEndpoint expected) {
        if (!(actual instanceof CircuitPostMeasurementEndpoint)) return false;
        CircuitPostMeasurementEndpoint ep = (CircuitPostMeasurementEndpoint)actual;
        return ep.getElement() == expected.getElement() && ep.getPostIndex() == expected.getPostIndex();
    }
    public GeneratedTemporalDependency getDependency(GeneratedBoardInstance owner) {
        requireOwnedBy(owner);
        TreeMap<String,String> parameters = new TreeMap<String,String>();
        parameters.put("sample-seconds", Double.toString(SAMPLE_SECONDS));
        parameters.put("live-seconds", "0.005");
        parameters.put("output-on-min-volts", "10.8");
        parameters.put("output-on-max-volts", "12.6");
        parameters.put("output-off-max-volts", "0.05");
        parameters.put("discharged-amps", Double.toString(DISCHARGED_AMPS));
        parameters.put("recipe", "HIGH-sample-LOW-sample-HIGH");
        parameters.put("output-location", "J4-external-load-side");
        if (intermittent) {
            parameters.put("recipe", "LOW-rest-HIGH-hold-LOW-rest-HIGH-hold");
            parameters.put("rest-seconds", Double.toString(REST_SECONDS));
            parameters.put("hold-seconds", Double.toString(HOLD_SECONDS));
            parameters.put("recheck-seconds", Double.toString(RECHECK_SECONDS));
        }
        if(plan != null) {
            parameters.put("design",plan.topology());
            parameters.put("output-on-min-volts","10.0");
            parameters.put("indicator-current-amps","0.002..0.004");
            parameters.put("capacitor-discharge-volts","0.05");
        }
        return new GeneratedTemporalDependency("RELAY_OUTPUT_TEMPORAL", 1,
            GeneratedTemporalDependency.FRESH_GENERATED_OWNER_COLD_V1, "J4.1", "J4.2", parameters);
    }
    public boolean isFaultedTargetInstalled(GeneratedBoardInstance owner, String id) {
        return GeneratedBoardFamilyPolicy.isFaultedTargetInstalled(owner, id);
    }
    public String getSessionInputSignature() {
        return isCommandedOn() ? GeneratedBoardOperationIds.CONTROL_INPUT_HIGH :
            GeneratedBoardOperationIds.CONTROL_INPUT_LOW;
    }

    public boolean isInputOperationActive(String id) {
        return (isCommandedOn() ? GeneratedBoardOperationIds.CONTROL_INPUT_HIGH :
            GeneratedBoardOperationIds.CONTROL_INPUT_LOW).equals(id);
    }

    public GeneratedBoardOperationCatalog getOperationCatalog() { return operations; }
    public GeneratedCustomerRetestProfile getCustomerRetestProfile() { return retest; }
    public double getLiveSolverAdvanceSeconds() { return .005; }
    public int getProfileWorkUnits() { return 1; }
    public GeneratedWork<GeneratedRepairStatus> beginProfile(final CirSim sim,
            final GeneratedBoardInstance owner, final Profile profile) {
        if (sim == null || owner == null || profile == null)
            throw new IllegalArgumentException("Missing relay profile context");
        final Object graph = sim.elmList;
        return new GeneratedWork<GeneratedRepairStatus>() {
            private boolean complete, cancelled;
            private GeneratedRepairStatus result;
            boolean step() {
                if (cancelled) throw new IllegalStateException("Relay profile was cancelled");
                if (complete) return false;
                if (sim.getGeneratedBoardInstance() != owner || sim.elmList != graph ||
                        owner.getTemporalBehavior() != RelayOutputBehavior.this)
                    throw new IllegalStateException("Relay profile lost its owner");
                requireOwnedBy(owner);
                if (profile == Profile.HEALTHY) {
                    prepareHealthyProfile(sim, owner);
                    result = GeneratedRepairStatus.CORRECTLY_RESTORED;
                } else if (profile == Profile.FAULTED) {
                    prepareFaultedProfile(sim, owner);
                    result = GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
                } else result = getRepairStatus(sim, owner, sim.getBoardModificationController(),
                    sim.getBoardPowerController().getState(), sim.activeMeasurementOverlay);
                complete = true;
                return false;
            }
            GeneratedRepairStatus finish() {
                if (!complete || cancelled) throw new IllegalStateException("Relay profile is incomplete");
                return result;
            }
            void cancel() { if (!complete) cancelled = true; }
            int getWorkUnits() { return 1; }
        };
    }
    boolean isCommandedOn() { return command.position == 0; }
    private void setCommand(CirSim sim, boolean on) {
        if (isCommandedOn() != on) command.toggle();
        useStepFor(sim);
        sim.advanceGeneratedTemporalProfile(SAMPLE_SECONDS);
    }
    /** Seconds of play need a longer step than the default; the relay is re-stamped for it. */
    private void useStepFor(CirSim sim) {
        if (!intermittent || sim.maxTimeStep == INTERMITTENT_STEP_SECONDS) return;
        sim.timeStep = sim.maxTimeStep = INTERMITTENT_STEP_SECONDS;
        if (sim.cv == null) {
            sim.solverExecutor.invalidate();
            sim.analyzeFlag = true;
        } else sim.needAnalyze();
    }
    /** Two switch-ons, the first held, so a fault on either a time or a count basis shows. */
    private boolean staysReliable(CirSim sim, GeneratedBoardInstance owner) {
        boolean ok = rests(sim, owner);
        ok &= holds(sim, owner, HOLD_SECONDS);
        ok &= rests(sim, owner);
        return holds(sim, owner, RECHECK_SECONDS) && ok;
    }
    private boolean rests(CirSim sim, GeneratedBoardInstance owner) {
        setCommand(sim, false);
        sim.advanceGeneratedTemporalProfile(REST_SECONDS);
        return healthyOff(owner);
    }
    private boolean holds(CirSim sim, final GeneratedBoardInstance owner, double seconds) {
        setCommand(sim, true);
        final boolean[] on = { healthyOn(owner) };
        sim.advanceGeneratedTemporalProfileSampled(seconds, SAMPLE_SECONDS,
            new GeneratedTemporalSampler() {
                public void sample(double time) { on[0] &= healthyOn(owner); }
            });
        return on[0];
    }
    double outputVoltage() {
        return output.getElement().getPostVoltage(output.getPostIndex()) -
            reference.getElement().getPostVoltage(reference.getPostIndex());
    }
    private boolean supportHealthy(GeneratedBoardInstance owner) { if (indicator == null) return true; PhysicalPart<?> part = owner.getPhysicalBoardRuntime().getInstalledPart("LED1"); if (!(part instanceof PhysicalLedPart)) return false; double current = ((PhysicalLedPart)part).getElement().getCurrent(); return current > .002 && current < .004; }
    private boolean healthyOn(GeneratedBoardInstance owner) { double v = outputVoltage(); return v > (plan == null ? 10.8 : 10.0) && v < 12.6 && supportHealthy(owner); }
    private boolean healthyOff(GeneratedBoardInstance owner) { return Math.abs(outputVoltage()) < .05 && supportHealthy(owner); }
    private boolean installedRatings(GeneratedBoardInstance owner) {
        if(plan == null) return true;
        PhysicalPart<?> part=owner.getPhysicalBoardRuntime().getInstalledPart("K1");
        return part instanceof PhysicalRelayPart && ((PhysicalRelayPart)part).getSpecification().nominalVolts == 12;
    }
    public void prepareHealthyProfile(CirSim sim, GeneratedBoardInstance owner) {
        requireOwnedBy(owner);
        if (intermittent && !staysReliable(sim, owner))
            throw new IllegalStateException("Healthy relay failed the held retest");
        setCommand(sim, true); boolean on = healthyOn(owner);
        setCommand(sim, false); boolean off = healthyOff(owner);
        setCommand(sim, true);
        if (!on || !off || !healthyOn(owner)) throw new IllegalStateException("Healthy relay failed HIGH/LOW retest");
    }
    public void prepareFaultedProfile(CirSim sim, GeneratedBoardInstance owner) {
        requireOwnedBy(owner);
        if (intermittent) {
            observed = staysReliable(sim, owner) ? null : GeneratedObservedBehavior.RELAY_LOAD_UNRELIABLE;
            // Hand the board over rested and switched on, as the customer left it.
            rests(sim, owner);
            setCommand(sim, true);
            return;
        }
        setCommand(sim, true);
        observed = healthyOn(owner) ? null : GeneratedObservedBehavior.RELAY_LOAD_NOT_SWITCHING;
    }
    public void verifyHealthy(GeneratedBoardInstance owner, BoardPowerState power) {
        requireOwnedBy(owner);
        if (power != BoardPowerState.POWERED || !healthyOn(owner))
            throw new IllegalStateException("Healthy relay output is absent");
    }
    public void verifyFaulted(GeneratedBoardInstance owner, BoardModificationController modifications,
            BoardPowerState power) {
        if (power != BoardPowerState.POWERED || observed != (intermittent ?
                GeneratedObservedBehavior.RELAY_LOAD_UNRELIABLE :
                GeneratedObservedBehavior.RELAY_LOAD_NOT_SWITCHING))
            throw new IllegalStateException("Relay fault has no meaningful symptom");
    }
    public void verifyFaultedProfile(CirSim sim, GeneratedBoardInstance owner,
            BoardModificationController modifications, BoardPowerState power) { verifyFaulted(owner, modifications, power); }
    public GeneratedObservedBehavior getObservedBehavior() { return observed; }
    public GeneratedRepairStatus getRepairStatus(GeneratedBoardInstance owner,
            BoardModificationController modifications, BoardPowerState power, boolean overlay) {
        return !overlay && power == BoardPowerState.POWERED && modifications.isFullyRestored() &&
            installedRatings(owner) &&
            (isCommandedOn() ? healthyOn(owner) : healthyOff(owner)) ? GeneratedRepairStatus.CORRECTLY_RESTORED :
                GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL;
    }
    public GeneratedRepairStatus getRepairStatus(CirSim sim, GeneratedBoardInstance owner,
            BoardModificationController modifications, BoardPowerState power, boolean overlay) {
        return getRepairStatus(owner, modifications, power, overlay);
    }
    public boolean isFunctionallyRepaired(GeneratedBoardInstance owner,
            BoardModificationController modifications, BoardPowerState power, boolean overlay) {
        return getRepairStatus(owner, modifications, power, overlay) == GeneratedRepairStatus.CORRECTLY_RESTORED;
    }
    static boolean isDischarged(GeneratedBoardInstance owner) {
        for (CircuitElm e : owner.getSimulationElements()) if (e instanceof CapacitorElm) {
            double volts=e.getPostVoltage(0)-e.getPostVoltage(1);
            if (!PowerDomainContract.finite(volts) || Math.abs(volts) >= .05) return false;
        }
        for (CircuitElm e : owner.getSimulationElements()) if (e instanceof ServiceRelayElm) {
            double amps = ((ServiceRelayElm)e).coilCurrent;
            if (!PowerDomainContract.finite(amps) || Math.abs(amps) >= DISCHARGED_AMPS) return false;
        }
        return true;
    }
    GeneratedScenarioCatalog<GeneratedObservedBehavior> scenarios() {
        Vector<GeneratedScenario<GeneratedObservedBehavior>> scenarios = new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        scenarios.add(new GeneratedScenario<GeneratedObservedBehavior>(
            intermittent ? "RELAY_OUTPUT_UNRELIABLE" : "RELAY_OUTPUT_ABSENT",
            intermittent ? "LOAD_UNRELIABLE" : "LOAD_WONT_START",
            intermittent ? "The external load is unreliable with the control input HIGH: sometimes " +
                "it does not come on, or it drops out again. Make it come on every time, stay on, " +
                "and turn off on LOW." :
            "The external load will not turn on when the control input is HIGH. Restore switching on HIGH and off on LOW.",
            intermittent ? GeneratedObservedBehavior.RELAY_LOAD_UNRELIABLE :
                GeneratedObservedBehavior.RELAY_LOAD_NOT_SWITCHING,
            new GeneratedScenarioCompatibility<GeneratedObservedBehavior>() {
                public boolean matches(GeneratedBoardInstance owner, BoardModificationController mods,
                        BoardPowerState power, GeneratedObservedBehavior behavior) {
                    return power == BoardPowerState.POWERED && observed == behavior;
                }
            }));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(scenarios, this);
    }
}
