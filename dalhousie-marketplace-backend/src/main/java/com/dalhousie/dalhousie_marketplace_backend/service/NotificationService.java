package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.model.Notification;
import com.dalhousie.dalhousie_marketplace_backend.model.NotificationType;
import com.dalhousie.dalhousie_marketplace_backend.model.User;
import com.dalhousie.dalhousie_marketplace_backend.model.UserPreferences;
import com.dalhousie.dalhousie_marketplace_backend.repository.NotificationRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserPreferencesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;
    @Autowired
    private UserPreferencesRepository userPreferencesRepository;
    @Autowired
    private SimpMessagingTemplate messagingTemplate; // For WebSockets

    public void sendNotification(User user, NotificationType type, String content) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setMessage(content);
        notification.setReadStatus(false);
        notification.setTimestamp(new Date());
        notificationRepository.save(notification);

        // Send real-time notification via WebSocket
        messagingTemplate.convertAndSend(
                "/queue/notifications/" + user.getUserId(),
                notification // send full notification object instead of just message
        );

    }

    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationRepository.findByUser_UserIdAndReadStatusFalse(userId);
    }

    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (notification != null) {
            notification.setReadStatus(true);
            notificationRepository.save(notification);
        }
    }

    public List<Notification> getNotificationsForUser(Long userId) {
        //return notificationRepository.findByUser_UserId(userId);
        UserPreferences preferences = userPreferencesRepository.findByUser_UserId(userId);


        List<Notification> notifications = getUnreadNotifications(userId);

        return notifications.stream()
                .filter(notif -> {
                    if (notif.getType() == null) {
                        return false; // skip if type is missing/null
                    }
                    switch (notif.getType()) {
                        case MESSAGE:
                            return preferences.isReceiveMessages();
                        case ITEM:
                            return preferences.isReceiveItems();
                        case BID:
                            return preferences.isReceiveBids();
                        default:
                            return false;
                    }
                })
                .collect(Collectors.toList());
    }

    public void markNotificationAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setReadStatus(true); 
        notificationRepository.save(notification);
    }
}
