package com.fdic.tip.retention.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
public class SubCategoryResponse {
    private UUID id;
    private UUID categoryId;
    private String code;
    private String name;
    private String description;
    private Integer retentionDurationValue;
    private String retentionDurationUnit;
    private String status;
    private Boolean hasEverHeldContent;
    private OffsetDateTime createdAt;
    private String createdBy;
    private OffsetDateTime updatedAt;
    private String updatedBy;
}
