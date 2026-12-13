package com.college.stock.repository;

import com.college.stock.entity.Item;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Integer> { // Changed here
    java.util.List<Item> findByStatus(com.college.stock.enums.ItemStatus status);
    boolean existsByItemCode(String itemCode);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Item i WHERE i.id = :id")
    Optional<Item> findByIdForUpdate(@Param("id") Integer id); // Changed here
}
