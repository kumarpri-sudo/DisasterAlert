package com.disaster.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;

@Service
public class AiPredictionService {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String AI_URL = "http://localhost:5000/predict";

    public String predictSeverity(String disasterType, int peopleAffected) 
    {
    	    try {

    	        Map<String, Object> request = new HashMap<>();
    	        request.put("disasterType", disasterType);
    	        request.put("peopleAffected", peopleAffected);

    	        ResponseEntity<Map> response =
    	                restTemplate.postForEntity(AI_URL, request, Map.class);

    	        if(response.getBody() != null &&
    	           response.getBody().containsKey("severity")){

    	            return response.getBody()
    	                    .get("severity")
    	                    .toString()
    	                    .toUpperCase();
    	        }

    	    } catch(Exception e){
    	        System.out.println("AI failed → fallback");
    	    }

    	    // 🔥 fallback logic

    	    if(peopleAffected >= 500) return "HIGH";
    	    if(peopleAffected >= 100) return "MEDIUM";

    	    return "LOW";

    }
}
