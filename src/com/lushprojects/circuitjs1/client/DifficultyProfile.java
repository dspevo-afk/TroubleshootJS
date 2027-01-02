package com.lushprojects.circuitjs1.client;

/** A difficulty is a range of part counts. It selects which circuits can appear and
 * nothing else: placement, routing and electrical rules are the same at every level. */
enum DifficultyProfile {
    EASY(1, 7), MEDIUM(8, 16), HARD(17, 60), PSYCHOTIC(0, 0);

    static final int VERSION = 2;
    final int minimumParts, maximumParts;

    DifficultyProfile(int minimumParts, int maximumParts) {
        this.minimumParts = minimumParts;
        this.maximumParts = maximumParts;
    }

    static DifficultyProfile forParts(int parts) {
        for (DifficultyProfile profile : values())
            if (profile.isAvailable() && parts >= profile.minimumParts && parts <= profile.maximumParts)
                return profile;
        throw new IllegalArgumentException("No difficulty covers this part count");
    }

    static DifficultyProfile parseAvailable(String value) {
        DifficultyProfile profile;
        try { profile = valueOf(value); }
        catch (RuntimeException invalid) { throw new IllegalArgumentException("Unknown difficulty profile"); }
        if (!profile.isAvailable()) throw new IllegalArgumentException("This difficulty profile is unavailable");
        return profile;
    }

    boolean isAvailable() { return this != PSYCHOTIC; }
}
