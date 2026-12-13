package com.college.stock.repository;

import com.college.stock.entity.RequestItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RequestItemRepository extends JpaRepository<RequestItem, Integer> {
    Optional<RequestItem> findByRequestIdAndItemId(Integer requestId, Integer itemId);
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"request", "request.department", "item"})
    Optional<RequestItem> findDetailedById(Integer id);
}
