package com.dalhousie.dalhousie_marketplace_backend;

import com.dalhousie.dalhousie_marketplace_backend.model.Listing;
import com.dalhousie.dalhousie_marketplace_backend.model.Message;
import com.dalhousie.dalhousie_marketplace_backend.model.Notification;
import com.dalhousie.dalhousie_marketplace_backend.model.User;
import com.dalhousie.dalhousie_marketplace_backend.repository.ListingRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.MessageRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.NotificationRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
import com.dalhousie.dalhousie_marketplace_backend.service.MessageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

public class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ListingRepository listingRepository;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private MessageService messageService;

    private User sender;
    private User receiver;
    private Listing mockListing;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);

        sender = new User();
        sender.setUserId(91L);
        sender.setUsername("sender");

        receiver = new User();
        receiver.setUserId(105L);
        receiver.setUsername("receiver");

        mockListing = new Listing();
        mockListing.setId(1L);
        mockListing.setSeller(receiver); 

        when(userRepository.findById(91L)).thenReturn(Optional.of(sender));
        when(userRepository.findById(105L)).thenReturn(Optional.of(receiver));
        when(listingRepository.findById(1L)).thenReturn(Optional.of(mockListing));
    }

    @Test
    public void testSendMessage_Success() {
        Long senderId = 91L;
        Long listingId = 1L;
        String content = "Hello, this is a test message.";

        Message mockMessage = new Message();
        mockMessage.setContent(content);
        mockMessage.setSender(sender);
        mockMessage.setReceiver(receiver);
        mockMessage.setListing(mockListing);

        when(messageRepository.save(any(Message.class))).thenReturn(mockMessage);
      
        Message result = messageService.sendMessage(senderId, listingId, content);

        assertNotNull(result);
        assertEquals(content, result.getContent());
        assertEquals(sender, result.getSender());
        assertEquals(receiver, result.getReceiver());
        assertEquals(mockListing, result.getListing());

        verify(messageRepository, times(1)).save(any(Message.class));
        verify(notificationRepository, times(1)).save(any(Notification.class));
        verify(messagingTemplate, times(1)).convertAndSend(eq("/topic/messages"), any(Message.class));
    }

    @Test
    public void testSendMessage_UserNotFound() {
        Long invalidSenderId = 999L;
        Long listingId = 1L;
        String content = "Test message.";

        when(userRepository.findById(invalidSenderId)).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            messageService.sendMessage(invalidSenderId, listingId, content);
        });

        assertEquals("Sender not found", exception.getMessage());

        verify(messageRepository, never()).save(any(Message.class));
        verify(notificationRepository, never()).save(any(Notification.class));
    }

    @Test
    public void testSendMessage_ListingNotFound() {
        Long senderId = 91L;
        Long invalidListingId = 999L;
        String content = "Hello, is this available?";

        when(listingRepository.findById(invalidListingId)).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            messageService.sendMessage(senderId, invalidListingId, content);
        });

        assertEquals("Listing not found", exception.getMessage());

        verify(messageRepository, never()).save(any(Message.class));
        verify(notificationRepository, never()).save(any(Notification.class));
    }

    @Test
    public void testSendMessage_CannotMessageYourself() {
        Long senderId = 91L;
        Long listingId = 1L;
        String content = "Hey, I am testing messaging myself.";

        mockListing.setSeller(sender);

        when(listingRepository.findById(listingId)).thenReturn(Optional.of(mockListing));

        Exception exception = assertThrows(RuntimeException.class, () -> {
            messageService.sendMessage(senderId, listingId, content);
        });

        assertEquals("You cannot message yourself.", exception.getMessage());

        verify(messageRepository, never()).save(any(Message.class));
        verify(notificationRepository, never()).save(any(Notification.class));
    }
}
