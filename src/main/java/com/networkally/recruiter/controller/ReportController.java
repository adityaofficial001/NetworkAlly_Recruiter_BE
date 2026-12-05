package com.networkally.recruiter.controller;

import com.networkally.recruiter.config.GatewayHeaders;
import com.networkally.recruiter.dto.request.ApplicationRequest;
import com.networkally.recruiter.dto.response.ApiResponse;
import com.networkally.recruiter.model.CandidateApplication;
import com.networkally.recruiter.service.ApplicationService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/recruiter")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Applicants summary used by the Report screen and dashboard")
public class ReportController {

    private final ApplicationService applicationService;

    @PostMapping("/applications")
    @Operation(summary = "Record a candidate application against a job")
    public ResponseEntity<ApiResponse<CandidateApplication>> create(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @Valid @RequestBody ApplicationRequest request) {
        CandidateApplication saved = applicationService.create(Text.requireUser(headerUserId, queryUserId), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Application saved", saved));
    }

    @GetMapping("/reports")
    @Operation(summary = "Applicants summary")
    public ResponseEntity<ApiResponse<List<CandidateApplication>>> report(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String technology,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(ApiResponse.ok(applicationService.report(
                Text.requireUser(headerUserId, queryUserId), query, technology, status, from, to)));
    }

    @GetMapping(value = "/reports/export", produces = "text/csv")
    @Operation(summary = "Download the applicants summary as CSV")
    public ResponseEntity<byte[]> export(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String technology,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        String csv = applicationService.export(
                Text.requireUser(headerUserId, queryUserId), query, technology, status, from, to);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=applicants-summary.csv")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }
}
