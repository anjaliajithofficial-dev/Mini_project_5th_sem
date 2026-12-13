package com.college.stock.repository;

import com.college.stock.entity.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Integer> {
 java.util.List<ActivityLog> findTop300ByOrderByCreatedAtDesc();
}
