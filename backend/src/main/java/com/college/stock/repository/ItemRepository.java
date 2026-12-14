// ItemRepository.java
package com.college.stock.repo;
import com.college.stock.entity.Item;
import com.college.stock.entity.enums.ItemStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByStatus(ItemStatus status);
    Optional<Item> findByItemCode(String code);
    boolean existsByItemCode(String code);
}