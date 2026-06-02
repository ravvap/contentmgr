package gov.fdic.tip.retention.service;

import gov.fdic.tip.retention.domain.*;
import gov.fdic.tip.retention.dto.TaxonomyDtos.*;
import gov.fdic.tip.retention.exception.InvalidTaxonomyException;
import gov.fdic.tip.retention.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class TaxonomyManagementService {

    private final CategoryRepository categoryRepo;
    private final SubCategoryRepository subCategoryRepo;
    private final OperationalTableRegistrationRepository tableRepo;

    public TaxonomyManagementService(CategoryRepository categoryRepo, SubCategoryRepository subCategoryRepo, OperationalTableRegistrationRepository tableRepo) {
        this.categoryRepo = categoryRepo;
        this.subCategoryRepo = subCategoryRepo;
        this.tableRepo = tableRepo;
    }

    @Transactional
    public Category createCategory(CategoryRequest req, String userId) {
        Category cat = new Category();
        cat.setId(UUID.randomUUID());
        cat.setCode(req.code());
        cat.setName(req.name());
        cat.setDescription(req.description());
        cat.setCreatedBy(userId);
        return categoryRepo.save(cat);
    }

    @Transactional
    public Category updateCategoryStatus(UUID id, StatusUpdateRequest req, String userId) {
        Category cat = categoryRepo.findById(id)
            .orElseThrow(() -> new InvalidTaxonomyException("Category not found"));
        
        // Validation Guardrail: Lock structural configuration states if lineage has context
        if (cat.getHasEverHeldContent() && "draft".equals(req.status())) {
            throw new InvalidTaxonomyException("Cannot revert Category to draft: it contains active document bindings.");
        }
        
        cat.setStatus(req.status());
        cat.setUpdatedAt(OffsetDateTime.now());
        cat.setUpdatedBy(userId);
        return categoryRepo.save(cat);
    }

    @Transactional
    public void deleteCategory(UUID id, String userId) {
        Category cat = categoryRepo.findById(id)
            .orElseThrow(() -> new InvalidTaxonomyException("Category not found"));
        
        if (cat.getHasEverHeldContent()) {
            throw new InvalidTaxonomyException("Defensive Deletion Block: Category has functional references.");
        }
        
        cat.setDeletedAt(OffsetDateTime.now());
        cat.setDeletedBy(userId);
        categoryRepo.save(cat); // Triggers soft delete column updates
    }

    @Transactional
    public SubCategory createSubCategory(SubCategoryRequest req, String userId) {
        Category parent = categoryRepo.findById(req.categoryId())
            .orElseThrow(() -> new InvalidTaxonomyException("Parent category does not exist."));

        SubCategory sub = new SubCategory();
        sub.setId(UUID.randomUUID());
        sub.setCategoryId(parent.getId());
        sub.setCode(req.code());
        sub.setName(req.name());
        sub.setDescription(req.description());
        sub.setRetentionDurationValue(req.retentionDurationValue());
        sub.setRetentionDurationUnit(req.retentionDurationUnit());
        sub.setCreatedBy(userId);
        return subCategoryRepo.save(sub);
    }

    @Transactional
    public OperationalTableRegistration registerTable(TableRegistrationRequest req, String userId) {
        OperationalTableRegistration reg = new OperationalTableRegistration();
        reg.setId(UUID.randomUUID());
        reg.setSchemaName(req.schemaName());
        reg.setTableName(req.tableName());
        reg.setPrimaryKeyColumns(req.primaryKeyColumns());
        reg.setBasisDateColumn(req.basisDateColumn());
        reg.setDefaultSubCategoryId(req.defaultSubCategoryId());
        reg.setRegisteredBy(userId);
        reg.setCreatedBy(userId);
        return tableRepo.save(reg);
    }
}