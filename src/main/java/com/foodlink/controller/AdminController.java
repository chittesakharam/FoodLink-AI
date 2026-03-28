package com.foodlink.controller;

import com.foodlink.entity.Role;
import com.foodlink.entity.User;
import com.foodlink.service.FoodDonationService;
import com.foodlink.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

import com.foodlink.entity.FoodDonation;
import com.foodlink.service.RequestService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequestMapping("/admin")

public class AdminController {

    @Autowired private UserService userService;
    @Autowired private FoodDonationService donationService;
    @Autowired private RequestService requestService;

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || user.getRole() != Role.ADMIN) return "redirect:/auth/login";

        List<User> allUsers = userService.findAllUsers();
        List<FoodDonation> allDonations = donationService.findAllDonations();
        
        model.addAttribute("users", allUsers);
        model.addAttribute("donations", allDonations);
        model.addAttribute("pendingRequests", requestService.getPendingRequests());
        
        // Prevent Jackson infinite recursion
        model.addAttribute("adminCount", allUsers.stream().filter(u -> u.getRole() == Role.ADMIN).count());
        model.addAttribute("donorCount", allUsers.stream().filter(u -> u.getRole() == Role.DONOR).count());
        model.addAttribute("ngoCount", allUsers.stream().filter(u -> u.getRole() == Role.NGO).count());
        
        model.addAttribute("availableCount", allDonations.stream().filter(d -> d.getStatus() == com.foodlink.entity.DonationStatus.AVAILABLE).count());
        model.addAttribute("acceptedCount", allDonations.stream().filter(d -> d.getStatus() == com.foodlink.entity.DonationStatus.ACCEPTED).count());
        model.addAttribute("completedCount", allDonations.stream().filter(d -> d.getStatus() == com.foodlink.entity.DonationStatus.COMPLETED).count());
        
        return "admin-dashboard";
    }

    @PostMapping("/request/{requestId}/accept")
    public String acceptRequest(@PathVariable Long requestId, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || user.getRole() != Role.ADMIN) return "redirect:/auth/login";
        requestService.acceptRequest(requestId);
        return "redirect:/admin/dashboard?success=true";
    }

    @PostMapping("/request/{requestId}/reject")
    public String rejectRequest(@PathVariable Long requestId, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || user.getRole() != Role.ADMIN) return "redirect:/auth/login";
        requestService.rejectRequest(requestId);
        return "redirect:/admin/dashboard?success=true";
    }
}

