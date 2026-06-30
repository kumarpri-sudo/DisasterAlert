package com.disaster.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.util.List;
import java.util.Map;

@Service
public class GeocodingService {

    private final RestTemplate restTemplate = new RestTemplate();

    public double[] getLatLng(String locationName) {
        try {
            // Address ko properly format karein
            String query = locationName.trim() + ", India";
            String url = "https://nominatim.openstreetmap.org/search?q=" + query + "&format=json&limit=1";

            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "DisasterAlertSystem/1.0"); // Block hone se bachne ke liye
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<List> response = restTemplate.exchange(url, HttpMethod.GET, entity, List.class);
            List<Map<String, Object>> body = response.getBody();

            if (body != null && !body.isEmpty()) {
                Map<String, Object> data = body.get(0);
                double lat = Double.parseDouble(data.get("lat").toString());
                double lon = Double.parseDouble(data.get("lon").toString());
                return new double[]{lat, lon};
            }
        } catch (Exception e) {
            System.err.println("Geocoding Error: " + e.getMessage());
        }

        // Smart Fallback: Agar API fail ho jaye
        if (locationName.toLowerCase().contains("lucknow")) return new double[]{26.8467, 80.9462};
        return new double[]{20.5937, 78.9629}; // Center of India
    }
}