package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "wound_images")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WoundImage {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;
    
    @Column(nullable = false)
    private String imagePath;
    
    private String thumbnailPath;
    
    private String woundLocation;
    
    @Enumerated(EnumType.STRING)
    private WoundType woundType;
    
    // AI Analysis Results
    @Column(length = 2000)
    private String aiAnalysis;
    
    @Enumerated(EnumType.STRING)
    private HealingStatus healingStatus;
    
    private Double woundAreaCm2;
    
    private Integer healingPercentage; // 0-100
    
    // Color Analysis
    private String dominantColor;
    
    private Boolean hasRedness;
    
    private Boolean hasSwelling;
    
    private Boolean hasPus;
    
    private Boolean hasDiscoloration;
    
    // Infection Risk Assessment
    @Enumerated(EnumType.STRING)
    private InfectionRisk infectionRisk;
    
    @Column(length = 1000)
    private String riskFactors;
    
    @Column(length = 1000)
    private String recommendations;
    
    private Boolean requiresImmediateAttention = false;
    
    // Progress Tracking
    @ManyToOne
    @JoinColumn(name = "previous_image_id")
    private WoundImage previousImage;
    
    @Column(length = 500)
    private String progressNotes;
    
    @Column(length = 500)
    private String patientNotes;
    
    @Enumerated(EnumType.STRING)
    private ProcessingStatus processingStatus = ProcessingStatus.PENDING;
    
    private String processingError;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime capturedAt;
    
    private LocalDateTime processedAt;
    
    public enum WoundType {
        SURGICAL_INCISION,
        PRESSURE_ULCER,
        DIABETIC_ULCER,
        VENOUS_ULCER,
        ARTERIAL_ULCER,
        BURN,
        LACERATION,
        ABRASION,
        OTHER
    }
    
    public enum HealingStatus {
        DETERIORATING,
        NO_CHANGE,
        SLIGHT_IMPROVEMENT,
        MODERATE_IMPROVEMENT,
        SIGNIFICANT_IMPROVEMENT,
        NEARLY_HEALED,
        FULLY_HEALED
    }
    
    public enum InfectionRisk {
        LOW,
        MODERATE,
        HIGH,
        CRITICAL
    }
    
    public enum ProcessingStatus {
        PENDING,
        PROCESSING,
        COMPLETED,
        FAILED
    }
}
