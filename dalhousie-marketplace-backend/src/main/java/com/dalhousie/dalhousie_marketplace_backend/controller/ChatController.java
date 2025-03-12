package com.dalhousie.dalhousie_marketplace_backend.controller;

import com.dalhousie.dalhousie_marketplace_backend.DTO.MessageRequest;
import com.dalhousie.dalhousie_marketplace_backend.model.Message;
import com.dalhousie.dalhousie_marketplace_backend.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private MessageService messageService;

    @MessageMapping("/sendMessage")  
    @SendTo("/topic/messages")  
    public Message sendMessage(@RequestBody MessageRequest messageRequest) {
        return messageService.sendMessage(messageRequest.getSenderId(), messageRequest.getListingId(), messageRequest.getContent());
    }
}
