// Request.java
package com.college.stock.entity;

import com.college.stock.entity.enums.RequestStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name = "requests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Request {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_id")
    private Department department;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status;

    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    @Column(length = 2000)
    private String remarks;

    @Column(name = "source_request_ids", length = 2000)
    private String sourceRequestIds;

    @Builder.Default
    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<RequestItem> items = new ArrayList<>();

    public void addItem(RequestItem ri) {
        ri.setRequest(this);
        items.add(ri);
    }
}