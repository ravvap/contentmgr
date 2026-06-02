package gov.fdic.tip.retention.controller;

import gov.fdic.tip.retention.domain.OperationalTableRegistration;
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
@RequestMapping("/api/v1/table-registrations")
public class TableRegistrationController {

    private final TaxonomyCrudService crudService;

    public TableRegistrationController(TaxonomyCrudService crudService) {
        this.crudService = crudService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_registrations.read')")
    public ResponseEntity<List<OperationalTableRegistration>> readAll() {
        return ResponseEntity.ok(crudService.getAllTableRegistrations());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_registrations.read')")
    public ResponseEntity<OperationalTableRegistration> readById(@PathVariable UUID id) {
        return ResponseEntity.ok(crudService.getTableRegistrationById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_registrations.write')")
    public ResponseEntity<OperationalTableRegistration> create(@Valid @RequestBody TableRegistrationRequest request, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(crudService.registerTable(request, jwt.getSubject()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_registrations.write')")
    public ResponseEntity<OperationalTableRegistration> update(@PathVariable UUID id, @Valid @RequestBody TableRegistrationRequest request, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(crudService.updateTableRegistration(id, request, jwt.getSubject()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_registrations.write')")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        crudService.unregisterTable(id, jwt.getSubject());
        return ResponseEntity.noContent().build();
    }
}