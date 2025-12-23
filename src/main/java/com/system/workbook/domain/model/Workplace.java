package com.system.workbook.domain.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "workplaces")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Workplace {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String companyName;

    @Column(nullable = false)
    private String positionTitle;

    @Column(nullable = false)
    private LocalDate startDate;

    private LocalDate endDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workbook_id", nullable = false)
    private Workbook workbook;

    public boolean overlaps(LocalDate otherStart, LocalDate otherEnd) {
        LocalDate endA = this.endDate == null ? LocalDate.MAX : this.endDate;
        LocalDate endB = otherEnd == null ? LocalDate.MAX : otherEnd;
        
        // startA <= endB AND endA >= startB
        return !this.startDate.isAfter(endB) && !endA.isBefore(otherStart);
    }
}