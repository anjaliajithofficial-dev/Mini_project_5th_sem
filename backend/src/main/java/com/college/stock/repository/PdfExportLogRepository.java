package com.college.stock.repository;

import com.college.stock.entity.PdfExportLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PdfExportLogRepository extends JpaRepository<PdfExportLog, Integer> {
    List<PdfExportLog> findTop300ByOrderByCreatedAtDesc();
}