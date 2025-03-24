package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.DTO.ConversationDTO;
import com.dalhousie.dalhousie_marketplace_backend.model.*;
import com.dalhousie.dalhousie_marketplace_backend.repository.ListingRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.MessageRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.NotificationRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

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
    @Autowired
    private NotificationService notificationService;

    /**
     * Overloaded method for backward compatibility (Supports old method calls).
     * This is required to fix failing tests.
     */
    public Message sendMessage(Long senderId, Long listingId, String content) {
        // Find the listing
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new RuntimeException("Listing not found"));

        // Get seller as the receiver
        Long receiverId = listing.getSeller().getUserId();

        // Generate conversation ID
        String conversationId = generateConversationId(senderId, receiverId, listingId);

        // Call the new sendMessage method with all required arguments
        return sendMessage(senderId, receiverId, listingId, content, conversationId);
    }

    /**
     * Sends a message between users for a listing.
     */
    public Message sendMessage(Long senderId, Long receiverId, Long listingId, String content, String conversationId) {
        System.out.println("📩 Incoming Message Request:");
        System.out.println("➡ Sender ID: " + senderId + " (Type: " + (senderId == null ? "null" : senderId.getClass().getSimpleName()) + ")");
        System.out.println("➡ Receiver ID: " + receiverId + " (Type: " + (receiverId == null ? "null" : receiverId.getClass().getSimpleName()) + ")");
        System.out.println("➡ Listing ID: " + listingId);
        System.out.println("➡ Conversation ID: " + conversationId);
    
        if (senderId.equals(receiverId)) {
            System.out.println("🚨 ERROR: Sender and Receiver are the same!");
            throw new RuntimeException("You cannot message yourself.");
        }
    
        // Fetch sender and receiver details
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Sender not found"));
        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new RuntimeException("Receiver not found"));
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new RuntimeException("Listing not found"));
    
        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent(content);
        message.setListing(listing);
        message.setConversationId(conversationId);
        message.setTimestamp(new Date());
    
        // Save message
        messageRepository.save(message);
        System.out.println("Message saved successfully with Conversation ID: " + message.getConversationId());
    
        // Create notification for receiver
        //createNotification(receiverId, sender.getUsername() + " sent you a message: " + content);
        notifyUserAboutNewMSG(receiverId, sender.getUsername() + " sent you a message: " + content);

        return message;
    }

    /**
     * Generates a unique and standardized conversation ID.
     */
    public String generateConversationId(Long senderId, Long receiverId, Long listingId) {
        // Null check for IDs
        if (senderId == null || receiverId == null || listingId == null) {
            throw new IllegalArgumentException("Sender, receiver, and listing IDs cannot be null");
        }
        
        // Check if sender and receiver are the same
        if (senderId.equals(receiverId)) {
            System.out.println("⚠️ Warning: Sender and Receiver IDs are the same!");
            // You could throw an exception here or handle it differently if needed
        }
        
        return senderId < receiverId
                ? senderId + "_" + receiverId + "_" + listingId
                : receiverId + "_" + senderId + "_" + listingId;
    }

    /**
     * Creates a notification for a user.
     */
//    private void createNotification(Long userId, String messageContent) {
//        Notification notification = new Notification();
//        User user = userRepository.findById(userId)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        notification.setUser(user);
//        notification.setMessage(messageContent);
//        notification.setTimestamp(new Date());
//        notificationRepository.save(notification);
//        //notifyUsersAboutNewMSG(notification, userId);
//    }
    private void notifyUserAboutNewMSG(Long receiverId, String messageContent) {
        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        notificationService.sendNotification(
                receiver,
                NotificationType.MESSAGE,
                messageContent
        );
    }

    /**
     * Retrieves message history for a specific conversation.
     */
    public List<Message> getMessageHistory(String conversationId) {
        return messageRepository.findByConversationId(conversationId);
    }

    /**
     * Retrieves all conversations for a seller.
     */
    public List<ConversationDTO> getSellerConversations(Long sellerId) {
        List<String> conversationIds = messageRepository.findDistinctConversationIdsBySeller(sellerId);

        return conversationIds.stream()
                .map(conversationId -> {
                    List<Message> messages = messageRepository.findByConversationId(conversationId);
                    if (!messages.isEmpty()) {
                        Message lastMessage = messages.get(messages.size() - 1);
                        Listing listing = lastMessage.getListing();
                        
                        // Determine the other party in the conversation (not the seller)
                        User otherParty;
                        if (lastMessage.getSender().getUserId().equals(sellerId)) {
                            otherParty = lastMessage.getReceiver();
                        } else {
                            otherParty = lastMessage.getSender();
                        }
                        
                        return new ConversationDTO(
                                conversationId,
                                otherParty.getUserId(),
                                otherParty.getUsername(),
                                lastMessage.getContent(),
                                lastMessage.getTimestamp().toString(),
                                listing.getId(),
                                listing.getTitle()
                        );
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all buyer-seller conversations for a specific listing.
     */
    public List<ConversationDTO> getMessagesForListing(Long listingId, Long userId) {
        List<Message> messages = messageRepository.findByListingAndUser(listingId, userId);
        Map<String, Message> latestMessagesMap = new HashMap<>();

        for (Message msg : messages) {
            String conversationId = msg.getConversationId();
            if (!latestMessagesMap.containsKey(conversationId) ||
                    msg.getTimestamp().after(latestMessagesMap.get(conversationId).getTimestamp())) {
                latestMessagesMap.put(conversationId, msg);
            }
        }

        return latestMessagesMap.values().stream()
                .map(msg -> {
                    // Determine the other party in the conversation (not userId)
                    User otherParty;
                    if (msg.getSender().getUserId().equals(userId)) {
                        otherParty = msg.getReceiver();
                    } else {
                        otherParty = msg.getSender();
                    }
                    
                    return new ConversationDTO(
                            msg.getConversationId(),
                            otherParty.getUserId(),
                            otherParty.getUsername(),
                            msg.getContent(),
                            msg.getTimestamp().toString(),
                            msg.getListing().getId(),
                            msg.getListing().getTitle()
                    );
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Retrieves all conversations for a buyer.
     */
    public List<ConversationDTO> getBuyerConversations(Long buyerId) {
        List<String> conversationIds = messageRepository.findDistinctConversationIdsByBuyer(buyerId);
        
        return conversationIds.stream()
                .map(conversationId -> {
                    List<Message> messages = messageRepository.findByConversationId(conversationId);
                    if (!messages.isEmpty()) {
                        Message lastMessage = messages.get(messages.size() - 1);
                        Listing listing = lastMessage.getListing();
                        
                        // For a buyer, we want to show the seller info
                        User seller = listing.getSeller();
                        
                        return new ConversationDTO(
                                conversationId,
                                seller.getUserId(),
                                seller.getUsername(),
                                lastMessage.getContent(),
                                lastMessage.getTimestamp().toString(),
                                listing.getId(),
                                listing.getTitle()
                        );
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}