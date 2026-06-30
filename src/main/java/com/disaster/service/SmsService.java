package com.disaster.service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.stereotype.Service;

@Service
public class SmsService {

    // 🚨 Twilio Details
    public static final String ACCOUNT_SID = "ACf78eb59c81967b46b159efbb7d8b9e31";
    public static final String AUTH_TOKEN = "c6c6f00583cc6ddd70c672bc92b7bb69";
    public static final String TWILIO_NUMBER = "+16415353529";

    // 1. Admin Alert Method (Jab koi naya disaster report ho)
    public void sendSmsAlert(String adminMobNo, String disasterType, String location) {
        try {
            Twilio.init(ACCOUNT_SID, AUTH_TOKEN);

            String msgBody = "🚨 ALERT: New " + disasterType + " reported at " + location + ". Check Admin Dashboard!";

            Message message = Message.creator(
                    new PhoneNumber(adminMobNo),
                    new PhoneNumber(TWILIO_NUMBER),
                    msgBody
            ).create();

            System.out.println("✅ Admin SMS Sent! SID: " + message.getSid());
        } catch (Exception e) {
            System.err.println("❌ Admin SMS Failed: " + e.getMessage());
        }
    }

    // 2. BROADCAST SMS METHOD (Saare users ko alert bhejane ke liye)
    public void sendDirectSms(String userPhone, String msg) {
        try {
            Twilio.init(ACCOUNT_SID, AUTH_TOKEN);

            // Format check: Phone number me '+' hona chahiye (e.g. +91...)
            if (userPhone != null && !userPhone.startsWith("+")) {
                userPhone = "+91" + userPhone;
            }

            Message message = Message.creator(
                    new PhoneNumber(userPhone),
                    new PhoneNumber(TWILIO_NUMBER),
                    msg
            ).create();

            System.out.println("✅ Broadcast SMS Sent to " + userPhone + "! SID: " + message.getSid());
        } catch (Exception e) {
            System.err.println("❌ Broadcast SMS Failed for " + userPhone + ": " + e.getMessage());
        }
    }
}