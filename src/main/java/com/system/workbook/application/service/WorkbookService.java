package com.system.workbook.application.service;

import com.system.workbook.infrastructure.dto.CreateWorkbookRequest;
import com.system.workbook.infrastructure.dto.ShareWorkbookRequest;
import com.system.workbook.infrastructure.dto.UpdateWorkbookRequest;
import com.system.workbook.infrastructure.dto.WorkbookResponse;
import com.system.workbook.infrastructure.dto.WorkbookShareResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface WorkbookService {
    Page<WorkbookResponse> getUserWorkbooks(String userEmail, Pageable pageable);
    WorkbookResponse createWorkbook(String userEmail, CreateWorkbookRequest request);
    WorkbookResponse getWorkbookById(Long workbookId, String userEmail);
    WorkbookResponse updateWorkbook(Long workbookId, String userEmail, UpdateWorkbookRequest request);
    void deleteWorkbook(Long workbookId, String userEmail);

    // Workbook Sharing methods
    WorkbookShareResponse shareWorkbook(Long workbookId, String ownerEmail, ShareWorkbookRequest request);
    List<WorkbookShareResponse> listWorkbookShares(Long workbookId, String ownerEmail);
    void unshareWorkbook(Long workbookId, Long shareId, String ownerEmail);
}
