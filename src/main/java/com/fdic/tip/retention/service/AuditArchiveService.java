package com.fdic.tip.retention.service;

import com.fdic.tip.retention.dto.response.AuditArchiveResponse;
import com.fdic.tip.retention.entity.RetentionAuditArchive;
import com.fdic.tip.retention.repository.RetentionAuditArchiveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Read-only service over tip_retention_audit_archive (Appendix A.5).
 * The archive is written exclusively by DB triggers.
 */
@Service
@RequiredArgsConstructor
public class AuditArchiveService {

    private final RetentionAuditArchiveRepository auditRepository;

    @Transactional(readOnly = true)
    public Page<AuditArchiveResponse> findBySubCategory(UUID subCategoryId, Pageable pageable) {
        return auditRepository.findBySubCategoryId(subCategoryId, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<AuditArchiveResponse> findBySourceSystem(String sourceSystem, Pageable pageable) {
        return auditRepository.findBySourceSystem(sourceSystem, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<AuditArchiveResponse> findByTable(String schemaName, String tableName, Pageable pageable) {
        return auditRepository.findBySchemaNameAndTableName(schemaName, tableName, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<AuditArchiveResponse> findByDateRange(OffsetDateTime from, OffsetDateTime to, Pageable pageable) {
        return auditRepository.findByDateRange(from, to, pageable).map(this::toResponse);
    }

    private AuditArchiveResponse toResponse(RetentionAuditArchive a) {
        return AuditArchiveResponse.builder()
                .id(a.getId())
                .eventType(a.getEventType())
                .entityType(a.getEntityType())
                .entityId(a.getEntityId())
                .schemaName(a.getSchemaName())
                .tableName(a.getTableName())
                .subCategoryId(a.getSubCategoryId())
                .eligibilityDate(a.getEligibilityDate())
                .basisDate(a.getBasisDate())
                .sourceSystem(a.getSourceSystem())
                .sourceReference(a.getSourceReference())
                .payload(a.getPayload())
                .actorUserId(a.getActorUserId())
                .correlationId(a.getCorrelationId())
                .occurredAt(a.getOccurredAt())
                .build();
    }
}
