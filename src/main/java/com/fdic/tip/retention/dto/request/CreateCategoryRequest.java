package com.fdic.tip.retention.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * Request to create a retention Category (taxonomy seed, Appendix A.1).
 */
@Data
public class CreateCategoryRequest {

    @NotBlank @Size(max = 64)
    private String code;

    @NotBlank @Size(max = 255)
    private String name;

    private String description;

    /** If omitted, defaults to 'draft'. Must be set to 'active' explicitly. */
    private String status;
}
