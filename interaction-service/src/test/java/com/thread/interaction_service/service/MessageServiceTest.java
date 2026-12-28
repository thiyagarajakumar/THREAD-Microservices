
package com.thread.interaction_service.service;

import com.thread.interaction_service.dto.MessageRequestDTO;
import com.thread.interaction_service.dto.MessageResponseDTO;
import com.thread.interaction_service.entity.Message;
import com.thread.interaction_service.repository.MessageRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @InjectMocks
    private MessageService messageService;

    private MessageRequestDTO request;

    @BeforeEach
    void setUp() {
        request = new MessageRequestDTO();
        request.setSenderId(101L);
        request.setReceiverId(102L);
        request.setContent("Hello! How are you?");
    }

    // Helper method to create Message objects
    private Message createMessage(
            Long id,
            Long senderId,
            Long receiverId,
            String content,
            boolean read) {

        Message message = new Message();

        message.setId(id);
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(content);
        message.setRead(read);
        message.setCreatedAt(LocalDateTime.now());

        return message;
    }

    // 1. Successfully send a message
    @Test
    void testSendMessageSuccessfully() {

        Message message = createMessage(
                1L, 101L, 102L, "Hello! How are you?", false);

        when(messageRepository.save(any(Message.class)))
                .thenReturn(message);

        MessageResponseDTO response =
                messageService.sendMessage(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(101L, response.getSenderId());
        assertEquals(102L, response.getReceiverId());
        assertEquals("Hello! How are you?", response.getContent());
        assertFalse(response.isRead());

        verify(messageRepository, times(1))
                .save(any(Message.class));
    }

    // 2. Prevent sending a message to yourself
    @Test
    void testSendMessageToSameUser() {

        request.setReceiverId(101L);

        assertThrows(
                IllegalArgumentException.class,
                () -> messageService.sendMessage(request)
        );

        verify(messageRepository, never())
                .save(any(Message.class));
    }

    // 3. Get conversation between two users
    @Test
    void testGetConversationSuccessfully() {

        Message message1 = createMessage(
                1L, 101L, 102L, "Hello!", false);

        Message message2 = createMessage(
                2L, 102L, 101L, "Hi!", false);

        when(messageRepository
                .findBySenderIdAndReceiverIdOrSenderIdAndReceiverIdOrderByCreatedAtAsc(
                        101L, 102L, 102L, 101L))
                .thenReturn(List.of(message1, message2));

        List<MessageResponseDTO> responses =
                messageService.getConversation(101L, 102L);

        assertEquals(2, responses.size());
        assertEquals("Hello!", responses.get(0).getContent());
        assertEquals("Hi!", responses.get(1).getContent());

        verify(messageRepository).findBySenderIdAndReceiverIdOrSenderIdAndReceiverIdOrderByCreatedAtAsc(
                101L, 102L, 102L, 101L);
    }

    // 4. Get inbox messages
    @Test
    void testGetInboxSuccessfully() {

        Message message1 = createMessage(
                1L, 101L, 102L, "Hello!", false);

        Message message2 = createMessage(
                2L, 103L, 102L, "How are you?", true);

        when(messageRepository
                .findByReceiverIdOrderByCreatedAtDesc(102L))
                .thenReturn(List.of(message1, message2));

        List<MessageResponseDTO> responses =
                messageService.getInbox(102L);

        assertEquals(2, responses.size());

        verify(messageRepository)
                .findByReceiverIdOrderByCreatedAtDesc(102L);
    }

    // 5. Get unread messages
    @Test
    void testGetUnreadMessagesSuccessfully() {

        Message message = createMessage(
                1L, 101L, 102L, "Hello!", false);

        when(messageRepository
                .findByReceiverIdAndReadFalseOrderByCreatedAtDesc(102L))
                .thenReturn(List.of(message));

        List<MessageResponseDTO> responses =
                messageService.getUnreadMessages(102L);

        assertEquals(1, responses.size());
        assertFalse(responses.get(0).isRead());

        verify(messageRepository)
                .findByReceiverIdAndReadFalseOrderByCreatedAtDesc(102L);
    }

    // 6. Successfully mark message as read
    @Test
    void testMarkAsReadSuccessfully() {

        Message message = createMessage(
                1L, 101L, 102L, "Hello!", false);

        when(messageRepository.findById(1L))
                .thenReturn(Optional.of(message));

        when(messageRepository.save(any(Message.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MessageResponseDTO response =
                messageService.markAsRead(1L, 102L);

        assertTrue(response.isRead());

        verify(messageRepository).save(message);
    }

    // 7. Reject marking another user's message as read
    @Test
    void testMarkAsReadByWrongReceiver() {

        Message message = createMessage(
                1L, 101L, 102L, "Hello!", false);

        when(messageRepository.findById(1L))
                .thenReturn(Optional.of(message));

        assertThrows(
                IllegalArgumentException.class,
                () -> messageService.markAsRead(1L, 103L)
        );

        verify(messageRepository, never())
                .save(any(Message.class));
    }

    // 8. Handle message not found while marking as read
    @Test
    void testMarkAsReadMessageNotFound() {

        when(messageRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> messageService.markAsRead(99L, 102L)
        );

        verify(messageRepository, never())
                .save(any(Message.class));
    }

    // 9. Successfully delete a message
    @Test
    void testDeleteMessageSuccessfully() {

        Message message = createMessage(
                1L, 101L, 102L, "Hello!", false);

        when(messageRepository.findById(1L))
                .thenReturn(Optional.of(message));

        assertDoesNotThrow(
                () -> messageService.deleteMessage(1L, 101L)
        );

        verify(messageRepository).delete(message);
    }

    // 10. Reject deletion by another user
    @Test
    void testDeleteMessageByWrongUser() {

        Message message = createMessage(
                1L, 101L, 102L, "Hello!", false);

        when(messageRepository.findById(1L))
                .thenReturn(Optional.of(message));

        assertThrows(
                IllegalArgumentException.class,
                () -> messageService.deleteMessage(1L, 102L)
        );

        verify(messageRepository, never())
                .delete(any(Message.class));
    }

    // 11. Handle message not found while deleting
    @Test
    void testDeleteMessageNotFound() {

        when(messageRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> messageService.deleteMessage(99L, 101L)
        );

        verify(messageRepository, never())
                .delete(any(Message.class));
    }

    // 12. Get unread message count
    @Test
    void testGetUnreadCountSuccessfully() {

        when(messageRepository.countByReceiverIdAndReadFalse(102L))
                .thenReturn(5L);

        long count = messageService.getUnreadCount(102L);

        assertEquals(5L, count);

        verify(messageRepository)
                .countByReceiverIdAndReadFalse(102L);
    }
}
