package com.dalhousie.dalhousie_marketplace_backend.controller;

import com.dalhousie.dalhousie_marketplace_backend.DTO.MessageRequest;
import com.dalhousie.dalhousie_marketplace_backend.model.Message;
import com.dalhousie.dalhousie_marketplace_backend.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * Handles WebSocket messages sent to "/app/sendMessage".
     * - Saves the message in the database.
     * - Broadcasts to the correct conversation topic.
     */
    @MessageMapping("/sendMessage")
    public void sendMessage(@Payload MessageRequest messageRequest) {
        try {
            if (messageRequest.getSenderId() == null || messageRequest.getReceiverId() == null || messageRequest.getListingId() == null) {
                System.err.println("Invalid message request: Missing sender, receiver, or listing ID.");
                return;
            }

            // 🔹 Generate conversation ID using senderId, receiverId, and listingId
            String conversationId = messageService.generateConversationId(
                    messageRequest.getSenderId(), 
                    messageRequest.getReceiverId(), 
                    messageRequest.getListingId()
            );

            // 🔹 Persist message in database
            Message savedMessage = messageService.sendMessage(
                    messageRequest.getSenderId(), 
                    messageRequest.getReceiverId(),
                    messageRequest.getListingId(), 
                    messageRequest.getContent(), 
                    conversationId
            );

            // 🔹 Send message to the correct WebSocket topic for **both users**
            messagingTemplate.convertAndSend("/topic/messages/" + conversationId, savedMessage);
            messagingTemplate.convertAndSend("/user/" + messageRequest.getReceiverId() + "/queue/messages", savedMessage);
            messagingTemplate.convertAndSend("/user/" + messageRequest.getSenderId() + "/queue/messages", savedMessage);

        } catch (Exception e) {
            System.err.println("Error sending message: " + e.getMessage());
        }
    }
}
