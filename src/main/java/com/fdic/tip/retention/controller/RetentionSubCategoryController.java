package com.fdic.tip.retention.controller;

import com.fdic.tip.retention.dto.request.CreateSubCategoryRequest;
import com.fdic.tip.retention.dto.response.SubCategoryResponse;
import com.fdic.tip.retention.service.RetentionSubCategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/retention/sub-categories")
@RequiredArgsConstructor
public class RetentionSubCategoryController {

    private final RetentionSubCategoryService subCategoryService;

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_retention.admin')")
    public ResponseEntity<List<SubCategoryResponse>> listByCategory(
            @RequestParam UUID categoryId) {
        return ResponseEntity.ok(subCategoryService.findByCategoryId(categoryId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_retention.admin')")
    public ResponseEntity<SubCategoryResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(subCategoryService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_retention.admin')")
    public ResponseEntity<SubCategoryResponse> create(@Valid @RequestBody CreateSubCategoryRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(subCategoryService.create(req));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('SCOPE_retention.admin')")
    public ResponseEntity<SubCategoryResponse> updateStatus(
            @PathVariable UUID id,
            @RequestParam String status) {
        return ResponseEntity.ok(subCategoryService.updateStatus(id, status));
    }
}
