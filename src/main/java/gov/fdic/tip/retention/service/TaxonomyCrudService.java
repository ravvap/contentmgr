package gov.fdic.tip.retention.service;

import gov.fdic.tip.retention.domain.*;
import gov.fdic.tip.retention.dto.TaxonomyDtos.*;
import gov.fdic.tip.retention.exception.InvalidTaxonomyException;
import gov.fdic.tip.retention.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TaxonomyCrudService {

    private final CategoryRepository categoryRepo;
    private final SubCategoryRepository subCategoryRepo;
    private final OperationalTableRegistrationRepository tableRepo;

    public TaxonomyCrudService(CategoryRepository categoryRepo, 
                               SubCategoryRepository subCategoryRepo, 
                               OperationalTableRegistrationRepository tableRepo) {
        this.categoryRepo = categoryRepo;
        this.subCategoryRepo = subCategoryRepo;
        this.tableRepo = tableRepo;
    }

    // ==========================================
    // CATEGORY CRUD
    // ==========================================

    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryRepo.findAll();
    }

    @Transactional(readOnly = true)
    public Category getCategoryById(UUID id) {
        return categoryRepo.findById(id)
                .orElseThrow(() -> new InvalidTaxonomyException("Category not found with ID: " + id));
    }

    @Transactional
    public Category createCategory(CategoryRequest req, String userId) {
        Category cat = new Category();
        cat.setId(UUID.randomUUID());
        cat.setCode(req.code());
        cat.setName(req.name());
        cat.setDescription(req.description());
        cat.setStatus("draft");
        cat.setCreatedBy(userId);
        return categoryRepo.save(cat);
    }

    @Transactional
    public Category updateCategory(UUID id, CategoryRequest req, String userId) {
        Category cat = getCategoryById(id);
        if (cat.getHasEverHeldContent()) {
            throw new InvalidTaxonomyException("Immutable Guardrail: Category structure cannot be updated because active records reference it.");
        }
        cat.setCode(req.code());
        cat.setName(req.name());
        cat.setDescription(req.description());
        cat.setUpdatedAt(OffsetDateTime.now());
        cat.setUpdatedBy(userId);
        return categoryRepo.save(cat);
    }

    @Transactional
    public Category patchCategoryStatus(UUID id, StatusUpdateRequest req, String userId) {
        Category cat = getCategoryById(id);
        if (cat.getHasEverHeldContent() && "draft".equals(req.status())) {
            throw new InvalidTaxonomyException("Validation Guardrail: Cannot revert Category to draft state while live document bindings exist.");
        }
        cat.setStatus(req.status());
        cat.setUpdatedAt(OffsetDateTime.now());
        cat.setUpdatedBy(userId);
        return categoryRepo.save(cat);
    }

    @Transactional
    public void deleteCategory(UUID id, String userId) {
        Category cat = getCategoryById(id);
        if (cat.getHasEverHeldContent()) {
            throw new InvalidTaxonomyException("Defensive Deletion Block: Cannot delete Category because it contains immutable historical retention lineages.");
        }
        cat.setDeletedAt(OffsetDateTime.now());
        cat.setDeletedBy(userId);
        categoryRepo.save(cat); // Executes Hibernate Soft-Delete updating columns
    }

    // ==========================================
    // SUB-CATEGORY CRUD
    // ==========================================

    @Transactional(readOnly = true)
    public List<SubCategory> getAllSubCategories() {
        return subCategoryRepo.findAll();
    }

    @Transactional(readOnly = true)
    public SubCategory getSubCategoryById(UUID id) {
        return subCategoryRepo.findById(id)
                .orElseThrow(() -> new InvalidTaxonomyException("Sub-Category not found with ID: " + id));
    }

    @Transactional
    public SubCategory createSubCategory(SubCategoryRequest req, String userId) {
        Category parent = getCategoryById(req.categoryId());
        
        SubCategory sub = new SubCategory();
        sub.setId(UUID.randomUUID());
        sub.setCategoryId(parent.getId());
        sub.setCode(req.code());
        sub.setName(req.name());
        sub.setDescription(req.description());
        sub.setRetentionDurationValue(req.retentionDurationValue());
        sub.setRetentionDurationUnit(req.retentionDurationUnit());
        sub.setStatus("draft");
        sub.setCreatedBy(userId);
        return subCategoryRepo.save(sub);
    }

    @Transactional
    public SubCategory updateSubCategory(UUID id, SubCategoryRequest req, String userId) {
        SubCategory sub = getSubCategoryById(id);
        if (sub.getHasEverHeldContent()) {
            throw new InvalidTaxonomyException("Immutable Guardrail: Sub-Category cannot be updated because active records reference it.");
        }
        sub.setCategoryId(req.categoryId());
        sub.setCode(req.code());
        sub.setName(req.name());
        sub.setDescription(req.description());
        sub.setRetentionDurationValue(req.retentionDurationValue());
        sub.setRetentionDurationUnit(req.retentionDurationUnit());
        sub.setUpdatedAt(OffsetDateTime.now());
        sub.setUpdatedBy(userId);
        return subCategoryRepo.save(sub);
    }

    @Transactional
    public SubCategory patchSubCategoryStatus(UUID id, StatusUpdateRequest req, String userId) {
        SubCategory sub = getSubCategoryById(id);
        if (sub.getHasEverHeldContent() && "draft".equals(req.status())) {
            throw new InvalidTaxonomyException("Validation Guardrail: Cannot revert Sub-Category to draft while live document bindings exist.");
        }
        sub.setStatus(req.status());
        sub.setUpdatedAt(OffsetDateTime.now());
        sub.setUpdatedBy(userId);
        return subCategoryRepo.save(sub);
    }

    @Transactional
    public void deleteSubCategory(UUID id, String userId) {
        SubCategory sub = getSubCategoryById(id);
        if (sub.getHasEverHeldContent()) {
            throw new InvalidTaxonomyException("Defensive Deletion Block: Cannot delete Sub-Category because it contains immutable historical retention lineages.");
        }
        sub.setDeletedAt(OffsetDateTime.now());
        sub.setDeletedBy(userId);
        subCategoryRepo.save(sub);
    }

    // ==========================================
    // OPERATIONAL TABLE REGISTRATION CRUD
    // ==========================================

    @Transactional(readOnly = true)
    public List<OperationalTableRegistration> getAllTableRegistrations() {
        return tableRepo.findAll();
    }

    @Transactional(readOnly = true)
    public OperationalTableRegistration getTableRegistrationById(UUID id) {
        return tableRepo.findById(id)
                .orElseThrow(() -> new InvalidTaxonomyException("Registration entity profile not found with ID: " + id));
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

    @Transactional
    public OperationalTableRegistration updateTableRegistration(UUID id, TableRegistrationRequest req, String userId) {
        OperationalTableRegistration reg = getTableRegistrationById(id);
        reg.setSchemaName(req.schemaName());
        reg.setTableName(req.tableName());
        reg.setPrimaryKeyColumns(req.primaryKeyColumns());
        reg.setBasisDateColumn(req.basisDateColumn());
        reg.setDefaultSubCategoryId(req.defaultSubCategoryId());
        reg.setUpdatedAt(OffsetDateTime.now());
        reg.setUpdatedBy(userId);
        return tableRepo.save(reg);
    }

    @Transactional
    public void unregisterTable(UUID id, String userId) {
        OperationalTableRegistration reg = getTableRegistrationById(id);
        reg.setDeletedAt(OffsetDateTime.now());
        reg.setDeletedBy(userId);
        tableRepo.save(reg);
    }
}