package com.networkally.recruiter.controller;

import com.networkally.recruiter.config.GatewayHeaders;
import com.networkally.recruiter.dto.response.ApiResponse;
import com.networkally.recruiter.service.JobService;
import com.networkally.recruiter.util.Text;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/recruiter/positions")
@RequiredArgsConstructor
@Tag(name = "Position Summary", description = "Open and closed position totals")
public class PositionSummaryController {

    private final JobService jobService;

    @GetMapping("/summary")
    @Operation(summary = "Position summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> summary(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId) {
        return ResponseEntity.ok(ApiResponse.ok(jobService.positionSummary(Text.requireUser(headerUserId, queryUserId))));
    }
}
