package com.college.stock.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "backup_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BackupLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String dbFile;
    private String zipFile;
    private Boolean success;
    @Column(columnDefinition = "TEXT")
    private String message;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}