package com.fdic.tip.retention.controller;

import com.fdic.tip.retention.dto.response.AuditArchiveResponse;
import com.fdic.tip.retention.service.AuditArchiveService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Audit query endpoints (Appendix A.5).
 * In the lean MVP auditors also query tip_retention_audit_archive directly
 * via SQL or Power BI; these endpoints provide the same data via HTTP.
 */
@RestController
@RequestMapping("/api/v1/retention/audit")
@RequiredArgsConstructor
public class AuditArchiveController {

    private final AuditArchiveService auditService;

    /** Document classification events by sub-category and optional date range. */
    @GetMapping("/by-sub-category/{subCategoryId}")
    @PreAuthorize("hasAuthority('SCOPE_retention.audit')")
    public ResponseEntity<Page<AuditArchiveResponse>> bySubCategory(
            @PathVariable UUID subCategoryId,
            @PageableDefault(size = 50) Pageable pageable) {
        return ResponseEntity.ok(auditService.findBySubCategory(subCategoryId, pageable));
    }

    /** Operational-record classification events by schema and table. */
    @GetMapping("/by-table")
    @PreAuthorize("hasAuthority('SCOPE_retention.audit')")
    public ResponseEntity<Page<AuditArchiveResponse>> byTable(
            @RequestParam String schemaName,
            @RequestParam String tableName,
            @PageableDefault(size = 50) Pageable pageable) {
        return ResponseEntity.ok(auditService.findByTable(schemaName, tableName, pageable));
    }

    /** Classification volume by source system. */
    @GetMapping("/by-source-system/{sourceSystem}")
    @PreAuthorize("hasAuthority('SCOPE_retention.audit')")
    public ResponseEntity<Page<AuditArchiveResponse>> bySourceSystem(
            @PathVariable String sourceSystem,
            @PageableDefault(size = 50) Pageable pageable) {
        return ResponseEntity.ok(auditService.findBySourceSystem(sourceSystem, pageable));
    }

    /** Date-range query — most common audit lookup. */
    @GetMapping("/by-date-range")
    @PreAuthorize("hasAuthority('SCOPE_retention.audit')")
    public ResponseEntity<Page<AuditArchiveResponse>> byDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to,
            @PageableDefault(size = 50) Pageable pageable) {
        return ResponseEntity.ok(auditService.findByDateRange(from, to, pageable));
    }
}
