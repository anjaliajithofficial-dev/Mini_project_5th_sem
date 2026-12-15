package com.college.stock.repository;

import com.college.stock.entity.Item;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Integer> {

    Optional<Item> findByItemCode(String itemCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Item i WHERE i.id = :id")
    Optional<Item> findByIdForUpdate(@Param("id") Integer id);

    @Query("SELECT i FROM Item i WHERE i.status = 'ACTIVE' AND i.deletedAt IS NULL")
    List<Item> findActive();

    @Query("SELECT i FROM Item i WHERE i.status = 'ACTIVE' AND i.deletedAt IS NULL " +
            "AND i.quantity < i.minimumStock")
    List<Item> findLowStock();

    boolean existsByItemCode(String itemCode);
}