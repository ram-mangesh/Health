package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "health_education")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HealthEducation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String title;
    
    @Column(length = 5000, nullable = false)
    private String content;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContentType contentType;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;
    
    @ElementCollection
    @CollectionTable(name = "education_tags", joinColumns = @JoinColumn(name = "education_id"))
    @Column(name = "tag")
    private Set<String> tags = new HashSet<>();
    
    private String videoUrl;
    
    private String thumbnailUrl;
    
    private String pdfUrl;
    
    @Column(length = 500)
    private String summary;
    
    private Integer readingTimeMinutes;
    
    private Integer viewCount = 0;
    
    private Double averageRating = 0.0;
    
    private Integer ratingCount = 0;
    
    @Enumerated(EnumType.STRING)
    private DifficultyLevel difficultyLevel = DifficultyLevel.BEGINNER;
    
    private Boolean isFeatured = false;
    
    private Boolean isActive = true;
    
    @ManyToOne
    @JoinColumn(name = "author_id")
    private User author;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    public enum ContentType {
        ARTICLE,
        VIDEO,
        INFOGRAPHIC,
        CHECKLIST,
        GUIDE,
        FAQ,
        EXERCISE_DEMO,
        NUTRITION_PLAN,
        MEDICATION_INFO
    }
    
    public enum Category {
        POST_SURGERY_CARE,
        PAIN_MANAGEMENT,
        WOUND_CARE,
        NUTRITION,
        EXERCISE,
        MENTAL_HEALTH,
        MEDICATION_SAFETY,
        FALL_PREVENTION,
        INFECTION_PREVENTION,
        MOBILITY_AIDS,
        BREATHING_EXERCISES,
        LIFESTYLE_MODIFICATIONS,
        EMERGENCY_PREPAREDNESS
    }
    
    public enum DifficultyLevel {
        BEGINNER,
        INTERMEDIATE,
        ADVANCED
    }
}