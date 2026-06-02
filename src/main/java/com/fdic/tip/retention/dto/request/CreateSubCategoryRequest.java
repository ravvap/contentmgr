package com.fdic.tip.retention.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateSubCategoryRequest {

    @NotNull
    private UUID categoryId;

    @NotBlank @Size(max = 64)
    private String code;

    @NotBlank @Size(max = 255)
    private String name;

    private String description;

    @NotNull @Min(1)
    private Integer retentionDurationValue;

    @NotBlank @Pattern(regexp = "days|months|years")
    private String retentionDurationUnit;

    /** If omitted, defaults to 'draft'. */
    private String status;
}
