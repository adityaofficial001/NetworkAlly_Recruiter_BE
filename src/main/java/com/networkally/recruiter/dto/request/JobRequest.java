package com.networkally.recruiter.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.networkally.recruiter.dto.json.ChargeValueDeserializer;
import com.networkally.recruiter.dto.json.ChargeValueSerializer;
import com.networkally.recruiter.dto.json.FlexibleIntegerDeserializer;
import com.networkally.recruiter.dto.json.SkillsDeserializer;
import com.networkally.recruiter.enums.ChargeType;
import com.networkally.recruiter.enums.InterviewMode;
import com.networkally.recruiter.enums.JobPriority;
import com.networkally.recruiter.enums.JobStatus;
import com.networkally.recruiter.enums.JoiningTimeline;
import com.networkally.recruiter.enums.PositionType;
import com.networkally.recruiter.enums.Qualification;
import com.networkally.recruiter.enums.ReplacementPeriod;
import com.networkally.recruiter.enums.WorkNature;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.List;

@Data
public class JobRequest {

    @NotBlank(message = "Job title is required")
    private String jobTitle;

    @NotNull(message = "Number of positions is required")
    @Positive(message = "Number of positions must be at least 1")
    @JsonAlias({"numberOfPosition", "numberOfPositions"})
    @JsonDeserialize(using = FlexibleIntegerDeserializer.class)
    @Schema(description = "Number Of Position", example = "3")
    private Integer positions;

    @NotNull(message = "Position type is required")
    private PositionType positionType;

    @NotNull(message = "Minimum experience is required")
    @JsonDeserialize(using = FlexibleIntegerDeserializer.class)
    @Schema(description = "Min Exp. (In Years)", example = "2")
    private Integer minExp;

    @NotNull(message = "Maximum experience is required")
    @JsonDeserialize(using = FlexibleIntegerDeserializer.class)
    @Schema(description = "Max Exp. (In Years)", example = "5")
    private Integer maxExp;

    @NotNull(message = "Qualification is required")
    private Qualification qualification;

    @NotNull(message = "Work nature is required")
    private WorkNature workNature;

    @NotEmpty(message = "Add at least one technology or primary skill")
    @JsonAlias({"technology", "primarySkills", "technologies"})
    @JsonDeserialize(using = SkillsDeserializer.class)
    @Schema(description = "Technology / Primary Skills. Send a list or one comma-separated string such as React, TypeScript, Node.js", example = "[\"React\", \"TypeScript\", \"Node.js\"]")
    private List<String> skills;

    @JsonDeserialize(using = FlexibleIntegerDeserializer.class)
    @Schema(description = "Min Budget (Thousand in INR)", example = "800")
    private Integer minBudget;

    @JsonDeserialize(using = FlexibleIntegerDeserializer.class)
    @Schema(description = "Max Budget (Thousand in INR)", example = "1400")
    private Integer maxBudget;

    @JsonAlias({"city", "cityLocation"})
    @Schema(description = "City / Location", example = "Bengaluru, Karnataka")
    private String location;

    @JsonAlias({"joiningTimeline"})
    @Schema(description = "Joining Timeline")
    private JoiningTimeline joining;

    private InterviewMode interviewMode;

    @Schema(description = "Working Hours / Shift", example = "9:30 AM - 6:30 PM IST")
    private String workingHours;

    private String interviewProcess;

    private ChargeType chargeType;

    @JsonDeserialize(using = ChargeValueDeserializer.class)
    @JsonSerialize(using = ChargeValueSerializer.class)
    @Schema(type = "number", description = "Charge Value (in %)", example = "8.33")
    private String chargeValue;

    private ReplacementPeriod replacementPeriod;

    private String paymentTerms;

    @NotBlank(message = "Job description is required")
    @JsonAlias({"jobDescription", "jd"})
    @Schema(description = "Job Description (JD)")
    private String description;

    private JobPriority priority;

    private String client;

    /** Open or Closed. Defaults to Open. */
    private JobStatus status;

    private String recruiterName;
}
