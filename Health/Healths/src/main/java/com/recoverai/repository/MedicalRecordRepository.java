package com.recoverai.repository;

import com.recoverai.entity.MedicalRecord;
import com.recoverai.entity.MedicalRecord.ProcessingStatus;
import com.recoverai.entity.MedicalRecord.RecordType;
import com.recoverai.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
    
    List<MedicalRecord> findByPatient(User patient);
    
    List<MedicalRecord> findByPatientId(Long patientId);
    
    List<MedicalRecord> findByPatientIdAndRecordType(Long patientId, RecordType recordType);
    
    List<MedicalRecord> findByProcessingStatus(ProcessingStatus status);
    
    List<MedicalRecord> findByPatientIdAndProcessed(Long patientId, Boolean processed);
    
    List<MedicalRecord> findByUploadedAtBetween(LocalDateTime start, LocalDateTime end);
    
    Long countByPatientIdAndProcessingStatus(Long patientId, ProcessingStatus status);
}
