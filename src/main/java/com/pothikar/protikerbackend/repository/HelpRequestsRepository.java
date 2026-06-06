package com.pothikar.protikerbackend.repository;

import com.pothikar.protikerbackend.entity.HelpRequests;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HelpRequestsRepository extends JpaRepository <HelpRequests, Long> {
}
