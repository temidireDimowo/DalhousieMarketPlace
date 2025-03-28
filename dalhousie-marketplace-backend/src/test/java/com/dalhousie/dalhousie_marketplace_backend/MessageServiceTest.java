// package com.dalhousie.dalhousie_marketplace_backend;

// import com.dalhousie.dalhousie_marketplace_backend.DTO.ConversationDTO;
// import com.dalhousie.dalhousie_marketplace_backend.model.*;
// import com.dalhousie.dalhousie_marketplace_backend.repository.ListingRepository;
// import com.dalhousie.dalhousie_marketplace_backend.repository.MessageRepository;
// import com.dalhousie.dalhousie_marketplace_backend.repository.NotificationRepository;
// import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
// import com.dalhousie.dalhousie_marketplace_backend.service.MessageService;
// import com.dalhousie.dalhousie_marketplace_backend.service.NotificationService;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.MockitoAnnotations;
// import org.springframework.messaging.simp.SimpMessagingTemplate;

// import java.util.*;

// import static org.junit.jupiter.api.Assertions.*;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.Mockito.*;

// public class MessageServiceTest {

//     @Mock
//     private MessageRepository messageRepository;

//     @Mock
//     private NotificationRepository notificationRepository;

//     @Mock
//     private UserRepository userRepository;

//     @Mock
//     private ListingRepository listingRepository;

//     @Mock
//     private SimpMessagingTemplate messagingTemplate;

//     @Mock
//     private NotificationService notificationService;


//     @InjectMocks
//     private MessageService messageService;

//     private User sender;
//     private User receiver;
//     private Listing mockListing;

//     @BeforeEach
//     public void setUp() {
//         MockitoAnnotations.openMocks(this);

//         sender = new User();
//         sender.setUserId(91L);
//         sender.setusername("sender");

//         receiver = new User();
//         receiver.setUserId(105L);
//         receiver.setusername("receiver");

//         mockListing = new Listing();
//         mockListing.setId(1L);
//         mockListing.setSeller(receiver); 

//         when(userRepository.findById(91L)).thenReturn(Optional.of(sender));
//         when(userRepository.findById(105L)).thenReturn(Optional.of(receiver));
//         when(listingRepository.findById(1L)).thenReturn(Optional.of(mockListing));
//     }

//     @Test
//     public void testSendMessage_Success() {
//         Long senderId = 91L;
//         Long listingId = 1L;
//         String content = "Hello, this is a test message.";
//         String conversationId = "91_105_1";

//         Message mockMessage = new Message();
//         mockMessage.setContent(content);
//         mockMessage.setSender(sender);
//         mockMessage.setReceiver(receiver);
//         mockMessage.setListing(mockListing);
//         mockMessage.setConversationId(conversationId);

//         when(messageRepository.save(any(Message.class))).thenReturn(mockMessage);
      
//         Message result = messageService.sendMessage(senderId, listingId, content);

//         assertNotNull(result);
//         assertEquals(content, result.getContent());
//         assertEquals(sender, result.getSender());
//         assertEquals(receiver, result.getReceiver());
//         assertEquals(mockListing, result.getListing());
//         assertEquals(conversationId, result.getConversationId());

//         verify(messageRepository, times(1)).save(any(Message.class));
//         verify(notificationService, times(1)).sendNotification(
//                 eq(receiver),
//                 eq(NotificationType.MESSAGE),
//                 contains("Hello, this is a test message.")
//         );

//     }

//     @Test
//     public void testSendMessage_ReceiverNotFound() {
//         Long senderId = 91L;
//         Long listingId = 1L;
//         String content = "Hello, is this available?";

//         when(userRepository.findById(105L)).thenReturn(Optional.empty());

//         Exception exception = assertThrows(RuntimeException.class, () -> {
//             messageService.sendMessage(senderId, listingId, content);
//         });

//         assertEquals("Receiver not found", exception.getMessage());

//         verify(messageRepository, never()).save(any(Message.class));
//         verify(notificationRepository, never()).save(any(Notification.class));
//     }

//     @Test
//     public void testSendMessage_ListingNotFound() {
//         Long senderId = 91L;
//         Long invalidListingId = 999L;
//         String content = "Hello, is this available?";

//         when(listingRepository.findById(invalidListingId)).thenReturn(Optional.empty());

//         Exception exception = assertThrows(RuntimeException.class, () -> {
//             messageService.sendMessage(senderId, invalidListingId, content);
//         });

//         assertEquals("Listing not found", exception.getMessage());

//         verify(messageRepository, never()).save(any(Message.class));
//     }

//     @Test
//     public void testGenerateConversationId() {
//         String conversationId = messageService.generateConversationId(91L, 105L, 1L);
//         assertEquals("91_105_1", conversationId);
//     }

//     @Test
//     public void testGetMessageHistory() {
//         String conversationId = "91_105_1";
//         Message message1 = new Message();
//         message1.setConversationId(conversationId);
//         message1.setContent("Message 1");

//         Message message2 = new Message();
//         message2.setConversationId(conversationId);
//         message2.setContent("Message 2");

//         when(messageRepository.findByConversationId(conversationId)).thenReturn(Arrays.asList(message1, message2));

//         List<Message> messages = messageService.getMessageHistory(conversationId);
//         assertEquals(2, messages.size());
//         assertEquals("Message 1", messages.get(0).getContent());
//         assertEquals("Message 2", messages.get(1).getContent());
//     }

//     @Test
//     public void testGetSellerConversations() {
//         String conversationId = "91_105_1";
//         Message lastMessage = new Message();
//         lastMessage.setConversationId(conversationId);
//         lastMessage.setSender(sender);
//         lastMessage.setReceiver(receiver);
//         lastMessage.setContent("Last message");
//         lastMessage.setTimestamp(new Date());
//         lastMessage.setListing(mockListing);

//         when(messageRepository.findDistinctConversationIdsBySeller(105L)).thenReturn(Collections.singletonList(conversationId));
//         when(messageRepository.findByConversationId(conversationId)).thenReturn(Collections.singletonList(lastMessage));

//         List<ConversationDTO> conversations = messageService.getSellerConversations(105L);
//         assertEquals(1, conversations.size());
//         assertEquals("Last message", conversations.get(0).getLastMessage());
//     }

//     @Test
//     public void testGetBuyerConversations() {
//         String conversationId = "91_105_1";
//         Message lastMessage = new Message();
//         lastMessage.setConversationId(conversationId);
//         lastMessage.setSender(sender);
//         lastMessage.setReceiver(receiver);
//         lastMessage.setContent("Buyer message");
//         lastMessage.setTimestamp(new Date());
//         lastMessage.setListing(mockListing);

//         when(messageRepository.findDistinctConversationIdsByBuyer(91L)).thenReturn(Collections.singletonList(conversationId));
//         when(messageRepository.findByConversationId(conversationId)).thenReturn(Collections.singletonList(lastMessage));

//         List<ConversationDTO> conversations = messageService.getBuyerConversations(91L);
//         assertEquals(1, conversations.size());
//         assertEquals("Buyer message", conversations.get(0).getLastMessage());
//     }
// }
