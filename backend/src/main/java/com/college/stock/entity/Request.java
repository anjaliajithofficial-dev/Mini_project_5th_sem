package com.college.stock.entity;

import com.college.stock.enums.RequestStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@com.fasterxml.jackson.annotation.JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@com.fasterxml.jackson.annotation.JsonIdentityInfo(generator = com.fasterxml.jackson.annotation.ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class Request {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // Changed to Integer

    @Column(name = "request_no", nullable = false, unique = true)
    private String requestNo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requested_by", nullable = false)
    private User requestedBy;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String purpose;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status = RequestStatus.PENDING_IETW;

    @Column(name = "ietw_remarks", columnDefinition = "TEXT")
    private String ietwRemarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ietw_processed_by")
    private User ietwProcessedBy;

    @Column(name = "ietw_processed_at")
    private LocalDateTime ietwProcessedAt;

    @Column(name = "gsssr_remarks", columnDefinition = "TEXT")
    private String gsssrRemarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gsssr_approved_by")
    private User gsssrApprovedBy;

    @Column(name = "gsssr_approved_at")
    private LocalDateTime gsssrApprovedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_issued_by")
    private User adminIssuedBy;

    @Column(name = "admin_issued_at")
    private LocalDateTime adminIssuedAt;

    @Column(name = "is_consolidated", nullable = false)
    private Boolean isConsolidated = false;

    @Column(name = "source_request_ids", columnDefinition = "TEXT")
    private String sourceRequestIds;

    @Column(name = "consolidated_by")
    private Integer consolidatedBy;

    @Column(name = "consolidated_at")
    private LocalDateTime consolidatedAt;

    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RequestItem> items = new ArrayList<>();

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
