package com.foodlink.controller;

import com.foodlink.entity.Role;
import com.foodlink.entity.User;
import com.foodlink.service.FoodDonationService;
import com.foodlink.service.RequestService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/ngo")

public class NgoController {

    @Autowired private FoodDonationService donationService;
    @Autowired private RequestService requestService;

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || user.getRole() != Role.NGO) return "redirect:/auth/login";

        model.addAttribute("availableDonations", donationService.getAvailableDonations());
        var requests = requestService.getNgoRequests(user.getId());
        model.addAttribute("myRequests", requests);
        
        long acceptedCount = requests.stream()
                .filter(r -> r.getStatus() == com.foodlink.entity.RequestStatus.ACCEPTED)
                .count();
        model.addAttribute("acceptedRequestsCount", acceptedCount);
        
        return "ngo-dashboard";
    }

    @PostMapping("/request/{foodId}")
    public String requestFood(@PathVariable Long foodId, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || user.getRole() != Role.NGO) return "redirect:/auth/login";

        try {
            requestService.createRequest(foodId, user);
        } catch (Exception e) {
            return "redirect:/ngo/dashboard?error=true";
        }
        
        return "redirect:/ngo/dashboard?success=true";
    }

    @PostMapping("/request/{requestId}/complete")
    public String completeRequest(@PathVariable Long requestId, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || user.getRole() != Role.NGO) return "redirect:/auth/login";
        requestService.completeRequest(requestId);
        return "redirect:/ngo/dashboard?success=true";
    }
}

