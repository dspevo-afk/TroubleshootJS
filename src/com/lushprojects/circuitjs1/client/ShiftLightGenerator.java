package com.lushprojects.circuitjs1.client;

/**
 * E10 shift light: each press of the button on J3 clocks a 74HC164, which takes the
 * switch on J2 as its new first bit and moves the earlier bits along. Lamps show the
 * first two. Both serial inputs carry the data and the clear input is tied high.
 */
final class ShiftLightGenerator {
    static final String FAMILY_ID = "SHIFT_LIGHT";

    GeneratedBoardInstance generate(long seed) { return definition().generate(seed, null); }

    GeneratedBoardInstance generateForHypothesis(long seed, String hypothesisKey) {
        if (hypothesisKey == null || hypothesisKey.length() == 0)
            throw new IllegalArgumentException("Missing shift light hypothesis");
        return definition().generate(seed, hypothesisKey);
    }

    static TroubleshootBoard routingBoard() { return new ShiftLightGenerator().definition().board(); }

    private SequentialBoard definition() {
        SequentialBoard board = new SequentialBoard();
        board.family = FAMILY_ID;
        board.variant = "HC164_TWO_BITS";
        board.title = "TSJ SHIFT";
        board.description = "shift light board";
        board.chip = ServiceChipSpecification.HC164;
        board.chipType = "SHIFT_REGISTER";
        board.chipPackage = PhysicalPackages.SHIFT_DIP_14;
        board.pins = ShiftRegisterChipElm.PINS;
        board.tiedHigh = new String[] { "NCLR" };
        board.mirrors = new String[] { "B", "A" };
        board.inputs = new SequentialBoard.Input[] {
            SequentialBoard.Input.toggle("J2", "DATA", "R1", "A", GeneratedBoardOperationIds.DATA_ONE,
                "Data 1", GeneratedBoardOperationIds.DATA_ZERO, "Data 0"),
            SequentialBoard.Input.button("J3", "CLOCK", "R2", "CLK", GeneratedBoardOperationIds.CLOCK_PRESS,
                "Press clock") };
        board.outputs = new SequentialBoard.Output[] {
            new SequentialBoard.Output("LED1", "FIRST", "R3", "QA"),
            new SequentialBoard.Output("LED2", "SECOND", "R4", "QB") };
        final String one = GeneratedBoardOperationIds.DATA_ONE, zero = GeneratedBoardOperationIds.DATA_ZERO,
            clock = GeneratedBoardOperationIds.CLOCK_PRESS;
        board.script = new String[] { one, clock, clock, zero, clock, clock };
        board.expected = new int[] { 0, 1, 3, 3, 2, 0 };
        board.judgement = new ScriptedLampFamilyState.Judgement() {
            public boolean shows(int[] lamps, GeneratedObservedBehavior behavior) {
                int ever = 0;
                for (int reading : lamps) ever |= reading;
                if (behavior == GeneratedObservedBehavior.SHIFT_NOTHING_LIGHTS) return ever == 0;
                if (behavior == GeneratedObservedBehavior.SHIFT_FIRST_DEAD) return ever == 2;
                return behavior == GeneratedObservedBehavior.SHIFT_SECOND_DEAD && ever == 1;
            }
            public String[] presentation(GeneratedObservedBehavior behavior) {
                return new String[] { one, clock, clock };
            }
        };
        board.scenarios = GeneratedScenarioLibrary.shiftLight();
        board.challengeId = "SHIFT_LIGHT_HC164";
        board.repaired = "Repair verified. The lamps follow the data along.";
        board.retestProfileId = "SHIFT_LIGHT_CUSTOMER_RETEST";
        board.retestText = "Clock ones in and then zeros. The first lamp should take each new value and " +
            "the second should follow it one press later.";
        board.providerId = "shift-light-diagnostic@1";
        board.templateId = "SHIFT_LIGHT_SEQUENCE";
        board.firstProbe = one;
        board.secondProbe = clock;
        board.rebuild = new ServiceBoardDiagnosticProvider.Builder() {
            public GeneratedBoardInstance build(long seed, String key) {
                return new ShiftLightGenerator().generateForHypothesis(seed, key);
            }
        };
        return board;
    }
}
