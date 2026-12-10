package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Message;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MessageRepository extends CrudRepository<Message, Long> {
    long countByRecipientIdAndSeenFalse(Long recipientId);
    List<Message> findBySenderIdAndRecipientIdAndSeenFalse(Long senderId, Long recipientId);

    // selecting messages between two users
    @Query("""

            SELECT message FROM Message message
        WHERE (message.senderId = :userId
            AND message.recipientId = :otherId)
        OR (message.senderId = :otherId
            AND message.recipientId = :userId)
        ORDER BY message.sentAt ASC, message.id ASC
        """)
    List<Message> findConversation(
            @Param("userId") Long userId,
            @Param("otherId") Long otherId
    );

    @Query("""
        SELECT message FROM Message message
        WHERE message.senderId = :userId
        OR message.recipientId = :userId
        ORDER BY message.sentAt DESC, message.id DESC
        """)
    List<Message> findAllUserMessages(
            @Param("userId") Long userId
    );


    }
