// src/main/java/com/college/stock/entity/BackupLog.java
package com.college.stock.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "backup_logs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BackupLog {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fileName;

    private long fileSize;

    @Column(nullable = false)
    private String status;          // SUCCESS | FAILED | PARTIAL

    @Column(length = 2000)
    private String message;

    @Builder.Default
    private Instant createdAt = Instant.now();
}