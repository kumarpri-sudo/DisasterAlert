package com.disaster.controller;

import com.disaster.model.Disaster;
import com.disaster.model.User;
import com.disaster.service.DisasterService;
import com.disaster.service.EmailService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class DisasterController {

    @Autowired
    private DisasterService disasterService;

    @Autowired
    private EmailService emailService;

    // ================= DASHBOARD MAPPING (FIXED) =================
    // Maine yahan dono mappings de di hain taaki redirect aur link dono kaam karein
    @GetMapping({"/home", "/dashboard"})
    public String dashboard(Model model, HttpSession session) {
        User loggedUser = (User) session.getAttribute("loggedUser");
        
        // Agar user logged in nahi hai, toh use login par bhej do (Optional but recommended)
        if (loggedUser == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("loggedUser", loggedUser);

        // Stats fetch kar rahe hain
        model.addAttribute("totalDisasters", disasterService.getTotalDisasterCount());
        model.addAttribute("highCount", disasterService.getHighSeverityCount());
        model.addAttribute("mediumCount", disasterService.getMediumDisasterCount());
        model.addAttribute("lowCount", disasterService.getLowSeverityCount());
        
        // Latest disasters
        model.addAttribute("disasters", disasterService.getAllDisastersLatestFirst());

        return "dashboard"; // dashboard.html file return hogi
    }

    // ================= PROTECTED REPORT FORM =================
    @GetMapping("/report-disaster")
    public String showReportPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedUser");

        if (user == null) {
            return "redirect:/login"; // Seedha redirect karein
        }

        model.addAttribute("disaster", new Disaster()); 
        return "report-disaster";
    }

    // ================= SAVE DISASTER & NOTIFY =================
    @PostMapping("/report-disaster")
    public String submitForm(@ModelAttribute Disaster disaster, HttpSession session) {
        User loggedUser = (User) session.getAttribute("loggedUser");

        if (loggedUser == null) {
            return "redirect:/login";
        }

        // --- DATA PREPARATION ---
        disaster.setReportedBy(loggedUser);
        disaster.setReportedAt(LocalDateTime.now());
        disaster.setStatus("REPORTED");

        // 1. Database mein save karein
        disasterService.saveDisaster(disaster);

        // --- NOTIFICATION LOGIC ---
        String adminEmail = "pritamkuswaha5@gmail.com"; 

        try {
            emailService.sendAdminNotification(
                adminEmail, 
                disaster.getDisasterType(), 
                disaster.getLocationName() + " (" + disaster.getState() + ")",
                loggedUser.getName(), 
                loggedUser.getPhone()
            );
            System.out.println("✅ Admin notified via Email!");
        } catch (Exception e) {
            System.err.println("⚠️ Email failed: " + e.getMessage());
        }

        // SMS logic commented properly now
        /*
        try {
            // smsService.sendSmsAlert(...);
        } catch (Exception e) {
            System.err.println("⚠️ SMS failed");
        }
        */

        return "redirect:/report-success"; // ✅ Ye ab function se bahar hai aur sahi kaam karega
    }

    // ================= DISASTER LIST & SEARCH =================
    @GetMapping("/disasters")
    public String allDisasters(@RequestParam(required = false) String keyword, Model model, HttpSession session) {
        List<Disaster> disasters;
        if (keyword != null && !keyword.isEmpty()) {
            disasters = disasterService.searchByIdOrLocation(keyword);
        } else {
            disasters = disasterService.getAllDisastersLatestFirst();
        }

        model.addAttribute("disasters", disasters);
        model.addAttribute("keyword", keyword);
        model.addAttribute("loggedUser", session.getAttribute("loggedUser"));

        return "disasters";
    }

    @GetMapping("/disaster/{id}")
    public String disasterDetails(@PathVariable Long id, Model model, HttpSession session) {
        Disaster disaster = disasterService.getDisasterById(id);
        if (disaster == null) {
            return "redirect:/disasters";
        }

        model.addAttribute("disaster", disaster);
        model.addAttribute("loggedUser", session.getAttribute("loggedUser"));
        return "disaster-details";
    }

    @GetMapping("/report-success")
    public String reportSuccess(Model model, HttpSession session) {
        model.addAttribute("loggedUser", session.getAttribute("loggedUser"));
        return "report-success";
    }
}