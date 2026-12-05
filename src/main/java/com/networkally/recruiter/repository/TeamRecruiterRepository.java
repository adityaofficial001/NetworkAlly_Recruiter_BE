package com.networkally.recruiter.repository;

import com.networkally.recruiter.model.TeamRecruiter;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface TeamRecruiterRepository extends MongoRepository<TeamRecruiter, String> {

    List<TeamRecruiter> findByOwnerUserIdOrderByCreatedAtDesc(String ownerUserId);

    Optional<TeamRecruiter> findByIdAndOwnerUserId(String id, String ownerUserId);

    boolean existsByOwnerUserIdAndEmailIgnoreCase(String ownerUserId, String email);

    boolean existsByOwnerUserIdAndEmailIgnoreCaseAndIdNot(String ownerUserId, String email, String id);
}
