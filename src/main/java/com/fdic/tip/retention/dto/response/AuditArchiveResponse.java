package com.fdic.tip.retention.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
public class AuditArchiveResponse {
    private UUID id;
    private String eventType;
    private String entityType;
    private String entityId;       // raw JSONB string
    private String schemaName;
    private String tableName;
    private UUID subCategoryId;
    private LocalDate eligibilityDate;
    private LocalDate basisDate;
    private String sourceSystem;
    private String sourceReference;
    private String payload;        // raw JSONB string
    private String actorUserId;
    private UUID correlationId;
    private OffsetDateTime occurredAt;
}
