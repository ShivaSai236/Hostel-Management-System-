package com.hostel.smarthostel.service;

import com.hostel.smarthostel.dto.NotificationResponse;
import com.hostel.smarthostel.entity.Notification;
import com.hostel.smarthostel.entity.User;
import com.hostel.smarthostel.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public void notify(User user, String message, Notification.NotificationType type) {
        Notification notification = Notification.builder()
                .user(user)
                .message(message)
                .type(type)
                .build();
        notificationRepository.save(notification);
    }

    public List<NotificationResponse> getForUser(String email) {
        return notificationRepository.findByUser_EmailOrderByCreatedAtDesc(email).stream()
                .map(n -> NotificationResponse.builder()
                        .id(n.getId())
                        .message(n.getMessage())
                        .type(n.getType())
                        .isRead(n.isRead())
                        .createdAt(n.getCreatedAt())
                        .build())
                .toList();
    }
}
