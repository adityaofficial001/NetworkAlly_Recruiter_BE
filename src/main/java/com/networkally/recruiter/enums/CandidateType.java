package com.networkally.recruiter.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum CandidateType {
    CONTRACTUAL("Contractual"),
    PERMANENT("Permanent");

    private final String label;

    CandidateType(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static CandidateType from(String value) {
        return Labels.match(values(), CandidateType::getLabel, value, "Candidate type must be Contractual or Permanent");
    }
}
