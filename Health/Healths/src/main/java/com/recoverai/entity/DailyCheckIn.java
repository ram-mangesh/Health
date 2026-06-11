package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "daily_check_ins")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailyCheckIn {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;
    
    @Column(nullable = false)
    private LocalDate checkInDate;
    
    // Pain Assessment (1-10)
    private Integer painLevel;
    
    private String painLocation;
    
    @Column(length = 500)
    private String painDescription;
    
    // Mood & Mental State
    @Enumerated(EnumType.STRING)
    private MoodLevel mood;
    
    private Integer anxietyLevel; // 1-10
    
    private Integer sleepQuality; // 1-10
    
    private Double hoursSlept;
    
    // Physical Activity
    private Integer stepsWalked;
    
    private Integer exerciseMinutes;
    
    @Enumerated(EnumType.STRING)
    private EnergyLevel energyLevel;
    
    // Symptoms
    private Boolean hasFever;
    
    private Double temperature;
    
    private Boolean hasNausea;
    
    private Boolean hasDizziness;
    
    private Boolean hasShortBreath;
    
    @Column(length = 1000)
    private String otherSymptoms;
    
    // Medication Adherence
    private Boolean tookAllMedications;
    
    @Column(length = 500)
    private String missedMedicationsReason;
    
    // Wound Care (if applicable)
    private Boolean woundCareCompleted;
    
    @Column(length = 500)
    private String woundNotes;
    
    // Environment Tracking (Feature 14)
    private Boolean environmentScanCompleted = false;
    
    private Integer cleanlinessScore; // 1-10
    
    private String environmentImageUrl;
    
    @Column(length = 1000)
    private String environmentAiAnalysis;
    
    // Appetite
    @Enumerated(EnumType.STRING)
    private AppetiteLevel appetite;
    
    private Integer mealsConsumed;
    
    private Integer waterIntakeMl;
    
    // AI Analysis
    @Column(length = 2000)
    private String aiRecommendations;
    
    @Column(length = 1000)
    private String aiRiskAssessment;
    
    private Boolean requiresAttention = false;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    public enum MoodLevel {
        EXCELLENT,
        GOOD,
        NEUTRAL,
        LOW,
        VERY_LOW
    }
    
    public enum EnergyLevel {
        HIGH,
        MODERATE,
        LOW,
        VERY_LOW
    }
    
    public enum AppetiteLevel {
        EXCELLENT,
        GOOD,
        FAIR,
        POOR,
        VERY_POOR
    }
}
