package com.networkally.recruiter.model;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.networkally.recruiter.dto.json.ChargeValueDeserializer;
import com.networkally.recruiter.dto.json.ChargeValueSerializer;
import com.networkally.recruiter.enums.ChargeType;
import com.networkally.recruiter.enums.InterviewMode;
import com.networkally.recruiter.enums.JobPriority;
import com.networkally.recruiter.enums.JobStatus;
import com.networkally.recruiter.enums.JoiningTimeline;
import com.networkally.recruiter.enums.PositionType;
import com.networkally.recruiter.enums.Qualification;
import com.networkally.recruiter.enums.ReplacementPeriod;
import com.networkally.recruiter.enums.WorkNature;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "recruiter_jobs")
public class RecruiterJob {

    @Id
    private String id;

    @Indexed
    private String ownerUserId;

    private String jobTitle;
    private Integer positions;
    private PositionType positionType;
    private Integer minExp;
    private Integer maxExp;
    private Qualification qualification;
    private WorkNature workNature;

    @Builder.Default
    private List<String> skills = new ArrayList<>();

    private Integer minBudget;
    private Integer maxBudget;
    private String location;
    private JoiningTimeline joining;
    private InterviewMode interviewMode;
    private String workingHours;
    private String interviewProcess;
    private ChargeType chargeType;

    @JsonDeserialize(using = ChargeValueDeserializer.class)
    @JsonSerialize(using = ChargeValueSerializer.class)
    @Schema(type = "number", description = "Charge Value (in %)", example = "8.33")
    private String chargeValue;
    private ReplacementPeriod replacementPeriod;
    private String paymentTerms;
    private String description;
    private JobPriority priority;
    private String client;
    private JobStatus status;
    private String recruiterName;
    private String recruiterUserId;
    private String documentPath;

    @Transient
    private long applied;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    public String getExperienceLabel() {
        if (minExp == null || maxExp == null) {
            return "";
        }
        return minExp + " - " + maxExp + " Years";
    }

    public String getTechnologyLabel() {
        if (skills == null || skills.isEmpty()) {
            return "";
        }
        return String.join(", ", skills);
    }
}
