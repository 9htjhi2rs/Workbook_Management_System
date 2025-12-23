package com.system.workbook.infrastructure.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class WorkbookResponse {
    private Long id;
    private String name;
    private String description; // Added description
    private String ownerEmail;
    private String accessType;
    private LocalDateTime createdAt;
}