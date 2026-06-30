package com.disaster.dto;

public class DisasterDTO {

    private Long id;
    private String disasterType;
    private String locationName;
    private Double latitude;
    private Double longitude;
    private String severityLevel;
    private String status;

    // 🔥 VERY IMPORTANT: EXACT constructor
    public DisasterDTO(Long id,
                       String disasterType,
                       String locationName,
                       Double latitude,
                       Double longitude,
                       String severityLevel,
                       String status) {
        this.id = id;
        this.disasterType = disasterType;
        this.locationName = locationName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.severityLevel = severityLevel;
        this.status = status;
    }

    public Long getId() { return id; }
    public String getDisasterType() { return disasterType; }
    public String getLocationName() { return locationName; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public String getSeverityLevel() { return severityLevel; }
    public String getStatus() { return status; }
}
