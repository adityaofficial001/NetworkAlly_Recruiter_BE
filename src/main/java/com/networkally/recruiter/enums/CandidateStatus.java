package com.networkally.recruiter.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum CandidateStatus {
    APPLIED("Applied"),
    OFFERED("Offered"),
    JOINED("Joined");

    private final String label;

    CandidateStatus(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static CandidateStatus from(String value) {
        return Labels.match(values(), CandidateStatus::getLabel, value, "Status must be Applied, Offered, or Joined");
    }
}
