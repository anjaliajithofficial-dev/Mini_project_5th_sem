// StockTransactionRepository.java
package com.college.stock.repo;
import com.college.stock.entity.StockTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface StockTransactionRepository extends JpaRepository<StockTransaction, Long> {
    List<StockTransaction> findAllByOrderByCreatedAtDesc();
}