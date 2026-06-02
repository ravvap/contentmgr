package com.fdic.tip.retention.entity;

import io.hypersistence.utils.hibernate.type.array.StringArrayType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * tip_operational_table_registrations — one row per operational table
 * enrolled in Pattern B retention (US-1.24-Lean).
 *
 * Registration is a one-time migration; subsequent INSERTs into the
 * registered table are automatically classified by the BEFORE INSERT trigger.
 */
@Entity
@Table(name = "tip_operational_table_registrations",
       uniqueConstraints = @UniqueConstraint(columnNames = {"schema_name", "table_name"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OperationalTableRegistration extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "schema_name", nullable = false, length = 255)
    private String schemaName;

    @Column(name = "table_name", nullable = false, length = 255)
    private String tableName;

    /** Only 'B' in lean MVP */
    @Column(name = "classification_pattern", nullable = false, length = 8)
    @Builder.Default
    private String classificationPattern = "B";

    /** Array of primary-key column names, e.g. {"id"} or {"tenant_id","record_id"} */
    @Type(StringArrayType.class)
    @Column(name = "primary_key_columns", nullable = false, columnDefinition = "text[]")
    private String[] primaryKeyColumns;

    @Column(name = "basis_date_column", nullable = false, length = 255)
    private String basisDateColumn;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "default_sub_category_id", nullable = false)
    private RetentionSubCategory defaultSubCategory;

    @Column(name = "registered_by", nullable = false, length = 255)
    private String registeredBy;

    @Column(name = "registered_at", nullable = false)
    @Builder.Default
    private OffsetDateTime registeredAt = OffsetDateTime.now();
}
