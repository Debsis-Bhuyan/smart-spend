package com.debasis.smartspend.controller;

import com.debasis.smartspend.dto.ApiResponse;
import com.debasis.smartspend.dto.NotificationDTO;
import com.debasis.smartspend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationDTO>>> getAllNotifications() {
        List<NotificationDTO> notifications = notificationService.getNotificationsForCurrentUser();
        ApiResponse<List<NotificationDTO>> response = ApiResponse.<List<NotificationDTO>>builder()
                .success(true)
                .message("Notifications retrieved successfully")
                .data(notifications)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/unread")
    public ResponseEntity<ApiResponse<List<NotificationDTO>>> getUnreadNotifications() {
        List<NotificationDTO> notifications = notificationService.getUnreadNotificationsForCurrentUser();
        ApiResponse<List<NotificationDTO>> response = ApiResponse.<List<NotificationDTO>>builder()
                .success(true)
                .message("Unread notifications retrieved successfully")
                .data(notifications)
                .build();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/mark-read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(true)
                .message("Notification marked as read successfully")
                .build();
        return ResponseEntity.ok(response);
    }
}
