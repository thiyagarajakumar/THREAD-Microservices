
package com.thread.interaction_service.service;

import com.thread.interaction_service.dto.MessageRequestDTO;
import com.thread.interaction_service.dto.MessageResponseDTO;
import com.thread.interaction_service.entity.Message;
import com.thread.interaction_service.repository.MessageRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MessageService {

    private final MessageRepository messageRepository;

    public MessageService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    // 1. Send message
    @Transactional
    public MessageResponseDTO sendMessage(MessageRequestDTO request) {

        if (request.getSenderId().equals(request.getReceiverId())) {
            throw new IllegalArgumentException(
                    "You cannot send a message to yourself");
        }

        Message message = new Message();

        message.setSenderId(request.getSenderId());
        message.setReceiverId(request.getReceiverId());
        message.setContent(request.getContent().trim());
        message.setRead(false);

        Message savedMessage = messageRepository.save(message);

        return convertToDTO(savedMessage);
    }

    // 2. Get conversation between two users
    public List<MessageResponseDTO> getConversation(
            Long user1,
            Long user2) {

        return messageRepository
                .findBySenderIdAndReceiverIdOrSenderIdAndReceiverIdOrderByCreatedAtAsc(
                        user1, user2, user2, user1)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // 3. Get inbox messages
    public List<MessageResponseDTO> getInbox(Long userId) {

        return messageRepository
                .findByReceiverIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // 4. Get unread messages
    public List<MessageResponseDTO> getUnreadMessages(Long userId) {

        return messageRepository
                .findByReceiverIdAndReadFalseOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // 5. Mark message as read
    @Transactional
    public MessageResponseDTO markAsRead(Long messageId, Long receiverId) {

        Message message = messageRepository.findById(messageId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Message not found"));

        if (!message.getReceiverId().equals(receiverId)) {
            throw new IllegalArgumentException(
                    "Only the receiver can mark this message as read");
        }

        message.setRead(true);

        Message updatedMessage = messageRepository.save(message);

        return convertToDTO(updatedMessage);
    }

    // 6. Delete message
    @Transactional
    public void deleteMessage(Long messageId, Long userId) {

        Message message = messageRepository.findById(messageId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Message not found"));

        if (!message.getSenderId().equals(userId)) {
            throw new IllegalArgumentException(
                    "Only the sender can delete this message");
        }

        messageRepository.delete(message);
    }

    // 7. Get unread message count
    public long getUnreadCount(Long userId) {

        return messageRepository.countByReceiverIdAndReadFalse(userId);
    }

    // Entity to DTO conversion
    private MessageResponseDTO convertToDTO(Message message) {

        return new MessageResponseDTO(
                message.getId(),
                message.getSenderId(),
                message.getReceiverId(),
                message.getContent(),
                message.isRead(),
                message.getCreatedAt()
        );
    }
}
