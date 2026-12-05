package com.networkally.recruiter.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ApplicantStatus {
    POSITION_CLOSED("Position Closed"),
    POSITION_HOLD("Position Hold"),
    PROFILE_REJECTED_INTERNALLY("Profile Rejected Internally");

    private final String label;

    ApplicantStatus(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static ApplicantStatus from(String value) {
        return Labels.match(values(), ApplicantStatus::getLabel, value,
                "Status must be Position Closed, Position Hold, or Profile Rejected Internally");
    }
}
