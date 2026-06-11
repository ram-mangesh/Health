package com.recoverai.repository;

import com.recoverai.entity.WoundImage;
import com.recoverai.entity.WoundImage.HealingStatus;
import com.recoverai.entity.WoundImage.InfectionRisk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WoundImageRepository extends JpaRepository<WoundImage, Long> {
    
    List<WoundImage> findByRequiresImmediateAttentionTrueOrderByCapturedAtDesc();
    
    @Query("SELECT w FROM WoundImage w JOIN FETCH w.patient WHERE w.requiresImmediateAttention = true ORDER BY w.capturedAt DESC")
    List<WoundImage> findAllUrgentRecent();
    
    List<WoundImage> findByPatientId(Long patientId);
    
    List<WoundImage> findByPatientIdAndWoundLocation(Long patientId, String woundLocation);
    
    List<WoundImage> findByPatientIdAndRequiresImmediateAttention(
        Long patientId, Boolean requiresAttention);
    
    List<WoundImage> findByPatientIdAndInfectionRisk(Long patientId, InfectionRisk risk);
    
    @Query("SELECT w FROM WoundImage w WHERE w.patient.id = :patientId " +
           "AND w.woundLocation = :location ORDER BY w.capturedAt DESC")
    List<WoundImage> findProgressionByLocation(
        @Param("patientId") Long patientId, 
        @Param("location") String location);
    
    @Query("SELECT w FROM WoundImage w WHERE w.patient.id = :patientId " +
           "ORDER BY w.capturedAt DESC")
    List<WoundImage> findRecentImages(@Param("patientId") Long patientId);
    
    List<WoundImage> findByCapturedAtBetween(LocalDateTime start, LocalDateTime end);
}
