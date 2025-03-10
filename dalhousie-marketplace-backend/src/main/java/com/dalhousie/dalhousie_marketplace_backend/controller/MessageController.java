package com.dalhousie.dalhousie_marketplace_backend.controller;

import com.dalhousie.dalhousie_marketplace_backend.DTO.MessageRequest;
import com.dalhousie.dalhousie_marketplace_backend.model.Message;
import com.dalhousie.dalhousie_marketplace_backend.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @PostMapping("/send/{senderId}/{receiverId}")
    public ResponseEntity<Message> sendMessage(@PathVariable Long senderId,
                                            @PathVariable Long receiverId,
                                            @RequestBody MessageRequest messageRequest) {
    Message message = messageService.sendMessage(senderId, receiverId, messageRequest.getContent());
    return ResponseEntity.ok(message);
}

    @GetMapping("/history/{user1Id}/{user2Id}")
    public ResponseEntity<List<Message>> getMessageHistory(@PathVariable Long user1Id,
                                                           @PathVariable Long user2Id) {
        List<Message> messages = messageService.getMessageHistory(user1Id, user2Id);
        return ResponseEntity.ok(messages);
    }
}
