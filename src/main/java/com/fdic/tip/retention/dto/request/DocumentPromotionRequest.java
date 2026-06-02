package com.fdic.tip.retention.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Request body for POST /api/v1/cm/documents (US-1.13-Lean).
 * All eight fields are required (non-null).
 */
@Data
public class DocumentPromotionRequest {

    /** Upstream module identifier (e.g. "examination_workflow"). Max 64 chars. */
    @NotBlank
    @Size(max = 64)
    private String sourceSystem;

    /** Upstream-module-owned reference (e.g. "finding:EW-2026-0314-finding-1"). Max 255 chars. */
    @NotBlank
    @Size(max = 255)
    private String sourceReference;

    /** UUID of an active Sub-Category. */
    @NotNull
    private UUID subCategoryId;

    /** ISO 8601 date — the date retention counting starts from. */
    @NotNull
    private LocalDate basisDate;

    @NotBlank
    @Size(max = 512)
    private String filename;

    /** File size in bytes; must be > 0. */
    @NotNull
    @Min(1)
    private Long sizeBytes;

    /** SHA-256 hex string (exactly 64 hex characters). */
    @NotBlank
    @Pattern(regexp = "^[0-9a-fA-F]{64}$", message = "sha256 must be a 64-character hex string")
    private String sha256;

    /** ID of the human user who uploaded the file in the upstream module. */
    @NotBlank
    @Size(max = 255)
    private String uploadedByUserId;
}
