package com.pothikar.protikerbackend.repository;

import com.pothikar.protikerbackend.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackRepository extends JpaRepository <Feedback, Long> {
}
