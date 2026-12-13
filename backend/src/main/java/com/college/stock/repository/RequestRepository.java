package com.college.stock.repository;

import com.college.stock.entity.Request;
import com.college.stock.enums.RequestStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface RequestRepository extends JpaRepository<Request, Integer> { // Changed here
    @Query("SELECT r FROM Request r WHERE r.status = 'PENDING_IETW' AND (r.isConsolidated = false OR r.isConsolidated IS NULL) ORDER BY r.createdAt ASC")
    List<Request> findPendingDepartmentRequests();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"items", "items.item", "department", "requestedBy"})
    @Query("SELECT r FROM Request r WHERE r.id = :id")
    Optional<Request> findByIdForUpdate(@Param("id") Integer id);

    @Query("SELECT r FROM Request r WHERE r.department.id = :deptId ORDER BY r.createdAt DESC")
    List<Request> findByDepartment(@Param("deptId") Integer deptId); // Changed here

    List<Request> findByStatusOrderByCreatedAtDesc(RequestStatus status);

    default List<Request> findByStatus(RequestStatus status) { return findByStatusOrderByCreatedAtDesc(status); }

    @EntityGraph(attributePaths = {"items", "items.item", "department", "requestedBy"})
    @Query("SELECT DISTINCT r FROM Request r WHERE r.status = :status ORDER BY r.createdAt DESC")
    List<Request> findDetailedByStatus(@Param("status") RequestStatus status);

    @EntityGraph(attributePaths = {"items", "items.item", "department", "requestedBy"})
    @Query("SELECT DISTINCT r FROM Request r WHERE r.status = 'PENDING_IETW' AND r.department.code <> 'ADMIN' ORDER BY r.createdAt ASC")
    List<Request> findDetailedPendingDepartmentRequests();
    @EntityGraph(attributePaths = {"items", "items.item", "department", "requestedBy"})
    @Query("SELECT DISTINCT r FROM Request r WHERE r.department.id = :deptId ORDER BY r.createdAt DESC")
    List<Request> findDetailedByDepartment(@Param("deptId") Integer deptId);
    @EntityGraph(attributePaths = {"items", "items.item", "department", "requestedBy"})
    @Query("SELECT r FROM Request r WHERE r.id = :id")
    Optional<Request> findDetailedById(@Param("id") Integer id);
}
