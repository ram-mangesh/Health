package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "goal_milestones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GoalMilestone {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "goal_id", nullable = false)
    private RecoveryGoal goal;
    
    @Column(nullable = false)
    private String title;
    
    private String description;
    
    private LocalDate targetDate;
    
    private LocalDate completedDate;
    
    @Enumerated(EnumType.STRING)
    private MilestoneStatus status = MilestoneStatus.PENDING;
    
    private Integer sequenceOrder;
    
    private String notes;
    
    public enum MilestoneStatus {
        PENDING,
        IN_PROGRESS,
        COMPLETED,
        SKIPPED
    }
}