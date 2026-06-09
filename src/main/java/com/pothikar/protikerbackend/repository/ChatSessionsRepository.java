package com.pothikar.protikerbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.pothikar.protikerbackend.entity.ChatSessions;
import com.pothikar.protikerbackend.entity.User;
import java.util.List;

public interface ChatSessionsRepository extends JpaRepository<ChatSessions, Long> {
    List<ChatSessions> findByUserOrderByUpdatedAtDesc(User user);
    List<ChatSessions> findByUser(User user);
    long countByUser(User user);
}
