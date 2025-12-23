package com.system.workbook.infrastructure.repository;

import com.system.workbook.domain.model.User;
import com.system.workbook.domain.model.Workbook;
import com.system.workbook.domain.model.WorkbookShare;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WorkbookShareRepository extends JpaRepository<WorkbookShare, Long> {
    Optional<WorkbookShare> findByWorkbookAndSharedWith(Workbook workbook, User sharedWith);
    List<WorkbookShare> findByWorkbook(Workbook workbook);
}