package com.networkally.recruiter.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum InterviewMode {
    VIRTUAL("Virtual"),
    ONSITE("Onsite"),
    HYBRID("Hybrid");

    private final String label;

    InterviewMode(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static InterviewMode from(String value) {
        return Labels.match(values(), InterviewMode::getLabel, value, "Interview mode must be Virtual, Onsite, or Hybrid");
    }
}
