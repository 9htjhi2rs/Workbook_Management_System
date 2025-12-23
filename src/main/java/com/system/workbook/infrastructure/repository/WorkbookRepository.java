package com.system.workbook.infrastructure.repository;

import com.system.workbook.domain.model.User;
import com.system.workbook.domain.model.Workbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface WorkbookRepository extends JpaRepository<Workbook, Long> {
    Page<Workbook> findByOwner(User owner, Pageable pageable);

    // Custom query to find workbooks owned by user OR shared with user
    // Revised query using EXISTS for shared workbooks to improve reliability with DISTINCT and pagination
    @Query("SELECT DISTINCT w FROM Workbook w " +
           "LEFT JOIN FETCH w.owner o " +
           "WHERE w.owner.email = :userEmail OR EXISTS (SELECT s FROM w.shares s WHERE s.sharedWith.email = :userEmail)")
    Page<Workbook> findWorkbooksAccessibleByUser(@Param("userEmail") String userEmail, Pageable pageable);

    Optional<Workbook> findByIdAndOwner(Long workbookId, User owner);
}
