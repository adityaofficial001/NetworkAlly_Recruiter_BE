package com.networkally.recruiter.controller;

import com.networkally.recruiter.config.GatewayHeaders;
import com.networkally.recruiter.dto.response.ApiResponse;
import com.networkally.recruiter.model.BulkUpload;
import com.networkally.recruiter.service.BulkUploadService;
import com.networkally.recruiter.util.Text;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/recruiter/bulk-uploads")
@RequiredArgsConstructor
@Tag(name = "Bulk Upload", description = "Bulk candidate CV zip summary")
public class BulkUploadController {

    private final BulkUploadService bulkUploadService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a zip of candidate CVs")
    public ResponseEntity<ApiResponse<BulkUpload>> upload(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @RequestPart(value = "zip", required = false) MultipartFile zip) throws IOException {
        MultipartFile upload = file != null && !file.isEmpty() ? file : zip;
        if (upload == null || upload.isEmpty()) {
            throw new IllegalArgumentException("Upload a ZIP file");
        }
        BulkUpload saved = bulkUploadService.upload(Text.requireUser(headerUserId, queryUserId), upload);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Archive added to the summary", saved));
    }

    @GetMapping
    @Operation(summary = "List bulk uploads")
    public ResponseEntity<ApiResponse<List<BulkUpload>>> list(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(ApiResponse.ok(bulkUploadService.list(Text.requireUser(headerUserId, queryUserId), from, to)));
    }
}
