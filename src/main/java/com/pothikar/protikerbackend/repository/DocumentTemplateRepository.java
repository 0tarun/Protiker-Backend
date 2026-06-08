package com.pothikar.protikerbackend.repository;

import com.pothikar.protikerbackend.entity.DocumentTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentTemplateRepository extends JpaRepository<DocumentTemplate, Short> {

    Optional<DocumentTemplate> findBySlug(String slug);

    List<DocumentTemplate> findByIsActiveTrueOrderByDisplayOrderAsc();

    List<DocumentTemplate> findByIsActiveTrueAndCategory_NameBnOrderByDisplayOrderAsc(String categoryNameBn);
}
