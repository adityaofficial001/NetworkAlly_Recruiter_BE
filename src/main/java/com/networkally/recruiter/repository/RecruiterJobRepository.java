package com.networkally.recruiter.repository;

import com.networkally.recruiter.enums.JobStatus;
import com.networkally.recruiter.model.RecruiterJob;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface RecruiterJobRepository extends MongoRepository<RecruiterJob, String> {

    List<RecruiterJob> findByOwnerUserIdOrderByCreatedAtDesc(String ownerUserId);

    Optional<RecruiterJob> findByIdAndOwnerUserId(String id, String ownerUserId);

    long countByOwnerUserIdAndStatus(String ownerUserId, JobStatus status);
}
