package gov.fdic.tip.retention.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "documents")
public class Document extends BaseAuditEntity {

    @Id
    @Column(name = "cm_document_id")
    private UUID cmDocumentId;

    @Column(name = "source_system", length = 64, nullable = false)
    private String sourceSystem;

    @Column(name = "source_reference", length = 255, nullable = false)
    private String sourceReference;

    @Column(name = "sub_category_id", nullable = false)
    private UUID subCategoryId;

    @Column(name = "basis_date", nullable = false)
    private LocalDate basisDate;

    @Column(name = "filename", length = 255, nullable = false)
    private String filename;

    @Column(name = "size_bytes", nullable = false)
    private Long sizeBytes;

    @Column(name = "sha256", length = 64, nullable = false)
    private String sha256;

    @Column(name = "eligibility_date", nullable = false)
    private LocalDate eligibilityDate;

    @Column(name = "retention_evaluated_at", nullable = false)
    private OffsetDateTime retentionEvaluatedAt;

    // Getters and Setters
    public UUID getCmDocumentId() { return cmDocumentId; }
    public void setCmDocumentId(UUID cmDocumentId) { this.cmDocumentId = cmDocumentId; }
    public String getSourceSystem() { return sourceSystem; }
    public void setSourceSystem(String sourceSystem) { this.sourceSystem = sourceSystem; }
    public String getSourceReference() { return sourceReference; }
    public void setSourceReference(String sourceReference) { this.sourceReference = sourceReference; }
    public UUID getSubCategoryId() { return subCategoryId; }
    public void setSubCategoryId(UUID subCategoryId) { this.subCategoryId = subCategoryId; }
    public LocalDate getBasisDate() { return basisDate; }
    public void setBasisDate(LocalDate basisDate) { this.basisDate = basisDate; }
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }
    public Long getSizeBytes() { return sizeBytes; }
    public void setSizeBytes(Long sizeBytes) { this.sizeBytes = sizeBytes; }
    public String getSha256() { return sha256; }
    public void setSha256(String sha256) { this.sha256 = sha256; }
    public LocalDate getEligibilityDate() { return eligibilityDate; }
    public void setEligibilityDate(LocalDate eligibilityDate) { this.eligibilityDate = eligibilityDate; }
    public OffsetDateTime getRetentionEvaluatedAt() { return retentionEvaluatedAt; }
    public void setRetentionEvaluatedAt(OffsetDateTime retentionEvaluatedAt) { this.retentionEvaluatedAt = retentionEvaluatedAt; }
}