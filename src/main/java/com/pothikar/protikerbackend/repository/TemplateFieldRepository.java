package com.pothikar.protikerbackend.repository;

import com.pothikar.protikerbackend.entity.TemplateField;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TemplateFieldRepository extends JpaRepository<TemplateField, Long> {

    List<TemplateField> findByTemplate_IdOrderByStepAscDisplayOrderAsc(Short templateId);

    long countByTemplate_Id(Short templateId);
}
