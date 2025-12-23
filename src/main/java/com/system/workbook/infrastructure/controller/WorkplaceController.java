package com.system.workbook.infrastructure.controller;

import com.system.workbook.application.service.WorkplaceService;
import com.system.workbook.infrastructure.dto.CreateWorkplaceRequest;
import com.system.workbook.infrastructure.dto.UpdateWorkplaceRequest;
import com.system.workbook.infrastructure.dto.WorkplaceResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workbooks/{workbookId}/workplaces")
@RequiredArgsConstructor
public class WorkplaceController {

    private final WorkplaceService workplaceService;

    @PostMapping
    public ResponseEntity<WorkplaceResponse> createWorkplace(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long workbookId,
            @Valid @RequestBody CreateWorkplaceRequest request) {
        WorkplaceResponse newWorkplace = workplaceService.createWorkplace(workbookId, userDetails.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(newWorkplace);
    }

    @GetMapping
    public ResponseEntity<Page<WorkplaceResponse>> listWorkplaces(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long workbookId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("startDate").descending());
        return ResponseEntity.ok(workplaceService.getWorkplacesByWorkbook(workbookId, userDetails.getUsername(), pageRequest));
    }

    @GetMapping("/{workplaceId}")
    public ResponseEntity<WorkplaceResponse> getWorkplace(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long workbookId,
            @PathVariable Long workplaceId) {
        WorkplaceResponse workplace = workplaceService.getWorkplaceById(workbookId, workplaceId, userDetails.getUsername());
        return ResponseEntity.ok(workplace);
    }

    @PutMapping("/{workplaceId}")
    public ResponseEntity<WorkplaceResponse> updateWorkplace(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long workbookId,
            @PathVariable Long workplaceId,
            @Valid @RequestBody UpdateWorkplaceRequest request) {
        WorkplaceResponse updatedWorkplace = workplaceService.updateWorkplace(workbookId, workplaceId, userDetails.getUsername(), request);
        return ResponseEntity.ok(updatedWorkplace);
    }

    @DeleteMapping("/{workplaceId}")
    public ResponseEntity<Void> deleteWorkplace(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long workbookId,
            @PathVariable Long workplaceId) {
        workplaceService.deleteWorkplace(workbookId, workplaceId, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}