package com.networkally.recruiter.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum EngagementType {
    ONSITE("Onsite"),
    REMOTE("Remote"),
    HYBRID("Hybrid");

    private final String label;

    EngagementType(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static EngagementType from(String value) {
        return Labels.match(values(), EngagementType::getLabel, value, "Engagement type must be Onsite, Remote, or Hybrid");
    }
}
