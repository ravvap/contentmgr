package gov.fdic.tip.retention.dto;

import jakarta.validation.constraints.*;
import java.util.List;
import java.util.UUID;

public class TaxonomyDtos {

    public record CategoryRequest(
        @NotBlank @Size(max = 50) String code,
        @NotBlank @Size(max = 255) String name,
        String description
    ) {}

    public record SubCategoryRequest(
        @NotNull UUID categoryId,
        @NotBlank @Size(max = 50) String code,
        @NotBlank @Size(max = 255) String name,
        String description,
        @NotNull @Positive Integer retentionDurationValue,
        @NotBlank @Pattern(regexp = "^(days|months|years)$") String retentionDurationUnit
    ) {}

    public record TableRegistrationRequest(
        @NotBlank String schemaName,
        @NotBlank String tableName,
        @NotEmpty List<String> primaryKeyColumns,
        @NotBlank String basisDateColumn,
        UUID defaultSubCategoryId
    ) {}
    
    public record StatusUpdateRequest(
        @NotBlank @Pattern(regexp = "^(draft|active)$") String status
    ) {}
}