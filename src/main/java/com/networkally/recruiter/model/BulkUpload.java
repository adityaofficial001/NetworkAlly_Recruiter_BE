package com.networkally.recruiter.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "bulk_uploads")
public class BulkUpload {

    @Id
    private String id;

    @Indexed
    private String ownerUserId;

    private String fileName;
    private String storedPath;
    private int totalCv;
    private int successCv;
    private int failedCv;
    private LocalDate createdDate;
    private String createdBy;

    @CreatedDate
    private Instant createdAt;
}
