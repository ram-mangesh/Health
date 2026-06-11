package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "medical_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicalRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;
    
    @Column(nullable = false)
    private String fileName;
    
    @Column(nullable = false)
    private String filePath;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecordType recordType;
    
    @Column(length = 10000)
    private String extractedText; // OCR output
    
    @Column(length = 5000)
    private String nlpSummary; // AI-generated summary
    
    @Column(length = 2000)
    private String keyFindings; // Extracted key medical findings
    
    @Column(length = 1000)
    private String medications; // Extracted medications
    
    @Column(length = 1000)
    private String diagnoses; // Extracted diagnoses
    
    private Boolean processed = false;
    
    @Enumerated(EnumType.STRING)
    private ProcessingStatus processingStatus = ProcessingStatus.PENDING;
    
    private String processingError;
    
    @Column(name = "uploaded_by")
    private Long uploadedBy;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime uploadedAt;
    
    private LocalDateTime processedAt;
    
    public enum RecordType {
        DISCHARGE_SUMMARY,
        LAB_REPORT,
        LAB_RESULT,
        BLOOD_TEST,
        PRESCRIPTION,
        RADIOLOGY_REPORT,
        PATHOLOGY_REPORT,
        SURGICAL_REPORT,
        CONSULTATION_NOTE,
        MEDICAL_BILL,
        OTHER
    }
    
    public enum ProcessingStatus {
        PENDING,
        PROCESSING,
        COMPLETED,
        FAILED
    }
}
