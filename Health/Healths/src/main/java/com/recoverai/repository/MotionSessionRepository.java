package com.recoverai.repository;

import com.recoverai.entity.MotionSession;
import com.recoverai.entity.MotionSession.ExerciseType;
import com.recoverai.entity.MotionSession.ProcessingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MotionSessionRepository extends JpaRepository<MotionSession, Long> {
    
    List<MotionSession> findByPatientId(Long patientId);
    
    List<MotionSession> findByPatientIdAndExerciseType(Long patientId, ExerciseType exerciseType);
    
    List<MotionSession> findByPatientIdAndRecordedAtBetween(
        Long patientId, LocalDateTime start, LocalDateTime end);
    
    List<MotionSession> findByProcessingStatus(ProcessingStatus status);
    
    @Query("SELECT m FROM MotionSession m WHERE m.patient.id = :patientId " +
           "ORDER BY m.recordedAt DESC")
    List<MotionSession> findRecentSessions(@Param("patientId") Long patientId);
    
    @Query("SELECT AVG(m.formAccuracyScore) FROM MotionSession m " +
           "WHERE m.patient.id = :patientId AND m.exerciseType = :type " +
           "AND m.formAccuracyScore IS NOT NULL")
    Double getAverageFormScore(
        @Param("patientId") Long patientId, 
        @Param("type") ExerciseType type);
}
