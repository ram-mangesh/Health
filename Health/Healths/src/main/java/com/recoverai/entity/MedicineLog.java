package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "medicine_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicineLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "schedule_id", nullable = false)
    private MedicineSchedule schedule;
    
    @Column(nullable = false)
    private LocalDateTime scheduledTime;
    
    private LocalDateTime actualTakenTime;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IntakeStatus status = IntakeStatus.PENDING;
    
    @Enumerated(EnumType.STRING)
    private DoseTime doseTime; // MORNING, AFTERNOON, EVENING, NIGHT
    
    // AI Call Tracking
    private Boolean aiCallMade = false;
    
    private Integer callAttempts = 0;
    
    private LocalDateTime firstCallTime;
    
    private LocalDateTime lastCallTime;
    
    @Enumerated(EnumType.STRING)
    private CallStatus callStatus;
    
    private String callSid; // Twilio call ID
    
    private Integer callDurationSeconds;
    
    @Column(length = 500)
    private String callRecordingUrl;
    
    // User Response
    private Boolean userConfirmedIntake = false;
    
    @Enumerated(EnumType.STRING)
    private ResponseMethod responseMethod; // CALL, APP, SMS
    
    @Column(length = 500)
    private String skipReason;
    
    @Column(length = 500)
    private String notes;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    public enum IntakeStatus {
        PENDING,
        TAKEN_ON_TIME,
        TAKEN_LATE,
        SKIPPED,
        MISSED
    }
    
    public enum DoseTime {
        MORNING,
        AFTERNOON,
        EVENING,
        NIGHT,
        CUSTOM
    }
    
    public enum CallStatus {
        NOT_INITIATED,
        CALLING,
        ANSWERED,
        NO_ANSWER,
        BUSY,
        FAILED,
        VOICEMAIL
    }
    
    public enum ResponseMethod {
        AI_CALL,
        MOBILE_APP,
        SMS,
        MANUAL_ENTRY
    }
}
