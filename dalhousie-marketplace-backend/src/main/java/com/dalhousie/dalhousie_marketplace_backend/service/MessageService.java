package com.dalhousie.dalhousie_marketplace_backend.service;

import com.dalhousie.dalhousie_marketplace_backend.DTO.ConversationDTO;
import com.dalhousie.dalhousie_marketplace_backend.model.*;
import com.dalhousie.dalhousie_marketplace_backend.repository.*;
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
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new RuntimeException("Listing not found"));

        Long receiverId = listing.getSeller().getUserId();
        String conversationId = generateConversationId(senderId, receiverId, listingId);

        return sendMessage(senderId, receiverId, listingId, content, conversationId);
    }

    /**
     * Sends a message between users for a listing.
     */
    public Message sendMessage(Long senderId, Long receiverId, Long listingId, String content, String conversationId) {
        if (senderId.equals(receiverId)) {
            throw new RuntimeException("You cannot message yourself.");
        }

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

        messageRepository.save(message);

        notifyUserAboutNewMSG(receiverId, sender.getUsername() + " sent you a message: " + content);

        return message;
    }

    /**
     * Generates a unique and standardized conversation ID.
     */
    public String generateConversationId(Long senderId, Long receiverId, Long listingId) {
        if (senderId == null || receiverId == null || listingId == null) {
            throw new IllegalArgumentException("Sender, receiver, and listing IDs cannot be null");
        }

        return senderId < receiverId
                ? senderId + "_" + receiverId + "_" + listingId
                : receiverId + "_" + senderId + "_" + listingId;
    }

    /**
     * Creates a notification for a user.
     */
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
                    if (messages.isEmpty()) return null;

                    Message last = messages.get(messages.size() - 1);
                    Listing listing = last.getListing();
                    User otherParty = last.getSender().getUserId().equals(sellerId)
                            ? last.getReceiver()
                            : last.getSender();

                    return new ConversationDTO(
                            conversationId,
                            otherParty.getUserId(),
                            otherParty.getUsername(),
                            last.getContent(),
                            last.getTimestamp().toString(),
                            listing.getId(),
                            listing.getTitle()
                    );
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all buyer-seller conversations for a specific listing.
     */
    public List<ConversationDTO> getMessagesForListing(Long listingId, Long userId) {
        List<Message> messages = messageRepository.findByListingAndUser(listingId, userId);
        Map<String, Message> latestMessages = new HashMap<>();

        for (Message msg : messages) {
            String cid = msg.getConversationId();
            if (!latestMessages.containsKey(cid) ||
                    msg.getTimestamp().after(latestMessages.get(cid).getTimestamp())) {
                latestMessages.put(cid, msg);
            }
        }

        return latestMessages.values().stream()
                .map(msg -> {
                    User otherParty = msg.getSender().getUserId().equals(userId)
                            ? msg.getReceiver()
                            : msg.getSender();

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
                    if (messages.isEmpty()) return null;

                    Message last = messages.get(messages.size() - 1);
                    Listing listing = last.getListing();
                    User seller = listing.getSeller();

                    return new ConversationDTO(
                            conversationId,
                            seller.getUserId(),
                            seller.getUsername(),
                            last.getContent(),
                            last.getTimestamp().toString(),
                            listing.getId(),
                            listing.getTitle()
                    );
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}
