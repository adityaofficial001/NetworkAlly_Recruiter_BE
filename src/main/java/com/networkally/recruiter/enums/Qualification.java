package com.networkally.recruiter.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Qualification {
    BACHELORS("Bachelor's"),
    MASTERS("Master's"),
    PHD("PhD"),
    DIPLOMA("Diploma"),
    ANY("Any");

    private final String label;

    Qualification(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static Qualification from(String value) {
        return Labels.match(values(), Qualification::getLabel, value, "Qualification must be Bachelor's, Master's, PhD, Diploma, or Any");
    }
}
