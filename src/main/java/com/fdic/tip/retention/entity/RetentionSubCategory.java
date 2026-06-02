package com.fdic.tip.retention.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * tip_retention_sub_categories — leaf-level retention buckets.
 * Each sub-category has a retention_duration_value + unit that define
 * how long classified content must be kept.
 */
@Entity
@Table(name = "tip_retention_sub_categories",
       uniqueConstraints = @UniqueConstraint(columnNames = {"category_id", "code"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RetentionSubCategory extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private RetentionCategory category;

    @Column(name = "code", nullable = false, length = 64)
    private String code;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "retention_duration_value", nullable = false)
    private Integer retentionDurationValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "retention_duration_unit", nullable = false, length = 16)
    private DurationUnit retentionDurationUnit;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    @Builder.Default
    private SubCategoryStatus status = SubCategoryStatus.draft;

    @Column(name = "has_ever_held_content", nullable = false)
    @Builder.Default
    private Boolean hasEverHeldContent = false;

    public enum DurationUnit {
        days, months, years
    }

    public enum SubCategoryStatus {
        active, draft, inactive
    }
}
