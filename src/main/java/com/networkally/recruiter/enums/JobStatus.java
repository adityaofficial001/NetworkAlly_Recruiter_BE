package com.networkally.recruiter.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum JobStatus {
    OPEN("Open"),
    CLOSED("Closed");

    private final String label;

    JobStatus(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static JobStatus from(String value) {
        return Labels.match(values(), JobStatus::getLabel, value, "Status must be Open or Closed");
    }
}
