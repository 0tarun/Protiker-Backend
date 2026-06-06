package com.pothikar.protikerbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.pothikar.protikerbackend.entity.LegalCategories;

public interface LegalCategoriesRepository extends JpaRepository <LegalCategories, Short> {
}
