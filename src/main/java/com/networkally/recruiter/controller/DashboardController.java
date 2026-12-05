package com.networkally.recruiter.controller;

import com.networkally.recruiter.config.GatewayHeaders;
import com.networkally.recruiter.dto.response.ApiResponse;
import com.networkally.recruiter.service.DashboardService;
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
@RequestMapping("/recruiter/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Recruiter home screen")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    @Operation(summary = "Dashboard cards, applicants, and latest jobs")
    public ResponseEntity<ApiResponse<Map<String, Object>>> dashboard(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId) {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.dashboard(Text.requireUser(headerUserId, queryUserId))));
    }
}
