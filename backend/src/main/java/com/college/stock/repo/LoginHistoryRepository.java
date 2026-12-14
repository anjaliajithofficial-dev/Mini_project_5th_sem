// src/main/java/com/college/stock/repo/LoginHistoryRepository.java
package com.college.stock.repo;

import com.college.stock.entity.LoginHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoginHistoryRepository extends JpaRepository<LoginHistory, Long> {
    Page<LoginHistory> findAllByOrderByCreatedAtDesc(Pageable pageable);
}