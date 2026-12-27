package com.lushprojects.circuitjs1.client;

/**
 * Shared finite four-terminal regulator branch.  The branch is a bounded
 * Norton equivalent, not an ideal output source: its target voltage is derived
 * from the solved input and enable terminals, and its finite regulation branch
 * plus declared current limit give the load response.
 */
abstract class AbstractRailRegulatorElm extends CircuitElm {
    static final int INPUT_POST = 0;
    static final int OUTPUT_POST = 1;
    static final int RETURN_POST = 2;
    static final int ENABLE_POST = 3;

    private static final double INPUT_LEAK_OHMS = 1000000.0;
    private static final double ENABLE_LEAK_OHMS = 1000000.0;
    // The limiter's flat branch is kept just barely conductive so that an
    // otherwise unconnected output remains numerically bounded.  Its current
    // contribution is far below the declared current-limit tolerance.
    private static final double CURRENT_LIMIT_LEAKAGE_SIEMENS = 1e-9;
    // A powered-off/reverse-driven output is a finite 1 Mohm internal bleed,
    // not an almost-open 1 Gohm matrix pivot.  The stronger finite branch is
    // still passive (at most 24 uA over the declared absolute envelope), but
    // keeps Parts Tray remove/install topology changes well-conditioned.
    private static final double REVERSE_LEAKAGE_SIEMENS = 1e-6;
    private static final double CURRENT_LIMIT_TOLERANCE_AMPS = 1e-9;
    private static final double UNSUPPORTED_VOLTAGE_TOLERANCE = 1e-6;
    private static final double BACKFEED_CURRENT_TOLERANCE_FRACTION = .01;
    // Bound Newton's trial across the current-limit knee.  The solved output
    // is never clipped; only the tangent point is bounded, as in CircuitJS's
    // diode and limited-supply models.
    private static final double MAX_NEWTON_DROP_STEP_VOLTS = .5;
    // A source/enable update can move the target by a few millivolts while
    // Newton is solving the coupled input/output network.  Restarting the
    // output tangent for every such update makes the target and input-current
    // branches chase one another.  A large target transition still starts
    // from the safe regulation tangent.
    private static final double TARGET_RESTART_STEP_VOLTS = .25;
    private static final double CHANGE_TOLERANCE = 1e-4;
    /** Newton trials taken as solved; later ones approach the terminal voltages gradually. */
    private static final int DAMPING_START = 100;
    private final double[] dampedVoltages = new double[3];
    private final double[] dampedShare = new double[3];
    private final double[] dampedMove = new double[3];
    private boolean damping;

    private final RailRegulationContract contract;
    /**
     * Set while the player has cut the return pin off from ground. This law has no operating
     * point then, so the regulator is modelled as off. A real one would let its output rise.
     */
    boolean groundCut;
    /**
     * Set once the player has cut or bridged this board's copper. Loads can then pull an output
     * below its return, which the pristine-board contract refuses; the step is accepted instead.
     */
    boolean copperReworked;
    /** The target the current limit is being read for; see {@link #limitKnee}. */
    private double limitTarget;
    private final Point[] posts = new Point[4];
    private double lastTarget = Double.NaN;
    private double lastInputCurrent = Double.NaN;
    private double lastEnableFraction = Double.NaN;
    private double lastOutputDrop = Double.NaN;
    // Adjacent actual Newton node points are retained only within one
    // timestep. They support a secant Jacobian when a trial crosses a known
    // piecewise-law knee; the current law and stamped operating-point value
    // remain the exact bounded model values.
    private int priorNewtonSubIteration = -1;
    private double priorNewtonTime = Double.NaN;
    private double priorNewtonInputVoltage = Double.NaN;
    private double priorNewtonEnableVoltage = Double.NaN;
    private double priorNewtonRequestedDrop = Double.NaN;
    private boolean priorNewtonOutputActive;
    private boolean priorNewtonStampValid;
    private double priorNewtonEvaluationOutput = Double.NaN;
    private double priorNewtonOutputCurrent = Double.NaN;
    private double priorNewtonOutputConductance = Double.NaN;
    private double priorNewtonOutputInputGain = Double.NaN;
    private double priorNewtonOutputEnableGain = Double.NaN;
    private double priorNewtonInputCurrent = Double.NaN;
    private double priorNewtonInputGain = Double.NaN;
    private double priorNewtonInputOutputGain = Double.NaN;
    private double priorNewtonInputEnableGain = Double.NaN;

    AbstractRailRegulatorElm(int x, int y, RailRegulationContract contract) {
        super(x, y);
        if (contract == null) throw new IllegalArgumentException("Missing rail contract");
        this.contract = contract;
    }

    AbstractRailRegulatorElm(int x, int y, int x2, int y2, int flags,
            RailRegulationContract contract) {
        super(x, y, x2, y2, flags);
        if (contract == null) throw new IllegalArgumentException("Missing rail contract");
        this.contract = contract;
    }

    final RailRegulationContract getContract() { return contract; }

    int getPostCount() { return 4; }

    Point getPost(int n) {
        if (n < 0 || n >= posts.length) throw new IllegalArgumentException("Invalid rail post");
        return posts[n];
    }

    void setPoints() {
        super.setPoints();
        int mx = (x + x2) / 2;
        int my = (y + y2) / 2;
        posts[INPUT_POST] = point1;
        posts[OUTPUT_POST] = point2;
        posts[RETURN_POST] = new Point(mx, my + 32);
        posts[ENABLE_POST] = new Point(mx, my - 32);
        setBbox(Math.min(x, x2) - 24, Math.min(y, y2) - 40,
                Math.max(x, x2) + 24, Math.max(y, y2) + 40);
    }

    void draw(Graphics g) {
        setBbox(Math.min(x, x2) - 24, Math.min(y, y2) - 40,
                Math.max(x, x2) + 24, Math.max(y, y2) + 40);
        if (posts[INPUT_POST] != null) {
            setVoltageColor(g, volts[INPUT_POST]);
            drawThickLine(g, posts[INPUT_POST], posts[OUTPUT_POST]);
            setVoltageColor(g, volts[RETURN_POST]);
            drawThickLine(g, posts[RETURN_POST], new Point((x + x2) / 2, (y + y2) / 2));
            setVoltageColor(g, volts[ENABLE_POST]);
            drawThickLine(g, posts[ENABLE_POST], new Point((x + x2) / 2, (y + y2) / 2));
            drawPosts(g);
        }
    }

    /** The model is deliberately nonlinear because input/enable target changes per solve. */
    boolean nonLinear() { return true; }

    void stamp() {
        validateContractForModel();
        sim.stampNonLinear(nodes[INPUT_POST]);
        sim.stampNonLinear(nodes[OUTPUT_POST]);
        sim.stampNonLinear(nodes[RETURN_POST]);
        sim.stampNonLinear(nodes[ENABLE_POST]);
        // These leaks make disconnected input/enable terminals finite without
        // creating an implicit return or an ideal source.
        sim.stampResistor(nodes[INPUT_POST], nodes[RETURN_POST], INPUT_LEAK_OHMS);
        sim.stampResistor(nodes[ENABLE_POST], nodes[RETURN_POST], ENABLE_LEAK_OHMS);
    }

    void startIteration() {
        super.startIteration();
        damping = false;
        clearNewtonChordHistory();
    }

    void doStep() {
        validateContractForModel();
        double inputVoltage = getInputVoltage();
        double outputVoltage = getOutputVoltage();
        double enableVoltage = getEnableVoltage();
        validateFiniteVoltages(inputVoltage, outputVoltage, enableVoltage);
        // With a rail cut, plain Newton can bounce between the regulator being on and off and
        // never settle. A step that already converges is untouched.
        boolean damped = false;
        if (sim.subIterations >= DAMPING_START && !groundCut) {
            double[] solved = { inputVoltage, outputVoltage, enableVoltage };
            for (int i = 0; i < solved.length; i++) {
                if (!damping) {
                    dampedVoltages[i] = solved[i];
                    dampedShare[i] = .5;
                    dampedMove[i] = 0.0;
                }
                // A reversal means the step overshot: take less of it. Steady progress takes more.
                double move = solved[i] - dampedVoltages[i];
                dampedShare[i] = move * dampedMove[i] < 0.0 ?
                        Math.max(.001, dampedShare[i] * .5) : Math.min(1.0, dampedShare[i] * 1.1);
                dampedMove[i] = move;
                dampedVoltages[i] += dampedShare[i] * move;
                damped |= changed(dampedVoltages[i], solved[i]);
            }
            damping = true;
            inputVoltage = dampedVoltages[0];
            outputVoltage = dampedVoltages[1];
            enableVoltage = dampedVoltages[2];
        }
        double enableFraction = enableFraction(enableVoltage);
        double target = targetVoltage(inputVoltage, enableFraction);
        boolean outputActive = target > 0.0;
        limitTarget = target;
        double requestedDrop = target - outputVoltage;
        boolean adjacentSolvedPoint = hasAdjacentSolvedPoint();
        boolean adjacentNewtonPoint = hasAdjacentNewtonPoint(outputActive);
        double evaluationDrop = limitNewtonDrop(requestedDrop, target,
                outputActive);
        double evaluationOutput = target - evaluationDrop;
        boolean boundedTrial = changed(evaluationDrop, requestedDrop);
        // Finite Newton trials may overshoot the device envelope while the
        // coupled graph settles. The raw globally converged state is checked
        // before CircuitJS accepts time or publishes any step observation.
        double outputCurrent = outputCurrentForDrop(evaluationDrop,
                outputActive);
        double outputConductance = outputConductanceForDrop(evaluationDrop,
                outputActive);
        double localOutputConductance = outputConductance;
        boolean boundedInteriorChord = boundedTrial && outputActive &&
                useBoundedInteriorChord(evaluationDrop, requestedDrop);
        double targetInputSlope = targetInputSlope(inputVoltage, enableFraction);
        // A bounded chord must share the CURRENT clipped evaluation anchor.
        // Prior raw-to-raw chords are valid only at an unclipped anchor.
        if (boundedInteriorChord) {
            outputConductance = boundedDropChordConductance(evaluationDrop,
                    requestedDrop, false, localOutputConductance);
        } else if (adjacentNewtonPoint && !boundedTrial) {
            outputConductance = outputKinkChordConductance(
                    priorNewtonRequestedDrop, requestedDrop, outputActive,
                    outputConductance);
        }
        // Target-law knees do not share the output-current law's active-state
        // gate: crossing the enable low knee can itself activate the target.
        if (adjacentSolvedPoint)
            targetInputSlope = targetInputChordSlope(priorNewtonInputVoltage,
                    inputVoltage, enableFraction, targetInputSlope);
        double inputLoadConductance = outputCurrent >= 0.0 ?
                outputConductance : 0.0;
        if (boundedInteriorChord)
            inputLoadConductance = boundedDropChordConductance(evaluationDrop,
                    requestedDrop, true, outputCurrent >= 0.0 ?
                        localOutputConductance : 0.0);
        else if (adjacentNewtonPoint && !boundedTrial)
            inputLoadConductance = inputLoadKinkChordConductance(
                    priorNewtonRequestedDrop, requestedDrop, outputActive,
                    inputLoadConductance);
        double enableSlope = enableFractionSlope(enableVoltage);
        boolean enableChord = adjacentSolvedPoint &&
                useEnableKinkChord(priorNewtonEnableVoltage, enableVoltage);
        if (enableChord)
            enableSlope = enableKinkChordSlope(priorNewtonEnableVoltage,
                    enableVoltage, enableSlope);
        // T=b(Vin)*f(Ven). With current f1 in the input chord, the matching
        // enable chord uses b0: deltaT=f1*(b1-b0)+b0*(f1-f0). This also gives
        // the exact joint endpoint difference on an unchanged input segment.
        double targetEnableSlope = baseTargetVoltage(enableChord ?
                priorNewtonInputVoltage : inputVoltage) * enableSlope;
        double outputInputGain = outputActive ?
                -outputConductance * targetInputSlope : 0.0;
        double outputEnableGain = outputActive ?
                -outputConductance * targetEnableSlope : 0.0;

        // Linearize the bounded delivered-current characteristic around the
        // evaluation point.  Current leaving OUTPUT is the negative of the
        // delivered load current, so the Norton offset is -I - g*Veval;
        // target dependence on INPUT and ENABLE is stamped as controlled
        // current so the source/rail loop is solved by the same Newton step.
        sim.stampConductance(nodes[OUTPUT_POST], nodes[RETURN_POST], outputConductance);
        sim.stampVCCurrentSource(nodes[OUTPUT_POST], nodes[RETURN_POST],
                nodes[INPUT_POST], nodes[RETURN_POST], outputInputGain);
        sim.stampVCCurrentSource(nodes[OUTPUT_POST], nodes[RETURN_POST],
                nodes[ENABLE_POST], nodes[RETURN_POST], outputEnableGain);
        sim.stampCurrentSource(nodes[OUTPUT_POST], nodes[RETURN_POST],
                -outputCurrent - outputConductance * evaluationOutput -
                outputInputGain * inputVoltage -
                outputEnableGain * enableVoltage);

        InputLinearization input = inputLinearization(inputVoltage,
                evaluationOutput, outputCurrent, enableFraction,
                enableSlope, targetInputSlope, targetEnableSlope, inputLoadConductance,
                outputActive);
        if (boundedInteriorChord && contract.isAveragedSwitching())
            input = boundedInputOutputChord(input, inputVoltage,
                    evaluationOutput, outputVoltage, requestedDrop,
                    enableFraction, outputActive);
        boolean physicalCurrentResidual = adjacentSolvedPoint &&
                priorStampHasPhysicalCurrentResidual(inputVoltage,
                        outputVoltage, enableVoltage, target, outputActive);
        sim.stampConductance(nodes[INPUT_POST], nodes[RETURN_POST], input.inputGain);
        sim.stampVCCurrentSource(nodes[INPUT_POST], nodes[RETURN_POST],
                nodes[OUTPUT_POST], nodes[RETURN_POST], input.outputGain);
        sim.stampVCCurrentSource(nodes[INPUT_POST], nodes[RETURN_POST],
                nodes[ENABLE_POST], nodes[RETURN_POST], input.enableGain);
        sim.stampCurrentSource(nodes[INPUT_POST], nodes[RETURN_POST],
                input.current - input.inputGain * inputVoltage -
                input.outputGain * evaluationOutput -
                input.enableGain * enableVoltage);

        boolean targetChanged = changed(lastTarget, target);
        boolean inputChanged = changed(lastInputCurrent, input.current);
        boolean enableChanged = changed(lastEnableFraction, enableFraction);
        boolean outputChanged = changed(lastOutputDrop, evaluationDrop);
        if (damped || boundedTrial || targetChanged || inputChanged || enableChanged ||
                outputChanged || physicalCurrentResidual)
            sim.converged = false;
        lastTarget = target;
        lastInputCurrent = input.current;
        lastEnableFraction = enableFraction;
        lastOutputDrop = evaluationDrop;
        rememberNewtonPoint(inputVoltage, enableVoltage, requestedDrop,
                outputActive, evaluationOutput, outputCurrent,
                outputConductance, outputInputGain, outputEnableGain, input);
        current = getInputCurrent();
    }

    private double targetVoltage(double inputVoltage, double enableFraction) {
        if (enableFraction <= 0.0 || inputVoltage <= 0.0) return 0.0;
        double available = inputVoltage - contract.getDropoutVolts();
        if (available <= 0.0) return 0.0;
        return Math.min(contract.getNominalOutputVolts(), available) * enableFraction;
    }

    private double inputCurrent(double inputVoltage, double outputVoltage,
            double outputCurrent, double enableFraction, boolean outputActive) {
        if (enableFraction <= 0.0 || inputVoltage <= 0.0) return 0.0;
        return modelInputCurrent(inputVoltage, outputVoltage,
                outputActive ? Math.max(0.0, outputCurrent) : 0.0,
                enableFraction);
    }

    /** Derivative of the target with respect to the solved input voltage. */
    private double targetInputSlope(double inputVoltage, double enableFraction) {
        if (enableFraction <= 0.0 || inputVoltage <= 0.0) return 0.0;
        double available = inputVoltage - contract.getDropoutVolts();
        if (available <= 0.0 || available >= contract.getNominalOutputVolts())
            return 0.0;
        return enableFraction;
    }

    private boolean hasAdjacentNewtonPoint(boolean outputActive) {
        return hasAdjacentSolvedPoint() &&
                priorNewtonOutputActive == outputActive;
    }

    private boolean hasAdjacentSolvedPoint() {
        return sim.subIterations > 0 &&
                priorNewtonSubIteration == sim.subIterations - 1 &&
                priorNewtonTime == sim.t &&
                finite(priorNewtonInputVoltage) &&
                finite(priorNewtonEnableVoltage) &&
                finite(priorNewtonRequestedDrop);
    }

    private void rememberNewtonPoint(double inputVoltage,
            double enableVoltage, double requestedDrop, boolean outputActive,
            double evaluationOutput, double outputCurrent,
            double outputConductance, double outputInputGain,
            double outputEnableGain, InputLinearization input) {
        priorNewtonSubIteration = sim.subIterations;
        priorNewtonTime = sim.t;
        priorNewtonInputVoltage = inputVoltage;
        priorNewtonEnableVoltage = enableVoltage;
        priorNewtonRequestedDrop = requestedDrop;
        priorNewtonOutputActive = outputActive;
        priorNewtonStampValid = true;
        priorNewtonEvaluationOutput = evaluationOutput;
        priorNewtonOutputCurrent = outputCurrent;
        priorNewtonOutputConductance = outputConductance;
        priorNewtonOutputInputGain = outputInputGain;
        priorNewtonOutputEnableGain = outputEnableGain;
        priorNewtonInputCurrent = input.current;
        priorNewtonInputGain = input.inputGain;
        priorNewtonInputOutputGain = input.outputGain;
        priorNewtonInputEnableGain = input.enableGain;
    }

    private void clearNewtonChordHistory() {
        priorNewtonSubIteration = -1;
        priorNewtonTime = Double.NaN;
        priorNewtonInputVoltage = Double.NaN;
        priorNewtonEnableVoltage = Double.NaN;
        priorNewtonRequestedDrop = Double.NaN;
        priorNewtonOutputActive = false;
        priorNewtonStampValid = false;
        priorNewtonEvaluationOutput = Double.NaN;
        priorNewtonOutputCurrent = Double.NaN;
        priorNewtonOutputConductance = Double.NaN;
        priorNewtonOutputInputGain = Double.NaN;
        priorNewtonOutputEnableGain = Double.NaN;
        priorNewtonInputCurrent = Double.NaN;
        priorNewtonInputGain = Double.NaN;
        priorNewtonInputOutputGain = Double.NaN;
        priorNewtonInputEnableGain = Double.NaN;
    }

    /**
     * CircuitJS tests convergence before it factors this trial's new matrix.
     * Compare the actual model currents at the solved nodes with the affine
     * currents from the matrix that produced them; small state changes alone
     * cannot certify this element's KCL residual across a piecewise knee.
     */
    private boolean priorStampHasPhysicalCurrentResidual(double inputVoltage,
            double outputVoltage, double enableVoltage, double target,
            boolean outputActive) {
        if (!priorNewtonStampValid) return true;
        double predictedOutputCurrent = priorNewtonOutputCurrent +
                priorNewtonOutputConductance *
                    (priorNewtonEvaluationOutput - outputVoltage) -
                priorNewtonOutputInputGain *
                    (inputVoltage - priorNewtonInputVoltage) -
                priorNewtonOutputEnableGain *
                    (enableVoltage - priorNewtonEnableVoltage);
        double actualOutputCurrent = outputCurrentForDrop(
                target - outputVoltage, outputActive);
        double predictedInputCurrent = priorNewtonInputCurrent +
                priorNewtonInputGain *
                    (inputVoltage - priorNewtonInputVoltage) +
                priorNewtonInputOutputGain *
                    (outputVoltage - priorNewtonEvaluationOutput) +
                priorNewtonInputEnableGain *
                    (enableVoltage - priorNewtonEnableVoltage);
        // The 1 Mohm input-to-return leak is a separate, exactly linear stamp.
        double actualInputCurrent = getInputCurrent() - getInputLeakCurrent();
        double tolerance = Math.max(CURRENT_LIMIT_TOLERANCE_AMPS,
                contract.getMaximumOutputCurrentAmps() * 1e-7);
        return !finite(predictedOutputCurrent) ||
                !finite(actualOutputCurrent) ||
                !finite(predictedInputCurrent) || !finite(actualInputCurrent) ||
                Math.abs(actualOutputCurrent - predictedOutputCurrent) > tolerance ||
                Math.abs(actualInputCurrent - predictedInputCurrent) > tolerance;
    }

    /**
     * Preserve local restart tangents at both knees and all same-branch or
     * both-flat intervals. Only a strict regulation-to-flat crossing qualifies.
     */
    private boolean useBoundedInteriorChord(double evaluationDrop,
            double requestedDrop) {
        double knee = limitKnee();
        double delta = requestedDrop - evaluationDrop;
        if (!finite(evaluationDrop) || !finite(requestedDrop) ||
                !finite(delta) || Math.abs(delta) < 1e-9 ||
                evaluationDrop == 0.0 || evaluationDrop == knee)
            return false;
        boolean evaluationInterior = evaluationDrop > 0.0 && evaluationDrop < knee;
        boolean requestedInterior = requestedDrop > 0.0 && requestedDrop < knee;
        return evaluationInterior && (requestedDrop < 0.0 || requestedDrop > knee) ||
                requestedInterior && (evaluationDrop < 0.0 || evaluationDrop > knee);
    }

    /** Secant the unchanged physical law from the current anchor to its raw trial. */
    private double boundedDropChordConductance(double evaluationDrop,
            double requestedDrop, boolean positiveLoad, double localConductance) {
        double evaluationCurrent = outputCurrentForDrop(evaluationDrop, true);
        double requestedCurrent = outputCurrentForDrop(requestedDrop, true);
        if (positiveLoad) {
            evaluationCurrent = Math.max(0.0, evaluationCurrent);
            requestedCurrent = Math.max(0.0, requestedCurrent);
        }
        double secant = (requestedCurrent - evaluationCurrent) /
                (requestedDrop - evaluationDrop);
        double resistanceSlope = 1.0 / contract.getOutputResistanceOhms();
        double minimum = positiveLoad ? 0.0 : Math.min(CURRENT_LIMIT_LEAKAGE_SIEMENS,
                Math.min(REVERSE_LEAKAGE_SIEMENS, resistanceSlope));
        double maximum = positiveLoad ? Math.max(CURRENT_LIMIT_LEAKAGE_SIEMENS,
                resistanceSlope) : Math.max(CURRENT_LIMIT_LEAKAGE_SIEMENS,
                Math.max(REVERSE_LEAKAGE_SIEMENS, resistanceSlope));
        double tolerance = Math.max(1e-12, maximum * 1e-10);
        if (!finite(secant) || secant < minimum - tolerance || secant > maximum + tolerance)
            return localConductance;
        return Math.max(minimum, Math.min(maximum, secant));
    }

    /** Keep the averaged input-power product exact along the same output chord. */
    private InputLinearization boundedInputOutputChord(InputLinearization input,
            double inputVoltage, double evaluationOutput, double requestedOutput,
            double requestedDrop, double enableFraction, boolean outputActive) {
        double delta = requestedOutput - evaluationOutput;
        if (!finite(delta) || Math.abs(delta) < 1e-9) return input;
        double requestedInputCurrent = inputCurrent(inputVoltage, requestedOutput,
                outputCurrentForDrop(requestedDrop, outputActive),
                enableFraction, outputActive);
        double secant = (requestedInputCurrent - input.current) / delta;
        if (!finite(secant)) return input;
        // Unlike the output branch conductance, this power-conversion
        // coefficient may have either sign. Retain the other selected gains.
        return new InputLinearization(input.current, input.inputGain,
                secant, input.enableGain);
    }

    /**
     * Use the physical secant only when adjacent solved drops cross an output
     * law knee. Elsewhere the exact local derivative is the better Jacobian.
     */
    private double outputKinkChordConductance(double previousDrop,
            double currentDrop, boolean outputActive, double localConductance) {
        double knee = limitKnee();
        if (!outputActive || !crossesKink(previousDrop, currentDrop, 0.0) &&
                !crossesKink(previousDrop, currentDrop, knee))
            return localConductance;
        double delta = currentDrop - previousDrop;
        if (Math.abs(delta) < 1e-9 ||
                Math.abs(delta) > MAX_NEWTON_DROP_STEP_VOLTS)
            return localConductance;
        double previousCurrent = outputCurrentForDrop(previousDrop, true);
        double currentOutputCurrent = outputCurrentForDrop(currentDrop, true);
        double secant = (currentOutputCurrent - previousCurrent) / delta;
        double resistanceSlope = 1.0 / contract.getOutputResistanceOhms();
        double minimum = Math.min(CURRENT_LIMIT_LEAKAGE_SIEMENS,
                Math.min(REVERSE_LEAKAGE_SIEMENS, resistanceSlope));
        double maximum = Math.max(CURRENT_LIMIT_LEAKAGE_SIEMENS,
                Math.max(REVERSE_LEAKAGE_SIEMENS, resistanceSlope));
        double tolerance = Math.max(1e-12, maximum * 1e-10);
        if (!finite(secant) || secant < minimum - tolerance ||
                secant > maximum + tolerance)
            return localConductance;
        return Math.max(minimum, Math.min(maximum, secant));
    }

    /**
     * The input port sees only max(0, delivered output current). Its chord
     * therefore has a separate secant across the reverse-to-forward boundary;
     * output reverse leakage remains dissipated at OUTPUT.
     */
    private double inputLoadKinkChordConductance(double previousDrop,
            double currentDrop, boolean outputActive, double localConductance) {
        double knee = limitKnee();
        if (!outputActive || !crossesKink(previousDrop, currentDrop, 0.0) &&
                !crossesKink(previousDrop, currentDrop, knee))
            return localConductance;
        double delta = currentDrop - previousDrop;
        if (Math.abs(delta) < 1e-9 ||
                Math.abs(delta) > MAX_NEWTON_DROP_STEP_VOLTS)
            return localConductance;
        double previousLoad = Math.max(0.0,
                outputCurrentForDrop(previousDrop, true));
        double currentLoad = Math.max(0.0,
                outputCurrentForDrop(currentDrop, true));
        double secant = (currentLoad - previousLoad) / delta;
        double maximum = Math.max(CURRENT_LIMIT_LEAKAGE_SIEMENS,
                1.0 / contract.getOutputResistanceOhms());
        double tolerance = Math.max(1e-12, maximum * 1e-10);
        if (!finite(secant) || secant < -tolerance ||
                secant > maximum + tolerance)
            return localConductance;
        return Math.max(0.0, Math.min(maximum, secant));
    }

    /** Secant the dropout/nominal target slope only across its real knee. */
    private double targetInputChordSlope(double previousInputVoltage,
            double currentInputVoltage, double enableFraction,
            double localSlope) {
        double dropout = contract.getDropoutVolts();
        double nominal = contract.getNominalOutputVolts();
        boolean previousOnDroopBranch = previousInputVoltage > dropout &&
                previousInputVoltage < dropout + nominal;
        boolean currentOnDroopBranch = currentInputVoltage > dropout &&
                currentInputVoltage < dropout + nominal;
        if (previousOnDroopBranch == currentOnDroopBranch)
            return localSlope;
        double delta = currentInputVoltage - previousInputVoltage;
        if (Math.abs(delta) < 1e-9 ||
                Math.abs(delta) > MAX_NEWTON_DROP_STEP_VOLTS)
            return localSlope;
        double previousBase = baseTargetVoltage(previousInputVoltage);
        double currentBase = baseTargetVoltage(currentInputVoltage);
        double secant = enableFraction * (currentBase - previousBase) / delta;
        double tolerance = Math.max(1e-12, enableFraction * 1e-10);
        if (!finite(secant) || secant < -tolerance ||
                secant > enableFraction + tolerance)
            return localSlope;
        return Math.max(0.0, Math.min(enableFraction, secant));
    }

    private double baseTargetVoltage(double inputVoltage) {
        double available = inputVoltage - contract.getDropoutVolts();
        if (available <= 0.0) return 0.0;
        return Math.min(contract.getNominalOutputVolts(), available);
    }

    private static boolean crossesKink(double first, double second,
            double kink) {
        return first != second &&
                (first <= kink && second >= kink ||
                second <= kink && first >= kink);
    }

    private double enableFractionSlope(double enableVoltage) {
        if (groundCut) return 0.0;
        if (enableVoltage <= contract.getEnableLowVolts() ||
                enableVoltage >= contract.getEnableHighVolts()) return 0.0;
        return 1.0 / (contract.getEnableHighVolts() -
                contract.getEnableLowVolts());
    }

    private boolean useEnableKinkChord(double previousEnableVoltage,
            double currentEnableVoltage) {
        double delta = currentEnableVoltage - previousEnableVoltage;
        return Math.abs(delta) >= 1e-9 &&
                Math.abs(delta) <= MAX_NEWTON_DROP_STEP_VOLTS &&
                (crossesKink(previousEnableVoltage, currentEnableVoltage,
                        contract.getEnableLowVolts()) ||
                crossesKink(previousEnableVoltage, currentEnableVoltage,
                        contract.getEnableHighVolts()));
    }

    /** Bounded fraction secant at either enable knee, using actual node trials. */
    private double enableKinkChordSlope(double previousEnableVoltage,
            double currentEnableVoltage, double localSlope) {
        double secant = (enableFraction(currentEnableVoltage) -
                enableFraction(previousEnableVoltage)) /
                (currentEnableVoltage - previousEnableVoltage);
        double maximum = 1.0 / (contract.getEnableHighVolts() -
                contract.getEnableLowVolts());
        double tolerance = Math.max(1e-12, maximum * 1e-10);
        if (!finite(secant) || secant < -tolerance ||
                secant > maximum + tolerance)
            return localSlope;
        return Math.max(0.0, Math.min(maximum, secant));
    }

    /**
     * Linearized input draw for the current solver trial.  The returned
     * coefficients describe current from INPUT to RETURN as
     * current + inputGain*Vin + outputGain*Vout + enableGain*Ven.
     */
    private InputLinearization inputLinearization(double inputVoltage,
            double outputVoltage, double outputCurrent, double enableFraction,
            double enableSlope, double targetInputSlope, double targetEnableSlope,
            double inputLoadConductance, boolean outputActive) {
        if (inputVoltage <= 0.0)
            return new InputLinearization(0.0, 0.0, 0.0, 0.0);
        double quiescent = contract.getQuiescentCurrentAmps();
        if (!outputActive)
            return new InputLinearization(quiescent * enableFraction,
                    0.0, 0.0, quiescent * enableSlope);
        // The delivered current is clamped exactly as in inputCurrent(). The
        // preselected load conductance is zero on an ordinary reverse trial,
        // but may be a physical secant across the reverse-to-forward knee.
        double deliveredOutputCurrent = Math.max(0.0, outputCurrent);
        double loadInputGain = inputLoadConductance * targetInputSlope;
        double loadOutputGain = -inputLoadConductance;
        double loadEnableGain = inputLoadConductance * targetEnableSlope;
        double current;
        double inputGain;
        double outputGain;
        double enableGain;
        if (!contract.isAveragedSwitching()) {
            current = deliveredOutputCurrent + quiescent * enableFraction;
            inputGain = loadInputGain;
            outputGain = loadOutputGain;
            enableGain = loadEnableGain + quiescent * enableSlope;
        } else {
            double efficiency = contract.getEfficiency();
            double conversion = inputVoltage > 0.0 ?
                    Math.max(0.0, outputVoltage) / (inputVoltage * efficiency) : 0.0;
            current = conversion * deliveredOutputCurrent + quiescent * enableFraction;
            inputGain = conversion * loadInputGain;
            if (inputVoltage > 0.0 && outputVoltage > 0.0)
                inputGain -= outputVoltage * deliveredOutputCurrent /
                        (inputVoltage * inputVoltage * efficiency);
            outputGain = (inputVoltage > 0.0 && outputVoltage > 0.0 ?
                    deliveredOutputCurrent / (inputVoltage * efficiency) : 0.0) +
                    conversion * loadOutputGain;
            enableGain = conversion * loadEnableGain + quiescent * enableSlope;
        }
        return new InputLinearization(current, inputGain, outputGain, enableGain);
    }

    private static final class InputLinearization {
        final double current;
        final double inputGain;
        final double outputGain;
        final double enableGain;

        InputLinearization(double current, double inputGain,
                double outputGain, double enableGain) {
            this.current = current;
            this.inputGain = inputGain;
            this.outputGain = outputGain;
            this.enableGain = enableGain;
        }
    }

    /** Implementations differ only in their bounded input-power accounting. */
    abstract double modelInputCurrent(double inputVoltage, double outputVoltage,
            double deliveredOutputCurrent, double enableFraction);

    final double effectiveOutputResistance() {
        // This is the declared in-regulation resistance.  Current limiting is
        // a separate solver-visible characteristic, not an artificial series
        // resistance that causes ordinary 25/50/75/90% loads to droop.
        return contract.getOutputResistanceOhms();
    }

    final double getInputVoltage() { return volts[INPUT_POST] - volts[RETURN_POST]; }
    final double getOutputVoltage() { return volts[OUTPUT_POST] - volts[RETURN_POST]; }
    final double getEnableVoltage() { return volts[ENABLE_POST] - volts[RETURN_POST]; }

    final double getTargetVoltage() {
        return targetVoltage(getInputVoltage(), enableFraction(getEnableVoltage()));
    }

    final double getInputCurrent() {
        double inputVoltage = getInputVoltage();
        double outputVoltage = getOutputVoltage();
        double enableFraction = enableFraction(getEnableVoltage());
        double target = targetVoltage(inputVoltage, enableFraction);
        boolean outputActive = target > 0.0;
        limitTarget = target;
        return inputCurrent(inputVoltage, outputVoltage,
                outputCurrentForDrop(target - outputVoltage, outputActive),
                enableFraction, outputActive) +
                getInputLeakCurrent();
    }

    final double getOutputCurrent() {
        double target = getTargetVoltage();
        limitTarget = target;
        return outputCurrentForDrop(target - getOutputVoltage(), target > 0.0);
    }

    final double getInputLeakCurrent() {
        return getInputVoltage() / INPUT_LEAK_OHMS;
    }
    final double getEnableLeakCurrent() {
        return getEnableVoltage() / ENABLE_LEAK_OHMS;
    }
    final double getEnablePowerWatts() {
        return getEnableVoltage() * getEnableLeakCurrent();
    }
    final double getInputPowerWatts() { return getInputVoltage() * getInputCurrent(); }
    final double getOutputPowerWatts() {
        double outputCurrent = getOutputCurrent();
        if (outputCurrent < -backfeedCurrentTolerance())
            throw new IllegalStateException("Unsupported rail output backfeed");
        return getOutputVoltage() * outputCurrent;
    }
    final double getPowerLossWatts() {
        return getInputPowerWatts() + getEnablePowerWatts() - getOutputPowerWatts();
    }

    final boolean isEnabled() { return enableFraction(getEnableVoltage()) > .5; }
    final boolean isInDropout() {
        return isEnabled() && getInputVoltage() > 0.0 &&
                getInputVoltage() < contract.getNominalOutputVolts() +
                contract.getDropoutVolts();
    }
    final boolean isCurrentLimited() {
        return getTargetVoltage() > 0.0 &&
                getOutputCurrent() >= contract.getMaximumOutputCurrentAmps() -
                CURRENT_LIMIT_TOLERANCE_AMPS;
    }

    double getVoltageDiff() { return getOutputVoltage(); }
    double getCurrent() { return getInputCurrent(); }
    double getPower() { return getPowerLossWatts(); }

    double getCurrentIntoNode(int n) {
        double input = getInputCurrent();
        double output = getOutputCurrent();
        if (n == INPUT_POST) return -input;
        if (n == OUTPUT_POST) return output;
        if (n == RETURN_POST) return input - output + getEnableLeakCurrent();
        if (n == ENABLE_POST) return -getEnableLeakCurrent();
        return 0.0;
    }

    void calculateCurrent() {
        current = getInputCurrent();
    }

    boolean getConnection(int n1, int n2) { return false; }
    boolean hasGroundConnection(int n) { return false; }

    void reset() {
        super.reset();
        lastTarget = Double.NaN;
        lastInputCurrent = Double.NaN;
        lastEnableFraction = Double.NaN;
        lastOutputDrop = Double.NaN;
        clearNewtonChordHistory();
    }

    void getInfo(String arr[]) {
        arr[0] = contract.getVariantId();
        arr[1] = "Vin = " + getVoltageText(getInputVoltage());
        arr[2] = "Vout = " + getVoltageText(getOutputVoltage());
        arr[3] = "Iin = " + getCurrentText(getInputCurrent());
        arr[4] = "P loss = " + getUnitText(getPowerLossWatts(), "W");
    }

    String dump() {
        return super.dump() + " " + contract.getVersion() + " " +
                dumpToken(contract.getVariantId(), "variantId") + " " +
                dumpToken(contract.getInputTerminalId(), "inputTerminalId") + " " +
                dumpToken(contract.getOutputTerminalId(), "outputTerminalId") + " " +
                dumpToken(contract.getReturnTerminalId(), "returnTerminalId") + " " +
                dumpToken(contract.getEnableTerminalId(), "enableTerminalId") + " " +
                contract.getNominalOutputVolts() + " " +
                contract.getMinimumInputVolts() + " " +
                contract.getMaximumInputVolts() + " " +
                contract.getDropoutVolts() + " " +
                contract.getMaximumOutputCurrentAmps() + " " +
                contract.getOutputResistanceOhms() + " " +
                contract.getEnableLowVolts() + " " +
                contract.getEnableHighVolts() + " " +
                contract.getQuiescentCurrentAmps() + " " +
                contract.getEfficiency() + " " +
                contract.isAveragedSwitching() + " " +
                contract.getUsableRegulatedCurrentFraction() + " " +
                contract.getRegulatedVoltageToleranceVolts();
    }

    /** Read only the current, bounded E02 contract payload. */
    static RailRegulationContract readDumpContract(StringTokenizer st,
            boolean expectedAveraged) {
        int version = nextDumpInt(st, "contract version");
        if (version != RailRegulationContract.VERSION)
            throw new IllegalArgumentException("Unsupported E02 rail contract version");
        String variantId = nextDumpToken(st, "variantId");
        String inputId = nextDumpToken(st, "inputTerminalId");
        String outputId = nextDumpToken(st, "outputTerminalId");
        String returnId = nextDumpToken(st, "returnTerminalId");
        String enableId = nextDumpToken(st, "enableTerminalId");
        double nominal = nextDumpDouble(st, "nominalOutputVolts");
        double minimumInput = nextDumpDouble(st, "minimumInputVolts");
        double maximumInput = nextDumpDouble(st, "maximumInputVolts");
        double dropout = nextDumpDouble(st, "dropoutVolts");
        double maximumCurrent = nextDumpDouble(st, "maximumOutputCurrentAmps");
        double outputResistance = nextDumpDouble(st, "outputResistanceOhms");
        double enableLow = nextDumpDouble(st, "enableLowVolts");
        double enableHigh = nextDumpDouble(st, "enableHighVolts");
        double quiescent = nextDumpDouble(st, "quiescentCurrentAmps");
        double efficiency = nextDumpDouble(st, "efficiency");
        String averagedText = nextDumpToken(st, "averagedSwitching");
        if (!("true".equals(averagedText) || "false".equals(averagedText)))
            throw new IllegalArgumentException("Invalid E02 averaged-switching flag");
        boolean averaged = "true".equals(averagedText);
        if (averaged != expectedAveraged)
            throw new IllegalArgumentException("E02 dump variant does not match element type");
        double usableCurrentFraction = nextDumpDouble(st,
                "usableRegulatedCurrentFraction");
        double voltageTolerance = nextDumpDouble(st,
                "regulatedVoltageToleranceVolts");
        if (st.hasMoreTokens())
            throw new IllegalArgumentException("Unexpected E02 rail dump payload");
        return new RailRegulationContract(variantId, inputId, outputId,
                returnId, enableId, nominal, minimumInput, maximumInput,
                dropout, maximumCurrent, outputResistance, enableLow,
                enableHigh, quiescent, efficiency, averaged, false,
                usableCurrentFraction, voltageTolerance);
    }

    private void validateFiniteVoltages(double inputVoltage, double outputVoltage,
            double enableVoltage) {
        if (!finite(inputVoltage) || !finite(outputVoltage) || !finite(enableVoltage))
            throw new IllegalArgumentException("Nonfinite E02 rail operating point");
    }

    /** Validate raw solved terminals only after the whole graph converges. */
    void validateConvergedState() {
        validateContractForModel();
        validateOperatingPoint(getInputVoltage(), getOutputVoltage(),
                getEnableVoltage());
    }

    private void validateOperatingPoint(double inputVoltage, double outputVoltage,
            double enableVoltage) {
        validateFiniteVoltages(inputVoltage, outputVoltage, enableVoltage);
        double target = targetVoltage(inputVoltage, enableFraction(enableVoltage));
        // The contract's nonpositive-input approximation is only the fixed
        // passive INPUT-to-RETURN leakage.  It does not regulate, deliver
        // reverse current, or grant a reverse-voltage rating.  The same
        // absolute terminal envelope is checked below for either polarity.
        // A negative ENABLE only holds the regulator off (enable fraction 0).
        // The declared 1 Mohm ENABLE-to-RETURN leak dissipates a reversed
        // passive stimulus, such as an ohmmeter source on a floating enable
        // node. It is bounded by the same absolute envelope as the output and
        // claims no clamp diode or reverse rating.
        if (enableVoltage < -(contract.getMaximumInputVolts() + UNSUPPORTED_VOLTAGE_TOLERANCE))
            throw new IllegalArgumentException("Negative E02 enable exceeds declared absolute envelope:" +
                " enable=" + enableVoltage + " maximum=" + contract.getMaximumInputVolts());
        // The disabled output law is the existing symmetric 1 Mohm leakage
        // path to RETURN. A reversed passive stimulus is dissipated by that
        // path; it does not turn an unpowered regulator into a supply.
        // Active regulation still excludes a negative accepted output.
        if (!copperReworked && target > 0.0 && outputVoltage < -UNSUPPORTED_VOLTAGE_TOLERANCE)
            throw new IllegalArgumentException("Negative E02 rail output is unsupported:" +
                " input=" + inputVoltage + " rawOutput=" + getOutputVoltage() +
                " evaluationOutput=" + outputVoltage + " enable=" + enableVoltage +
                " target=" + target + " lastTarget=" + lastTarget +
                " lastOutputDrop=" + lastOutputDrop +
                " time=" + sim.t + " timeStep=" + sim.timeStep +
                " subIteration=" + sim.subIterations);
        // With the source or enable absent, an isolated regulator output is a
        // high-impedance reverse-leakage node.  Passive instruments and board
        // topology changes may therefore move it outside the *regulated*
        // band without the regulator sourcing energy.  The conservative
        // absolute terminal ceiling is the contract's declared maximum input
        // voltage, applied in both polarities to the disabled output. Outside
        // that common device envelope the operating point is
        // rejected.  Reverse current remains independently leakage-bounded.
        if ((target > 0.0 ? outputVoltage : Math.abs(outputVoltage)) > contract.getMaximumInputVolts() +
                UNSUPPORTED_VOLTAGE_TOLERANCE)
            throw new IllegalArgumentException(
                "Unsupported E02 rail output backfeed voltage: output=" +
                outputVoltage + " target=" + target + " ceiling=" +
                contract.getMaximumInputVolts());
        if (Math.abs(inputVoltage) > contract.getMaximumInputVolts() +
                UNSUPPORTED_VOLTAGE_TOLERANCE)
            throw new IllegalArgumentException("Rail input exceeds declared absolute envelope:" +
                " input=" + inputVoltage + " maximum=" + contract.getMaximumInputVolts() +
                " rawOutput=" + getOutputVoltage() + " evaluationOutput=" + outputVoltage +
                " enable=" + enableVoltage + " target=" + target +
                " time=" + sim.t +
                " timeStep=" + sim.timeStep + " subIteration=" + sim.subIterations);
        double outputCurrent = outputCurrentForDrop(target - outputVoltage,
                target > 0.0);
        if (!finite(outputCurrent) || !finite(getInputCurrent()))
            throw new IllegalArgumentException("Nonfinite E02 rail current");
        if (outputCurrent < -backfeedCurrentTolerance())
            throw new IllegalArgumentException("Unsupported rail output backfeed: output=" +
                    outputVoltage + " target=" + target + " current=" + outputCurrent);
        if (outputCurrent > contract.getMaximumOutputCurrentAmps() +
                UNSUPPORTED_VOLTAGE_TOLERANCE)
            throw new IllegalArgumentException("Rail output exceeds declared current limit");
    }

    private static String nextDumpToken(StringTokenizer st, String name) {
        if (st == null || !st.hasMoreTokens())
            throw new IllegalArgumentException("Missing E02 rail " + name);
        return st.nextToken();
    }

    private static int nextDumpInt(StringTokenizer st, String name) {
        try {
            return Integer.parseInt(nextDumpToken(st, name));
        } catch (NumberFormatException failure) {
            throw new IllegalArgumentException("Invalid E02 rail " + name);
        }
    }

    private static double nextDumpDouble(StringTokenizer st, String name) {
        try {
            return Double.parseDouble(nextDumpToken(st, name));
        } catch (NumberFormatException failure) {
            throw new IllegalArgumentException("Invalid E02 rail " + name);
        }
    }

    private static String dumpToken(String value, String name) {
        if (value == null || value.length() == 0 ||
                value.indexOf(' ') >= 0 || value.indexOf('\t') >= 0 ||
                value.indexOf('\r') >= 0 || value.indexOf('\n') >= 0)
            throw new IllegalStateException("E02 rail " + name + " is not dump-safe");
        return value;
    }

    private static boolean finite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }

    private double backfeedCurrentTolerance() {
        return Math.max(1e-6, contract.getMaximumOutputCurrentAmps() *
                BACKFEED_CURRENT_TOLERANCE_FRACTION);
    }

    /**
     * Delivered load current as a function of target-to-output drop.
     *
     * <p>Inside the declared output resistance the branch regulates near its
     * target.  Once the drop reaches the knee implied by that resistance and
     * the declared limit, the branch becomes a bounded current source.  The
     * tiny leakage on the flat branch prevents an isolated-node singularity
     * without creating meaningful current or power.</p>
     */
    /**
     * The drop at which the current limit takes over. It never exceeds the target, so the
     * delivered current falls to nothing with the target instead of jumping from full limit
     * when an output held below its return loses its input.
     */
    private double limitKnee() {
        return Math.min(limitTarget, contract.getMaximumOutputCurrentAmps() *
                contract.getOutputResistanceOhms());
    }

    private double outputCurrentForDrop(double drop, boolean outputActive) {
        if (!outputActive) return drop * REVERSE_LEAKAGE_SIEMENS;
        double resistance = contract.getOutputResistanceOhms();
        double knee = limitKnee();
        if (drop <= 0.0) return drop * REVERSE_LEAKAGE_SIEMENS;
        if (drop <= knee) return drop / resistance;
        return knee / resistance + (drop - knee) * CURRENT_LIMIT_LEAKAGE_SIEMENS;
    }

    private double outputConductanceForDrop(double drop, boolean outputActive) {
        if (!outputActive) return REVERSE_LEAKAGE_SIEMENS;
        double resistance = contract.getOutputResistanceOhms();
        double knee = limitKnee();
        // Match the reverse-leakage characteristic exactly.  Using the
        // forward 0.1-ohm tangent for a small negative drop clamped an
        // externally measured, powered-off output near RETURN even though
        // the reported branch current was only leakage.
        if (drop < 0.0) return REVERSE_LEAKAGE_SIEMENS;
        if (drop <= knee) return 1.0 / resistance;
        return CURRENT_LIMIT_LEAKAGE_SIEMENS;
    }

    /**
     * Limit only the Newton tangent point, never the solved reading.  Target
     * changes start at the regulation branch; load mutations can cross the
     * current-limit knee in either direction and are allowed to settle through
     * it on subsequent iterations.
     */
    private double limitNewtonDrop(double requestedDrop, double target,
            boolean outputActive) {
        if (!finite(requestedDrop)) return requestedDrop;
        double knee = limitKnee();
        if (Double.isNaN(lastOutputDrop) || Double.isNaN(lastTarget) ||
                Math.abs(lastTarget - target) > TARGET_RESTART_STEP_VOLTS)
            return 0.0;

        double drop = requestedDrop;
        double previous = lastOutputDrop;
        if (outputActive && previous <= knee && drop > knee) {
            // Enter the flat current-limit branch only after the regulation
            // tangent has reached its knee.
            drop = previous < knee ? knee : knee +
                    Math.min(MAX_NEWTON_DROP_STEP_VOLTS, drop - knee);
        } else if (outputActive && previous > knee && drop <= knee) {
            // Leave the flat branch at the continuous knee, avoiding a large
            // reverse Newton jump when a load is removed.
            drop = knee;
        }
        // Bound moves on every branch, including successive forward
        // current-limit trials. Its nearly flat tangent can jump far beyond
        // the accepted solution when an enable path is reconnected. Visiting
        // finite tangents changes no operating-point law or envelope: a
        // persistent unsupported voltage still reaches validation, while a
        // stale unaccepted trial can converge through CircuitJS normally.
        if (Math.abs(drop - previous) > MAX_NEWTON_DROP_STEP_VOLTS)
            drop = previous + (drop > previous ? MAX_NEWTON_DROP_STEP_VOLTS :
                    -MAX_NEWTON_DROP_STEP_VOLTS);
        return drop;
    }

    private double enableFraction(double enableVoltage) {
        if (groundCut) return 0.0;
        if (enableVoltage <= contract.getEnableLowVolts()) return 0.0;
        if (enableVoltage >= contract.getEnableHighVolts()) return 1.0;
        return (enableVoltage - contract.getEnableLowVolts()) /
                (contract.getEnableHighVolts() - contract.getEnableLowVolts());
    }

    private void validateContractForModel() {
        if (contract.getTerminalIds().size() != 4 ||
                contract.supportsSwitchingWaveform() ||
                contract.supportsFrequencyMeasurement())
            throw new IllegalArgumentException("Rail contract is not a bounded solver model contract");
    }

    private static boolean changed(double before, double after) {
        if (Double.isNaN(before)) return true;
        return Math.abs(before - after) > CHANGE_TOLERANCE *
                Math.max(1.0, Math.max(Math.abs(before), Math.abs(after)));
    }
}
