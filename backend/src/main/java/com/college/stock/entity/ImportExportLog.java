package com.college.stock.entity;
import jakarta.persistence.*; import lombok.*; import java.time.LocalDateTime;
@Entity @Table(name="import_export_logs") @Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ImportExportLog { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id; @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id") private User user; @Column(nullable=false) private String operation; @Column(name="file_name") private String fileName; @Column(columnDefinition="TEXT") private String details; @Column(name="created_at",updatable=false) private LocalDateTime createdAt=LocalDateTime.now(); }
