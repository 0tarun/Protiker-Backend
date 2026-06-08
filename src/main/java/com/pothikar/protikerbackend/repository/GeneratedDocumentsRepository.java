package com.pothikar.protikerbackend.repository;

import com.pothikar.protikerbackend.entity.GeneratedDocuments;
import com.pothikar.protikerbackend.enums.DocStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GeneratedDocumentsRepository extends JpaRepository<GeneratedDocuments, Long> {

    List<GeneratedDocuments> findByUser_IdOrderByCreatedAtDesc(Long userId);

    Optional<GeneratedDocuments> findByIdAndUser_Id(Long id, Long userId);

    long countByUser_Id(Long userId);

    long countByUser_IdAndDocStatus(Long userId, DocStatus docStatus);
}
