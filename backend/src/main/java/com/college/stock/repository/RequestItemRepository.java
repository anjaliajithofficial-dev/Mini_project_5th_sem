package com.college.stock.repository;

import com.college.stock.entity.RequestItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RequestItemRepository extends JpaRepository<RequestItem, Integer> {
    List<RequestItem> findByRequestId(Integer requestId);

    Optional<RequestItem> findByRequestIdAndItemId(Integer requestId, Integer itemId);
}