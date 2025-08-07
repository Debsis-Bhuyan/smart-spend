package com.debasis.smartspend.service;

import com.debasis.smartspend.entity.User;

public interface AlertService {
    void sendEmailNotification(User user, String message);
    void sendPushNotification(User user, String message);
}
