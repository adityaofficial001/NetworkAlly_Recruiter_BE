package com.networkally.recruiter.repository;

import com.networkally.recruiter.enums.Availability;
import com.networkally.recruiter.model.Candidate;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CandidateRepository extends MongoRepository<Candidate, String> {

    List<Candidate> findByOwnerUserIdOrderByUpdatedAtDesc(String ownerUserId);

    Optional<Candidate> findByIdAndOwnerUserId(String id, String ownerUserId);

    boolean existsByOwnerUserIdAndEmailIgnoreCase(String ownerUserId, String email);

    long countByOwnerUserIdAndAvailability(String ownerUserId, Availability availability);
}
