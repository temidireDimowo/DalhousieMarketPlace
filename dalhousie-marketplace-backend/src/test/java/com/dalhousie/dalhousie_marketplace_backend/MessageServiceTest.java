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
import org.springframework.beans.factory.annotation.Autowired;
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

        Message message = messageService.sendMessage(senderId, receiverId, content);

        
        assertNotNull(message);
        assertEquals(content, message.getContent());
        assertEquals(senderId, message.getSender().getUserId());
        assertEquals(receiverId, message.getReceiver().getUserId());

        verify(messageRepository, times(1)).save(message);
        
        verify(notificationRepository, times(1)).save(any(Notification.class));
    }
}
