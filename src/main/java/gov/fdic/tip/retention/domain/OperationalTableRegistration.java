package gov.fdic.tip.retention.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "tip_operational_table_registrations", schema = "tip_retention")
@SQLDelete(sql = "UPDATE tip_retention.tip_operational_table_registrations SET deleted_at = NOW(), deleted_by = CURRENT_USER WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
public class OperationalTableRegistration extends BaseAuditEntity {

    @Id
    private UUID id;

    @Column(name = "schema_name", nullable = false, length = 100)
    private String schemaName;

    @Column(name = "table_name", nullable = false, length = 100)
    private String tableName;

    @Column(name = "classification_pattern", nullable = false, length = 1)
    private String classificationPattern = "B";

    @ElementCollection
    @CollectionTable(name = "tip_operational_table_pk_cols", schema = "tip_retention", joinColumns = @JoinColumn(name = "registration_id"))
    @Column(name = "column_name")
    private List<String> primaryKeyColumns;

    @Column(name = "basis_date_column", nullable = false, length = 100)
    private String basisDateColumn;

    @Column(name = "default_sub_category_id")
    private UUID defaultSubCategoryId;

    @Column(name = "registered_by", nullable = false, length = 100)
    private String registeredBy;

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getSchemaName() { return schemaName; }
    public void setSchemaName(String schemaName) { this.schemaName = schemaName; }
    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }
    public String getClassificationPattern() { return classificationPattern; }
    public void setClassificationPattern(String classificationPattern) { this.classificationPattern = classificationPattern; }
    public List<String> getPrimaryKeyColumns() { return primaryKeyColumns; }
    public void setPrimaryKeyColumns(List<String> primaryKeyColumns) { this.primaryKeyColumns = primaryKeyColumns; }
    public String getBasisDateColumn() { return basisDateColumn; }
    public void setBasisDateColumn(String basisDateColumn) { this.basisDateColumn = basisDateColumn; }
    public UUID getDefaultSubCategoryId() { return defaultSubCategoryId; }
    public void setDefaultSubCategoryId(UUID defaultSubCategoryId) { this.defaultSubCategoryId = defaultSubCategoryId; }
    public String getRegisteredBy() { return registeredBy; }
    public void setRegisteredBy(String registeredBy) { this.registeredBy = registeredBy; }
}