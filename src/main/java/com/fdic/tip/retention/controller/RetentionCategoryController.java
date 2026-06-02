package com.fdic.tip.retention.controller;

import com.fdic.tip.retention.dto.request.CreateCategoryRequest;
import com.fdic.tip.retention.dto.response.CategoryResponse;
import com.fdic.tip.retention.service.RetentionCategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Taxonomy Category management endpoints (Appendix A.1).
 * Restricted to retention administrators.
 */
@RestController
@RequestMapping("/api/v1/retention/categories")
@RequiredArgsConstructor
public class RetentionCategoryController {

    private final RetentionCategoryService categoryService;

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_retention.admin')")
    public ResponseEntity<List<CategoryResponse>> listAll() {
        return ResponseEntity.ok(categoryService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_retention.admin')")
    public ResponseEntity<CategoryResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(categoryService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_retention.admin')")
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CreateCategoryRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.create(req));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('SCOPE_retention.admin')")
    public ResponseEntity<CategoryResponse> updateStatus(
            @PathVariable UUID id,
            @RequestParam String status) {
        return ResponseEntity.ok(categoryService.updateStatus(id, status));
    }
}
