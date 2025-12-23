package com.system.workbook.infrastructure.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ShareWorkbookRequest {
    @Email(message = "Invalid email format for shared user")
    @NotBlank(message = "Email of the user to share with is mandatory")
    private String sharedWithEmail;
}
