package com.networkally.recruiter.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Availability {
    YES("Yes"),
    NO("No");

    private final String label;

    Availability(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static Availability from(String value) {
        return Labels.match(values(), Availability::getLabel, value, "Availability must be Yes or No");
    }
}
