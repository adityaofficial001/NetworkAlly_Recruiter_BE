package com.networkally.recruiter.repository;

import com.networkally.recruiter.model.AppNotification;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface AppNotificationRepository extends MongoRepository<AppNotification, String> {

    List<AppNotification> findTop5ByOwnerUserIdOrderByCreatedAtDesc(String ownerUserId);

    List<AppNotification> findByOwnerUserIdAndReadFalse(String ownerUserId);

    Optional<AppNotification> findByIdAndOwnerUserId(String id, String ownerUserId);
}
