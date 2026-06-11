package com.recoverai.repository;

import com.recoverai.entity.DailyCheckIn;
import com.recoverai.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyCheckInRepository extends JpaRepository<DailyCheckIn, Long> {
    
    List<DailyCheckIn> findByPatientId(Long patientId);
    
    Optional<DailyCheckIn> findByPatientIdAndCheckInDate(Long patientId, LocalDate checkInDate);
    
    List<DailyCheckIn> findByPatientIdAndCheckInDateBetween(
        Long patientId, LocalDate startDate, LocalDate endDate);
    
    List<DailyCheckIn> findByPatientIdAndRequiresAttention(Long patientId, Boolean requiresAttention);
    
    @Query("SELECT d FROM DailyCheckIn d WHERE d.patient.id = :patientId " +
           "ORDER BY d.checkInDate DESC")
    List<DailyCheckIn> findRecentCheckIns(@Param("patientId") Long patientId);
    
    @Query("SELECT d FROM DailyCheckIn d WHERE d.checkInDate = :date AND d.requiresAttention = true")
    List<DailyCheckIn> findCheckInsRequiringAttentionByDate(@Param("date") LocalDate date);
    
    List<DailyCheckIn> findByRequiresAttention(Boolean requiresAttention);
    
    Boolean existsByPatientIdAndCheckInDate(Long patientId, LocalDate checkInDate);
}
