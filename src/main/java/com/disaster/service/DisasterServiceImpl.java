package com.disaster.service;

import com.disaster.dto.DisasterDTO;
import com.disaster.model.Disaster;
import com.disaster.repository.DisasterRepository;
import com.disaster.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DisasterServiceImpl implements DisasterService {

    private final UserRepository userRepository;

    @Autowired
    private DisasterRepository disasterRepository;

    @Autowired
    private GeocodingService geocodingService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private AiPredictionService aiPredictionService;

    DisasterServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ================= UPDATE STATUS =================

    public void updateStatus(Long id, String status) {
        Disaster disaster = disasterRepository.findById(id).orElse(null);

        if (disaster != null) {
            disaster.setStatus(status);
            disasterRepository.save(disaster);
        }
    }

    // ================= SEARCH =================

    @Override
    public List<Disaster> searchByIdOrLocation(String keyword) {

        try {
            Long id = Long.parseLong(keyword);
            Disaster d = disasterRepository.findById(id).orElse(null);
            return d != null ? List.of(d) : List.of();

        } catch (NumberFormatException e) {

            return disasterRepository
                    .findByLocationNameContainingIgnoreCase(keyword);
        }
    }

    // ================= SAVE DISASTER =================

    @Override
    public Disaster saveDisaster(Disaster disaster) {

        // 1️⃣ AUTO GEOLOCATION
        double[] latLng =
                geocodingService.getLatLng(disaster.getLocationName());

        disaster.setLatitude(latLng[0]);
        disaster.setLongitude(latLng[1]);

        // 2️⃣ AI SEVERITY PREDICTION
        String aiSeverity =
                aiPredictionService.predictSeverity(
                        disaster.getDisasterType(),
                        disaster.getPeopleAffected()
                );

        disaster.setSeverityLevel(aiSeverity);
        disaster.setStatus("REPORTED");

        Disaster savedDisaster =
                disasterRepository.save(disaster);

        // 3️⃣ HIGH SEVERITY ALERT
        if ("HIGH".equalsIgnoreCase(aiSeverity)) {

            try {

                emailService.sendSeverityAlert(
                        "admin@disaster.com",
                        aiSeverity,
                        disaster.getLocationName(),
                        disaster.getPeopleAffected()
                );

                System.out.println("🚨 High severity alert email sent");

            } catch (Exception e) {

                System.out.println("❌ Email alert failed");
            }
        }

        return savedDisaster;
    }

    // ================= BASIC FETCH =================

    @Override
    public List<Disaster> getAllDisasters() {
        return disasterRepository.findAll();
    }

    @Override
    public List<Disaster> getAllDisastersLatestFirst() {
        return disasterRepository.findAllOrderByReportedAtDesc();
    }

    @Override
    public Disaster getDisasterById(Long id) {
        return disasterRepository.findById(id).orElse(null);
    }

    @Override
    public List<Disaster> getDisastersByStatus(String status) {
        return disasterRepository.findByStatus(status);
    }

    @Override
    public List<Disaster> getDisastersBySeverity(String severity) {
        return disasterRepository.findBySeverityLevel(severity);
    }

    // ================= DASHBOARD =================

    @Override
    public long getTotalDisasterCount() {
        return disasterRepository.count();
    }

    @Override
    public long getHighSeverityCount() {
        return disasterRepository.countBySeverityLevel("HIGH");
    }

    @Override
    public long getMediumDisasterCount() {
        return disasterRepository.countBySeverityLevel("MEDIUM");
    }

    @Override
    public long getLowSeverityCount() {
        return disasterRepository.countBySeverityLevel("LOW");
    }

    // ================= MAP DATA =================

    @Override
    public List<DisasterDTO> getDisastersForMap() {
        return disasterRepository.findAllForMap();
    }

    // ================= ADMIN =================

    @Override
    public void deleteDisasterById(Long id) {
        disasterRepository.deleteById(id);
    }

    // ================= UNUSED =================

    @Override
    public void save(Disaster disaster) {
        // not used
    }

    @Override
    public long getHighDisasterCount() {
        return 0;
    }

    @Override
    public long getLowDisasterCount() {
        return 0;
    }
}