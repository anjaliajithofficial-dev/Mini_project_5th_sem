// StockTransaction.java
package com.college.stock.entity;

import com.college.stock.entity.enums.TxnType;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity @Table(name = "stock_transactions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StockTransaction {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String transactionNo;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "item_id")
    private Item item;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TxnType txnType;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Integer beforeQty;

    @Column(nullable = false)
    private Integer afterQty;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User performedBy;

    private String remarks;

    private Instant createdAt = Instant.now();
}