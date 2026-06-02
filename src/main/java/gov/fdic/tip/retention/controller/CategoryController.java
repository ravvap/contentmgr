package gov.fdic.tip.retention.controller;

import gov.fdic.tip.retention.domain.Category;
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
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final TaxonomyCrudService crudService;

    public CategoryController(TaxonomyCrudService crudService) {
        this.crudService = crudService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_taxonomies.read')")
    public ResponseEntity<List<Category>> readAll() {
        return ResponseEntity.ok(crudService.getAllCategories());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_taxonomies.read')")
    public ResponseEntity<Category> readById(@PathVariable UUID id) {
        return ResponseEntity.ok(crudService.getCategoryById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_taxonomies.write')")
    public ResponseEntity<Category> create(@Valid @RequestBody CategoryRequest request, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(crudService.createCategory(request, jwt.getSubject()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_taxonomies.write')")
    public ResponseEntity<Category> update(@PathVariable UUID id, @Valid @RequestBody CategoryRequest request, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(crudService.updateCategory(id, request, jwt.getSubject()));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('SCOPE_taxonomies.write')")
    public ResponseEntity<Category> patchStatus(@PathVariable UUID id, @Valid @RequestBody StatusUpdateRequest request, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(crudService.patchCategoryStatus(id, request, jwt.getSubject()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_taxonomies.write')")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        crudService.deleteCategory(id, jwt.getSubject());
        return ResponseEntity.noContent().build();
    }
}