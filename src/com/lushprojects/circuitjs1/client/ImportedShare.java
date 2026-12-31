package com.lushprojects.circuitjs1.client;

/**
 * A board made from the player's own circuit, as a file: the circuit text, what its author
 * said it should do, which board was built from them and, for a saved game, the work done on
 * it. A replay code alone cannot carry a circuit, so the text itself travels. Nothing in the
 * file names the failed part; that is worked out again from the circuit and the seed.
 *
 * <p>Fields are a decimal length, ':' and that many characters, then a newline, in a fixed
 * order. The last is a checksum, which catches damage and editing; it is not a signature.</p>
 */
final class ImportedShare {
    static final String SCHEMA = "tsj-import/1";
    /** Changes when the same text and declarations would no longer make the same board. */
    static final String READER = "tsj-import-reader/1";
    private static final String MAGIC = SCHEMA.length() + ":" + SCHEMA + "\n";
    private static final int FIELDS = 8;

    final String replay, loads, expect, source, session;

    ImportedShare(String replay, String loads, String expect, String source, String session) {
        if (replay == null || loads == null || expect == null || session == null)
            throw new IllegalArgumentException("This circuit file is incomplete");
        // A checksum or a name of a circuit is no use without the circuit.
        if (source == null || source.trim().length() == 0)
            throw new IllegalArgumentException("This file does not contain the circuit itself");
        if (source.length() > ImportedCircuit.MAX_CHARACTERS)
            throw new IllegalArgumentException("The circuit text is too long to import");
        if (session.length() > PlayerSessionSave.MAX_CHARACTERS)
            throw new IllegalArgumentException("This circuit file is too large");
        this.replay = replay; this.loads = loads; this.expect = expect;
        this.source = source; this.session = session;
    }

    /** Whether text is meant to be one of these files. */
    static boolean looksLike(String text) { return text != null && text.startsWith(MAGIC); }

    String encode() {
        StringBuilder out = new StringBuilder();
        for (String field : new String[] { SCHEMA, READER, replay, loads, expect, source, session })
            field(out, field);
        field(out, checksum(out.toString()));
        return out.toString();
    }

    static ImportedShare decode(String text) {
        if (!looksLike(text)) throw new IllegalArgumentException("This is not an imported-circuit file");
        String[] fields = new String[FIELDS];
        int at = 0, beforeChecksum = 0;
        for (int i = 0; i < FIELDS; i++) {
            int colon = text.indexOf(':', at);
            if (colon <= at || colon - at > 8) throw damaged();
            int length = 0;
            for (int c = at; c < colon; c++) {
                char digit = text.charAt(c);
                if (digit < '0' || digit > '9') throw damaged();
                length = length * 10 + digit - '0';
            }
            int end = colon + 1 + length;
            if (end >= text.length() || text.charAt(end) != '\n') throw damaged();
            fields[i] = text.substring(colon + 1, end);
            if (i == FIELDS - 1) beforeChecksum = at;
            at = end + 1;
            if (i == 1 && !READER.equals(fields[1]))
                throw new IllegalArgumentException("This file was made by a different version of " +
                    "the importer and cannot be opened");
        }
        if (at != text.length() || !checksum(text.substring(0, beforeChecksum)).equals(fields[FIELDS - 1]))
            throw damaged();
        return new ImportedShare(fields[2], fields[3], fields[4], fields[5], fields[6]);
    }

    private static IllegalArgumentException damaged() {
        return new IllegalArgumentException("This circuit file has been changed or damaged");
    }

    private static void field(StringBuilder out, String value) {
        out.append(value.length()).append(':').append(value).append('\n');
    }

    private static String checksum(String text) {
        long hash = 0xcbf29ce484222325L;
        for (int i = 0; i < text.length(); i++) hash = (hash ^ text.charAt(i)) * 0x100000001b3L;
        return Long.toHexString(hash);
    }
}
