package com.fdic.tip.retention.service;

import com.fdic.tip.retention.dto.request.CreateCategoryRequest;
import com.fdic.tip.retention.dto.response.CategoryResponse;
import com.fdic.tip.retention.entity.RetentionCategory;
import com.fdic.tip.retention.exception.DuplicateCodeException;
import com.fdic.tip.retention.exception.ResourceNotFoundException;
import com.fdic.tip.retention.repository.RetentionCategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Taxonomy Category management (Appendix A.1).
 * In the lean MVP taxonomy changes happen via database migration scripts,
 * but this service provides the API layer for administrative use.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RetentionCategoryService {

    private final RetentionCategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll().stream()
                .filter(c -> c.getDeletedAt() == null)
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(UUID id) {
        return toResponse(requireCategory(id));
    }

    @Transactional
    public CategoryResponse create(CreateCategoryRequest req) {
        if (categoryRepository.existsByCode(req.getCode())) {
            throw new DuplicateCodeException("Category", req.getCode());
        }
        RetentionCategory category = RetentionCategory.builder()
                .code(req.getCode())
                .name(req.getName())
                .description(req.getDescription())
                .status(req.getStatus() != null
                        ? RetentionCategory.CategoryStatus.valueOf(req.getStatus())
                        : RetentionCategory.CategoryStatus.draft)
                .build();
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse updateStatus(UUID id, String newStatus) {
        RetentionCategory category = requireCategory(id);
        category.setStatus(RetentionCategory.CategoryStatus.valueOf(newStatus));
        return toResponse(categoryRepository.save(category));
    }

    private RetentionCategory requireCategory(UUID id) {
        return categoryRepository.findById(id)
                .filter(c -> c.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }

    private CategoryResponse toResponse(RetentionCategory c) {
        return CategoryResponse.builder()
                .id(c.getId())
                .code(c.getCode())
                .name(c.getName())
                .description(c.getDescription())
                .status(c.getStatus().name())
                .hasEverHeldContent(c.getHasEverHeldContent())
                .createdAt(c.getCreatedAt())
                .createdBy(c.getCreatedBy())
                .updatedAt(c.getUpdatedAt())
                .updatedBy(c.getUpdatedBy())
                .build();
    }
}
