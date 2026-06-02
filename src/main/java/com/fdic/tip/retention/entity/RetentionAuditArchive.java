package com.fdic.tip.retention.entity;

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * tip_retention_audit_archive — immutable audit log.
 *
 * Written exclusively by DB triggers (tip_retention_emit_audit).
 * Read via SQL or Power BI dashboards. The JPA entity is read-only
 * from the application layer.
 */
@Entity
@Table(name = "tip_retention_audit_archive")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RetentionAuditArchive extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /** e.g. retention.document.classified | retention.record.classified | retention.record.reclassified */
    @Column(name = "event_type", nullable = false, length = 128)
    private String eventType;

    /** document | record */
    @Column(name = "entity_type", nullable = false, length = 64)
    private String entityType;

    /** {"id": "<uuid>"} or composite PK JSON */
    @Type(JsonBinaryType.class)
    @Column(name = "entity_id", nullable = false, columnDefinition = "jsonb")
    private String entityId;

    @Column(name = "schema_name", length = 255)
    private String schemaName;

    @Column(name = "table_name", length = 255)
    private String tableName;

    @Column(name = "sub_category_id")
    private UUID subCategoryId;

    @Column(name = "eligibility_date")
    private LocalDate eligibilityDate;

    @Column(name = "basis_date")
    private LocalDate basisDate;

    @Column(name = "source_system", length = 64)
    private String sourceSystem;

    @Column(name = "source_reference", length = 255)
    private String sourceReference;

    @Type(JsonBinaryType.class)
    @Column(name = "payload", nullable = false, columnDefinition = "jsonb")
    private String payload;

    @Column(name = "actor_user_id", length = 255)
    private String actorUserId;

    @Column(name = "correlation_id")
    private UUID correlationId;

    @Column(name = "occurred_at", nullable = false)
    private OffsetDateTime occurredAt;
}
