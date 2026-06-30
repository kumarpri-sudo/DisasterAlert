package com.disaster.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;
    
    // 1. Admin Notification Method (Jab koi user report kare)
    public void sendAdminNotification(String adminEmail, String disasterType, String location, String reportedBy, String mobNo) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(adminEmail);
        message.setSubject("🚨 NEW DISASTER REPORTED: " + disasterType);
        message.setText("Hello Admin,\n\n" +
                "A new disaster has been reported on the portal.\n\n" +
                "📍 Location: " + location + "\n" +
                "🔥 Type: " + disasterType + "\n" +
                "👤 Reported By: " + reportedBy + "\n" +
                "📞 Contact No: " + mobNo + "\n\n" +
                "Please login to the Admin Dashboard to verify and take action.");
        
        mailSender.send(message);
    }

    // 2. BROADCAST ALERT METHOD (Admin se saare Users ko bhejane ke liye) ✅ Naya Add Kiya
    public void sendBroadcastEmail(String userEmail, String subject, String messageContent) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(userEmail);
        message.setSubject("🚨 EMERGENCY ALERT: " + subject);
        message.setText("Important Update from Disaster Management Team:\n\n" +
                messageContent + "\n\n" +
                "Please stay alert and follow safety guidelines.\n" +
                "System: Smart Disaster Guard");
        
        mailSender.send(message);
    }
    
    // 3. OTP Verification Method
    public void sendOtp(String to, String otp) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(to);
        msg.setSubject("OTP Verification - Disaster Alert System");
        msg.setText("Your OTP is: " + otp);

        mailSender.send(msg);
    }

    // 4. Severity Alert Method
    public void sendSeverityAlert(
            String to,
            String severity,
            String location,
            int people
    ) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(to);
        msg.setSubject("🚨 Disaster Alert: " + severity);
        msg.setText(
            "Severity: " + severity +
            "\nLocation: " + location +
            "\nPeople Affected: " + people +
            "\n\nPlease take necessary action immediately."
        );

        mailSender.send(msg);
    }
}