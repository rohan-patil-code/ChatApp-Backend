package com.Master.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Master.models.ChatRoom;
import com.Master.models.Message;
import com.Master.models.Users;
import com.Master.repositories.MessageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class MessageService {

    private static final Logger logger = LoggerFactory.getLogger(MessageService.class);

    @Autowired
    private MessageRepository messageRepository;

    @Transactional
    public Message sendMessage(Users sender, Users receiver, String content) {
        logger.info("Saving message from {} to {} with content: {}", sender.getId(), receiver.getId(), content);

        if (sender == null || receiver == null) {
            throw new IllegalArgumentException("Sender and receiver are required for one-to-one message");
        }

        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent(content);
        message.setTimestamp(LocalDateTime.now());

        Message savedMessage = messageRepository.save(message);

        logger.info("Message saved with ID: {}", savedMessage.getId());

        return savedMessage;
    }



    @Transactional
    public Message sendGroupMessage(Users sender, ChatRoom chatRoom, String content) {
        if (sender == null || chatRoom == null) {
            throw new IllegalArgumentException("Sender and chat room are required for group message");
        }
        Message message = new Message();
        message.setSender(sender);
        message.setChatRoom(chatRoom);
        message.setContent(content);
        message.setTimestamp(LocalDateTime.now());
        return messageRepository.save(message);
    }

    public List<Message> getPrivateMessages(Long userId) {
        return messageRepository.findPrivateMessagesByUserId(userId);
    }

    public List<Message> getGroupMessages(Long chatRoomId) {
        return messageRepository.findByChatRoomId(chatRoomId);
    }
    
    public List<Message> getConversation(Long userId1, Long userId2) {
        return messageRepository.findConversationBetweenUsers(userId1, userId2);
    }
}
