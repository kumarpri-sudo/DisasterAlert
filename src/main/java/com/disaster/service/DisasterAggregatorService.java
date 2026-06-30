package com.disaster.service;

import com.disaster.dto.ExternalDisasterDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@Service
public class DisasterAggregatorService {

    @Autowired
    private RestTemplate restTemplate;

    // IMPORTANT: OpenWeatherMap API key yaha zaroor dalein
    private final String WEATHER_API_KEY = "YOUR_FREE_API_KEY_HERE";

    public List<ExternalDisasterDTO> getCombinedDisasters() {
        List<ExternalDisasterDTO> raw = new ArrayList<>();

        // 1. USGS (Earthquakes)
        raw.addAll(fetchUSGSEarthquakes());
        
        // 2. NASA (Wildfires, Floods, Severe Storms)
        raw.addAll(fetchNASADisasters());
        
        // 3. Weather (Current Alerts)
        raw.addAll(fetchWeatherAlerts("India")); 

        return mergeDuplicates(raw);
    }

    // ================= NASA FIXED =================
    private List<ExternalDisasterDTO> fetchNASADisasters() {
        List<ExternalDisasterDTO> list = new ArrayList<>();
        try {
            // Humne status=open aur limit lagayi hai taaki data clean mile
            String url = "https://eonet.gsfc.nasa.gov/api/v3/events?status=open&days=20";
            Map response = restTemplate.getForObject(url, Map.class);
            
            if (response != null && response.containsKey("events")) {
                List<Map> events = (List<Map>) response.get("events");

                for (Map event : events) {
                    String title = event.get("title").toString();
                    
                    // Category fetch logic
                    List<Map> categories = (List<Map>) event.get("categories");
                    String category = categories.isEmpty() ? "NATURAL DISASTER" : categories.get(0).get("title").toString();
                    
                    List<Map> geometries = (List<Map>) event.get("geometry");

                    if (!geometries.isEmpty()) {
                        // NASA coordinates [Longitude, Latitude] format mein bhejta hai
                        Map geo = geometries.get(0);
                        List coords = (List) geo.get("coordinates");
                        
                        double lon = Double.parseDouble(coords.get(0).toString());
                        double lat = Double.parseDouble(coords.get(1).toString());

                        // Data check for valid coordinates
                        if (lat != 0 && lon != 0) {
                            list.add(new ExternalDisasterDTO("NASA", category.toUpperCase(), title, lat, lon, "MEDIUM"));
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("❌ NASA API Parse Error: " + e.getMessage());
        }
        return list;
    }

    // ================= WEATHER ALERT FIXED =================
    private List<ExternalDisasterDTO> fetchWeatherAlerts(String country) {
        List<ExternalDisasterDTO> list = new ArrayList<>();
        try {
            // Current weather alerts for specific regions
            String url = "https://api.openweathermap.org/data/2.5/weather?q=" + country + "&appid=" + WEATHER_API_KEY;
            Map response = restTemplate.getForObject(url, Map.class);
            
            if (response != null && response.containsKey("weather")) {
                List<Map> weatherList = (List<Map>) response.get("weather");
                Map coord = (Map) response.get("coord");
                
                String condition = weatherList.get(0).get("main").toString();
                String description = weatherList.get(0).get("description").toString();
                
                double lat = Double.parseDouble(coord.get("lat").toString());
                double lon = Double.parseDouble(coord.get("lon").toString());

                // Sirf tabhi add karein jab condition 'Severe' ho
                List<String> dangerTypes = Arrays.asList("Thunderstorm", "Rain", "Snow", "Tornado", "Squall");
                if (dangerTypes.contains(condition)) {
                    list.add(new ExternalDisasterDTO("WEATHER-OFFICE", "WEATHER ALERT", description.toUpperCase(), lat, lon, "HIGH"));
                }
            }
        } catch (Exception e) {
            System.err.println("⚠️ Weather API Skip: Key check required");
        }
        return list;
    }

    // ================= USGS FIXED =================
    private List<ExternalDisasterDTO> fetchUSGSEarthquakes() {
        List<ExternalDisasterDTO> list = new ArrayList<>();
        try {
            String url = "https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/all_day.geojson";
            Map response = restTemplate.getForObject(url, Map.class);
            
            if (response != null && response.containsKey("features")) {
                List<Map> features = (List<Map>) response.get("features");
                for (Map f : features) {
                    Map prop = (Map) f.get("properties");
                    Map geo = (Map) f.get("geometry");
                    List co = (List) geo.get("coordinates");

                    // USGS index: 0=Lon, 1=Lat
                    double lon = Double.parseDouble(co.get(0).toString());
                    double lat = Double.parseDouble(co.get(1).toString());
                    String place = prop.get("place").toString();

                    list.add(new ExternalDisasterDTO("USGS", "EARTHQUAKE", place, lat, lon, "HIGH"));
                }
            }
        } catch (Exception e) {
            System.err.println("❌ USGS API Error: " + e.getMessage());
        }
        return list;
    }

    // ================= SMART MERGE =================
    private List<ExternalDisasterDTO> mergeDuplicates(List<ExternalDisasterDTO> raw) {
        List<ExternalDisasterDTO> merged = new ArrayList<>();
        for (ExternalDisasterDTO d : raw) {
            boolean isDuplicate = false;
            for (ExternalDisasterDTO m : merged) {
                // Radius increased to 80km for better grouping
                if (calculateDistance(d.getLatitude(), d.getLongitude(), m.getLatitude(), m.getLongitude()) < 80) {
                    if (!m.getSources().contains(d.getSources().get(0))) {
                        m.addSource(d.getSources().get(0));
                    }
                    isDuplicate = true;
                    break;
                }
            }
            if (!isDuplicate) merged.add(d);
        }
        return merged;
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat/2)*Math.sin(dLat/2) + Math.cos(Math.toRadians(lat1))*Math.cos(Math.toRadians(lat2))*Math.sin(dLon/2)*Math.sin(dLon/2);
        return R * (2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a)));
    }
}