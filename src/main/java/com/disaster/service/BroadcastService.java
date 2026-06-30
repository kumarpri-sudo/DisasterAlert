package com.disaster.service;

import com.disaster.model.Broadcast;
import com.disaster.repository.BroadcastRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class BroadcastService {

    private final RestTemplate restTemplate;

    private final OtpService otpService;

    @Autowired
    private BroadcastRepository broadcastRepository;

    BroadcastService(OtpService otpService, RestTemplate restTemplate) {
        this.otpService = otpService;
        this.restTemplate = restTemplate;
    }

    // Alert save karne ke liye (Admin use karega)
    public void saveAlert(String subject, String message) {
        Broadcast broadcast = new Broadcast();
        broadcast.setSubject(subject);
        broadcast.setMessage(message);
        broadcastRepository.save(broadcast);
    }

    // Latest alert dikhane ke liye (User Dashboard use karega)
    public Broadcast getLatestNotice() {
        return broadcastRepository.findLatestAlert();
    }
}