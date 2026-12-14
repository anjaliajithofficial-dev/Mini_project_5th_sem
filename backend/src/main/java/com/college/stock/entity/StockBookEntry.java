// StockBookEntry.java
package com.college.stock.entity;

import com.college.stock.entity.enums.TxnType;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity @Table(name = "stock_book")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StockBookEntry {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "item_id")
    private Item item;

    @Enumerated(EnumType.STRING)
    private TxnType txnType;

    private Integer inQty = 0;
    private Integer outQty = 0;
    private Integer balance;

    private Instant createdAt = Instant.now();
}