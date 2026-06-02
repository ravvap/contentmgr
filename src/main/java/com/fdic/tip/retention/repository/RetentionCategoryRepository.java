package com.fdic.tip.retention.repository;

import com.fdic.tip.retention.entity.RetentionCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RetentionCategoryRepository extends JpaRepository<RetentionCategory, UUID> {
    Optional<RetentionCategory> findByCode(String code);
    boolean existsByCode(String code);
}
