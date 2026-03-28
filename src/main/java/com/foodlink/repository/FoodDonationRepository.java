package com.foodlink.repository;

import com.foodlink.entity.FoodDonation;
import com.foodlink.entity.DonationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoodDonationRepository extends JpaRepository<FoodDonation, Long> {
    List<FoodDonation> findByDonorIdOrderByCreatedAtDesc(Long donorId);
    List<FoodDonation> findByStatusOrderByCreatedAtDesc(DonationStatus status);
}
