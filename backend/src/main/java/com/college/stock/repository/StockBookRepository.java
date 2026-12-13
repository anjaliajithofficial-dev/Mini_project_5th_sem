package com.college.stock.repository;

import com.college.stock.entity.StockBookEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockBookRepository extends JpaRepository<StockBookEntry, Integer> {
}
