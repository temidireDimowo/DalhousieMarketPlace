package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.model.Message;
import com.dalhousie.dalhousie_marketplace_backend.model.Notification;
import com.dalhousie.dalhousie_marketplace_backend.model.User;
import com.dalhousie.dalhousie_marketplace_backend.repository.MessageRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.NotificationRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository; 
    
    public Message sendMessage(Long senderId, Long receiverId, String content) {
        User sender = userRepository.findById(senderId).orElseThrow(() -> new RuntimeException("Sender not found"));
        User receiver = userRepository.findById(receiverId).orElseThrow(() -> new RuntimeException("Receiver not found"));

        Message message = new Message();
        message.setSender(sender); 
        message.setReceiver(receiver); 
        message.setContent(content);
        messageRepository.save(message);

        createNotification(receiverId, "You have a new message from user " + senderId);

        return message;
    }

    
    public List<Message> getMessageHistory(Long user1Id, Long user2Id) {
        
        return messageRepository.findBySender_UserIdAndReceiver_UserId(user1Id, user2Id);
    }

    private void createNotification(Long userId, String messageContent) {
        Notification notification = new Notification();
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        notification.setUser(user);  
        notification.setMessage(messageContent);
        notificationRepository.save(notification);
    }
}
