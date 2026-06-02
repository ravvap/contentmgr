package com.fdic.tip.retention.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Response body for POST /api/v1/cm/documents (AC-1).
 * Returns the new document's identifier plus the trigger-computed
 * eligibility metadata.
 */
@Data
@Builder
public class DocumentPromotionResponse {
    private UUID cmDocumentId;
    private UUID subCategoryId;
    private LocalDate basisDate;
    private LocalDate eligibilityDate;
    private OffsetDateTime retentionEvaluatedAt;
}
