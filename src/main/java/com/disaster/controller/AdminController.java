package com.disaster.controller;

import com.disaster.model.User;
import com.disaster.repository.UserRepository;
import com.disaster.model.Broadcast;
import com.disaster.model.Disaster;
import com.disaster.service.DisasterService;
import com.disaster.service.UserService;
import com.disaster.service.EmailService;
import com.disaster.service.SmsService;
//import com.disaster.service.SmsService;
import com.disaster.service.BroadcastService; // ✅ Naya Import
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DisasterService disasterService;

    @Autowired
    private UserService userService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private SmsService smsService;

    @Autowired
    private BroadcastService broadcastService; // ✅ Inject Kiya

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Helper method
    private boolean isNotAdmin(HttpSession session) {
        User user = (User) session.getAttribute("loggedUser");
        return user == null || !"ADMIN".equals(user.getRole());
    }

    // ================= 1. ADMIN LOGIN PAGE =================
    @GetMapping("/admin/login")
    public String adminLoginPage(HttpSession session) {
        if (!isNotAdmin(session)) {
            return "redirect:/admin/dashboard";
        }
        return "admin-login"; 
    }

    // ================= 2. PROCESS ADMIN LOGIN =================
    @PostMapping("/admin/login")
    public String processAdminLogin(@RequestParam String email, 
                                    @RequestParam String password, 
                                    HttpSession session, 
                                    Model model) {
        
        User user = userService.findByEmail(email);

        if (user != null && 
            passwordEncoder.matches(password, user.getPassword()) && 
            "ADMIN".equals(user.getRole())) {
            
            session.setAttribute("loggedUser", user);
            return "redirect:/admin/dashboard";
        }

        model.addAttribute("error", "Opps! Credentials galat hain ya aap Admin nahi hain.");
        return "admin-login";
    }

    // ================= 3. ADMIN DASHBOARD =================
    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model, HttpSession session) {
        if (isNotAdmin(session)) {
            return "redirect:/admin/login";
        }
        
        User user = (User) session.getAttribute("loggedUser");
        model.addAttribute("loggedUser", user); 
        model.addAttribute("disasters", disasterService.getAllDisasters());
        
        model.addAttribute("totalDisasters", disasterService.getTotalDisasterCount());
        model.addAttribute("highCount", disasterService.getHighSeverityCount());
        
        return "admin-dashboard"; 
    }

    // ================= 4. SHOW BROADCAST PAGE =================
    @GetMapping("/admin/broadcast")
    public String showBroadcastPage(HttpSession session, Model model) {
        if (isNotAdmin(session)) {
            return "redirect:/admin/login";
        }
        model.addAttribute("loggedUser", session.getAttribute("loggedUser"));
        return "admin-broadcast";
    }
    
    // ================= 5. PROCESS BROADCAST ALERT (MERGED) =================
    @PostMapping("/admin/broadcast-alert")
    public String processBroadcast(@RequestParam String subject, 
                                   @RequestParam String message, 
                                   HttpSession session, 
                                   RedirectAttributes redirectAttributes) {
        
        if (isNotAdmin(session)) {
            return "redirect:/admin/login";
        }

        // 1. Database mein save karo taaki User Dashboard par "Important Notice" dikhe
        broadcastService.saveAlert(subject, message);

        // 2. Saare Users fetch karke Email aur SMS bhejo
        List<User> allUsers = userService.getAllUsers();
        int successCount = 0;

        for (User user : allUsers) {
            try {
                 //Email Notification
                emailService.sendBroadcastEmail(user.getEmail(), subject, message);
                
                 //SMS Notification (Twilio)
                smsService.sendDirectSms(user.getPhone(), "ALERT: " + subject + " - " + message);
                
                successCount++;
            } catch (Exception e) {
                System.err.println("Failed to notify user: " + user.getEmail());
            }
        }

        redirectAttributes.addFlashAttribute("success", "Alert saved & broadcasted to " + successCount + " users!");
        return "redirect:/admin/dashboard";
    }
    
    // ================= 6. UPDATE DISASTER STATUS =================
    @PostMapping("/admin/update-status")
    public String updateStatus(@RequestParam Long id, 
                               @RequestParam String status, 
                               HttpSession session) {
        if (isNotAdmin(session)) {
            return "redirect:/admin/login";
        }
        disasterService.updateStatus(id, status);
        return "redirect:/admin/dashboard";
    }

    // ================= 7. DELETE DISASTER =================
    @GetMapping("/admin/disaster/delete/{id}")
    public String deleteDisaster(@PathVariable Long id, HttpSession session) {
        if (isNotAdmin(session)) {
            return "redirect:/admin/login";
        }
        disasterService.deleteDisasterById(id);
        return "redirect:/admin/dashboard";
    }

    // ================= 8. ADMIN LOGOUT =================
    @GetMapping("/admin/logout")
    public String adminLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login?logout";
    }
    
}