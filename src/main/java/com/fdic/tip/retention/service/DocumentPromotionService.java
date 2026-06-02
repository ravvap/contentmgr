package com.fdic.tip.retention.service;

import com.fdic.tip.retention.dto.request.DocumentPromotionRequest;
import com.fdic.tip.retention.dto.response.DocumentPromotionResponse;
import com.fdic.tip.retention.entity.CmDocument;
import com.fdic.tip.retention.entity.RetentionSubCategory;
import com.fdic.tip.retention.exception.ForbiddenException;
import com.fdic.tip.retention.repository.CmDocumentRepository;
import com.fdic.tip.retention.repository.RetentionSubCategoryRepository;
import com.fdic.tip.retention.security.ServicePrincipalAllowlist;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for US-1.13-Lean — Classify Document at Creation.
 *
 * Implements the allowlist check (AC-2) and delegates eligibility
 * computation and audit emission to the DB trigger
 * (tip_retention_classify_document) by simply INSERTing the row.
 * All of that is one atomic database transaction.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentPromotionService {

    private final CmDocumentRepository documentRepository;
    private final RetentionSubCategoryRepository subCategoryRepository;
    private final ServicePrincipalAllowlist allowlist;

    /**
     * Promotes one attachment into long-term retention.
     *
     * @param req                    the promotion request (validated by caller)
     * @param callerServicePrincipalId the 'oid' claim from the Entra JWT
     * @return the trigger-computed response metadata
     */
    @Transactional
    public DocumentPromotionResponse promote(
            DocumentPromotionRequest req,
            String callerServicePrincipalId) {

        // AC-2: Defence-in-depth allowlist check alongside @PreAuthorize scope check.
        // Returns true iff the OID is in the cached JSONB array.
        if (!allowlist.contains(callerServicePrincipalId)) {
            log.warn("Rejected promotion from unallowlisted principal: {}", callerServicePrincipalId);
            throw new ForbiddenException(
                "Service principal not authorized for cm.documents.promote: " + callerServicePrincipalId);
        }

        // Resolve Sub-Category reference (trigger will also validate, but we want a
        // readable 422 rather than a raw SQLSTATE 23503/23514 if the ID is wrong).
        RetentionSubCategory subCategory = subCategoryRepository.findById(req.getSubCategoryId())
                .orElseThrow(() -> new com.fdic.tip.retention.exception.SubCategoryNotFoundException(
                        req.getSubCategoryId()));

        // Build the entity — the BEFORE INSERT trigger fills eligibility_date and
        // retention_evaluated_at before the row is persisted.
        CmDocument doc = CmDocument.builder()
                .subCategory(subCategory)
                .sourceSystem(req.getSourceSystem())
                .sourceReference(req.getSourceReference())
                .filename(req.getFilename())
                .sizeBytes(req.getSizeBytes())
                .sha256(req.getSha256().toLowerCase())
                .uploadedByUserId(req.getUploadedByUserId())
                .basisDate(req.getBasisDate())
                .build();

        // INSERT — trigger fires, computes eligibility, emits audit row.
        CmDocument saved = documentRepository.save(doc);

        // Re-read the trigger-computed fields (JPA flush + refresh pattern).
        documentRepository.flush();

        log.info("Document promoted: cmDocumentId={}, subCategoryId={}, eligibilityDate={}",
                saved.getId(), saved.getSubCategory().getId(), saved.getEligibilityDate());

        return DocumentPromotionResponse.builder()
                .cmDocumentId(saved.getId())
                .subCategoryId(saved.getSubCategory().getId())
                .basisDate(saved.getBasisDate())
                .eligibilityDate(saved.getEligibilityDate())
                .retentionEvaluatedAt(saved.getRetentionEvaluatedAt())
                .build();
    }
}
