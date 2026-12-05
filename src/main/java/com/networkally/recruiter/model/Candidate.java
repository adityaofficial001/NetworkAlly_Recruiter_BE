package com.networkally.recruiter.model;

import com.networkally.recruiter.enums.Availability;
import com.networkally.recruiter.enums.CandidateStatus;
import com.networkally.recruiter.enums.CandidateType;
import com.networkally.recruiter.enums.EngagementType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "candidates")
public class Candidate {

    @Id
    private String id;

    @Indexed
    private String ownerUserId;

    private String firstName;
    private String lastName;
    private String email;
    private String mobileNumber;
    private String designation;
    @Schema(description = "Experience (In Years)", example = "5.5")
    private Double experienceYears;
    private String location;
    private String primaryTechnology;
    private String technologyRate;
    private String linkedInUrl;
    private String pancardNo;
    private String highestQualification;
    private EngagementType engagementType;
    private Availability availability;
    @Schema(example = "Permanent")
    private CandidateType candidateType;
    private String currentCompany;
    private String noticePeriod;
    private String currentCtc;
    private String expectedCtc;

    /** Applied, Offered, or Joined. */
    private CandidateStatus status;

    private LocalDate availableFrom;
    private String photoPath;
    private String cvPath;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    public String displayName() {
        String last = lastName == null ? "" : lastName.trim();
        String first = firstName == null ? "" : firstName.trim();
        return (first + " " + last).trim();
    }
}
