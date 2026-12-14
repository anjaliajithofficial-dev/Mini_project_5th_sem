// StockBookEntryRepository.java
package com.college.stock.repo;
import com.college.stock.entity.StockBookEntry;
import org.springframework.data.jpa.repository.JpaRepository;
public interface StockBookEntryRepository extends JpaRepository<StockBookEntry, Long> {}