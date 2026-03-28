package com.foodlink.service;

import com.foodlink.entity.DonationStatus;
import com.foodlink.entity.FoodDonation;
import com.foodlink.entity.User;
import com.foodlink.entity.Location;
import com.foodlink.repository.FoodDonationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service

public class FoodDonationService {

    @Autowired private FoodDonationRepository donationRepository;
    @Autowired private NotificationService notificationService;
    @Autowired private LocationService locationService;
    @Autowired private com.foodlink.repository.RequestRepository requestRepository;

    public FoodDonation saveDonation(FoodDonation donation) {
        FoodDonation savedDonation = donationRepository.save(donation);
        
        // Find nearby NGOs and auto-create requests
        Optional<Location> donorLocation = locationService.getUserLocation(donation.getDonor().getId());
        if (donorLocation.isPresent()) {
            List<User> nearbyUsers = locationService.findNearbyUsers(
                donorLocation.get().getLatitude(), 
                donorLocation.get().getLongitude(), 
                10.0 // 10 km radius
            );
            
            for (User u : nearbyUsers) {
                if (u.getRole().name().equals("NGO")) {
                    com.foodlink.entity.Request req = new com.foodlink.entity.Request();
                    req.setFood(savedDonation);
                    req.setNgo(u);
                    req.setStatus(com.foodlink.entity.RequestStatus.PENDING);
                    requestRepository.save(req);

                    notificationService.createNotification(u, 
                        "System matched: A donation (" + donation.getFoodName() + ") nearby is pending admin approval for you.");
                }
            }
        }
        return savedDonation;
    }

    public List<FoodDonation> getDonationsByDonor(Long donorId) {
        return donationRepository.findByDonorIdOrderByCreatedAtDesc(donorId);
    }

    public List<FoodDonation> getAvailableDonations() {
        return donationRepository.findByStatusOrderByCreatedAtDesc(DonationStatus.AVAILABLE);
    }
    
    public FoodDonation findById(Long id) {
        return donationRepository.findById(id).orElseThrow(() -> new RuntimeException("Donation not found"));
    }
    
    public void updateStatus(Long id, DonationStatus status) {
        FoodDonation donation = findById(id);
        donation.setStatus(status);
        donationRepository.save(donation);
    }

    public List<FoodDonation> findAllDonations() {
        return donationRepository.findAll();
    }
}

