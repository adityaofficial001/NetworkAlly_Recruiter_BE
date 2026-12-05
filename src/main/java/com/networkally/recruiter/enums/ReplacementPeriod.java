package com.networkally.recruiter.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ReplacementPeriod {
    DAYS_30("30 Days"),
    DAYS_60("60 Days"),
    DAYS_90("90 Days");

    private final String label;

    ReplacementPeriod(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static ReplacementPeriod from(String value) {
        return Labels.match(values(), ReplacementPeriod::getLabel, value, "Replacement period must be 30 Days, 60 Days, or 90 Days");
    }
}
