package com.networkally.recruiter.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum PositionType {
    PERMANENT("Permanent"),
    CONTRACTUAL("Contractual");

    private final String label;

    PositionType(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static PositionType from(String value) {
        return Labels.match(values(), PositionType::getLabel, value, "Position type must be Permanent or Contractual");
    }
}
