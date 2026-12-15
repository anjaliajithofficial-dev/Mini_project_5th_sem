package com.college.stock.repository;

import com.college.stock.entity.BackupLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BackupLogRepository extends JpaRepository<BackupLog, Integer> {
    Optional<BackupLog> findTopBySuccessTrueOrderByCreatedAtDesc();
}