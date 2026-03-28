package com.foodlink.repository;

import com.foodlink.entity.Request;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RequestRepository extends JpaRepository<Request, Long> {
    List<Request> findByNgoIdOrderByAcceptedAtDesc(Long ngoId);
    List<Request> findByFoodId(Long foodId);
    boolean existsByFoodIdAndNgoId(Long foodId, Long ngoId);
    List<Request> findByStatus(com.foodlink.entity.RequestStatus status);
}
