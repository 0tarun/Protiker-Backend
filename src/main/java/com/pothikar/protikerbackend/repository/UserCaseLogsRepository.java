package com.pothikar.protikerbackend.repository;

import com.pothikar.protikerbackend.entity.UserCaseLogs;
import com.pothikar.protikerbackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserCaseLogsRepository extends JpaRepository<UserCaseLogs, Long> {
    long countByUser(User user);
}
