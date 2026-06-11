package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "medicine_schedules")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicineSchedule {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;
    
    @ManyToOne
    @JoinColumn(name = "doctor_id", nullable = false)
    private User doctor;
    
    @Column(nullable = false)
    private String medicineName;
    
    @Column(length = 1000)
    private String description;
    
    private String dosage;
    
    @Enumerated(EnumType.STRING)
    private MedicineType medicineType;
    
    private Integer totalQuantity; // Initial stock
    
    private Integer remainingQuantity; // Current stock
    
    private Integer thresholdQuantity; // Alert when below this
    
    @Column(nullable = false)
    private LocalDate startDate;
    
    private LocalDate endDate;
    
    // Time Slots
    private Boolean morningDose = false;
    private LocalTime morningTime;
    
    private Boolean afternoonDose = false;
    private LocalTime afternoonTime;
    
    private Boolean eveningDose = false;
    private LocalTime eveningTime;
    
    private Boolean nightDose = false;
    private LocalTime nightTime;
    
    // Custom times for specific medications
    @ElementCollection
    @CollectionTable(name = "custom_dose_times", joinColumns = @JoinColumn(name = "schedule_id"))
    @Column(name = "dose_time")
    private Set<LocalTime> customDoseTimes = new HashSet<>();
    
    // Instructions
    @Column(length = 1000)
    private String instructions; // e.g., "Take with food", "Before bed"
    
    @Column(length = 500)
    private String sideEffects;
    
    // AI Calling System Configuration
    private Boolean enableAiCalling = true;
    
    private Boolean callBeforeTime = false; // Call 5 minutes before
    
    private Integer maxCallAttempts = 3;
    
    private Integer callIntervalMinutes = 5; // Time between retry calls
    
    @Enumerated(EnumType.STRING)
    private VoiceGender voiceGender = VoiceGender.FEMALE;
    
    @Enumerated(EnumType.STRING)
    private VoiceLanguage voiceLanguage = VoiceLanguage.ENGLISH_US;
    
    // Status
    @Enumerated(EnumType.STRING)
    private ScheduleStatus status = ScheduleStatus.ACTIVE;
    
    private Boolean isActive = true;
    
    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL)
    private Set<MedicineLog> medicineLogs = new HashSet<>();
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    public enum MedicineType {
        TABLET,
        CAPSULE,
        SYRUP,
        INJECTION,
        INHALER,
        DROPS,
        OINTMENT,
        PATCH,
        OTHER
    }
    
    public enum ScheduleStatus {
        ACTIVE,
        PAUSED,
        COMPLETED,
        CANCELLED
    }
    
    public enum VoiceGender {
        MALE,
        FEMALE
    }
    
    public enum VoiceLanguage {
        ENGLISH_US,
        ENGLISH_UK,
        ENGLISH_IN,
        HINDI,
        BENGALI,
        TELUGU,
        MARATHI,
        TAMIL,
        SPANISH,
        FRENCH,
        GERMAN,
        MANDARIN
    }
}
