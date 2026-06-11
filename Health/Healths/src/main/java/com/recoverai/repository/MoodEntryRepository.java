package com.recoverai.repository;

import com.recoverai.entity.MoodEntry;
import com.recoverai.entity.MoodEntry.MoodLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MoodEntryRepository extends JpaRepository<MoodEntry, Long> {
    
    List<MoodEntry> findByPatientId(Long patientId);
    
    List<MoodEntry> findByPatientIdAndCreatedAtBetween(
        Long patientId, LocalDateTime start, LocalDateTime end);
    
    List<MoodEntry> findByPatientIdAndRequiresProfessionalAttention(
        Long patientId, Boolean requiresAttention);
    
    @Query("SELECT m FROM MoodEntry m WHERE m.patient.id = :patientId " +
           "ORDER BY m.createdAt DESC")
    List<MoodEntry> findRecentMoodEntries(@Param("patientId") Long patientId);
    
    @Query("SELECT AVG(m.sentimentPositivity) FROM MoodEntry m " +
           "WHERE m.patient.id = :patientId AND m.createdAt BETWEEN :start AND :end " +
           "AND m.sentimentPositivity IS NOT NULL")
    Double getAverageSentiment(
        @Param("patientId") Long patientId,
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end);

	List<MoodEntry> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    
    List<MoodEntry> findByRequiresProfessionalAttentionTrue();
}
