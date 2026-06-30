package com.disaster.controller;

import com.disaster.model.Broadcast;
import com.disaster.model.User;
import com.disaster.repository.UserRepository;
import com.disaster.service.BroadcastService;
import com.disaster.service.EmailService;
import com.disaster.service.OtpService;
import com.disaster.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private BroadcastService broadcastService;

    // ================= 1. USER LOGIN =================
    
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String email,
                          @RequestParam String password,
                          HttpSession session,
                          Model model) {

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            model.addAttribute("error", "Invalid email or password");
            return "login";
        }

        if ("ADMIN".equals(user.getRole())) {
            model.addAttribute("error", "Admin please use the Admin Portal to login.");
            return "login";
        }

        if (!user.isEnabled()) {
            model.addAttribute("error", "Please verify OTP before login");
            return "login";
        }

        session.setAttribute("loggedUser", user);
        return "redirect:/user/dashboard";
    }

    // ================= 2. REGISTER & INITIAL OTP =================

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("user", new User()); 
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user, Model model) {
        if (userRepository.existsByEmail(user.getEmail())) {
            model.addAttribute("error", "Email already registered");
            return "register";
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setOtp(OtpService.generateOtp());
        user.setEnabled(false);
        user.setRole("USER"); 
        userRepository.save(user);
        emailService.sendOtp(user.getEmail(), user.getOtp());
        return "redirect:/verify-otp?email=" + user.getEmail();
    }

    @GetMapping("/verify-otp")
    public String verifyOtpPage(@RequestParam String email, Model model) {
        model.addAttribute("email", email);
        return "verify-otp";
    }

    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam String email, @RequestParam String otp, Model model) {
        User user = userRepository.findByEmail(email.trim()).orElse(null);
        if (user != null && otp.trim().equals(user.getOtp())) {
            user.setEnabled(true);
            user.setOtp(null);
            userRepository.save(user);
            return "redirect:/login?verified=true";
        }
        model.addAttribute("error", "Invalid OTP.");
        return "verify-otp";
    }

    // ================= USER DASHBOARD (GUEST SUPPORTED) =================
    @GetMapping("/user/dashboard")
    public String userDashboard(Model model, HttpSession session) {
        // Session check: Guest user ke liye null rehne do
        User user = (User) session.getAttribute("loggedUser");

        // Latest alert fetch karo database se
        Broadcast latest = broadcastService.getLatestNotice(); 
        
        // Agar user login hai toh model mein daalo, varna guest rahega
        if (user != null) {
            model.addAttribute("loggedUser", user);
        }
        
        model.addAttribute("latestAlert", latest);
        
        // Aapki file ka naam 'dashboard.html' hai toh return "dashboard" karein
        return "dashboard"; 
    }

    // ================= LIVE AI INSIGHTS API =================
    @GetMapping("/api/ai-insights")
    @ResponseBody // Zaroori hai JSON data ke liye
    public List<String> getAIInsights() {
        List<String> insights = new ArrayList<>();
        
        // Database se latest update uthao
        Broadcast latest = broadcastService.getLatestNotice();
        
        if (latest != null) {
            insights.add("⚠️ ALERT: " + latest.getSubject());
        }
        
        // Static AI Insights for demo
        insights.add("🔥 Flood risk high in coastal areas");
        insights.add("⚡ Fire risk increasing in cities");
        insights.add("🌪️ Cyclone tracking active");
        
        return insights;
    }

    // ================= 3. FORGOT PASSWORD SECTION =================

    @GetMapping("/forgot-password")
    public String showForgotPasswordPage() {
        return "forgot-password"; 
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam String email, Model model) {
        User user = userRepository.findByEmail(email.trim()).orElse(null);
        
        if (user == null) {
            model.addAttribute("error", "Email registered nahi hai!");
            return "forgot-password";
        }

        String resetOtp = OtpService.generateOtp();
        user.setOtp(resetOtp);
        userRepository.save(user);

        try {
            emailService.sendOtp(user.getEmail(), resetOtp);
            model.addAttribute("email", user.getEmail());
            model.addAttribute("message", "Reset code aapke email par bhej diya gaya hai.");
            return "verify-reset-otp"; 
        } catch (Exception e) {
            model.addAttribute("error", "Email bhejne mein samasya aayi.");
            return "forgot-password";
        }
    }

    @PostMapping("/reset-password")
    public String handleResetPassword(@RequestParam String email, 
                                      @RequestParam String otp, 
                                      @RequestParam String newPassword, 
                                      Model model) {
        
        User user = userRepository.findByEmail(email.trim()).orElse(null);

        if (user != null && user.getOtp() != null && user.getOtp().equals(otp.trim())) {
            user.setPassword(passwordEncoder.encode(newPassword));
            user.setOtp(null); 
            userRepository.save(user);
            return "redirect:/login?resetSuccess=true";
        }

        model.addAttribute("error", "Galt OTP! Kripya sahi code check karein.");
        model.addAttribute("email", email);
        return "verify-reset-otp";
    }

    // ================= 4. LOGOUT =================

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}