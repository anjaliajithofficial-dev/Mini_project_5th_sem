package com.college.stock.repository;

import com.college.stock.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Integer> { // <--- Change Long to Integer
    List<Notification> findByUserIdOrderByCreatedAtDesc(Integer userId); // <--- Change Long to Integer

    long countByUserIdAndIsReadFalse(Integer userId); // <--- Change Long to Integer

    @Modifying
    @org.springframework.transaction.annotation.Transactional
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.user.id = :userId")
    void markAllRead(@Param("userId") Integer userId); // <--- Change Long to Integer
}
