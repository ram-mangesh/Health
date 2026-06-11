package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "caregiver_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaregiverProfile {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Enumerated(EnumType.STRING)
    private RelationshipType relationshipType;
    
    private String certifications;
    
    private Boolean isProfessional = false;
    
    @ManyToMany
    @JoinTable(
        name = "caregiver_patients",
        joinColumns = @JoinColumn(name = "caregiver_id"),
        inverseJoinColumns = @JoinColumn(name = "patient_id")
    )
    private Set<User> assignedPatients = new HashSet<>();
    
    public enum RelationshipType {
        FAMILY_MEMBER,
        FRIEND,
        PROFESSIONAL_NURSE,
        HOME_HEALTH_AIDE,
        OTHER
    }
}
