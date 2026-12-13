package com.college.stock.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "request_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@com.fasterxml.jackson.annotation.JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@com.fasterxml.jackson.annotation.JsonIdentityInfo(generator = com.fasterxml.jackson.annotation.ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class RequestItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // Changed to Integer

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false)
    private Request request;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @Column(name = "requested_quantity", nullable = false, precision = 12, scale = 0)
    private BigDecimal requestedQuantity;

    @Column(columnDefinition = "TEXT")
    private String justification;

    @Column(name = "ietw_recommended_qty", nullable = false, precision = 12, scale = 0)
    private BigDecimal ietwRecommendedQty = BigDecimal.ZERO;

    @Column(name = "gsssr_approved_qty", nullable = false, precision = 12, scale = 0)
    private BigDecimal gsssrApprovedQty = BigDecimal.ZERO;

    @Column(name = "issued_quantity", nullable = false, precision = 12, scale = 0)
    private BigDecimal issuedQuantity = BigDecimal.ZERO;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
