package com.system.workbook.infrastructure.dto;

import lombok.Data;

@Data
public class WorkbookShareResponse {
    private Long id;
    private Long workbookId;
    private String sharedWithEmail;
}
