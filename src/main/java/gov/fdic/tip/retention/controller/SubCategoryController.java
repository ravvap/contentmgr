package gov.fdic.tip.retention.controller;

import gov.fdic.tip.retention.domain.SubCategory;
import gov.fdic.tip.retention.dto.TaxonomyDtos.*;
import gov.fdic.tip.retention.service.TaxonomyCrudService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sub-categories")
public class SubCategoryController {

    private final TaxonomyCrudService crudService;

    public SubCategoryController(TaxonomyCrudService crudService) {
        this.crudService = crudService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_taxonomies.read')")
    public ResponseEntity<List<SubCategory>> readAll() {
        return ResponseEntity.ok(crudService.getAllSubCategories());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_taxonomies.read')")
    public ResponseEntity<SubCategory> readById(@PathVariable UUID id) {
        return ResponseEntity.ok(crudService.getSubCategoryById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_taxonomies.write')")
    public ResponseEntity<SubCategory> create(@Valid @RequestBody SubCategoryRequest request, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(crudService.createSubCategory(request, jwt.getSubject()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_taxonomies.write')")
    public ResponseEntity<SubCategory> update(@PathVariable UUID id, @Valid @RequestBody SubCategoryRequest request, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(crudService.updateSubCategory(id, request, jwt.getSubject()));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('SCOPE_taxonomies.write')")
    public ResponseEntity<SubCategory> patchStatus(@PathVariable UUID id, @Valid @RequestBody StatusUpdateRequest request, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(crudService.patchSubCategoryStatus(id, request, jwt.getSubject()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_taxonomies.write')")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        crudService.deleteSubCategory(id, jwt.getSubject());
        return ResponseEntity.noContent().build();
    }
}