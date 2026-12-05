package com.networkally.recruiter.controller;

import com.networkally.recruiter.config.GatewayHeaders;
import com.networkally.recruiter.dto.request.CandidateRequest;
import com.networkally.recruiter.dto.response.ApiResponse;
import com.networkally.recruiter.dto.response.PageResponse;
import com.networkally.recruiter.model.Candidate;
import com.networkally.recruiter.service.CandidateService;
import com.networkally.recruiter.util.Text;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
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
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@RestController
@RequestMapping("/recruiter/candidates")
@RequiredArgsConstructor
@Tag(name = "Candidates", description = "Recruiter candidate APIs")
public class CandidateController {

    private final CandidateService candidateService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Create a candidate")
    public ResponseEntity<ApiResponse<Candidate>> create(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @Valid @RequestBody CandidateRequest request) throws IOException {
        Candidate saved = candidateService.create(Text.requireUser(headerUserId, queryUserId), request, null, null);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Candidate saved", saved));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Create a candidate with photo and CV", description = "Send the JSON as the candidate part. Photo is JPG or PNG up to 2MB. CV is PDF, DOC, or DOCX.")
    public ResponseEntity<ApiResponse<Candidate>> createWithFiles(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @RequestPart("candidate") @Valid CandidateRequest request,
            @RequestPart(value = "photo", required = false) MultipartFile photo,
            @RequestPart(value = "cv", required = false) MultipartFile cv) throws IOException {
        Candidate saved = candidateService.create(Text.requireUser(headerUserId, queryUserId), request, photo, cv);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Candidate saved", saved));
    }

    @GetMapping
    @Operation(summary = "List candidates")
    public ResponseEntity<ApiResponse<PageResponse<Candidate>>> list(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String technology,
            @RequestParam(required = false) Double minExp,
            @RequestParam(required = false) Double maxExp,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availableFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availableTo,
            @RequestParam(required = false) String availability,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String engagement,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(candidateService.list(
                Text.requireUser(headerUserId, queryUserId),
                query, technology, minExp, maxExp, availableFrom, availableTo,
                availability, location, engagement, status, page, size)));
    }

    @GetMapping(value = "/export", produces = "text/csv")
    @Operation(summary = "Download candidates as CSV")
    public ResponseEntity<byte[]> export(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String technology,
            @RequestParam(required = false) Double minExp,
            @RequestParam(required = false) Double maxExp,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availableFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availableTo,
            @RequestParam(required = false) String availability,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String engagement,
            @RequestParam(required = false) String status) {
        String csv = candidateService.export(
                Text.requireUser(headerUserId, queryUserId),
                query, technology, minExp, maxExp, availableFrom, availableTo,
                availability, location, engagement, status);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=candidates.csv")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a candidate")
    public ResponseEntity<ApiResponse<Candidate>> get(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(candidateService.get(Text.requireUser(headerUserId, queryUserId), id)));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Update a candidate")
    public ResponseEntity<ApiResponse<Candidate>> update(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @PathVariable String id,
            @Valid @RequestBody CandidateRequest request) throws IOException {
        return ResponseEntity.ok(ApiResponse.ok("Candidate updated",
                candidateService.update(Text.requireUser(headerUserId, queryUserId), id, request, null, null)));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Update a candidate with photo and CV")
    public ResponseEntity<ApiResponse<Candidate>> updateWithFiles(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @PathVariable String id,
            @RequestPart("candidate") @Valid CandidateRequest request,
            @RequestPart(value = "photo", required = false) MultipartFile photo,
            @RequestPart(value = "cv", required = false) MultipartFile cv) throws IOException {
        return ResponseEntity.ok(ApiResponse.ok("Candidate updated",
                candidateService.update(Text.requireUser(headerUserId, queryUserId), id, request, photo, cv)));
    }

    @PostMapping(value = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a candidate photo")
    public ResponseEntity<ApiResponse<Candidate>> photo(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @PathVariable String id,
            @RequestPart("photo") MultipartFile photo) throws IOException {
        return ResponseEntity.ok(ApiResponse.ok("Photo uploaded",
                candidateService.storePhoto(Text.requireUser(headerUserId, queryUserId), id, photo)));
    }

    @PostMapping(value = "/{id}/cv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a candidate CV")
    public ResponseEntity<ApiResponse<Candidate>> cv(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @PathVariable String id,
            @RequestPart("cv") MultipartFile cv) throws IOException {
        return ResponseEntity.ok(ApiResponse.ok("CV uploaded",
                candidateService.storeCv(Text.requireUser(headerUserId, queryUserId), id, cv)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a candidate")
    public ResponseEntity<ApiResponse<Void>> delete(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @PathVariable String id) {
        candidateService.delete(Text.requireUser(headerUserId, queryUserId), id);
        return ResponseEntity.ok(ApiResponse.ok("Candidate deleted", null));
    }
}
