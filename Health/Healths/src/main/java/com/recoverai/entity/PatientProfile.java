package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "patient_profiles")
@Getter
@Setter
@ToString(exclude = "user")
@EqualsAndHashCode(exclude = "user")
@NoArgsConstructor
@AllArgsConstructor
public class PatientProfile {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    private LocalDate dateOfBirth;
    
    @Enumerated(EnumType.STRING)
    private Gender gender;
    
    private String bloodGroup;
    
    private Double heightCm;
    
    private Double weightKg;
    
    @Column(length = 1000)
    private String medicalHistory;
    
    @Column(length = 1000)
    private String allergies;
    
    @Column(length = 1000)
    private String currentMedications;
    
    private LocalDate admissionDate;
    
    private LocalDate dischargeDate;
    
    @Column(length = 2000)
    private String diagnosisDetails;
    
    @Column(length = 2000)
    private String surgeryDetails;
    
    private String hospitalName;
    
    @Column(length = 2000)
    private String dischargeInstructions;
    
    private String emergencyContactName;
    
    private String emergencyContactPhone;
    
    @Enumerated(EnumType.STRING)
    private RecoveryStatus recoveryStatus = RecoveryStatus.RECOVERING;
    
    private Integer recoveryDurationDays;
    
    private String wearableDeviceId; // Fitbit, Apple Watch, etc.
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    public enum Gender {
        MALE, FEMALE, OTHER
    }
    
    public enum RecoveryStatus {
        CRITICAL,
        RECOVERING,
        STABLE,
        IMPROVED,
        FULLY_RECOVERED
    }
}
