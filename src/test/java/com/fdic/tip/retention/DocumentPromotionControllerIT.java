package com.fdic.tip.retention;

import com.fdic.tip.retention.dto.request.DocumentPromotionRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration test using Testcontainers (real PostgreSQL).
 * Validates the full request → trigger → response flow for US-1.13-Lean.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class DocumentPromotionControllerIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("tip_retention_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        // Disable Entra JWT validation in tests
        registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri",
                () -> "https://test.example.com/");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void promote_withValidPayload_returns201AndEligibilityDate() throws Exception {
        DocumentPromotionRequest req = new DocumentPromotionRequest();
        req.setSourceSystem("examination_workflow");
        req.setSourceReference("finding:EW-2026-0314-finding-1");
        // Uses the seeded sub-category from V3 migration
        req.setSubCategoryId(UUID.fromString("8f9a2c3d-0000-0000-0000-000000000002"));
        req.setBasisDate(LocalDate.of(2026, 5, 29));
        req.setFilename("finding-1-summary.pdf");
        req.setSizeBytes(1048576L);
        req.setSha256("a3f5c0" + "a".repeat(58)); // 64-char hex placeholder
        req.setUploadedByUserId("examiner_jdoe");

        mockMvc.perform(post("/api/v1/cm/documents")
                .with(jwt()
                        .jwt(j -> j
                                .claim("oid", "test-service-principal-oid")
                                .claim("scp", "cm.documents.promote")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cmDocumentId").isNotEmpty())
                .andExpect(jsonPath("$.eligibilityDate").value("2051-05-29"))
                .andExpect(jsonPath("$.retentionEvaluatedAt").isNotEmpty());
    }

    @Test
    void promote_withInvalidSubCategory_returns422() throws Exception {
        DocumentPromotionRequest req = new DocumentPromotionRequest();
        req.setSourceSystem("examination_workflow");
        req.setSourceReference("finding:EW-9999-0001-finding-1");
        req.setSubCategoryId(UUID.randomUUID()); // non-existent
        req.setBasisDate(LocalDate.now());
        req.setFilename("test.pdf");
        req.setSizeBytes(1024L);
        req.setSha256("b".repeat(64));
        req.setUploadedByUserId("test_user");

        mockMvc.perform(post("/api/v1/cm/documents")
                .with(jwt()
                        .jwt(j -> j
                                .claim("oid", "test-service-principal-oid")
                                .claim("scp", "cm.documents.promote")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void promote_withoutAuthentication_returns401() throws Exception {
        mockMvc.perform(post("/api/v1/cm/documents")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isUnauthorized());
    }
}
