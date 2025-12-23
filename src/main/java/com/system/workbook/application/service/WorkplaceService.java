package com.system.workbook.application.service;

import com.system.workbook.infrastructure.dto.CreateWorkplaceRequest;
import com.system.workbook.infrastructure.dto.UpdateWorkplaceRequest;
import com.system.workbook.infrastructure.dto.WorkplaceResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface WorkplaceService {
    WorkplaceResponse createWorkplace(Long workbookId, String userEmail, CreateWorkplaceRequest request);
    Page<WorkplaceResponse> getWorkplacesByWorkbook(Long workbookId, String userEmail, Pageable pageable);
    WorkplaceResponse getWorkplaceById(Long workbookId, Long workplaceId, String userEmail);
    WorkplaceResponse updateWorkplace(Long workbookId, Long workplaceId, String userEmail, UpdateWorkplaceRequest request);
    void deleteWorkplace(Long workbookId, Long workplaceId, String userEmail);
}