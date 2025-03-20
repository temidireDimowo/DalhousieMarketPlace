// package com.dalhousie.dalhousie_marketplace_backend.repository;

// import com.dalhousie.dalhousie_marketplace_backend.model.Listing;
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

// import java.util.Collections;
// import java.util.List;

// import static org.junit.jupiter.api.Assertions.*;
// import static org.mockito.Mockito.*;

// @ExtendWith(MockitoExtension.class) 
// public class MessageRepositoryTest {

//     @Mock
//     private MessageRepository messageRepository;

//     @Mock
//     private UserRepository userRepository;

//     @InjectMocks
//     private MessageService messageService; 

//     private User sender;
//     private User receiver;
//     private Listing listing;

//     @BeforeEach
//     public void setUp() {
//         MockitoAnnotations.openMocks(this);

//         sender = new User();
//         sender.setUserId(91L);
//         sender.setbannerId("banner123");
//         sender.setEmail("sender@example.com");
//         sender.setusername("senderUser");
//         sender.setPasswordHash("Password");

//         receiver = new User();
//         receiver.setUserId(105L);
//         receiver.setbannerId("banner456");
//         receiver.setEmail("receiver@example.com");
//         receiver.setusername("receiverUser");
//         receiver.setPasswordHash("Password");
// //         sender = new User();
//         sender.setUserId(91L);
//         sender.setbannerId("banner123");
//         sender.setEmail("sender@example.com");
//         sender.setUsername("senderUser");
//         sender.setPasswordHash("Password");

//         receiver = new User();
//         receiver.setUserId(105L);
//         receiver.setbannerId("banner456");
//         receiver.setEmail("receiver@example.com");
//         receiver.setUsername("receiverUser");
//         receiver.setPasswordHash("Password");


//         listing = new Listing();  
//         listing.setId(202L);
//         listing.setTitle("Test Listing");
//         listing.setSeller(receiver); 
        
//     }

//     @Test
//     public void testFindBySenderAndReceiverAndListing() {
        
//         when(messageRepository.findBySenderAndReceiverAndListing(sender, receiver, listing))
//                 .thenReturn(Collections.emptyList());
    
        
//         List<Message> messages = messageRepository.findBySenderAndReceiverAndListing(sender, receiver, listing);
    
//         assertTrue(messages.isEmpty(), "The message list should be empty when no messages exist between the sender and receiver for a listing.");
//         verify(messageRepository, times(1)).findBySenderAndReceiverAndListing(sender, receiver, listing);
//     }
// }
