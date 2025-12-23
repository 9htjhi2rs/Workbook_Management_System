package com.system.workbook.application.service.impl;

import com.system.workbook.application.mapper.WorkbookMapper;
import com.system.workbook.application.mapper.WorkbookShareMapper;
import com.system.workbook.application.service.WorkbookService;
import com.system.workbook.domain.model.User;
import com.system.workbook.domain.model.Workbook;
import com.system.workbook.domain.model.WorkbookShare;
import com.system.workbook.infrastructure.dto.CreateWorkbookRequest;
import com.system.workbook.infrastructure.dto.ShareWorkbookRequest;
import com.system.workbook.infrastructure.dto.UpdateWorkbookRequest;
import com.system.workbook.infrastructure.dto.WorkbookResponse;
import com.system.workbook.infrastructure.dto.WorkbookShareResponse;
import com.system.workbook.infrastructure.repository.UserRepository;
import com.system.workbook.infrastructure.repository.WorkbookRepository;
import com.system.workbook.infrastructure.repository.WorkbookShareRepository;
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
public class WorkbookServiceImpl implements WorkbookService {

    private final WorkbookRepository workbookRepository;
    private final UserRepository userRepository;
    private final WorkbookShareRepository workbookShareRepository;
    private final WorkbookMapper workbookMapper;
    private final WorkbookShareMapper workbookShareMapper;

    // Helper method to get workbook and check ownership
    private Workbook getWorkbookAndCheckOwnership(Long workbookId, String userEmail) {
        Workbook workbook = workbookRepository.findById(workbookId)
                .orElseThrow(() -> new IllegalArgumentException("Workbook not found with ID: " + workbookId));

        if (!workbook.getOwner().getEmail().equals(userEmail)) {
            throw new SecurityException("Access denied: User does not own this workbook.");
        }
        return workbook;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WorkbookResponse> getUserWorkbooks(String userEmail, Pageable pageable) {
        Page<Workbook> accessibleWorkbooksPage = workbookRepository.findWorkbooksAccessibleByUser(userEmail, pageable);

        List<WorkbookResponse> workbookResponses = accessibleWorkbooksPage.getContent().stream()
                .map(workbook -> {
                    WorkbookResponse response = workbookMapper.toResponse(workbook);
                    if (workbook.getOwner().getEmail().equals(userEmail)) {
                        response.setAccessType("Owner");
                    } else {
                        response.setAccessType("Read-only"); // For now, all shares are read-only
                    }
                    return response;
                })
                .collect(Collectors.toList());

        return new PageImpl<>(workbookResponses, pageable, accessibleWorkbooksPage.getTotalElements());
    }

    @Override
    @Transactional
    public WorkbookResponse createWorkbook(String userEmail, CreateWorkbookRequest request) {
        User owner = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + userEmail));

        Workbook workbook = Workbook.builder()
                .name(request.getName())
                .description(request.getDescription())
                .owner(owner)
                .build();

        Workbook savedWorkbook = workbookRepository.save(workbook);
        WorkbookResponse response = workbookMapper.toResponse(savedWorkbook);
        response.setAccessType("Owner");
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public WorkbookResponse getWorkbookById(Long workbookId, String userEmail) {
        Workbook workbook = workbookRepository.findById(workbookId)
                .orElseThrow(() -> new IllegalArgumentException("Workbook not found with ID: " + workbookId));

        // Check if the user is the owner or if the workbook is shared with them
        boolean isOwner = workbook.getOwner().getEmail().equals(userEmail);
        boolean isSharedWithUser = workbook.getShares().stream()
                .anyMatch(share -> share.getSharedWith().getEmail().equals(userEmail));

        if (!isOwner && !isSharedWithUser) {
            throw new SecurityException("Access denied: User does not have access to this workbook.");
        }

        WorkbookResponse response = workbookMapper.toResponse(workbook);
        response.setAccessType(isOwner ? "Owner" : "Read-only");
        return response;
    }

    @Override
    @Transactional
    public WorkbookResponse updateWorkbook(Long workbookId, String userEmail, UpdateWorkbookRequest request) {
        Workbook workbook = getWorkbookAndCheckOwnership(workbookId, userEmail); // Ensures ownership

        workbook.setName(request.getName());
        workbook.setDescription(request.getDescription());

        Workbook updatedWorkbook = workbookRepository.save(workbook);
        WorkbookResponse response = workbookMapper.toResponse(updatedWorkbook);
        response.setAccessType("Owner"); // Always owner for update
        return response;
    }

    @Override
    @Transactional
    public void deleteWorkbook(Long workbookId, String userEmail) {
        Workbook workbook = getWorkbookAndCheckOwnership(workbookId, userEmail); // Ensures ownership
        workbookRepository.delete(workbook);
    }

    @Override
    @Transactional
    public WorkbookShareResponse shareWorkbook(Long workbookId, String ownerEmail, ShareWorkbookRequest request) {
        Workbook workbook = getWorkbookAndCheckOwnership(workbookId, ownerEmail); // Only owner can share

        User sharedWithUser = userRepository.findByEmail(request.getSharedWithEmail())
                .orElseThrow(() -> new IllegalArgumentException("User to share with not found with email: " + request.getSharedWithEmail()));

        if (workbook.getOwner().equals(sharedWithUser)) {
            throw new IllegalArgumentException("Cannot share a workbook with its owner.");
        }

        if (workbookShareRepository.findByWorkbookAndSharedWith(workbook, sharedWithUser).isPresent()) {
            throw new IllegalArgumentException("Workbook is already shared with this user.");
        }

        WorkbookShare share = WorkbookShare.builder()
                .workbook(workbook)
                .sharedWith(sharedWithUser)
                .build();

        WorkbookShare savedShare = workbookShareRepository.save(share);
        return workbookShareMapper.toResponse(savedShare);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkbookShareResponse> listWorkbookShares(Long workbookId, String ownerEmail) {
        Workbook workbook = getWorkbookAndCheckOwnership(workbookId, ownerEmail); // Only owner can list shares
        return workbook.getShares().stream()
                .map(workbookShareMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void unshareWorkbook(Long workbookId, Long shareId, String ownerEmail) {
        Workbook workbook = getWorkbookAndCheckOwnership(workbookId, ownerEmail); // Only owner can unshare

        WorkbookShare share = workbookShareRepository.findById(shareId)
                .orElseThrow(() -> new IllegalArgumentException("Workbook share not found with ID: " + shareId));

        if (!share.getWorkbook().equals(workbook)) {
            throw new IllegalArgumentException("Share ID " + shareId + " does not belong to workbook ID " + workbookId);
        }

        workbookShareRepository.delete(share);
    }
}
