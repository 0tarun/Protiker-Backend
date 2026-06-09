package com.pothikar.protikerbackend.repository;

import com.pothikar.protikerbackend.entity.ChatMessage;
import com.pothikar.protikerbackend.entity.ChatSessions;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findBySessionOrderByIdAsc(ChatSessions session);
    long countBySession(ChatSessions session);
}
