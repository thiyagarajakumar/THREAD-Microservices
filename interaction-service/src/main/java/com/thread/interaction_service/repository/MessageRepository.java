
package com.thread.interaction_service.repository;

import com.thread.interaction_service.entity.Message;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    // Get conversation between two users
    List<Message> findBySenderIdAndReceiverIdOrSenderIdAndReceiverIdOrderByCreatedAtAsc(
            Long sender1,
            Long receiver1,
            Long sender2,
            Long receiver2
    );

    // Get messages received by a user
    List<Message> findByReceiverIdOrderByCreatedAtDesc(Long receiverId);

    // Get unread messages received by a user
    List<Message> findByReceiverIdAndReadFalseOrderByCreatedAtDesc(Long receiverId);

    // Count unread messages
    long countByReceiverIdAndReadFalse(Long receiverId);
}
