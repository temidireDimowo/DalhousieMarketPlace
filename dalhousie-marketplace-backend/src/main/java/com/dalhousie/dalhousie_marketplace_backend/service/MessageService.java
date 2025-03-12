package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.model.Listing;
import com.dalhousie.dalhousie_marketplace_backend.model.Message;
import com.dalhousie.dalhousie_marketplace_backend.model.Notification;
import com.dalhousie.dalhousie_marketplace_backend.model.User;
import com.dalhousie.dalhousie_marketplace_backend.repository.ListingRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.MessageRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.NotificationRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private ListingRepository listingRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository; 

    @Autowired
    private SimpMessagingTemplate messagingTemplate; 
    
    public Message sendMessage(Long senderId, Long listingId, String content) {
        User sender = userRepository.findById(senderId).orElseThrow(() -> new RuntimeException("Sender not found"));
        Listing listing = listingRepository.findById(listingId).orElseThrow(() -> new RuntimeException("Listing not found"));
        User receiver = listing.getSeller();

        if (receiver == null) {
            throw new RuntimeException("Seller not found for this listing");
        }

        if (sender.getUserId().equals(receiver.getUserId())) {
            throw new RuntimeException("You cannot message yourself.");
        }

        Message message = new Message();
        message.setSender(sender); 
        message.setReceiver(receiver); 
        message.setContent(content);
        message.setListing(listing);
        messageRepository.save(message);
        
        messagingTemplate.convertAndSend("/topic/messages", message);
        createNotification(receiver.getUserId(), "New message on your listing:" + listing.getTitle());

        return message;    
    }

    
    public List<Message> getMessageHistory(Long senderId, Long receiverId, Long listingId) {
    User sender = userRepository.findById(senderId)
            .orElseThrow(() -> new RuntimeException("Sender not found"));

    User receiver = userRepository.findById(receiverId)
            .orElseThrow(() -> new RuntimeException("Receiver not found"));

    Listing listing = listingRepository.findById(listingId)
            .orElseThrow(() -> new RuntimeException("Listing not found"));

    return messageRepository.findBySenderAndReceiverAndListing(sender, receiver, listing);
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
