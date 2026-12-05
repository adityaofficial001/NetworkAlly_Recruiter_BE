package com.networkally.recruiter.model;

import com.networkally.recruiter.enums.ApplicantStatus;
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

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "candidate_applications")
public class CandidateApplication {

    @Id
    private String id;

    @Indexed
    private String ownerUserId;

    @Indexed
    private String candidateId;

    @Indexed
    private String jobId;

    private String name;
    private String jobTitle;
    private String technology;
    private String client;
    private ApplicantStatus status;
    private String remark;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
