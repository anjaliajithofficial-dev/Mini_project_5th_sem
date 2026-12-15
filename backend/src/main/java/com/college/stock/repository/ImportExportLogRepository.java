package com.college.stock.repository;

import com.college.stock.entity.ImportExportLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImportExportLogRepository extends JpaRepository<ImportExportLog, Integer> {
}