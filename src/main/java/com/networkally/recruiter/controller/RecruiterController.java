package com.networkally.recruiter.controller;

import com.networkally.recruiter.config.GatewayHeaders;
import com.networkally.recruiter.dto.request.TeamRecruiterRequest;
import com.networkally.recruiter.dto.request.TeamRecruiterUpdateRequest;
import com.networkally.recruiter.dto.response.ApiResponse;
import com.networkally.recruiter.model.TeamRecruiter;
import com.networkally.recruiter.service.RecruiterProfileService;
import com.networkally.recruiter.service.TeamRecruiterService;
import com.networkally.recruiter.util.Text;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/recruiter")
@RequiredArgsConstructor
@Tag(name = "Recruiter", description = "Add Recruiter screen APIs")
public class RecruiterController {

    private final TeamRecruiterService recruiterService;
    private final RecruiterProfileService profileService;

    @PostMapping("/register")
    @Operation(summary = "Add a recruiter", description = "Saves first name, last name, email, and mobile number. Password is optional.")
    public ResponseEntity<ApiResponse<TeamRecruiter>> register(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @Valid @RequestBody TeamRecruiterRequest request) {
        TeamRecruiter saved = recruiterService.create(Text.requireUser(headerUserId, queryUserId), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Recruiter added", saved));
    }

    @GetMapping
    @Operation(summary = "List recruiters")
    public ResponseEntity<ApiResponse<List<TeamRecruiter>>> list(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId) {
        return ResponseEntity.ok(ApiResponse.ok(recruiterService.list(Text.requireUser(headerUserId, queryUserId))));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a recruiter")
    public ResponseEntity<ApiResponse<TeamRecruiter>> get(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(recruiterService.get(Text.requireUser(headerUserId, queryUserId), id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Edit a recruiter", description = "Updates first name, last name, email, and mobile number. Send password and confirmPassword only when changing the password.")
    public ResponseEntity<ApiResponse<TeamRecruiter>> update(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @PathVariable String id,
            @Valid @RequestBody TeamRecruiterUpdateRequest request) {
        TeamRecruiter saved = recruiterService.update(Text.requireUser(headerUserId, queryUserId), id, request);
        return ResponseEntity.ok(ApiResponse.ok("Recruiter updated", saved));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a recruiter")
    public ResponseEntity<ApiResponse<Void>> delete(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @PathVariable String id) {
        recruiterService.delete(Text.requireUser(headerUserId, queryUserId), id);
        return ResponseEntity.ok(ApiResponse.ok("Recruiter deleted", null));
    }

    @GetMapping("/info")
    @Operation(summary = "Service info")
    public ResponseEntity<ApiResponse<Map<String, String>>> info() {
        return ResponseEntity.ok(ApiResponse.ok(profileService.getInfo()));
    }
}
