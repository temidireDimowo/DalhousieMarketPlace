// package com.dalhousie.dalhousie_marketplace_backend.controller;

// import com.dalhousie.dalhousie_marketplace_backend.DTO.MessageRequest;
// import com.dalhousie.dalhousie_marketplace_backend.model.Message;
// import com.dalhousie.dalhousie_marketplace_backend.model.User;
// import com.dalhousie.dalhousie_marketplace_backend.service.MessageService;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.MockitoAnnotations;
// import org.mockito.junit.jupiter.MockitoExtension;
// import org.springframework.http.MediaType;
// import org.springframework.test.web.servlet.MockMvc;
// import org.springframework.test.web.servlet.setup.MockMvcBuilders;

// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.Mockito.when;
// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// @ExtendWith(MockitoExtension.class) // Enables Mockito support
// public class MessageControllerTest {

//     private MockMvc mockMvc;

//     @Mock
//     private MessageService messageService;

//     @InjectMocks
//     private MessageController messageController;

//     private User sender;
//     private User receiver;

//     @BeforeEach
//     public void setUp() {
//         MockitoAnnotations.openMocks(this);
//         mockMvc = MockMvcBuilders.standaloneSetup(messageController).build();

//         sender = new User();
//         sender.setUserId(1L);
//         sender.setUsername("senderUser");
//         sender.setEmail("sender@dal.ca");

//         receiver = new User();
//         receiver.setUserId(2L);
//         receiver.setUsername("receiverUser");
//         receiver.setEmail("receiver@dal.ca");
//     }

//     @Test
//     public void testSendMessage() throws Exception {
//         MessageRequest messageRequest = new MessageRequest();
//         messageRequest.setContent("Hello, How are you?");

//         Message mockMessage = new Message();
//         mockMessage.setId(1L);
//         mockMessage.setSender(sender);
//         mockMessage.setReceiver(receiver);
//         mockMessage.setContent("Hello, How are you?");

//         when(messageService.sendMessage(any(Long.class), any(Long.class), any(String.class)))
//                 .thenReturn(mockMessage);

//         mockMvc.perform(post("/api/messages/send/{senderId}/{receiverId}", 1L, 2L)
//                 .contentType(MediaType.APPLICATION_JSON)
//                 .content("{\"content\":\"Hello, How are you?\"}"))
//                 .andExpect(status().isOk())
//                 .andExpect(jsonPath("$.id").value(1L))
//                 .andExpect(jsonPath("$.content").value("Hello, How are you?"))
//                 .andExpect(jsonPath("$.sender.username").value("senderUser"))
//                 .andExpect(jsonPath("$.receiver.username").value("receiverUser"));
//     }
// }
