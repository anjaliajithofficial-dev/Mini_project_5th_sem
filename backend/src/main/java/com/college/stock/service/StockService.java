package com.college.stock.service;

import com.college.stock.entity.*;
import com.college.stock.enums.TxnType;
import com.college.stock.exception.*;
import com.college.stock.repository.*;
import com.college.stock.security.CurrentUser;
import com.college.stock.util.TransactionNoGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class StockService {

    private final ItemRepository itemRepo;
    private final StockTransactionRepository txnRepo;
    private final StockBookRepository bookRepo;
    private final TransactionNoGenerator noGen;
    private final CurrentUser currentUser;

    public StockService(ItemRepository itemRepo,
            StockTransactionRepository txnRepo,
            StockBookRepository bookRepo,
            TransactionNoGenerator noGen,
            CurrentUser currentUser) {
        this.itemRepo = itemRepo;
        this.txnRepo = txnRepo;
        this.bookRepo = bookRepo;
        this.noGen = noGen;
        this.currentUser = currentUser;
    }

    @Transactional
    public void record(Integer itemId, TxnType type, BigDecimal quantity,
            String remarks, Integer requestItemId) {
        if (quantity == null || quantity.signum() <= 0)
            throw new IllegalArgumentException("Quantity must be positive");
        if (type == null) throw new IllegalArgumentException("Transaction type is required");
        if (quantity.stripTrailingZeros().scale() > 0) throw new IllegalArgumentException("Stock quantities must be whole numbers");

        // 1. Fetch and lock the item
        Item item = itemRepo.findByIdForUpdate(itemId)
                .orElseThrow(() -> new NotFoundException("Item not found: " + itemId));

        BigDecimal old = item.getQuantity();
        BigDecimal delta = switch (type) {
            case INWARD, RETURN -> quantity;
            case ADJUSTMENT -> quantity;
            case OUTWARD -> quantity.negate();
        };
        BigDecimal next = old.add(delta);

        if (next.signum() < 0)
            throw new InsufficientStockException("Stock cannot go negative for " + item.getItemName());

        // 2. Update Item
        item.setQuantity(next);
        item.setUpdatedAt(LocalDateTime.now());

        User user = currentUser.getOrNull();

        // 3. Write to StockTransaction
        StockTransaction txn = new StockTransaction();
        txn.setTransactionNo(noGen.next());
        txn.setItem(item);
        txn.setRequestItemId(requestItemId);
        txn.setType(type);
        txn.setQuantity(quantity);
        txn.setPreviousQuantity(old);
        txn.setNewQuantity(next);
        txn.setRemarks(remarks);
        txn.setCreatedBy(user);
        txnRepo.save(txn);

        // 4. Write to StockBook (Dual-write)
        StockBookEntry book = new StockBookEntry();
        book.setItem(item);
        book.setTransactionType(type);
        book.setInwardQty(type == TxnType.INWARD || type == TxnType.RETURN ? quantity : BigDecimal.ZERO);
        book.setOutwardQty(type == TxnType.OUTWARD ? quantity : BigDecimal.ZERO);
        book.setBalanceQty(next);
        book.setRemarks(remarks);
        book.setCreatedBy(user);
        bookRepo.save(book);
    }
}
