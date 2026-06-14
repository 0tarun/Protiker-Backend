package com.pothikar.protikerbackend.repository;

import com.pothikar.protikerbackend.entity.TemplateField;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TemplateFieldRepository extends JpaRepository<TemplateField, Long> {

    List<TemplateField> findByTemplate_IdOrderByStepAscDisplayOrderAsc(Short templateId);

    long countByTemplate_Id(Short templateId);
}
