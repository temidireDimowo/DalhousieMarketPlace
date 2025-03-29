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

import java.util.*;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserPreferencesRepository userPreferencesRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public void sendNotification(User user, NotificationType type, String content) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setMessage(content);
        notification.setReadStatus(false);
        notification.setTimestamp(new Date());

        notificationRepository.save(notification);

        messagingTemplate.convertAndSend(
                "/queue/notifications/" + user.getUserId(),
                notification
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
        UserPreferences preferences = userPreferencesRepository.findByUser_UserId(userId);

        if (preferences == null) {
            preferences = new UserPreferences();
            preferences.setReceiveMessages(true);
            preferences.setReceiveItems(true);
            preferences.setReceiveBids(true);
            preferences.setKeywords(new ArrayList<>());
        }

        boolean receiveMessages = preferences.isReceiveMessages();
        boolean receiveItems = preferences.isReceiveItems();
        boolean receiveBids = preferences.isReceiveBids();
        List<String> keywords = preferences.getKeywords();

        List<Notification> notifications = getUnreadNotifications(userId);

        return notifications.stream()
                .filter(notif -> {
                    if (notif.getType() == null) return false;

                    switch (notif.getType()) {
                        case MESSAGE:
                            return receiveMessages;

                        case ITEM:
                            if (!receiveItems) return false;
                            String message = notif.getMessage();
                            if (keywords == null || keywords.isEmpty()) return true;
                            if (message == null) return false;

                            return keywords.stream()
                                    .anyMatch(keyword -> message.toLowerCase().contains(keyword.toLowerCase()));

                        case BID:
                            return receiveBids;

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
