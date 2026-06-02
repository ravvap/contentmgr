package gov.fdic.tip.retention.controller;

import gov.fdic.tip.retention.domain.*;
import gov.fdic.tip.retention.dto.TaxonomyDtos.*;
import gov.fdic.tip.retention.service.TaxonomyManagementService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/retention-management")
public class TaxonomyManagementController {

    private final TaxonomyManagementService managementService;

    public TaxonomyManagementController(TaxonomyManagementService managementService) {
        this.managementService = managementService;
    }

    // --- CATEGORY ACTIONS ---
    @PostMapping("/categories")
    @PreAuthorize("hasAuthority('SCOPE_taxonomies.write')")
    public ResponseEntity<Category> createCategory(
            @Valid @RequestBody CategoryRequest request, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(managementService.createCategory(request, jwt.getSubject()));
    }

    @PatchMapping("/categories/{id}/status")
    @PreAuthorize("hasAuthority('SCOPE_taxonomies.write')")
    public ResponseEntity<Category> patchCategoryStatus(
            @PathVariable UUID id, @Valid @RequestBody StatusUpdateRequest request, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(managementService.updateCategoryStatus(id, request, jwt.getSubject()));
    }

    @DeleteMapping("/categories/{id}")
    @PreAuthorize("hasAuthority('SCOPE_taxonomies.write')")
    public ResponseEntity<Void> deleteCategory(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        managementService.deleteCategory(id, jwt.getSubject());
        return ResponseEntity.noContent().build();
    }

    // --- SUB-CATEGORY ACTIONS ---
    @PostMapping("/sub-categories")
    @PreAuthorize("hasAuthority('SCOPE_taxonomies.write')")
    public ResponseEntity<SubCategory> createSubCategory(
            @Valid @RequestBody SubCategoryRequest request, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(managementService.createSubCategory(request, jwt.getSubject()));
    }

    // --- PATTERN B DATABASE REGISTRATIONS ---
    @PostMapping("/table-registrations")
    @PreAuthorize("hasAuthority('SCOPE_registrations.write')")
    public ResponseEntity<OperationalTableRegistration> registerTable(
            @Valid @RequestBody TableRegistrationRequest request, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(managementService.registerTable(request, jwt.getSubject()));
    }
}