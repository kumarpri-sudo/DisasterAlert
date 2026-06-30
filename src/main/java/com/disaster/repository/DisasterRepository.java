package com.disaster.repository;

import com.disaster.model.Disaster;
import com.disaster.model.User;
import com.disaster.dto.DisasterDTO;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DisasterRepository extends JpaRepository<Disaster, Long> {

    // =========================
    // BASIC QUERIES
    // =========================

    @Query("SELECT d FROM Disaster d ORDER BY d.reportedAt DESC")
    List<Disaster> findAllOrderByReportedAtDesc();

    List<Disaster> findByReportedBy(User user);

    List<Disaster> findByStatus(String status);

    List<Disaster> findBySeverityLevel(String severityLevel);

    long countBySeverityLevel(String severityLevel);

    // =========================
    // 🔥 MAP / API SAFE QUERY (DTO) — FIXED
    // =========================

    @Query(
        "SELECT new com.disaster.dto.DisasterDTO(" +
        "d.id, d.disasterType, d.locationName, " +
        "d.latitude, d.longitude, d.severityLevel, d.status) " +
        "FROM Disaster d " +
        "WHERE d.latitude IS NOT NULL AND d.longitude IS NOT NULL"
    )
    List<DisasterDTO> findAllForMap();

	List<Disaster> findByLocationNameContainingIgnoreCase(String keyword);

    // deleteById(Long id) → already provided by JpaRepository
}
