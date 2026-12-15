package com.college.stock.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "excel_import_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ImportExportLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    @Column(name = "file_name")
    private String fileName;
    @Column(name = "action_type")
    private String actionType;
    private String status;
    @Column(name = "rows_processed")
    private Integer rowsProcessed;
    @Column(columnDefinition = "TEXT")
    private String remarks;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}