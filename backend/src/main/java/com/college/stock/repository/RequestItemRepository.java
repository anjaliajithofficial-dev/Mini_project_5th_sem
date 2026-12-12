package com.college.stock.repository;

import com.college.stock.entity.RequestItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RequestItemRepository extends JpaRepository<RequestItem, Long> {
    Optional<RequestItem> findByRequestIdAndItemId(Long requestId, Long itemId);
}