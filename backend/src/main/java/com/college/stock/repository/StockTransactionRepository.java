package com.college.stock.repository;

import com.college.stock.entity.StockTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockTransactionRepository extends JpaRepository<StockTransaction, Integer> {
    java.util.List<StockTransaction> findTop300ByOrderByCreatedAtDesc();
}
