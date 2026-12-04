package com.revenant;

import java.time.Instant;

/** Plain-Java assertion tests: run with `java -cp out com.revenant.DiagnosisEngineTest`. */
public final class DiagnosisEngineTest {

    private static int passed = 0;

    public static void main(String[] args) {
        expectCause(letter("{\"amount\": 10}", 2, 2, 120, false), Cause.UNKNOWN, "healthy falls through");
        expectCause(letter("{\"amount\": 10", 2, 2, 120, false), Cause.POISON_PAYLOAD, "truncated json");
        expectCause(letter("{\"amount\": 10}", 1, 2, 120, false), Cause.SCHEMA_MISMATCH, "old schema");
        expectCause(letter("{\"amount\": 10}", 2, 2, 9_000, false), Cause.TIMEOUT, "slow processing");
        expectCause(letter("{\"amount\": 10}", 2, 2, 120, true), Cause.DUPLICATE_DELIVERY, "duplicate key");

        check(DiagnosisEngine.resurrect(letter("{\"amount\": 10", 2, 2, 120, false)),
                "poison payload resurrects after repair");
        check(!DiagnosisEngine.resurrect(letter("{\"amount\": 10}", 2, 2, 120, false)),
                "unknown cause does not auto-resurrect");

        System.out.println("All " + passed + " checks passed.");
    }

    private static DeadLetter letter(String payload, int payloadVersion, int consumerVersion,
                                     long millis, boolean duplicate) {
        return new DeadLetter("dl-test", "orders", "order-1", payload, "boom",
                payloadVersion, consumerVersion, millis, duplicate, Instant.now(), 1);
    }

    private static void expectCause(DeadLetter letter, Cause expected, String label) {
        Cause actual = DiagnosisEngine.diagnose(letter).cause();
        check(actual == expected, label + " (expected " + expected + ", got " + actual + ")");
    }

    private static void check(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError("FAILED: " + label);
        }
        passed++;
    }
}
