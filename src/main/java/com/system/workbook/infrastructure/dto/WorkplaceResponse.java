package com.system.workbook.infrastructure.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class WorkplaceResponse {
    private Long id;
    private String companyName;
    private String positionTitle;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long workbookId;
}