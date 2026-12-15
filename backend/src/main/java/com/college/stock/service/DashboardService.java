package com.college.stock.service;

import com.college.stock.enums.RequestStatus;
import com.college.stock.repository.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class DashboardService {
    private final ItemRepository itemRepo;
    private final RequestRepository requestRepo;
    private final StockTransactionRepository txnRepo;

    public DashboardService(ItemRepository itemRepo, RequestRepository requestRepo,
            StockTransactionRepository txnRepo) {
        this.itemRepo = itemRepo;
        this.requestRepo = requestRepo;
        this.txnRepo = txnRepo;
    }

    public Map<String, Object> stats() {
        Map<String, Object> m = new HashMap<>();
        m.put("total_items", itemRepo.count());
        m.put("pending_requests", requestRepo.countByStatusIn(
                List.of(RequestStatus.PENDING_IETW, RequestStatus.CONSOLIDATED_BY_IETW)));
        m.put("low_stock", itemRepo.findLowStock().size());
        m.put("transactions", txnRepo.count());
        return m;
    }
}