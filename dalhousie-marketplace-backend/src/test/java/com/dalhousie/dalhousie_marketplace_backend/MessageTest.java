package com.dalhousie.dalhousie_marketplace_backend;

import com.dalhousie.dalhousie_marketplace_backend.model.Message;
import com.dalhousie.dalhousie_marketplace_backend.model.User;
import com.dalhousie.dalhousie_marketplace_backend.repository.MessageRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) 
public class MessageTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private UserRepository userRepository;

    private User sender;
    private User receiver;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);

        sender = new User();
        sender.setUserId(1L);
        sender.setusername("senderUser");
        sender.setEmail("sender@dal.ca");
        sender.setPasswordHash("passwordHash");

        receiver = new User();
        receiver.setUserId(2L);
        receiver.setusername("receiverUser");
        receiver.setEmail("receiver@dal.ca");
        receiver.setPasswordHash("passwordHash");
    }

    @Test
    public void testMessageCreation() {
        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent("Hello, how are you?");
        message.setTimestamp(new Date());

      
        when(messageRepository.save(any(Message.class))).thenAnswer(invocation -> {
            Message savedMessage = invocation.getArgument(0);
            savedMessage.setId(1L);
            return savedMessage;
        });

        Message savedMessage = messageRepository.save(message);

        assertNotNull(savedMessage.getId());
        assertNotNull(savedMessage.getTimestamp());
        assertEquals("Hello, how are you?", savedMessage.getContent());
        assertEquals(sender, savedMessage.getSender());
        assertEquals(receiver, savedMessage.getReceiver());

        verify(messageRepository, times(1)).save(any(Message.class));
    }

    @Test
    public void testMessageHistory() {
        Message message1 = new Message();
        message1.setId(101L);
        message1.setSender(sender);
        message1.setReceiver(receiver);
        message1.setContent("Message 1");
        message1.setTimestamp(new Date());

        Message message2 = new Message();
        message2.setId(102L);
        message2.setSender(sender);
        message2.setReceiver(receiver);
        message2.setContent("Message 2");
        message2.setTimestamp(new Date());

        when(messageRepository.findById(101L)).thenReturn(Optional.of(message1));
        when(messageRepository.findById(102L)).thenReturn(Optional.of(message2));

        Optional<Message> retrievedMessage1 = messageRepository.findById(101L);
        Optional<Message> retrievedMessage2 = messageRepository.findById(102L);

        assertTrue(retrievedMessage1.isPresent());
        assertTrue(retrievedMessage2.isPresent());
        assertEquals("Message 1", retrievedMessage1.get().getContent());
        assertEquals("Message 2", retrievedMessage2.get().getContent());

        verify(messageRepository, times(1)).findById(101L);
        verify(messageRepository, times(1)).findById(102L);
    }
}
