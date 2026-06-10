package com.pothikar.protikerbackend.repository;

import com.pothikar.protikerbackend.entity.LegalCategories;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LegalCategoriesRepository extends JpaRepository<LegalCategories, Short> {

    List<LegalCategories> findByIsActiveTrueOrderByDisplayOrderAsc();

    Optional<LegalCategories> findBySlug(String slug);

    /**
     * Search categories by nameBn, nameEn, or descriptionBn (case-insensitive).
     */
    @Query("SELECT c FROM LegalCategories c WHERE c.isActive = true AND (LOWER(c.nameBn) LIKE LOWER(CONCAT('%',:q,'%')) OR LOWER(c.nameEn) LIKE LOWER(CONCAT('%',:q,'%')) OR LOWER(c.descriptionBn) LIKE LOWER(CONCAT('%',:q,'%')))")
    List<LegalCategories> searchByNameOrDescription(@Param("q") String query);
}
