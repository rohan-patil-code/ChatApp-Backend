package com.Master.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.Master.models.ChatRoom;
import com.Master.models.Message;
import com.Master.models.MessageRequest;
import com.Master.models.Users;
import com.Master.models.UserNotFoundException;
import com.Master.service.ChatRoomService;
import com.Master.service.MessageService;
import com.Master.service.UserService;

import lombok.Data;

@RestController

@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private UserService userService;

    @Autowired
    private ChatRoomService chatRoomService;

    /**
     * Send a private message
     * Sender is determined from JWT token, not request body
     */
    @PostMapping("/send")
    public ResponseEntity<?> sendMessage(@RequestBody MessageRequest request) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            Users sender = userService.findByUsername(username);
            Users receiver = userService.findById(request.getReceiverId());

            messageService.sendMessage(sender, receiver, request.getContent());

            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Message sent successfully"
            ));
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of(
                "status", "error",
                "message", e.getMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "status", "error",
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Get all private messages for the authenticated user
     */
    @GetMapping("/messages")
    public ResponseEntity<?> getPrivateMessages() {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            Users currentUser = userService.findByUsername(username);

            List<Message> messages = messageService.getPrivateMessages(currentUser.getId());
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "status", "error",
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Send a group message
     */
    @PostMapping("/send-group")
    public ResponseEntity<?> sendGroupMessage(@RequestBody GroupMessageRequest request) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            Users sender = userService.findByUsername(username);

            ChatRoom chatRoom = chatRoomService.findById(request.getChatRoomId());
            messageService.sendGroupMessage(sender, chatRoom, request.getContent());

            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Group message sent successfully"
            ));
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of(
                "status", "error",
                "message", e.getMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "status", "error",
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Get all messages from a specific group
     */
    @GetMapping("/group-messages")
    public ResponseEntity<?> getGroupMessages(@RequestParam("chatRoomId") Long chatRoomId) {
        try {
            List<Message> messages = messageService.getGroupMessages(chatRoomId);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "status", "error",
                "message", e.getMessage()
            ));
        }
    }
    @GetMapping("/messages/{receiverId}")
    public ResponseEntity<?> getConversation(@PathVariable Long receiverId) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            Users currentUser = userService.findByUsername(username);
            Users receiver = userService.findById(receiverId);

            List<Message> conversation = messageService.getConversation(currentUser.getId(), receiver.getId());
            return ResponseEntity.ok(conversation);
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of(
                "status", "error",
                "message", e.getMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "status", "error",
                "message", e.getMessage()
            ));
        }
    }


    @Data
    static class GroupMessageRequest {
        private Long chatRoomId;
        private String content;
    }
}
