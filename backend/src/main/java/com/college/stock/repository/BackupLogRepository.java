package com.college.stock.repository;
import com.college.stock.entity.BackupLog; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface BackupLogRepository extends JpaRepository<BackupLog,Integer> { List<BackupLog> findTop100ByOrderByCreatedAtDesc(); }
