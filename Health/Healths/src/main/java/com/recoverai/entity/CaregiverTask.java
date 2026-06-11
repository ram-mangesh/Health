package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "caregiver_tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaregiverTask {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;
    
    @ManyToOne
    @JoinColumn(name = "caregiver_id", nullable = true)
    private User caregiver;
    
    @ManyToOne
    @JoinColumn(name = "assigned_by")
    private User assignedBy; // Doctor or system
    
    @Column(nullable = false)
    private String title;
    
    @Column(length = 2000)
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskType taskType;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority = Priority.MEDIUM;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status = TaskStatus.PENDING;
    
    private LocalDateTime dueDateTime;
    
    private LocalDateTime completedAt;
    
    @Column(length = 1000)
    private String completionNotes;
    
    private Boolean requiresPhoto = false;
    
    private String photoPath;
    
    private Boolean isRecurring = false;
    
    @Enumerated(EnumType.STRING)
    private RecurrencePattern recurrencePattern;
    
    private Integer recurrenceIntervalDays;
    
    private Boolean sendReminder = true;
    
    private Integer reminderMinutesBefore = 30;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    public enum TaskType {
        MEDICATION_ADMINISTRATION,
        WOUND_CARE,
        VITAL_MONITORING,
        MEAL_PREPARATION,
        HYGIENE_ASSISTANCE,
        MOBILITY_ASSISTANCE,
        EXERCISE_SUPERVISION,
        APPOINTMENT_REMINDER,
        EQUIPMENT_CHECK,
        EMOTIONAL_SUPPORT,
        OTHER
    }
    
    public enum Priority {
        LOW,
        MEDIUM,
        HIGH,
        URGENT
    }
    
    public enum TaskStatus {
        PENDING,
        CLAIMED,
        IN_PROGRESS,
        COMPLETED,
        SKIPPED,
        OVERDUE,
        CANCELLED
    }
    
    public enum RecurrencePattern {
        DAILY,
        EVERY_OTHER_DAY,
        WEEKLY,
        BI_WEEKLY,
        MONTHLY
    }
}
