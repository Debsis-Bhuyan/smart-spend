package com.debasis.smartspend.serviceImpl;

import com.debasis.smartspend.entity.User;
import com.debasis.smartspend.service.AlertService;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AlertServiceImpl implements AlertService {
    private final JavaMailSender mailSender;

    @Override
    public void sendEmailNotification(User user, String message) {
        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            return;
        }

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(user.getEmail());
        mail.setSubject("SmartSpend Alert 🚨");
        mail.setText(message);
        mail.setFrom("your_email@gmail.com"); // Must match spring.mail.username

        mailSender.send(mail);
    }

    @Override
    public void sendPushNotification(User user, String message) {
        // TODO: Integrate FCM or other service
    }
    public void sendPushNotification(String token, String title, String body) throws FirebaseMessagingException {
        Message message = Message.builder()
                .setToken(token)
                .setNotification(Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build())
                .build();

        String response = FirebaseMessaging.getInstance().send(message);
        System.out.println("Push notification sent: " + response);
    }

}
