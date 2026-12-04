package com.revenant;

/** Pure rule-based autopsy: classifies why a message died and how to fix it. */
public final class DiagnosisEngine {

    public static final long TIME_BUDGET_MILLIS = 2_000;

    private DiagnosisEngine() {
    }

    public static Diagnosis diagnose(DeadLetter letter) {
        if (letter.keyAlreadyProcessed()) {
            return new Diagnosis(Cause.DUPLICATE_DELIVERY,
                    "Key " + letter.key() + " was already processed successfully.",
                    "Skip replay; mark as duplicate and drop.");
        }
        if (!isWellFormed(letter.payload())) {
            return new Diagnosis(Cause.POISON_PAYLOAD,
                    "Payload is not well-formed JSON: " + abbreviate(letter.payload()),
                    "Repair the payload (close truncated JSON) and replay.");
        }
        if (letter.payloadVersion() != letter.consumerVersion()) {
            return new Diagnosis(Cause.SCHEMA_MISMATCH,
                    "Payload schema v" + letter.payloadVersion()
                            + " does not match consumer schema v" + letter.consumerVersion() + ".",
                    "Migrate the payload to schema v" + letter.consumerVersion() + " and replay.");
        }
        if (letter.processingMillis() > TIME_BUDGET_MILLIS) {
            return new Diagnosis(Cause.TIMEOUT,
                    "Processing took " + letter.processingMillis() + " ms, over the "
                            + TIME_BUDGET_MILLIS + " ms budget.",
                    "Replay with an extended timeout budget.");
        }
        return new Diagnosis(Cause.UNKNOWN,
                "No rule matched. Last error: " + letter.error(),
                "Inspect manually before replaying.");
    }

    /** Resurrection succeeds when the suggested fix addresses the cause. */
    public static boolean resurrect(DeadLetter letter) {
        return diagnose(letter).cause() != Cause.UNKNOWN;
    }

    static boolean isWellFormed(String payload) {
        if (payload == null) {
            return false;
        }
        String trimmed = payload.trim();
        return trimmed.startsWith("{") && trimmed.endsWith("}")
                && trimmed.chars().filter(c -> c == '{').count()
                        == trimmed.chars().filter(c -> c == '}').count();
    }

    private static String abbreviate(String payload) {
        if (payload == null) {
            return "<null>";
        }
        return payload.length() <= 60 ? payload : payload.substring(0, 57) + "...";
    }
}
