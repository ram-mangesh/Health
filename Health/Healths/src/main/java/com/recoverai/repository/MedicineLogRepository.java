package com.recoverai.repository;

import com.recoverai.entity.MedicineLog;
import com.recoverai.entity.MedicineLog.IntakeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicineLogRepository extends JpaRepository<MedicineLog, Long> {
    
    List<MedicineLog> findByScheduleId(Long scheduleId);
    
    List<MedicineLog> findByScheduleIdAndStatus(Long scheduleId, IntakeStatus status);
    
    Optional<MedicineLog> findByScheduleIdAndScheduledTime(Long scheduleId, LocalDateTime scheduledTime);
    
    @Query("SELECT ml FROM MedicineLog ml WHERE ml.schedule.patient.id = :patientId " +
           "AND ml.scheduledTime BETWEEN :start AND :end ORDER BY ml.scheduledTime DESC")
    List<MedicineLog> findLogsByPatientAndDateRange(
        @Param("patientId") Long patientId,
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end);
    
    @Query("SELECT ml FROM MedicineLog ml WHERE ml.status = 'PENDING' " +
           "AND ml.scheduledTime <= :now AND ml.aiCallMade = false")
    List<MedicineLog> findPendingCallReminders(@Param("now") LocalDateTime now);
    
    @Query("SELECT COUNT(ml) FROM MedicineLog ml WHERE ml.schedule.patient.id = :patientId " +
           "AND ml.status IN ('TAKEN_ON_TIME', 'TAKEN_LATE') " +
           "AND ml.scheduledTime BETWEEN :start AND :end")
    Long countCompletedMedications(
        @Param("patientId") Long patientId,
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end);
}
