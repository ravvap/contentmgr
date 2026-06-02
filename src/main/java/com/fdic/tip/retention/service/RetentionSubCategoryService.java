package com.fdic.tip.retention.service;

import com.fdic.tip.retention.dto.request.CreateSubCategoryRequest;
import com.fdic.tip.retention.dto.response.SubCategoryResponse;
import com.fdic.tip.retention.entity.RetentionCategory;
import com.fdic.tip.retention.entity.RetentionSubCategory;
import com.fdic.tip.retention.exception.DuplicateCodeException;
import com.fdic.tip.retention.exception.ResourceNotFoundException;
import com.fdic.tip.retention.repository.RetentionCategoryRepository;
import com.fdic.tip.retention.repository.RetentionSubCategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RetentionSubCategoryService {

    private final RetentionSubCategoryRepository subCategoryRepository;
    private final RetentionCategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<SubCategoryResponse> findByCategoryId(UUID categoryId) {
        return subCategoryRepository.findByCategoryId(categoryId).stream()
                .filter(sc -> sc.getDeletedAt() == null)
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SubCategoryResponse findById(UUID id) {
        return toResponse(requireSubCategory(id));
    }

    @Transactional
    public SubCategoryResponse create(CreateSubCategoryRequest req) {
        RetentionCategory category = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", req.getCategoryId()));

        if (subCategoryRepository.findByCategoryIdAndCode(req.getCategoryId(), req.getCode()).isPresent()) {
            throw new DuplicateCodeException("SubCategory", req.getCode());
        }

        RetentionSubCategory sc = RetentionSubCategory.builder()
                .category(category)
                .code(req.getCode())
                .name(req.getName())
                .description(req.getDescription())
                .retentionDurationValue(req.getRetentionDurationValue())
                .retentionDurationUnit(RetentionSubCategory.DurationUnit.valueOf(req.getRetentionDurationUnit()))
                .status(req.getStatus() != null
                        ? RetentionSubCategory.SubCategoryStatus.valueOf(req.getStatus())
                        : RetentionSubCategory.SubCategoryStatus.draft)
                .build();
        return toResponse(subCategoryRepository.save(sc));
    }

    @Transactional
    public SubCategoryResponse updateStatus(UUID id, String newStatus) {
        RetentionSubCategory sc = requireSubCategory(id);
        sc.setStatus(RetentionSubCategory.SubCategoryStatus.valueOf(newStatus));
        return toResponse(subCategoryRepository.save(sc));
    }

    private RetentionSubCategory requireSubCategory(UUID id) {
        return subCategoryRepository.findById(id)
                .filter(sc -> sc.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("SubCategory", id));
    }

    private SubCategoryResponse toResponse(RetentionSubCategory sc) {
        return SubCategoryResponse.builder()
                .id(sc.getId())
                .categoryId(sc.getCategory().getId())
                .code(sc.getCode())
                .name(sc.getName())
                .description(sc.getDescription())
                .retentionDurationValue(sc.getRetentionDurationValue())
                .retentionDurationUnit(sc.getRetentionDurationUnit().name())
                .status(sc.getStatus().name())
                .hasEverHeldContent(sc.getHasEverHeldContent())
                .createdAt(sc.getCreatedAt())
                .createdBy(sc.getCreatedBy())
                .updatedAt(sc.getUpdatedAt())
                .updatedBy(sc.getUpdatedBy())
                .build();
    }
}
