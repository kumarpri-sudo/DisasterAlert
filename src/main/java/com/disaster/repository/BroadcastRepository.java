package com.disaster.repository;

import com.disaster.model.Broadcast;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface BroadcastRepository extends JpaRepository<Broadcast, Long> {
    
    // Sabse naya alert nikalne ke liye custom query
    @Query("SELECT b FROM Broadcast b ORDER BY b.createdAt DESC LIMIT 1")
    Broadcast findLatestAlert();
}