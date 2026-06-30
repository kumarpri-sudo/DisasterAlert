package com.disaster.dto;

import java.util.ArrayList;
import java.util.List;

public class ExternalDisasterDTO {

    private String disasterType;
    private String location;
    private double latitude;
    private double longitude;
    private String severity;

    // ⭐ NEW FIELDS
    private List<String> sources = new ArrayList<>();
    private int verificationScore;

    public ExternalDisasterDTO(){}

    public ExternalDisasterDTO(
            String source,
            String disasterType,
            String location,
            double latitude,
            double longitude,
            String severity){

        this.disasterType = disasterType;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
        this.severity = severity;

        this.sources.add(source);
        this.verificationScore = 10;
    }

    public void addSource(String source){
        this.sources.add(source);
        this.verificationScore += 10;
    }

    public String getDisasterType() {
        return disasterType;
    }

    public String getLocation() {
        return location;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public String getSeverity() {
        return severity;
    }

    public List<String> getSources() {
        return sources;
    }

    public int getVerificationScore() {
        return verificationScore;
    }
}