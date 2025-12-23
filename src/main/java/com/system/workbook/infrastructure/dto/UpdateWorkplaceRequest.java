package com.system.workbook.infrastructure.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDate;

@Data
public class UpdateWorkplaceRequest {
    @NotBlank(message = "Company name is mandatory")
    @Size(min = 2, max = 100, message = "Company name must be between 2 and 100 characters")
    private String companyName;

    @NotBlank(message = "Position title is mandatory")
    @Size(min = 2, max = 100, message = "Position title must be between 2 and 100 characters")
    private String positionTitle;

    @NotNull(message = "Start date is mandatory")
    @PastOrPresent(message = "Start date cannot be in the future")
    private LocalDate startDate;

    @PastOrPresent(message = "End date cannot be in the future")
    private LocalDate endDate;
}