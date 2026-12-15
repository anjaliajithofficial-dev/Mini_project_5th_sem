package com.college.stock.repository;

import com.college.stock.entity.Request;
import java.util.List;
import com.college.stock.enums.RequestStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface RequestRepository extends JpaRepository<Request, Integer> { // Changed here
    @Query("SELECT r FROM Request r WHERE r.status = 'PENDING_IETW' AND (r.isConsolidated = false OR r.isConsolidated IS NULL) ORDER BY r.createdAt ASC")
    List<Request> findPendingDepartmentRequests();

    long countByStatusIn(List<RequestStatus> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Request r WHERE r.id = :id")
    Optional<Request> findByIdForUpdate(@Param("id") Integer id); // Changed here

    @Query("SELECT r FROM Request r WHERE r.department.id = :deptId ORDER BY r.createdAt DESC")
    List<Request> findByDepartment(@Param("deptId") Integer deptId); // Changed here

    @Query("SELECT r FROM Request r " +
            "LEFT JOIN FETCH r.items i " +
            "LEFT JOIN FETCH i.item " +
            "WHERE r.status IN :statuses " +
            "ORDER BY r.createdAt ASC")
    List<Request> findConsolidatedByStatuses(@Param("statuses") List<RequestStatus> statuses);
}