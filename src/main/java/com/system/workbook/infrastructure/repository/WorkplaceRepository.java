package com.system.workbook.infrastructure.repository;

import com.system.workbook.domain.model.Workbook;
import com.system.workbook.domain.model.Workplace;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WorkplaceRepository extends JpaRepository<Workplace, Long> {
    Page<Workplace> findByWorkbook(Workbook workbook, Pageable pageable);
    List<Workplace> findByWorkbook(Workbook workbook); // For validation purposes
    Optional<Workplace> findByIdAndWorkbook(Long id, Workbook workbook);
}