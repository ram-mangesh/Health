package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "recovery_goals")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecoveryGoal {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;
    
    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy; // Doctor or patient
    
    @Column(nullable = false)
    private String goalTitle;
    
    @Column(length = 2000)
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GoalCategory category;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GoalStatus status = GoalStatus.NOT_STARTED;
    
    @Column(nullable = false)
    private LocalDate startDate;
    
    @Column(nullable = false)
    private LocalDate targetDate;
    
    private LocalDate completedDate;
    
    // Progress tracking
    private Integer currentProgress = 0; // 0-100%
    
    private String targetMetric; // e.g., "Walk 5000 steps", "Pain level < 3"
    
    private String currentValue;
    
    private String targetValue;
    
    @Enumerated(EnumType.STRING)
    private Priority priority = Priority.MEDIUM;
    
    // Milestones
    @OneToMany(mappedBy = "goal", cascade = CascadeType.ALL)
    private Set<GoalMilestone> milestones = new HashSet<>();
    
    // AI suggestions
    @Column(length = 2000)
    private String aiRecommendations;
    
    private Boolean isSmartGoal = false; // Specific, Measurable, Achievable, Relevant, Time-bound
    
    @Column(length = 500)
    private String barriers;
    
    @Column(length = 500)
    private String supportStrategies;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    public enum GoalCategory {
        MOBILITY,
        PAIN_MANAGEMENT,
        EXERCISE,
        NUTRITION,
        MENTAL_HEALTH,
        MEDICATION_ADHERENCE,
        WOUND_HEALING,
        SLEEP,
        WEIGHT_MANAGEMENT,
        SOCIAL_ENGAGEMENT,
        RETURN_TO_WORK,
        INDEPENDENCE,
        CUSTOM
    }
    
    public enum GoalStatus {
        NOT_STARTED,
        IN_PROGRESS,
        ON_TRACK,
        AT_RISK,
        DELAYED,
        COMPLETED,
        ABANDONED,
        MODIFIED
    }
    
    public enum Priority {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }
}