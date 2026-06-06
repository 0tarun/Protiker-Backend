package com.pothikar.protikerbackend.repository;

import com.pothikar.protikerbackend.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository <AuditLog, Long> {
}
