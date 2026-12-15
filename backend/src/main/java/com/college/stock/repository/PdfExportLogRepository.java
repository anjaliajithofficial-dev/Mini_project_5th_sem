package com.college.stock.repository;

import com.college.stock.entity.PdfExportLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PdfExportLogRepository extends JpaRepository<PdfExportLog, Integer> {
}