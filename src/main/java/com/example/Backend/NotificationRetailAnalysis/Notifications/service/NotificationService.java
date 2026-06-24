package com.example.Backend.NotificationRetailAnalysis.Notifications.service;

import com.example.Backend.NotificationRetailAnalysis.Notifications.Repo.NotificationRepo;
import com.example.Backend.NotificationRetailAnalysis.Notifications.model.Notification;
import com.example.Backend.UserIdentity.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepo repo;

    public String sendMsg(Notification notification) {
        repo.save(notification);
        return "notification has sent successfully";
    }

    public List<Notification> getAllMsg(Integer uId) {
        List<Notification> list = repo.findByUser_Id(uId);
        if (list == null || list.isEmpty()) {
            throw new RuntimeException("no notifications found for this user");
        }
        return list;
    }

    public String markRead(Long notificationId) {
        Notification n = repo.findById(notificationId).orElse(null);
        if (n != null) {
            n.setStatus(Notification.Status.READ);
            repo.save(n);
            return "marked as read";
        }
        return "nothing found with that id";
    }

    public String markDismiss(Long notificationId) {
        Notification n = repo.findById(notificationId).orElse(null);
        if (n != null) {
            n.setStatus(Notification.Status.DISMISSED);
            repo.save(n);
            return "notification dismissed";
        }
        return "nothing found with that id";
    }

    public List<Notification> getUnread(Integer uId) {
        List<Notification> list = repo.findByUser_IdAndStatus(uId, Notification.Status.UNREAD);
        if (list == null || list.isEmpty()) {
            throw new RuntimeException("no unread notifications found for this user");
        }
        return list;
    }

    public String deleteMsg(Long notificationId) {
        repo.deleteById(notificationId);
        return "notification deleted successfully";
    }

    public int countUnread(Integer uId) {
        return repo.countByUser_IdAndStatus(uId, Notification.Status.UNREAD);
    }


    public void sendNotification(User customer, String s) {
        sendNotification(customer, s, Notification.Category.ORDER);
    }

    public void sendNotification(User customer, String message, Notification.Category category) {
        Notification notification = new Notification();
        notification.setCategory(category);
        notification.setMessage(message);
        notification.setUser(customer);
        repo.save(notification);
    }

    public boolean isOwner(Long notificationId, Integer userId) {
        Notification n = repo.findById(notificationId).orElse(null);
        if (n == null) return false;
        return n.getUser() != null && n.getUser().getId() != null && n.getUser().getId().equals(userId);
    }
}
