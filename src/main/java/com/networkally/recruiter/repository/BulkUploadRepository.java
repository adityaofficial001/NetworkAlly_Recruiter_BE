package com.networkally.recruiter.repository;

import com.networkally.recruiter.model.BulkUpload;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface BulkUploadRepository extends MongoRepository<BulkUpload, String> {

    List<BulkUpload> findByOwnerUserIdOrderByCreatedAtDesc(String ownerUserId);
}
