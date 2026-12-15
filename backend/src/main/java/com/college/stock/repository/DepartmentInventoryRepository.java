package com.college.stock.repository;

import com.college.stock.entity.DepartmentInventory;
import com.college.stock.entity.DepartmentItemId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DepartmentInventoryRepository
        extends JpaRepository<DepartmentInventory, DepartmentItemId> {

    @Query("SELECT di FROM DepartmentInventory di " +
            "JOIN FETCH di.item JOIN FETCH di.department " +
            "WHERE (:deptId IS NULL OR di.department.id = :deptId) " +
            "ORDER BY di.department.code, di.item.itemName")
    List<DepartmentInventory> findFiltered(@Param("deptId") Integer deptId);
}