package com.fdic.tip.retention.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fdic.tip.retention.entity.RetentionConfiguration;
import com.fdic.tip.retention.repository.RetentionConfigurationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Cached allowlist of Entra service-principal OIDs authorized to call
 * POST /api/v1/cm/documents (AC-2, US-1.13-Lean).
 *
 * The value is stored in tip_retention_configuration under the key
 * 'cm_documents.authorized_promotion_services' as a JSONB array of strings.
 * It is refreshed every 60 seconds so a newly added OID takes effect
 * without a restart.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ServicePrincipalAllowlist {

    public static final String CONFIG_KEY = "cm_documents.authorized_promotion_services";

    private final RetentionConfigurationRepository configRepository;
    private final ObjectMapper objectMapper;

    private final AtomicReference<List<String>> cachedOids =
            new AtomicReference<>(Collections.emptyList());

    @Scheduled(fixedDelayString = "${tip.allowlist.refresh-ms:60000}", initialDelay = 0)
    public void refresh() {
        try {
            RetentionConfiguration cfg = configRepository.findById(CONFIG_KEY).orElse(null);
            if (cfg == null) {
                log.warn("Allowlist config key '{}' not found; disabling promotion endpoint.", CONFIG_KEY);
                cachedOids.set(Collections.emptyList());
                return;
            }
            List<String> oids = objectMapper.readValue(cfg.getValue(), new TypeReference<>() {});
            cachedOids.set(oids);
            log.debug("Allowlist refreshed: {} OID(s)", oids.size());
        } catch (Exception e) {
            log.error("Failed to refresh service-principal allowlist", e);
        }
    }

    /**
     * Returns true iff the supplied OID is in the allowlist.
     *
     * @param servicePrincipalOid the 'oid' claim from the Entra JWT
     */
    public boolean contains(String servicePrincipalOid) {
        return servicePrincipalOid != null && cachedOids.get().contains(servicePrincipalOid);
    }
}
