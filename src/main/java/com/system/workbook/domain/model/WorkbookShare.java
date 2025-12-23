package com.system.workbook.domain.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "workbook_shares", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"workbook_id", "user_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkbookShare {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workbook_id", nullable = false)
    private Workbook workbook;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User sharedWith;
}