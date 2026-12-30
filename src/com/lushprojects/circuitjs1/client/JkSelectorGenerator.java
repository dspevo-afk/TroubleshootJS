package com.lushprojects.circuitjs1.client;

/**
 * E10 JK latch light: the switches on J2 and J3 set the J and K inputs and the
 * button on J4 clocks them in. J sets the ON lamp, K sets the OFF lamp, both
 * together change over and neither holds. The reset input is tied high.
 */
final class JkSelectorGenerator {
    static final String FAMILY_ID = "JK_CONTROL";

    GeneratedBoardInstance generate(long seed) { return definition().generate(seed, null); }

    GeneratedBoardInstance generateForHypothesis(long seed, String hypothesisKey) {
        if (hypothesisKey == null || hypothesisKey.length() == 0)
            throw new IllegalArgumentException("Missing JK control hypothesis");
        return definition().generate(seed, hypothesisKey);
    }

    static TroubleshootBoard routingBoard() { return new JkSelectorGenerator().definition().board(); }

    private SequentialBoard definition() {
        SequentialBoard board = new SequentialBoard();
        board.family = FAMILY_ID;
        board.variant = "JK_ON_OFF";
        board.title = "TSJ JK";
        board.description = "JK control board";
        board.chip = ServiceChipSpecification.JK_FLIPFLOP;
        board.chipType = "FLIPFLOP";
        board.chipPackage = PhysicalPackages.JK_DIP_8;
        board.pins = JkFlipFlopChipElm.PINS;
        board.tiedHigh = new String[] { "NRST" };
        board.inputs = new SequentialBoard.Input[] {
            SequentialBoard.Input.toggle("J2", "J", "R1", "J", GeneratedBoardOperationIds.J_ON, "J on",
                GeneratedBoardOperationIds.J_OFF, "J off"),
            SequentialBoard.Input.toggle("J3", "K", "R2", "K", GeneratedBoardOperationIds.K_ON, "K on",
                GeneratedBoardOperationIds.K_OFF, "K off"),
            SequentialBoard.Input.button("J4", "CLOCK", "R3", "CLK", GeneratedBoardOperationIds.CLOCK_PRESS,
                "Press clock") };
        board.outputs = new SequentialBoard.Output[] {
            new SequentialBoard.Output("LED1", "ON", "R4", "Q"),
            new SequentialBoard.Output("LED2", "OFF", "R5", "NQ") };
        final String jOn = GeneratedBoardOperationIds.J_ON, jOff = GeneratedBoardOperationIds.J_OFF,
            kOn = GeneratedBoardOperationIds.K_ON, kOff = GeneratedBoardOperationIds.K_OFF,
            clock = GeneratedBoardOperationIds.CLOCK_PRESS;
        // Set, clear, change over twice, then hold.
        board.script = new String[] { jOn, clock, jOff, kOn, clock, jOn, clock, clock, jOff, kOff, clock };
        board.expected = new int[] { 2, 1, 1, 1, 2, 2, 1, 2, 2, 2, 2 };
        board.judgement = new ScriptedLampFamilyState.Judgement() {
            public boolean shows(int[] lamps, GeneratedObservedBehavior behavior) {
                boolean everOn = false, everOff = false, onAlways = true, offAlways = true;
                for (int reading : lamps) {
                    everOn |= (reading & 1) != 0;
                    everOff |= (reading & 2) != 0;
                    onAlways &= (reading & 1) != 0;
                    offAlways &= (reading & 2) != 0;
                }
                switch (behavior) {
                case JK_WILL_NOT_SET: return !everOn && offAlways;
                // Once set it stays set: after the first clock the ON lamp never goes out.
                case JK_WILL_NOT_CLEAR: return everOn && (lamps[4] & 1) != 0 && (lamps[10] & 1) != 0;
                case JK_ON_LAMP_DEAD: return !everOn && !offAlways;
                case JK_OFF_LAMP_DEAD: return !everOff && !onAlways && everOn;
                default: return false;
                }
            }
            public String[] presentation(GeneratedObservedBehavior behavior) {
                if (behavior == GeneratedObservedBehavior.JK_WILL_NOT_CLEAR)
                    return new String[] { jOn, clock, jOff, kOn, clock };
                if (behavior == GeneratedObservedBehavior.JK_OFF_LAMP_DEAD)
                    return new String[] { kOn, clock };
                return new String[] { jOn, clock };
            }
        };
        board.scenarios = GeneratedScenarioLibrary.jkControl();
        board.challengeId = "JK_CONTROL_FLIPFLOP";
        board.repaired = "Repair verified. J sets it, K clears it and both change it over.";
        board.retestProfileId = "JK_CONTROL_CUSTOMER_RETEST";
        board.retestText = "Clock with J, then with K, then with both and with neither. ON and OFF should " +
            "set, clear, change over and hold.";
        board.providerId = "jk-control-diagnostic@1";
        board.templateId = "JK_CONTROL_SEQUENCE";
        board.firstProbe = jOn;
        board.secondProbe = clock;
        board.rebuild = new ServiceBoardDiagnosticProvider.Builder() {
            public GeneratedBoardInstance build(long seed, String key) {
                return new JkSelectorGenerator().generateForHypothesis(seed, key);
            }
        };
        return board;
    }
}
