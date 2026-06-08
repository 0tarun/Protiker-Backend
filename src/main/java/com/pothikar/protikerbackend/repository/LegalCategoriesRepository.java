package com.pothikar.protikerbackend.repository;

import com.pothikar.protikerbackend.entity.LegalCategories;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LegalCategoriesRepository extends JpaRepository<LegalCategories, Short> {

    List<LegalCategories> findByIsActiveTrueOrderByDisplayOrderAsc();

    Optional<LegalCategories> findBySlug(String slug);
}
