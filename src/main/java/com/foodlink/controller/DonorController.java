package com.foodlink.controller;

import com.foodlink.entity.FoodDonation;
import com.foodlink.entity.Role;
import com.foodlink.entity.User;
import com.foodlink.service.AiSimulationService;
import com.foodlink.service.FileStorageService;
import com.foodlink.service.FoodDonationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/donor")

public class DonorController {

    @Autowired private FoodDonationService donationService;
    @Autowired private FileStorageService fileStorageService;
    @Autowired private AiSimulationService aiService;

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || user.getRole() != Role.DONOR) return "redirect:/auth/login";

        model.addAttribute("donations", donationService.getDonationsByDonor(user.getId()));
        return "donor-dashboard";
    }

    @PostMapping("/donate")
    public String donateFood(@RequestParam("foodName") String foodName,
                             @RequestParam("quantity") String quantity,
                             @RequestParam("image") MultipartFile image,
                             HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || user.getRole() != Role.DONOR) return "redirect:/auth/login";

        String imageUrl = fileStorageService.storeFile(image);
        
        // AI Simulation
        AiSimulationService.AiAnalysisResult aiResult = aiService.analyzeFood(foodName, quantity);

        FoodDonation donation = new FoodDonation();
        donation.setDonor(user);
        donation.setFoodName(foodName);
        donation.setQuantity(aiResult.getEstimatedQuantity());
        donation.setFreshnessScore(aiResult.getFreshnessScore());
        donation.setExpiryTime(aiResult.getExpiryTime());
        donation.setImageUrl(imageUrl);
        
        donationService.saveDonation(donation);

        return "redirect:/donor/dashboard?success=true";
    }
}

