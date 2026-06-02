package com.fdic.tip.retention.controller;

import com.fdic.tip.retention.dto.request.DocumentPromotionRequest;
import com.fdic.tip.retention.dto.response.DocumentPromotionResponse;
import com.fdic.tip.retention.service.DocumentPromotionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * POST /api/v1/cm/documents  — US-1.13-Lean Classify Document at Creation.
 *
 * AC-2: Caller must authenticate via Entra OAuth2 client_credentials flow.
 *       The service principal's OID must appear in the allowlist stored in
 *       tip_retention_configuration (checked by DocumentPromotionService).
 *       Human-user tokens are rejected; unauthenticated requests → 401.
 *
 * AC-3/4: Validation and eligibility computation are handled by the DB trigger.
 *         SQLSTATE 23503 → HTTP 422 (sub-cat not found)
 *         SQLSTATE 23514 → HTTP 422 (sub-cat or parent category inactive)
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/cm/documents")
@RequiredArgsConstructor
public class DocumentPromotionController {

    private final DocumentPromotionService promotionService;

    /**
     * Promotes one attachment into long-term retention.
     *
     * @param jwt  the Entra-issued JWT (client_credentials flow; must be a service principal)
     * @param req  validated request body
     * @return 200 OK with cmDocumentId and computed eligibility metadata
     */
    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_cm.documents.promote')")
    public ResponseEntity<DocumentPromotionResponse> promote(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody DocumentPromotionRequest req) {

        // Extract service-principal OID from the 'oid' claim (Entra JWT standard claim)
        String oid = jwt.getClaimAsString("oid");

        log.info("Document promotion request from principal oid={} sourceSystem={} sourceRef={}",
                oid, req.getSourceSystem(), req.getSourceReference());

        DocumentPromotionResponse response = promotionService.promote(req, oid);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.getCmDocumentId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_cm.documents.promote')")
    public ResponseEntity<DocumentPromotionResponse> getById(
            @PathVariable java.util.UUID id) {
        // Minimal read-back so upstream modules can re-query if needed
        throw new UnsupportedOperationException("GET not required by lean MVP — use the 200 response body");
    }
}
