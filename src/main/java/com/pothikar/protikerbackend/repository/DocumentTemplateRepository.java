package com.pothikar.protikerbackend.repository;

import com.pothikar.protikerbackend.entity.DocumentTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentTemplateRepository extends JpaRepository <DocumentTemplate, Short> {
}
