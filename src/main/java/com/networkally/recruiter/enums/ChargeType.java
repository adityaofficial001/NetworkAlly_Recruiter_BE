package com.networkally.recruiter.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ChargeType {
    PERCENTAGE("Percentage (%)"),
    FIXED("Fixed");

    private final String label;

    ChargeType(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static ChargeType from(String value) {
        return Labels.match(values(), ChargeType::getLabel, value, "Charge type must be Percentage (%) or Fixed");
    }
}
