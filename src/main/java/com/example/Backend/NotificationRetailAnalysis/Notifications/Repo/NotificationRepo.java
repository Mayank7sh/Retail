package com.example.Backend.NotificationRetailAnalysis.Notifications.Repo;

import com.example.Backend.NotificationRetailAnalysis.Notifications.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepo extends JpaRepository<Notification, Long> {
    List<Notification> findByUser_Id(Integer userId);
    List<Notification> findByUser_IdAndStatus(Integer userId, Notification.Status status);
    int countByUser_IdAndStatus(Integer userId, Notification.Status status);
}
