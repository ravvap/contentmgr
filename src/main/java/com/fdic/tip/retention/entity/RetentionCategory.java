package com.fdic.tip.retention.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * tip_retention_categories — top-level retention groupings (e.g. "Examination Records").
 * status must be explicitly set to 'active'; default from DB is 'draft'.
 */
@Entity
@Table(name = "tip_retention_categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RetentionCategory extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "code", nullable = false, unique = true, length = 64)
    private String code;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    @Builder.Default
    private CategoryStatus status = CategoryStatus.draft;

    @Column(name = "has_ever_held_content", nullable = false)
    @Builder.Default
    private Boolean hasEverHeldContent = false;

    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Builder.Default
    private List<RetentionSubCategory> subCategories = new ArrayList<>();

    public enum CategoryStatus {
        active, draft, inactive
    }
}
