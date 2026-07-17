package com.hostel.smarthostel.repository;

import com.hostel.smarthostel.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUser_EmailOrderByCreatedAtDesc(String email);
}
