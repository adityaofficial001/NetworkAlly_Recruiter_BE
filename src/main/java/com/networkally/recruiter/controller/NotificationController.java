package com.networkally.recruiter.controller;

import com.networkally.recruiter.config.GatewayHeaders;
import com.networkally.recruiter.dto.response.ApiResponse;
import com.networkally.recruiter.model.AppNotification;
import com.networkally.recruiter.service.NotificationService;
import com.networkally.recruiter.util.Text;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/recruiter/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Recruiter dashboard notifications")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    @Operation(summary = "Latest notifications")
    public ResponseEntity<ApiResponse<List<AppNotification>>> list(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId) {
        return ResponseEntity.ok(ApiResponse.ok(notificationService.latest(Text.requireUser(headerUserId, queryUserId))));
    }

    @PostMapping("/{id}/read")
    @Operation(summary = "Mark one notification read")
    public ResponseEntity<ApiResponse<Void>> read(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId,
            @PathVariable String id) {
        notificationService.markRead(Text.requireUser(headerUserId, queryUserId), id);
        return ResponseEntity.ok(ApiResponse.ok("Notification marked as read", null));
    }

    @PostMapping("/read-all")
    @Operation(summary = "Mark every notification read")
    public ResponseEntity<ApiResponse<Void>> readAll(
            @RequestHeader(value = GatewayHeaders.USER_ID, required = false) String headerUserId,
            @RequestParam(value = "userId", required = false) String queryUserId) {
        notificationService.markAllRead(Text.requireUser(headerUserId, queryUserId));
        return ResponseEntity.ok(ApiResponse.ok("Notifications marked as read", null));
    }
}
