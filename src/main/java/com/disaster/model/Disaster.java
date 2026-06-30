package com.disaster.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "disasters")
public class Disaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Type: Flood, Earthquake, Fire, Cyclone
    @Column(nullable = false)
    private String disasterType;

    @Column(nullable = false)
    private String locationName;

    // Naya Field: State (e.g., Bihar, Maharashtra)
    private String state;

    @Column(length = 1000)
    private String description;

    private double latitude;
    private double longitude;

    private int peopleAffected;

    // Severity: LOW, MEDIUM, HIGH
    private String severityLevel;

    private String imagePath;

    // Status: REPORTED, IN_PROGRESS, RESOLVED, VERIFIED
    private String status;

    private LocalDateTime reportedAt;

    // User who reported this disaster
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reported_by")
    private User reportedBy;

    // ======================
    // CONSTRUCTOR
    // ======================
    public Disaster() {
        this.reportedAt = LocalDateTime.now();
        this.status = "REPORTED";
    }

    // ======================
    // GETTERS & SETTERS
    // ======================
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDisasterType() { return disasterType; }
    public void setDisasterType(String disasterType) { this.disasterType = disasterType; }

    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public int getPeopleAffected() { return peopleAffected; }
    public void setPeopleAffected(int peopleAffected) { this.peopleAffected = peopleAffected; }

    public String getSeverityLevel() { return severityLevel; }
    public void setSeverityLevel(String severityLevel) { this.severityLevel = severityLevel; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getReportedAt() { return reportedAt; }
    public void setReportedAt(LocalDateTime reportedAt) { this.reportedAt = reportedAt; }

    public User getReportedBy() { return reportedBy; }
    public void setReportedBy(User reportedBy) { this.reportedBy = reportedBy; }
}