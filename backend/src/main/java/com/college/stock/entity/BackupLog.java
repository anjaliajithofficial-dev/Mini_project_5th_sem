package com.college.stock.entity;
import jakarta.persistence.*; import lombok.*; import java.time.LocalDateTime;
@Entity @Table(name="backup_logs") @Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class BackupLog { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id; @Column(name="file_name",nullable=false) private String fileName; @Column(nullable=false) private String status; @Column(columnDefinition="TEXT") private String details; @Column(name="created_at",updatable=false) private LocalDateTime createdAt=LocalDateTime.now(); }
