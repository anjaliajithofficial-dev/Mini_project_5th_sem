package com.college.stock.repository;

import com.college.stock.entity.LoginHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;

public interface LoginHistoryRepository extends JpaRepository<LoginHistory, Integer> {
    java.util.List<com.college.stock.entity.LoginHistory> findTop300ByOrderByCreatedAtDesc();
    @Query("SELECT COUNT(lh) FROM LoginHistory lh WHERE lh.success = false AND lh.email = :email AND lh.createdAt > :since")
    long countFailuresByEmail(@Param("email") String email, @Param("since") LocalDateTime since);

    @Query("SELECT COUNT(lh) FROM LoginHistory lh WHERE lh.success = false AND lh.ipAddress = :ip AND lh.createdAt > :since")
    long countFailuresByIp(@Param("ip") String ip, @Param("since") LocalDateTime since);
}
