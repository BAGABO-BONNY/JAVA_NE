package com.spring.JavaT.notification;

import com.spring.JavaT.common.ApiResponse;
import com.spring.JavaT.common.ResponseBuilder;
import com.spring.JavaT.notification.dto.NotificationDto;
import com.spring.JavaT.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "In-app bill and payment notifications")
@SecurityRequirement(name = "bearerAuth")
public class NotificationMessageController {

    private final NotificationMessageService notificationService;

    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Get my notifications — CUSTOMER")
    public ResponseEntity<ApiResponse<List<NotificationDto>>> myNotifications(HttpServletRequest request) {
        return ResponseBuilder.ok(
                notificationService.getMyNotifications(SecurityUtils.currentUserEmail()),
                "Notifications retrieved", request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @Operation(summary = "List all notifications — ADMIN/FINANCE")
    public ResponseEntity<ApiResponse<List<NotificationDto>>> list(HttpServletRequest request) {
        return ResponseBuilder.ok(notificationService.getAll(), "Notifications retrieved", request);
    }

    @PatchMapping("/{id}/read")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Mark notification as read")
    public ResponseEntity<ApiResponse<NotificationDto>> markRead(
            @PathVariable Long id, HttpServletRequest request) {
        return ResponseBuilder.ok(
                notificationService.markAsRead(id, SecurityUtils.currentUserEmail()),
                "Notification marked as read", request);
    }
}
