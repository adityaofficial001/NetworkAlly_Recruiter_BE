package com.networkally.recruiter.repository;

import com.networkally.recruiter.model.CandidateApplication;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CandidateApplicationRepository extends MongoRepository<CandidateApplication, String> {

    List<CandidateApplication> findByOwnerUserIdOrderByUpdatedAtDesc(String ownerUserId);

    long countByOwnerUserIdAndJobId(String ownerUserId, String jobId);

    void deleteByOwnerUserIdAndCandidateId(String ownerUserId, String candidateId);
}
