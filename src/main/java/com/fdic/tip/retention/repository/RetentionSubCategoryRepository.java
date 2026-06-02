package com.fdic.tip.retention.repository;

import com.fdic.tip.retention.entity.RetentionSubCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RetentionSubCategoryRepository extends JpaRepository<RetentionSubCategory, UUID> {

    List<RetentionSubCategory> findByCategoryId(UUID categoryId);

    @Query("SELECT sc FROM RetentionSubCategory sc WHERE sc.category.id = :categoryId AND sc.status = 'active'")
    List<RetentionSubCategory> findActiveByCategoryId(UUID categoryId);

    Optional<RetentionSubCategory> findByCategoryIdAndCode(UUID categoryId, String code);
}
