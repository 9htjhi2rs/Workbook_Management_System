package com.system.workbook.application.service.impl;

import com.system.workbook.application.mapper.WorkplaceMapper;
import com.system.workbook.application.service.WorkplaceService;
import com.system.workbook.domain.model.Workbook;
import com.system.workbook.domain.model.Workplace;
import com.system.workbook.domain.service.WorkplaceValidationService;
import com.system.workbook.infrastructure.dto.CreateWorkplaceRequest;
import com.system.workbook.infrastructure.dto.UpdateWorkplaceRequest;
import com.system.workbook.infrastructure.dto.WorkplaceResponse;
import com.system.workbook.infrastructure.repository.WorkbookRepository;
import com.system.workbook.infrastructure.repository.WorkplaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkplaceServiceImpl implements WorkplaceService {

    private final WorkbookRepository workbookRepository;
    private final WorkplaceRepository workplaceRepository;
    private final WorkplaceMapper workplaceMapper;
    private final WorkplaceValidationService workplaceValidationService;

    private Workbook getWorkbookAndCheckAccess(Long workbookId, String userEmail) {
        Workbook workbook = workbookRepository.findById(workbookId)
                .orElseThrow(() -> new IllegalArgumentException("Workbook not found with ID: " + workbookId));

        if (!workbook.getOwner().getEmail().equals(userEmail)) {
            throw new SecurityException("Access denied: User does not own this workbook.");
        }
        return workbook;
    }

    private Workplace getWorkplaceAndCheckAccess(Long workbookId, Long workplaceId, String userEmail) {
        Workbook workbook = getWorkbookAndCheckAccess(workbookId, userEmail); // Checks workbook ownership
        Workplace workplace = workplaceRepository.findByIdAndWorkbook(workplaceId, workbook)
                .orElseThrow(() -> new IllegalArgumentException("Workplace not found with ID: " + workplaceId + " in workbook: " + workbookId));
        return workplace;
    }

    @Override
    @Transactional
    public WorkplaceResponse createWorkplace(Long workbookId, String userEmail, CreateWorkplaceRequest request) {
        Workbook workbook = getWorkbookAndCheckAccess(workbookId, userEmail);

        Workplace newWorkplace = Workplace.builder()
                .companyName(request.getCompanyName())
                .positionTitle(request.getPositionTitle())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .workbook(workbook)
                .build();

        // Validate against existing workplaces in the same workbook
        List<Workplace> existingWorkplaces = workplaceRepository.findByWorkbook(workbook);
        workplaceValidationService.validateWorkplace(newWorkplace, existingWorkplaces);

        Workplace savedWorkplace = workplaceRepository.save(newWorkplace);
        return workplaceMapper.toResponse(savedWorkplace);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WorkplaceResponse> getWorkplacesByWorkbook(Long workbookId, String userEmail, Pageable pageable) {
        // This method allows listing for both owner and shared users (read-only)
        Workbook workbook = workbookRepository.findById(workbookId)
                .orElseThrow(() -> new IllegalArgumentException("Workbook not found with ID: " + workbookId));

        boolean isOwner = workbook.getOwner().getEmail().equals(userEmail);
        boolean isSharedWithUser = workbook.getShares().stream()
                .anyMatch(share -> share.getSharedWith().getEmail().equals(userEmail));

        if (!isOwner && !isSharedWithUser) {
            throw new SecurityException("Access denied: User does not have access to this workbook's workplaces.");
        }

        Page<Workplace> workplacesPage = workplaceRepository.findByWorkbook(workbook, pageable);
        List<WorkplaceResponse> responses = workplacesPage.getContent().stream()
                .map(workplaceMapper::toResponse)
                .collect(Collectors.toList());
        return new PageImpl<>(responses, pageable, workplacesPage.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public WorkplaceResponse getWorkplaceById(Long workbookId, Long workplaceId, String userEmail) {
        // This method allows getting for both owner and shared users (read-only)
        Workbook workbook = workbookRepository.findById(workbookId)
                .orElseThrow(() -> new IllegalArgumentException("Workbook not found with ID: " + workbookId));

        boolean isOwner = workbook.getOwner().getEmail().equals(userEmail);
        boolean isSharedWithUser = workbook.getShares().stream()
                .anyMatch(share -> share.getSharedWith().getEmail().equals(userEmail));

        if (!isOwner && !isSharedWithUser) {
            throw new SecurityException("Access denied: User does not have access to this workbook's workplaces.");
        }

        Workplace workplace = workplaceRepository.findByIdAndWorkbook(workplaceId, workbook)
                .orElseThrow(() -> new IllegalArgumentException("Workplace not found with ID: " + workplaceId + " in workbook: " + workbookId));
        return workplaceMapper.toResponse(workplace);
    }

    @Override
    @Transactional
    public WorkplaceResponse updateWorkplace(Long workbookId, Long workplaceId, String userEmail, UpdateWorkplaceRequest request) {
        Workbook workbook = getWorkbookAndCheckAccess(workbookId, userEmail); // Checks workbook ownership
        Workplace existingWorkplace = workplaceRepository.findByIdAndWorkbook(workplaceId, workbook)
                .orElseThrow(() -> new IllegalArgumentException("Workplace not found with ID: " + workplaceId + " in workbook: " + workbookId));

        existingWorkplace.setCompanyName(request.getCompanyName());
        existingWorkplace.setPositionTitle(request.getPositionTitle());
        existingWorkplace.setStartDate(request.getStartDate());
        existingWorkplace.setEndDate(request.getEndDate());

        // Validate against existing workplaces in the same workbook, excluding itself
        List<Workplace> allWorkplacesInWorkbook = workplaceRepository.findByWorkbook(workbook);
        workplaceValidationService.validateWorkplace(existingWorkplace, allWorkplacesInWorkbook);

        Workplace updatedWorkplace = workplaceRepository.save(existingWorkplace);
        return workplaceMapper.toResponse(updatedWorkplace);
    }

    @Override
    @Transactional
    public void deleteWorkplace(Long workbookId, Long workplaceId, String userEmail) {
        Workbook workbook = getWorkbookAndCheckAccess(workbookId, userEmail); // Checks workbook ownership
        Workplace workplace = workplaceRepository.findByIdAndWorkbook(workplaceId, workbook)
                .orElseThrow(() -> new IllegalArgumentException("Workplace not found with ID: " + workplaceId + " in workbook: " + workbookId));
        workplaceRepository.delete(workplace);
    }
}