package com.pothikar.protikerbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.pothikar.protikerbackend.entity.GeneratedDocuments;

public interface GeneratedDocumentsRepository extends JpaRepository <GeneratedDocuments, Long> {
}
