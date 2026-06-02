package com.fdic.tip.retention.repository;

import com.fdic.tip.retention.entity.RetentionAuditArchive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.UUID;

@Repository
public interface RetentionAuditArchiveRepository extends JpaRepository<RetentionAuditArchive, UUID> {

    Page<RetentionAuditArchive> findBySubCategoryId(UUID subCategoryId, Pageable pageable);

    Page<RetentionAuditArchive> findBySourceSystem(String sourceSystem, Pageable pageable);

    Page<RetentionAuditArchive> findBySchemaNameAndTableName(String schemaName, String tableName, Pageable pageable);

    @Query("SELECT a FROM RetentionAuditArchive a WHERE a.occurredAt BETWEEN :from AND :to ORDER BY a.occurredAt DESC")
    Page<RetentionAuditArchive> findByDateRange(OffsetDateTime from, OffsetDateTime to, Pageable pageable);

    @Query("SELECT a FROM RetentionAuditArchive a WHERE a.subCategoryId = :subCategoryId " +
           "AND a.occurredAt BETWEEN :from AND :to ORDER BY a.occurredAt DESC")
    Page<RetentionAuditArchive> findBySubCategoryIdAndDateRange(
            UUID subCategoryId, OffsetDateTime from, OffsetDateTime to, Pageable pageable);
}
