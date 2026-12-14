// src/main/java/com/college/stock/service/StockService.java
package com.college.stock.service;

import com.college.stock.entity.*;
import com.college.stock.entity.enums.TxnType;
import com.college.stock.repo.ItemRepository;
import com.college.stock.repo.StockBookEntryRepository;
import com.college.stock.repo.StockTransactionRepository;
import com.college.stock.toc.TocEventPublisher;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class StockService {

    private final EntityManager em;
    private final ItemRepository items;
    private final StockTransactionRepository txns;
    private final StockBookEntryRepository book;
    private final TocEventPublisher toc;

    public StockService(EntityManager em,
                        ItemRepository items,
                        StockTransactionRepository txns,
                        StockBookEntryRepository book,
                        TocEventPublisher toc) {
        this.em = em;
        this.items = items;
        this.txns = txns;
        this.book = book;
        this.toc = toc;
    }

    @Transactional
    public StockTransaction record(Long itemId, TxnType type, int qty,
                                   User performedBy, String remarks) {
        if (qty <= 0) {
            throw new RuntimeException("Quantity must be positive");
        }

        // Pessimistic lock — prevents concurrent transactions from going negative
        Item item = em.find(Item.class, itemId, LockModeType.PESSIMISTIC_WRITE);
        if (item == null) {
            throw new RuntimeException("Item not found: " + itemId);
        }

        int before = item.getQuantity();
        int after = switch (type) {
            case INWARD, RETURN       -> before + qty;
            case OUTWARD, ADJUSTMENT  -> before - qty;
        };
        if (after < 0) {
            throw new RuntimeException("Insufficient stock for " + item.getItemCode()
                    + " (have " + before + ", need " + qty + ")");
        }

        item.setQuantity(after);
        items.save(item);

        StockTransaction t = StockTransaction.builder()
                .transactionNo("TXN-" + UUID.randomUUID().toString()
                        .substring(0, 8).toUpperCase())
                .item(item)
                .txnType(type)
                .quantity(qty)
                .beforeQty(before)
                .afterQty(after)
                .performedBy(performedBy)
                .remarks(remarks)
                .build();
        t = txns.save(t);

        book.save(StockBookEntry.builder()
                .item(item)
                .txnType(type)
                .inQty(type == TxnType.INWARD || type == TxnType.RETURN ? qty : 0)
                .outQty(type == TxnType.OUTWARD || type == TxnType.ADJUSTMENT ? qty : 0)
                .balance(after)
                .build());

        toc.publish("TRANSACTION_RECORDED", "StockTransaction", t.getId(),
                Map.of("txnType", type.name(),
                       "qty", qty,
                       "itemCode", item.getItemCode(),
                       "newBalance", after));

        return t;
    }
}