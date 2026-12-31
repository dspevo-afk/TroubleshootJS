package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * X07: an optional review of a finished job. It only reads what happened: good parts left off,
 * new parts tried and pulled again, parts damaged by overload and return visits. Measuring,
 * lifting leads, copper work, retests and time cost nothing. Nothing here touches the board.
 */
final class JobReview {
    static final int GOOD_PART = 10, TRIED_PART = 5, DAMAGED_PART = 15, RETURN_VISIT = 25;

    final int goodPartsLeftOff, partsTried, partsDamaged, returnVisits;

    private JobReview(int goodPartsLeftOff, int partsTried, int partsDamaged, int returnVisits) {
        this.goodPartsLeftOff = goodPartsLeftOff;
        this.partsTried = partsTried;
        this.partsDamaged = partsDamaged;
        this.returnVisits = returnVisits;
    }

    static JobReview of(GeneratedBoardInstance board) {
        PhysicalBoardRuntime runtime = board.getPhysicalBoardRuntime();
        Vector<String> damaged = new Vector<String>();
        for (PartStressMonitor.Wear item : runtime.getPartStress().wear())
            if (item.failed) addOnce(damaged, item.part.getId());
        for (PhysicalPart<?> part : runtime.getPhysicalParts())
            if (PhysicalFailureState.SECONDARY_FAILURE.equals(part.getFailureState().getKind()))
                addOnce(damaged, part.getId());

        int good = 0;
        for (PhysicalPart<?> part : runtime.getPhysicalParts())
            if (part.isOriginal() && !part.isInstalled() && !part.isFaulted() &&
                    !ownsFault(part, board.getFaultBinding()) && !damaged.contains(part.getId()))
                good++;

        Vector<String> fitted = new Vector<String>();
        int returns = 0;
        for (PlayerSessionSave.Operation operation : runtime.getSessionHistory().operations()) {
            if ("INSTALL".equals(operation.kind)) addOnce(fitted, operation.argument);
            else if ("CATALOG".equals(operation.kind)) addOnce(fitted, operation.result);
            else if ("HANDBACK".equals(operation.kind) && "RETURNED".equals(operation.result))
                returns++;
        }
        int tried = 0;
        for (PhysicalPart<?> part : runtime.getPhysicalParts())
            if (!part.isOriginal() && !part.isInstalled() && fitted.contains(part.getId()) &&
                    !damaged.contains(part.getId()))
                tried++;
        return new JobReview(good, tried, damaged.size(), returns);
    }

    /** The part that carries the board's fault is never counted as a good one. */
    private static boolean ownsFault(PhysicalPart<?> part, GeneratedFaultBinding fault) {
        return part instanceof GeneratedFaultOwningPart &&
            ((GeneratedFaultOwningPart) part).ownsGeneratedFault(fault);
    }

    private static void addOnce(Vector<String> ids, String id) {
        if (!ids.contains(id)) ids.add(id);
    }

    int score() {
        return Math.max(0, 100 - GOOD_PART * goodPartsLeftOff - TRIED_PART * partsTried -
            DAMAGED_PART * partsDamaged - RETURN_VISIT * returnVisits);
    }

    /** Counts only: the lines never name a part. */
    Vector<String> lines() {
        Vector<String> lines = new Vector<String>();
        line(lines, goodPartsLeftOff, GOOD_PART, "good part taken off and left off",
            "good parts taken off and left off");
        line(lines, partsTried, TRIED_PART, "new part fitted and then taken out again",
            "new parts fitted and then taken out again");
        line(lines, partsDamaged, DAMAGED_PART, "part damaged by overload",
            "parts damaged by overload");
        line(lines, returnVisits, RETURN_VISIT, "return visit from the customer",
            "return visits from the customer");
        if (lines.isEmpty()) lines.add("No deductions.");
        return lines;
    }

    private static void line(Vector<String> lines, int count, int each, String one, String many) {
        if (count > 0) lines.add("-" + (count * each) + ": " + count + " " + (count == 1 ? one : many));
    }
}
