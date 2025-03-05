package com.dalhousie.dalhousie_marketplace_backend;

import com.dalhousie.dalhousie_marketplace_backend.DTO.MessageRequest;
import com.dalhousie.dalhousie_marketplace_backend.controller.MessageController;
import com.dalhousie.dalhousie_marketplace_backend.model.Message;
import com.dalhousie.dalhousie_marketplace_backend.model.User;
import com.dalhousie.dalhousie_marketplace_backend.repository.MessageRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
import com.dalhousie.dalhousie_marketplace_backend.service.MessageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
public class MessageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private MessageService messageService;

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MessageController messageController;

    private User sender;
    private User receiver;

    @BeforeEach
    public void setUp() {
        sender = new User();
        sender.setUserId(1L);
        sender.setUsername("senderUser");
        sender.setEmail("sender@dal.ca");

        receiver = new User();
        receiver.setUserId(2L);
        receiver.setUsername("receiverUser");
        receiver.setEmail("receiver@dal.ca");
    }

    @Test
    public void testSendMessage() throws Exception {

        MessageRequest messageRequest = new MessageRequest();
        messageRequest.setContent("Hello, How are you?");

        Message mockMessage = new Message();
        mockMessage.setSender(sender);
        mockMessage.setReceiver(receiver);
        mockMessage.setContent("Hello, How are you?");
        mockMessage.setId(1L); 

        when(messageService.sendMessage(1L, 2L, "Hello, How are you?")).thenReturn(mockMessage);

        mockMvc.perform(post("/api/messages/send/{senderId}/{receiverId}", 1L, 2L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"content\":\"Hello, How are you?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.content").value("Hello, How are you?"))
                .andExpect(jsonPath("$.sender.username").value("senderUser"))
                .andExpect(jsonPath("$.receiver.username").value("receiverUser"));
    }

    
}
