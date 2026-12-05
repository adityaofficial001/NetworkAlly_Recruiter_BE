package com.networkally.recruiter.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum WorkNature {
    ONSITE("Onsite"),
    HYBRID("Hybrid"),
    REMOTE("Remote");

    private final String label;

    WorkNature(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static WorkNature from(String value) {
        return Labels.match(values(), WorkNature::getLabel, value, "Work nature must be Onsite, Hybrid, or Remote");
    }
}
