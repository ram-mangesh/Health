package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "mood_entries")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MoodEntry {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MoodLevel moodLevel;
    
    @Column(length = 2000)
    private String journalEntry;
    
    // AI Sentiment Analysis
    @Enumerated(EnumType.STRING)
    private SentimentScore sentimentScore;
    
    private Double sentimentPositivity; // -1.0 to 1.0
    
    @Column(length = 1000)
    private String detectedEmotions; // JSON array of emotions
    
    @Column(length = 2000)
    private String aiInsights;
    
    // Mental Health Indicators
    private Boolean showsAnxietySignals = false;
    
    private Boolean showsDepressionSignals = false;
    
    private Boolean requiresProfessionalAttention = false;
    
    @Column(length = 1000)
    private String concerningPatterns;
    
    @Column(length = 1000)
    private String supportiveRecommendations;
    
    // Triggers & Context
    @Column(length = 500)
    private String triggers; // What affected mood
    
    @Column(length = 500)
    private String copingStrategies; // What helped
    
    private Integer stressLevel; // 1-10
    
    private Integer energyLevel; // 1-10
    
    @Enumerated(EnumType.STRING)
    private ProcessingStatus processingStatus = ProcessingStatus.PENDING;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime processedAt;
    
    public enum MoodLevel {
        VERY_HAPPY,
        HAPPY,
        CONTENT,
        NEUTRAL,
        SAD,
        VERY_SAD,
        ANXIOUS,
        STRESSED,
        FRUSTRATED,
        ANGRY
    }
    
    public enum SentimentScore {
        VERY_POSITIVE,
        POSITIVE,
        NEUTRAL,
        NEGATIVE,
        VERY_NEGATIVE
    }
    
    public enum ProcessingStatus {
        PENDING,
        PROCESSING,
        COMPLETED,
        FAILED
    }
}
