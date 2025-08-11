package com.Master.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
// import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;

import com.Master.models.Message;
import com.Master.service.MessageService;
import com.Master.service.UserService;

import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.Master.models.Users;
import java.security.Principal;

@RestController

public class WebSocketChatController {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketChatController.class);

    @Autowired
    private MessageService chatService;

    @Autowired
    private UserService myappservicee;

    @Autowired
    private com.Master.service.ChatRoomService chatRoomService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/sendMessage")
    public void sendMessage(MessageDTO messageDTO, Principal principal) {
        logger.info("Received private message from principal={}, receiverId={}, content={}",
                principal != null ? principal.getName() : "anonymous", messageDTO.getReceiverId(), messageDTO.getContent());

        Users sender = myappservicee.findByUsername(principal.getName());
        Users receiver = myappservicee.findById(messageDTO.getReceiverId());

        if (sender == null) {
            logger.error("Sender user not found for principal {}", principal != null ? principal.getName() : "anonymous");
            throw new IllegalArgumentException("Invalid sender");
        }

        if (receiver == null) {
            logger.error("Receiver user not found for ID {}", messageDTO.getReceiverId());
            throw new IllegalArgumentException("Invalid receiver ID");
        }

        try {
            Message savedMessage = chatService.sendMessage(sender, receiver, messageDTO.getContent());
            logger.info("Dispatching to user topics: {}", savedMessage);
            // send to both participants' topics
            messagingTemplate.convertAndSend("/topic/users/" + receiver.getId(), savedMessage);
            messagingTemplate.convertAndSend("/topic/users/" + sender.getId(), savedMessage);
        } catch (Exception e) {
            logger.error("Error saving message", e);
            throw e; // or handle gracefully as per your app design
        }
    }

    @MessageMapping("/sendGroupMessage")
    public void sendGroupMessage(GroupMessageDTO messageDTO, Principal principal) {
        logger.info("Received group message from principal={}, chatRoomId={}, content={}",
                principal != null ? principal.getName() : "anonymous", messageDTO.getChatRoomId(), messageDTO.getContent());

        Users sender = myappservicee.findByUsername(principal.getName());
        if (sender == null) {
            logger.error("Sender user not found for principal {}", principal != null ? principal.getName() : "anonymous");
            throw new IllegalArgumentException("Invalid sender");
        }

        var chatRoom = chatRoomService.findById(messageDTO.getChatRoomId());

        try {
            Message savedMessage = chatService.sendGroupMessage(sender, chatRoom, messageDTO.getContent());
            logger.info("Broadcasting to chat room /topic/chatrooms/{}", chatRoom.getId());
            messagingTemplate.convertAndSend("/topic/chatrooms/" + chatRoom.getId(), savedMessage);
        } catch (Exception e) {
            logger.error("Error saving group message", e);
            throw e;
        }
    }
    @Data
    public static class MessageDTO {
        private Long receiverId;
        private String content;
    }

    @Data
    public static class GroupMessageDTO {
        private Long chatRoomId;
        private String content;
    }
}