package com.college.stock.repository;
import com.college.stock.entity.ImportExportLog; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ImportExportLogRepository extends JpaRepository<ImportExportLog,Integer> { List<ImportExportLog> findTop300ByOrderByCreatedAtDesc(); }
