package com.system.workbook.infrastructure.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateWorkbookRequest {
    @NotBlank(message = "Workbook name is mandatory")
    @Size(min = 3, max = 100, message = "Workbook name must be between 3 and 100 characters")
    private String name;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;
}
