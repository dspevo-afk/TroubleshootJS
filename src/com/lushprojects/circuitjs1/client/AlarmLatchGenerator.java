package com.lushprojects.circuitjs1.client;

/**
 * E10 alarm latch: the sensor button on J2 sets a set-reset latch, which keeps the
 * ALARM lamp lit until the reset button on J3 clears it. The ARMED lamp is lit
 * whenever no alarm is held. The seed picks 3.3 or 5 V.
 */
final class AlarmLatchGenerator {
    static final String FAMILY_ID = "ALARM_LATCH";

    GeneratedBoardInstance generate(long seed) { return definition().generate(seed, null); }

    GeneratedBoardInstance generateForHypothesis(long seed, String hypothesisKey) {
        if (hypothesisKey == null || hypothesisKey.length() == 0)
            throw new IllegalArgumentException("Missing alarm latch hypothesis");
        return definition().generate(seed, hypothesisKey);
    }

    static TroubleshootBoard routingBoard() { return new AlarmLatchGenerator().definition().board(); }

    private SequentialBoard definition() {
        SequentialBoard board = new SequentialBoard();
        board.family = FAMILY_ID;
        board.variant = "SR_LATCH_ALARM";
        board.title = "TSJ ALARM";
        board.description = "alarm latch board";
        board.chip = ServiceChipSpecification.SR_LATCH;
        board.chipType = "LATCH";
        board.chipPackage = PhysicalPackages.LATCH_DIP_8;
        board.pins = SrLatchElm.PINS;
        board.inputs = new SequentialBoard.Input[] {
            SequentialBoard.Input.button("J2", "SENSOR", "R1", "S", GeneratedBoardOperationIds.SENSOR_TRIP,
                "Trip sensor"),
            SequentialBoard.Input.button("J3", "RESET", "R2", "R", GeneratedBoardOperationIds.ALARM_RESET,
                "Press reset") };
        board.outputs = new SequentialBoard.Output[] {
            new SequentialBoard.Output("LED1", "ALARM", "R3", "Q"),
            new SequentialBoard.Output("LED2", "ARMED", "R4", "NQ") };
        board.script = new String[] { GeneratedBoardOperationIds.SENSOR_TRIP,
            GeneratedBoardOperationIds.ALARM_RESET };
        board.expected = new int[] { 1, 2 };
        board.judgement = new ScriptedLampFamilyState.Judgement() {
            public boolean shows(int[] lamps, GeneratedObservedBehavior behavior) {
                boolean alarm = (lamps[0] & 1) != 0, held = (lamps[1] & 1) != 0;
                boolean armed = ((lamps[0] | lamps[1]) & 2) != 0;
                if (behavior == GeneratedObservedBehavior.ALARM_NEVER_SOUNDS) return !alarm;
                if (behavior == GeneratedObservedBehavior.ALARM_WILL_NOT_RESET) return alarm && held;
                return behavior == GeneratedObservedBehavior.ARMED_LAMP_DEAD && !armed && !held;
            }
            public String[] presentation(GeneratedObservedBehavior behavior) {
                if (behavior == GeneratedObservedBehavior.ALARM_WILL_NOT_RESET)
                    return new String[] { GeneratedBoardOperationIds.SENSOR_TRIP,
                        GeneratedBoardOperationIds.ALARM_RESET };
                if (behavior == GeneratedObservedBehavior.ARMED_LAMP_DEAD)
                    return new String[] { GeneratedBoardOperationIds.ALARM_RESET };
                return new String[] { GeneratedBoardOperationIds.SENSOR_TRIP };
            }
        };
        board.scenarios = GeneratedScenarioLibrary.alarmLatch();
        board.challengeId = "ALARM_LATCH_SR";
        board.repaired = "Repair verified. The alarm latches and resets.";
        board.retestProfileId = "ALARM_LATCH_CUSTOMER_RETEST";
        board.retestText = "Trip the sensor, then press reset. The alarm lamp should stay lit after the " +
            "sensor releases and clear on reset, with the armed lamp lit otherwise.";
        board.providerId = "alarm-latch-diagnostic@1";
        board.templateId = "ALARM_LATCH_SEQUENCE";
        board.firstProbe = GeneratedBoardOperationIds.SENSOR_TRIP;
        board.secondProbe = GeneratedBoardOperationIds.ALARM_RESET;
        board.rebuild = new ServiceBoardDiagnosticProvider.Builder() {
            public GeneratedBoardInstance build(long seed, String key) {
                return new AlarmLatchGenerator().generateForHypothesis(seed, key);
            }
        };
        return board;
    }
}
