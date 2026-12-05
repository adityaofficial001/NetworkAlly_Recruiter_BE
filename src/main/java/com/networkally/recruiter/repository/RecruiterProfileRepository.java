package com.networkally.recruiter.repository;

import com.networkally.recruiter.model.RecruiterProfile;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface RecruiterProfileRepository extends MongoRepository<RecruiterProfile, String> {

    Optional<RecruiterProfile> findByUserId(String userId);

    boolean existsByEmailIgnoreCaseAndUserIdNot(String email, String userId);
}
