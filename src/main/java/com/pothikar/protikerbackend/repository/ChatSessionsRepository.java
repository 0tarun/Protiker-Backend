package com.pothikar.protikerbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.pothikar.protikerbackend.entity.ChatSessions;

public interface ChatSessionsRepository extends JpaRepository <ChatSessions, Long> {
}
