package com.college.stock.repository;

import com.college.stock.entity.DepartmentInventory;
import com.college.stock.entity.DepartmentItemId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentInventoryRepository extends JpaRepository<DepartmentInventory, DepartmentItemId> {
    java.util.List<DepartmentInventory> findByDepartmentId(Integer departmentId);
}
