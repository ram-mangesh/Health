package com.recoverai.repository;

import com.recoverai.entity.CaregiverTask;
import com.recoverai.entity.CaregiverTask.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CaregiverTaskRepository extends JpaRepository<CaregiverTask, Long> {
    
    List<CaregiverTask> findByPatientId(Long patientId);
    
    List<CaregiverTask> findByCaregiverId(Long caregiverId);
    
    List<CaregiverTask> findByCaregiverIdAndStatus(Long caregiverId, TaskStatus status);
    
    List<CaregiverTask> findByPatientIdAndStatus(Long patientId, TaskStatus status);
    
    @Query("SELECT t FROM CaregiverTask t WHERE t.caregiver.id = :caregiverId " +
           "AND t.status = 'PENDING' AND t.dueDateTime <= :now ORDER BY t.dueDateTime ASC")
    List<CaregiverTask> findUpcomingTasksForCaregiver(
        @Param("caregiverId") Long caregiverId, 
        @Param("now") LocalDateTime now);
    
    @Query("SELECT t FROM CaregiverTask t WHERE t.patient.id = :patientId " +
           "AND t.dueDateTime BETWEEN :start AND :end ORDER BY t.dueDateTime ASC")
    List<CaregiverTask> findTasksInDateRange(
        @Param("patientId") Long patientId,
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end);
    
    List<CaregiverTask> findByDueDateTimeLessThanAndStatus(LocalDateTime dateTime, TaskStatus status);
}
