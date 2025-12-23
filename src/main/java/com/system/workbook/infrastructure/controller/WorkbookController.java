package com.system.workbook.infrastructure.controller;

import com.system.workbook.application.service.WorkbookService;
import com.system.workbook.infrastructure.dto.CreateWorkbookRequest;
import com.system.workbook.infrastructure.dto.ShareWorkbookRequest;
import com.system.workbook.infrastructure.dto.UpdateWorkbookRequest;
import com.system.workbook.infrastructure.dto.WorkbookResponse;
import com.system.workbook.infrastructure.dto.WorkbookShareResponse;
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

import java.util.List;

@RestController
@RequestMapping("/api/workbooks")
@RequiredArgsConstructor
public class WorkbookController {
    private final WorkbookService workbookService;

    @GetMapping
    public ResponseEntity<Page<WorkbookResponse>> listWorkbooks(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(workbookService.getUserWorkbooks(userDetails.getUsername(), pageRequest));
    }

    @PostMapping
    public ResponseEntity<WorkbookResponse> createWorkbook(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CreateWorkbookRequest request) {
        WorkbookResponse newWorkbook = workbookService.createWorkbook(userDetails.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(newWorkbook);
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkbookResponse> getWorkbook(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        WorkbookResponse workbook = workbookService.getWorkbookById(id, userDetails.getUsername());
        return ResponseEntity.ok(workbook);
    }

    @PutMapping("/{id}")
    public ResponseEntity<WorkbookResponse> updateWorkbook(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody UpdateWorkbookRequest request) {
        WorkbookResponse updatedWorkbook = workbookService.updateWorkbook(id, userDetails.getUsername(), request);
        return ResponseEntity.ok(updatedWorkbook);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkbook(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        workbookService.deleteWorkbook(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }

    // --- Workbook Sharing Endpoints ---

    @PostMapping("/{workbookId}/shares")
    public ResponseEntity<WorkbookShareResponse> shareWorkbook(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long workbookId,
            @Valid @RequestBody ShareWorkbookRequest request) {
        WorkbookShareResponse share = workbookService.shareWorkbook(workbookId, userDetails.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(share);
    }

    @GetMapping("/{workbookId}/shares")
    public ResponseEntity<List<WorkbookShareResponse>> listWorkbookShares(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long workbookId) {
        List<WorkbookShareResponse> shares = workbookService.listWorkbookShares(workbookId, userDetails.getUsername());
        return ResponseEntity.ok(shares);
    }

    @DeleteMapping("/{workbookId}/shares/{shareId}")
    public ResponseEntity<Void> unshareWorkbook(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long workbookId,
            @PathVariable Long shareId) {
        workbookService.unshareWorkbook(workbookId, shareId, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
