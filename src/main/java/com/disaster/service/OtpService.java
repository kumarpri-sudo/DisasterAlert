package com.disaster.service;

import org.springframework.stereotype.Service;

@Service
public class OtpService {

    public static String generateOtp() {
        return String.valueOf((int)(Math.random() * 900000) + 100000);
    }
}
