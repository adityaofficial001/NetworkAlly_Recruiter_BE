package com.networkally.recruiter.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum JoiningTimeline {
    IMMEDIATE("Immediate"),
    DAYS_15("15 days"),
    DAYS_30("30 days"),
    DAYS_60("60 days"),
    DAYS_90("90 days");

    private final String label;

    JoiningTimeline(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static JoiningTimeline from(String value) {
        return Labels.match(values(), JoiningTimeline::getLabel, value,
                "Joining timeline must be Immediate, 15 days, 30 days, 60 days, or 90 days");
    }
}
