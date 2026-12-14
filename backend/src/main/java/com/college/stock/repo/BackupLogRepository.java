// src/main/java/com/college/stock/repo/BackupLogRepository.java
package com.college.stock.repo;

import com.college.stock.entity.BackupLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BackupLogRepository extends JpaRepository<BackupLog, Long> {
    Optional<BackupLog> findTopByOrderByCreatedAtDesc();
}