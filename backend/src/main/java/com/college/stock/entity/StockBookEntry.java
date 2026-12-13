package com.college.stock.entity;

import com.college.stock.enums.TxnType;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_book")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StockBookEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // Changed to Integer

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TxnType transactionType;

    @Column(name = "inward_qty", nullable = false, precision = 12, scale = 0)
    private BigDecimal inwardQty = BigDecimal.ZERO;

    @Column(name = "outward_qty", nullable = false, precision = 12, scale = 0)
    private BigDecimal outwardQty = BigDecimal.ZERO;

    @Column(name = "balance_qty", nullable = false, precision = 12, scale = 0)
    private BigDecimal balanceQty;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
