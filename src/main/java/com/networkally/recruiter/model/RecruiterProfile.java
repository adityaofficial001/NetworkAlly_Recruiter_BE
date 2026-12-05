package com.networkally.recruiter.model;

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
@Document(collection = "recruiter_profiles")
public class RecruiterProfile {

    @Id
    private String id;

    @Indexed(unique = true)
    private String userId;

    @Indexed
    private String email;

    private String firstName;
    private String lastName;
    private String mobileNumber;
    private String agencyName;

    @Builder.Default
    private boolean profileCompleted = true;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
