package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "insurance_claims")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InsuranceClaim {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;
    
    @ManyToOne
    @JoinColumn(name = "medical_bill_id")
    private MedicalBill medicalBill;
    
    @Column(nullable = false, unique = true)
    private String claimNumber;
    
    private String insuranceProvider;
    
    private String policyNumber;
    
    @Column(nullable = false)
    private LocalDate claimDate;
    
    private LocalDate serviceDate;
    
    @Column(length = 1000)
    private String serviceDescription;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal claimedAmount;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal approvedAmount;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal deniedAmount;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal patientResponsibility;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimStatus status = ClaimStatus.SUBMITTED;
    
    @Enumerated(EnumType.STRING)
    private ClaimType claimType;
    
    @Column(length = 2000)
    private String denialReason;
    
    private Boolean isAppealed = false;
    
    @Column(length = 2000)
    private String appealNotes;
    
    private LocalDate appealDate;
    
    @Enumerated(EnumType.STRING)
    private AppealStatus appealStatus;
    
    private String documentPath;
    
    private LocalDate expectedPaymentDate;
    
    private LocalDate actualPaymentDate;
    
    @Column(length = 1000)
    private String notes;
    
    // AI assistance
    @Column(length = 2000)
    private String aiRecommendations;
    
    private Boolean requiresAction = false;
    
    @Column(length = 500)
    private String requiredActions;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    public enum ClaimStatus {
        DRAFT,
        SUBMITTED,
        UNDER_REVIEW,
        APPROVED,
        PARTIALLY_APPROVED,
        DENIED,
        APPEALED,
        PAID,
        CLOSED
    }
    
    public enum ClaimType {
        HOSPITALIZATION,
        SURGERY,
        CONSULTATION,
        DIAGNOSTIC_TEST,
        MEDICATION,
        THERAPY,
        EMERGENCY,
        PREVENTIVE_CARE
    }
    
    public enum AppealStatus {
        NOT_APPEALED,
        APPEAL_SUBMITTED,
        APPEAL_UNDER_REVIEW,
        APPEAL_APPROVED,
        APPEAL_DENIED
    }
}