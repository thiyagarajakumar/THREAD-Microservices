
package com.thread.interaction_service.controller;

import com.thread.interaction_service.dto.MessageRequestDTO;
import com.thread.interaction_service.dto.MessageResponseDTO;
import com.thread.interaction_service.service.MessageService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interactions/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    // 1. Send message
    @PostMapping
    public ResponseEntity<MessageResponseDTO> sendMessage(
            @Valid @RequestBody MessageRequestDTO request) {

        MessageResponseDTO response =
                messageService.sendMessage(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. Get conversation
    @GetMapping("/conversation")
    public ResponseEntity<List<MessageResponseDTO>> getConversation(
            @RequestParam Long user1,
            @RequestParam Long user2) {

        return ResponseEntity.ok(
                messageService.getConversation(user1, user2));
    }

    // 3. Get inbox
    @GetMapping("/inbox/{userId}")
    public ResponseEntity<List<MessageResponseDTO>> getInbox(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                messageService.getInbox(userId));
    }

    // 4. Get unread messages
    @GetMapping("/unread/{userId}")
    public ResponseEntity<List<MessageResponseDTO>> getUnreadMessages(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                messageService.getUnreadMessages(userId));
    }

    // 5. Mark as read
    @PutMapping("/{messageId}/read")
    public ResponseEntity<MessageResponseDTO> markAsRead(
            @PathVariable Long messageId,
            @RequestParam Long receiverId) {

        return ResponseEntity.ok(
                messageService.markAsRead(messageId, receiverId));
    }

    // 6. Delete message
    @DeleteMapping("/{messageId}")
    public ResponseEntity<String> deleteMessage(
            @PathVariable Long messageId,
            @RequestParam Long userId) {

        messageService.deleteMessage(messageId, userId);

        return ResponseEntity.ok("Message deleted successfully");
    }

    // 7. Unread count
    @GetMapping("/unread/{userId}/count")
    public ResponseEntity<Long> getUnreadCount(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                messageService.getUnreadCount(userId));
    }
}
