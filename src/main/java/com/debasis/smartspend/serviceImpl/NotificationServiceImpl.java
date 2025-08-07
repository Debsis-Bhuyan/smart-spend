package com.debasis.smartspend.serviceImpl;

import com.debasis.smartspend.dto.NotificationDTO;
import com.debasis.smartspend.entity.Notification;
import com.debasis.smartspend.entity.User;
import com.debasis.smartspend.repository.NotificationRepository;
import com.debasis.smartspend.security.auth.AuthenticationService;
import com.debasis.smartspend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final AuthenticationService userService;

    @Override
    public List<NotificationDTO> getNotificationsForCurrentUser() {
        User user = userService.getCurrentUser();
        return notificationRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public void createNotification(String message) {
        User user = userService.getCurrentUser();

        Notification notification = Notification.builder()
                .user(user)
                .message(message)
                .createdAt(LocalDateTime.now())
                .read(false)
                .build();

        notificationRepository.save(notification);
    }
    @Override
    public List<NotificationDTO> getUnreadNotificationsForCurrentUser() {
        User user = userService.getCurrentUser();
        List<Notification> unread = notificationRepository.findByUserAndReadFalseOrderByCreatedAtDesc(user);
        return unread.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    private NotificationDTO toDto(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId());
        dto.setMessage(notification.getMessage());
        dto.setCreatedAt(notification.getCreatedAt());
        dto.setRead(notification.isRead());
        return dto;
    }
}
