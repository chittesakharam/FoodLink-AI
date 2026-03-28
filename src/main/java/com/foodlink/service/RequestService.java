package com.foodlink.service;

import com.foodlink.entity.*;
import com.foodlink.repository.RequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service

public class RequestService {

    @Autowired private RequestRepository requestRepository;
    @Autowired private FoodDonationService foodDonationService;
    @Autowired private NotificationService notificationService;

    public Request createRequest(Long foodId, User ngo) {
        if (requestRepository.existsByFoodIdAndNgoId(foodId, ngo.getId())) {
            throw new RuntimeException("Request already exists");
        }
        
        FoodDonation donation = foodDonationService.findById(foodId);
        if (donation.getStatus() != DonationStatus.AVAILABLE) {
            throw new RuntimeException("Food is not available");
        }

        Request request = new Request();
        request.setFood(donation);
        request.setNgo(ngo);
        request.setStatus(RequestStatus.PENDING);
        
        request = requestRepository.save(request);
        
        // Notify donor
        notificationService.createNotification(donation.getDonor(), 
            ngo.getName() + " has requested your donation: " + donation.getFoodName());
            
        return request;
    }

    public void acceptRequest(Long requestId) {
        Request request = requestRepository.findById(requestId)
            .orElseThrow(() -> new RuntimeException("Request not found"));
            
        request.setStatus(RequestStatus.ACCEPTED);
        request.setAcceptedAt(LocalDateTime.now());
        requestRepository.save(request);
        
        // Update food status
        foodDonationService.updateStatus(request.getFood().getId(), DonationStatus.ACCEPTED);
        
        // Notify NGO
        notificationService.createNotification(request.getNgo(), 
            "Your request for " + request.getFood().getFoodName() + " was ACCEPTED!");
            
        // Reject all other pending requests for this food
        List<Request> otherRequests = requestRepository.findByFoodId(request.getFood().getId());
        for (Request r : otherRequests) {
            if (!r.getId().equals(requestId) && r.getStatus() == RequestStatus.PENDING) {
                r.setStatus(RequestStatus.REJECTED);
                requestRepository.save(r);
                notificationService.createNotification(r.getNgo(), 
                    "Your request for " + request.getFood().getFoodName() + " was declined.");
            }
        }
    }
    
    public void rejectRequest(Long requestId) {
        Request request = requestRepository.findById(requestId)
            .orElseThrow(() -> new RuntimeException("Request not found"));
            
        request.setStatus(RequestStatus.REJECTED);
        requestRepository.save(request);
        
        notificationService.createNotification(request.getNgo(), 
            "Your request for " + request.getFood().getFoodName() + " was declined.");
    }
    
    public List<Request> getNgoRequests(Long ngoId) {
        return requestRepository.findByNgoIdOrderByAcceptedAtDesc(ngoId);
    }
    
    public List<Request> getRequestsForDonation(Long foodId) {
        return requestRepository.findByFoodId(foodId);
    }
    
    public List<Request> getPendingRequests() {
        return requestRepository.findByStatus(RequestStatus.PENDING);
    }
    
    public void completeRequest(Long requestId) {
        Request request = requestRepository.findById(requestId)
            .orElseThrow(() -> new RuntimeException("Request not found"));
            
        if (request.getStatus() != RequestStatus.ACCEPTED) {
            throw new RuntimeException("Only accepted requests can be completed");
        }
        
        // No separate COMPLETE state for RequestStatus in the enum currently
        // Alternatively, we can just update the food donation status to COMPLETED
        foodDonationService.updateStatus(request.getFood().getId(), DonationStatus.COMPLETED);
        
        notificationService.createNotification(request.getNgo(), 
            "Successfully marked " + request.getFood().getFoodName() + " as received.");
        notificationService.createNotification(request.getFood().getDonor(), 
            "Your donation " + request.getFood().getFoodName() + " was successfully received by " + request.getNgo().getName() + ".");
    }
}

