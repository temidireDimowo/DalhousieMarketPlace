package com.dalhousie.dalhousie_marketplace_backend;

import com.dalhousie.dalhousie_marketplace_backend.model.Message;
import com.dalhousie.dalhousie_marketplace_backend.model.Notification;
import com.dalhousie.dalhousie_marketplace_backend.model.User;
import com.dalhousie.dalhousie_marketplace_backend.repository.MessageRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.NotificationRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
import com.dalhousie.dalhousie_marketplace_backend.service.MessageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MessageService messageService;

    private User sender;
    private User receiver;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);

        sender = new User();
        sender.setUserId(91L);
        sender.setUsername("sender");

        receiver = new User();
        receiver.setUserId(105L);
        receiver.setUsername("receiver");

        when(userRepository.findById(91L)).thenReturn(java.util.Optional.of(sender));
        when(userRepository.findById(105L)).thenReturn(java.util.Optional.of(receiver));
    }

    @Test
    public void testSendMessage() {
        Long senderId = 91L;
        Long receiverId = 105L;
        String content = "Hello, this is a test message.";

        Message mockMessage = new Message();
        mockMessage.setContent(content);

        when(messageRepository.save(any(Message.class))).thenReturn(mockMessage);
        Message result = messageService.sendMessage(senderId, receiverId, content);

        assertNotNull(result);
        assertEquals(content, result.getContent());

        verify(messageRepository, times(1)).save(any(Message.class));
        verify(notificationRepository, times(1)).save(any(Notification.class));
    }

    @Test
    public void testSendMessage_UserNotFound() {
        Long invalidSenderId = 999L;
        Long receiverId = 105L;
        String content = "Test message.";

        when(userRepository.findById(invalidSenderId)).thenReturn(java.util.Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            messageService.sendMessage(invalidSenderId, receiverId, content);
        });

        assertEquals("Sender not found", exception.getMessage());

        verify(messageRepository, never()).save(any(Message.class));
        verify(notificationRepository, never()).save(any(Notification.class));
    }
}
