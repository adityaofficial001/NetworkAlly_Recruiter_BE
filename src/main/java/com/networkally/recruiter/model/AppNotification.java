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

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "recruiter_notifications")
public class AppNotification {

    @Id
    private String id;

    @Indexed
    private String ownerUserId;

    private String message;

    @Builder.Default
    private boolean read = false;

    @CreatedDate
    private Instant createdAt;
}
