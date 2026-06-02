package gov.fdic.tip.retention.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import java.util.UUID;

@Entity
@Table(name = "tip_categories")
@SQLDelete(sql = "UPDATE tip_retention.tip_categories SET deleted_at = NOW(), deleted_by = CURRENT_USER WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
public class Category extends BaseAuditEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 50)
    private String status = "draft"; // draft, active

    @Column(name = "has_ever_held_content", nullable = false)
    private Boolean hasEverHeldContent = false;

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Boolean getHasEverHeldContent() { return hasEverHeldContent; }
    public void setHasEverHeldContent(Boolean hasEverHeldContent) { this.hasEverHeldContent = hasEverHeldContent; }
}