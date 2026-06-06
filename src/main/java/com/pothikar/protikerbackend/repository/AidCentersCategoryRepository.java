package com.pothikar.protikerbackend.repository;

import com.pothikar.protikerbackend.entity.AidCenterCategory;
import com.pothikar.protikerbackend.entity.AidCenterCategoryId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AidCentersCategoryRepository extends JpaRepository <AidCenterCategory, AidCenterCategoryId> {
}
