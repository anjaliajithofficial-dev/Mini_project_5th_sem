// DepartmentInventoryRepository.java
package com.college.stock.repo;
import com.college.stock.entity.DepartmentInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface DepartmentInventoryRepository extends JpaRepository<DepartmentInventory, Long> {
    List<DepartmentInventory> findByDepartmentId(Long departmentId);
    Optional<DepartmentInventory> findByDepartmentIdAndItemId(Long departmentId, Long itemId);
}