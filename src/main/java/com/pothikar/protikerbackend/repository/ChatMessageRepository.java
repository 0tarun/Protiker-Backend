package com.pothikar.protikerbackend.repository;

import com.pothikar.protikerbackend.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatMessageRepository extends JpaRepository <ChatMessage, Long> {
}
