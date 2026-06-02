package com.fdic.tip.retention.entity;

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

/**
 * tip_retention_configuration — key-value configuration.
 *
 * The key 'cm_documents.authorized_promotion_services' holds a JSONB array
 * of Entra service-principal OIDs permitted to call POST /api/v1/cm/documents.
 */
@Entity
@Table(name = "tip_retention_configuration")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RetentionConfiguration extends AuditableEntity {

    @Id
    @Column(name = "key", length = 255)
    private String key;

    /**
     * JSONB value. Stored as String here; ServicePrincipalAllowlist
     * deserialises it as needed.
     */
    @Type(JsonBinaryType.class)
    @Column(name = "value", nullable = false, columnDefinition = "jsonb")
    private String value;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
}
