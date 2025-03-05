package com.dalhousie.dalhousie_marketplace_backend;

import com.dalhousie.dalhousie_marketplace_backend.model.Message;
import com.dalhousie.dalhousie_marketplace_backend.model.User;
import com.dalhousie.dalhousie_marketplace_backend.repository.MessageRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
public class MessageTest {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;  
    private User sender;
    private User receiver;

    @BeforeEach
    public void setUp() {

        sender = new User();
        sender.setUsername("senderUser");
        sender.setEmail("sender@dal.ca");
        sender.setPasswordHash("passwordHash");
        userRepository.save(sender);

        receiver = new User();
        receiver.setUsername("receiverUser");
        receiver.setEmail("receiver@dal.ca");
        receiver.setPasswordHash("passwordHash");
        userRepository.save(receiver);
    }

    @Test
    public void testMessageCreation() {
        
        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent("Hello, how are you?");

        Message savedMessage = messageRepository.save(message);

        assertNotNull(savedMessage.getId());
        assertNotNull(savedMessage.getTimestamp());
        assertEquals("Hello, how are you?", savedMessage.getContent());
        assertEquals(sender, savedMessage.getSender());
        assertEquals(receiver, savedMessage.getReceiver());
    }

    @Test
    public void testMessageHistory() {
        Message message1 = new Message();
        message1.setSender(sender);
        message1.setReceiver(receiver);
        message1.setContent("Message 1");
        messageRepository.save(message1);

        Message message2 = new Message();
        message2.setSender(sender);
        message2.setReceiver(receiver);
        message2.setContent("Message 2");
        messageRepository.save(message2);

        
        Optional<Message> retrievedMessage1 = messageRepository.findById(message1.getId());
        Optional<Message> retrievedMessage2 = messageRepository.findById(message2.getId());

        assertNotNull(retrievedMessage1);
        assertNotNull(retrievedMessage2);
        assertEquals("Message 1", retrievedMessage1.get().getContent());
        assertEquals("Message 2", retrievedMessage2.get().getContent());
    }
}
