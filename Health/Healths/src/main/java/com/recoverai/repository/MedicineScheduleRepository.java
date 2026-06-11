package com.recoverai.repository;

import com.recoverai.entity.MedicineSchedule;
import com.recoverai.entity.MedicineSchedule.ScheduleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MedicineScheduleRepository extends JpaRepository<MedicineSchedule, Long> {
    
    List<MedicineSchedule> findByPatientId(Long patientId);
    
    List<MedicineSchedule> findByDoctorId(Long doctorId);
    
    List<MedicineSchedule> findByPatientIdAndStatus(Long patientId, ScheduleStatus status);
    
    List<MedicineSchedule> findByPatientIdAndIsActive(Long patientId, Boolean isActive);
    
    @Query("SELECT m FROM MedicineSchedule m WHERE m.patient.id = :patientId " +
           "AND m.isActive = true AND m.status = 'ACTIVE' " +
           "AND (m.endDate IS NULL OR m.endDate >= :today)")
    List<MedicineSchedule> findActiveSchedules(
        @Param("patientId") Long patientId, 
        @Param("today") LocalDate today);
    
    @Query("SELECT m FROM MedicineSchedule m WHERE m.isActive = true " +
           "AND m.status = 'ACTIVE' AND m.enableAiCalling = true " +
           "AND m.startDate <= :today " +
           "AND (m.endDate IS NULL OR m.endDate >= :today)")
    List<MedicineSchedule> findAllActiveSchedulesWithCalling(@Param("today") LocalDate today);

    @Query("SELECT m FROM MedicineSchedule m WHERE m.isActive = true AND m.status = 'ACTIVE' " +
           "AND m.endDate IS NOT NULL AND m.endDate < :today")
    List<MedicineSchedule> findExpiredSchedules(@Param("today") LocalDate today);
}
