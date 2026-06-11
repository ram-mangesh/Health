package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "motion_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MotionSession {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;
    
    @Column(nullable = false)
    private String sessionName;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExerciseType exerciseType;
    
    private String videoPath;
    
    private String thumbnailPath;
    
    private Integer durationSeconds;
    
    // AI Analysis Results
    @Column(length = 2000)
    private String poseAnalysis;
    
    private Integer repetitionsCompleted;
    
    private Integer formAccuracyScore; // 0-100
    
    @Column(length = 1000)
    private String formFeedback;
    
    @Column(length = 1000)
    private String improvementSuggestions;
    
    private Boolean hasCompletedSuccessfully;
    
    // Detected Issues
    private Boolean hasImproperForm;
    
    private Boolean hasRangeOfMotionIssue;
    
    private Boolean hasBalanceIssue;
    
    @Column(length = 1000)
    private String detectedIssues;
    
    // Progress Tracking
    private Integer caloriesBurned;
    
    private Integer averageHeartRate;
    
    private Integer maxHeartRate;
    
    @Enumerated(EnumType.STRING)
    private DifficultyLevel perceivedDifficulty;
    
    @Enumerated(EnumType.STRING)
    private ProcessingStatus processingStatus = ProcessingStatus.PENDING;
    
    private String processingError;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime recordedAt;
    
    private LocalDateTime processedAt;
    
    public enum ExerciseType {
        WALKING,
        STRETCHING,
        STRENGTH_TRAINING,
        BALANCE_EXERCISE,
        BREATHING_EXERCISE,
        PHYSICAL_THERAPY,
        YOGA,
        CUSTOM
    }
    
    public enum DifficultyLevel {
        VERY_EASY,
        EASY,
        MODERATE,
        HARD,
        VERY_HARD
    }
    
    public enum ProcessingStatus {
        PENDING,
        PROCESSING,
        COMPLETED,
        FAILED
    }
}
