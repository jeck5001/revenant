package com.revenant;

public record Diagnosis(Cause cause, String evidence, String suggestedFix) {
}
