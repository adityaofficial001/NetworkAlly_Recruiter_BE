package com.networkally.recruiter.controller;

import com.networkally.recruiter.config.GatewayHeaders;
import com.networkally.recruiter.dto.request.JobRequest;
import com.networkally.recruiter.dto.response.ApiResponse;
import com.networkally.recruiter.model.RecruiterJob;
import com.networkally.recruiter.service.JobService;
import com.networkally.recruiter.util.Text;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/recruiter/jobs")
@RequiredArgsConstructor
@Tag(name = "Jobs", description = "Recruiter job APIs")
public class JobController {

    private final JobService jobService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Create a job")
    public ResponseEntity<ApiResponse<RecruiterJob>> create(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @Valid @RequestBody JobRequest request) throws IOException {
        RecruiterJob saved = jobService.create(Text.requireUser(headerUserId, queryUserId), request, null);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Job submitted", saved));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Create a job with JD file", description = "Same fields as Create a job. Send the JSON as the job part and the PDF, DOC, or DOCX (up to 10MB) as the document part.")
    public ResponseEntity<ApiResponse<RecruiterJob>> createWithDocument(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @RequestPart("job") @Valid JobRequest request,
            @RequestPart(value = "document", required = false) MultipartFile document) throws IOException {
        RecruiterJob saved = jobService.create(Text.requireUser(headerUserId, queryUserId), request, document);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Job submitted", saved));
    }

    @GetMapping
    @Operation(summary = "List jobs")
    public ResponseEntity<ApiResponse<List<RecruiterJob>>> list(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String location,
            @RequestParam(defaultValue = "false") boolean mine) {
        return ResponseEntity.ok(ApiResponse.ok(jobService.list(
                Text.requireUser(headerUserId, queryUserId), query, priority, location, mine)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a job")
    public ResponseEntity<ApiResponse<RecruiterJob>> get(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(jobService.get(Text.requireUser(headerUserId, queryUserId), id)));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Update a job")
    public ResponseEntity<ApiResponse<RecruiterJob>> update(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @PathVariable String id,
            @Valid @RequestBody JobRequest request) throws IOException {
        return ResponseEntity.ok(ApiResponse.ok("Job updated",
                jobService.update(Text.requireUser(headerUserId, queryUserId), id, request, null)));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Update a job with JD file")
    public ResponseEntity<ApiResponse<RecruiterJob>> updateWithDocument(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @PathVariable String id,
            @RequestPart("job") @Valid JobRequest request,
            @RequestPart(value = "document", required = false) MultipartFile document) throws IOException {
        return ResponseEntity.ok(ApiResponse.ok("Job updated",
                jobService.update(Text.requireUser(headerUserId, queryUserId), id, request, document)));
    }

    @PostMapping(value = "/{id}/document", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a job description document")
    public ResponseEntity<ApiResponse<RecruiterJob>> document(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @PathVariable String id,
            @RequestPart("document") MultipartFile document) throws IOException {
        return ResponseEntity.ok(ApiResponse.ok("Job document uploaded",
                jobService.storeDocument(Text.requireUser(headerUserId, queryUserId), id, document)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a job")
    public ResponseEntity<ApiResponse<Void>> delete(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @PathVariable String id) {
        jobService.delete(Text.requireUser(headerUserId, queryUserId), id);
        return ResponseEntity.ok(ApiResponse.ok("Job deleted", null));
    }
}
