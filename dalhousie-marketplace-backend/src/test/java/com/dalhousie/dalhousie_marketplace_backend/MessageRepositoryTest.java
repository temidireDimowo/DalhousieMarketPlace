package com.dalhousie.dalhousie_marketplace_backend;

import com.dalhousie.dalhousie_marketplace_backend.model.Message;
import com.dalhousie.dalhousie_marketplace_backend.model.User;
import com.dalhousie.dalhousie_marketplace_backend.repository.MessageRepository;
import com.dalhousie.dalhousie_marketplace_backend.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

@DataJpaTest
public class MessageRepositoryTest {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    private User sender;
    private User receiver;

    @BeforeEach
    public void setUp() {
        
        sender = new User();
        sender.setbannerId("banner123");
        sender.setEmail("sender@example.com");
        sender.setUsername("senderUser");
        sender.setPasswordHash("Password");
        userRepository.save(sender);

        receiver = new User();
        receiver.setbannerId("banner456");
        receiver.setEmail("receiver@example.com");
        receiver.setUsername("receiverUser");
        receiver.setPasswordHash("Password");
        userRepository.save(receiver);
    }

    @Test
    public void testFindBySender_UserIdAndReceiver_UserIdWhenNoMessagesExist() {


        List<Message> messages = messageRepository.findBySender_UserIdAndReceiver_UserId(sender.getUserId(), receiver.getUserId());

        assertTrue(messages.isEmpty(), "The message list should be empty when no messages exist between the sender and receiver.");
    }
}
