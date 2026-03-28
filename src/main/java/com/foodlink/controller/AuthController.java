package com.foodlink.controller;

import com.foodlink.entity.Role;
import com.foodlink.entity.User;
import com.foodlink.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;

@Controller
@RequestMapping("/auth")

public class AuthController {

    @Autowired
    private UserService userService;

    @Value("${google.maps.api-key:}")
    private String googleMapsApiKey;

    @GetMapping("/login")
    public String showLoginForm(Model model) {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {
        Optional<User> userOpt = userService.authenticate(email, password);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            session.setAttribute("loggedInUser", user);

            return switch (user.getRole()) {
                case ADMIN -> "redirect:/admin/dashboard";
                case DONOR -> "redirect:/donor/dashboard";
                case NGO -> "redirect:/ngo/dashboard";
            };
        } else {
            model.addAttribute("error", "Invalid email or password");
            return "login";
        }
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("googleMapsApiKey", googleMapsApiKey);
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute User user,
            @RequestParam double latitude,
            @RequestParam double longitude,
            Model model) {
        try {
            userService.registerUser(user, latitude, longitude);
            return "redirect:/auth/login?success=true";
        } catch (Exception e) {
            model.addAttribute("error", "Registration failed. Email might already exist.");
            return "register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
