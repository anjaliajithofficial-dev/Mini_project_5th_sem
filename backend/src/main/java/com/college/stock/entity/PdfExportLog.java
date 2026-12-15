package com.college.stock.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pdf_export_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PdfExportLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    @Column(name = "report_type")
    private String reportType;
    @Column(name = "file_name")
    private String fileName;
    @Column(name = "ip_address")
    private String ipAddress;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}