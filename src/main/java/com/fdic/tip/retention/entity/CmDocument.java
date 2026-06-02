package com.fdic.tip.retention.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * content_manager.documents — documents promoted via US-1.13-Lean.
 *
 * The BEFORE INSERT trigger (tip_retention_classify_document) computes
 * eligibility_date and retention_evaluated_at; the application sets all
 * other fields and inserts the row. TIP is the system of record;
 * the upstream module retains only the returned cmDocumentId.
 */
@Entity
@Table(name = "documents", schema = "content_manager")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CmDocument extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sub_category_id", nullable = false)
    private RetentionSubCategory subCategory;

    /** The upstream module's identifier (e.g. "examination_workflow") */
    @Column(name = "source_system", nullable = false, length = 64)
    private String sourceSystem;

    /** An upstream-module-owned reference (e.g. "finding:EW-2026-0314-finding-1") */
    @Column(name = "source_reference", nullable = false, length = 255)
    private String sourceReference;

    @Column(name = "filename", nullable = false, length = 512)
    private String filename;

    @Column(name = "size_bytes", nullable = false)
    private Long sizeBytes;

    /** SHA-256 hex string (64 chars) for integrity checks */
    @Column(name = "sha256", nullable = false, length = 64, columnDefinition = "CHAR(64)")
    private String sha256;

    @Column(name = "uploaded_by_user_id", nullable = false, length = 255)
    private String uploadedByUserId;

    /** The date retention counting starts from (e.g. closure date of an examination) */
    @Column(name = "basis_date", nullable = false)
    private LocalDate basisDate;

    /**
     * Computed by the DB trigger: basis_date + sub-category retention duration.
     * Never set by application code on INSERT.
     */
    @Column(name = "eligibility_date")
    private LocalDate eligibilityDate;

    /** Timestamp when retention was last evaluated. Set by the DB trigger. */
    @Column(name = "retention_evaluated_at")
    private OffsetDateTime retentionEvaluatedAt;
}
