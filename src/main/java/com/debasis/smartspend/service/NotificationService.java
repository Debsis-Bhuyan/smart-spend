package com.debasis.smartspend.service;

import com.debasis.smartspend.dto.NotificationDTO;

import java.util.List;

public interface NotificationService {
    List<NotificationDTO> getNotificationsForCurrentUser();
    void createNotification(String message);
    List<NotificationDTO> getUnreadNotificationsForCurrentUser();
    void markAsRead(Long notificationId);

}
