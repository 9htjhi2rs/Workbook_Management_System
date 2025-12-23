package com.system.workbook.domain.service;

import com.system.workbook.domain.model.Workplace;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class WorkplaceValidationService {

    public void validateWorkplace(Workplace newWorkplace, List<Workplace> existingWorkplaces) {
        if (newWorkplace.getEndDate() != null && newWorkplace.getStartDate().isAfter(newWorkplace.getEndDate())) {
            throw new IllegalArgumentException("Start date must be before end date");
        }

        boolean hasOngoing = existingWorkplaces.stream()
                .anyMatch(w -> w.getEndDate() == null && !w.getId().equals(newWorkplace.getId()));
        
        if (newWorkplace.getEndDate() == null && hasOngoing) {
            throw new IllegalArgumentException("Only one ongoing workplace is allowed per workbook");
        }

        for (Workplace existing : existingWorkplaces) {
            if (existing.getId().equals(newWorkplace.getId())) continue;
            
            if (existing.overlaps(newWorkplace.getStartDate(), newWorkplace.getEndDate())) {
                throw new IllegalArgumentException("Workplace dates overlap with existing records");
            }
        }
    }
}