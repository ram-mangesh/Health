package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "emergency_contacts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyContact {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;
    
    @Column(nullable = false)
    private String fullName;
    
    @Column(nullable = false)
    private String phoneNumber;
    
    private String alternatePhone;
    
    private String email;
    
    @Column(nullable = false)
    private String relationship;
    
    private String address;
    
    private Integer priority = 1; // 1 = primary, 2 = secondary, etc.
    
    private Boolean canMakeMedicalDecisions = false;
    
    private Boolean notifyOnEmergency = true;
    
    private Boolean notifyOnAppointments = false;
    
    private Boolean notifyOnMedications = false;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}