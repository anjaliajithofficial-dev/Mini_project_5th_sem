// RequestRepository.java
package com.college.stock.repo;
import com.college.stock.entity.Request;
import com.college.stock.entity.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface RequestRepository extends JpaRepository<Request, Long> {
    List<Request> findByStatusOrderByCreatedAtDesc(RequestStatus status);
    List<Request> findByDepartmentIdOrderByCreatedAtDesc(Long departmentId);
    long countByStatus(RequestStatus status);
}