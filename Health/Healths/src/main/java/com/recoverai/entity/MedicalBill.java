package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "medical_bills")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicalBill {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;
    
    @Column(nullable = false)
    private String billNumber;
    
    private String providerName;
    
    private LocalDate billDate;
    
    private LocalDate dueDate;
    
    @Column(nullable = false)
    private String filePath;
    
    // Extracted Information
    @Column(precision = 10, scale = 2)
    private BigDecimal totalAmount;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal insuranceCovered;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal patientResponsibility;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal amountPaid;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal balanceDue;
    
    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BillLineItem> lineItems = new ArrayList<>();
    
    // AI Simplified Summary
    @Column(length = 3000)
    private String simplifiedSummary;
    
    @Column(length = 1000)
    private String keyHighlights;
    
    @Column(length = 1000)
    private String potentialSavings;
    
    @Column(length = 1000)
    private String appealableCharges;
    
    private Boolean hasPotentialErrors = false;
    
    @Column(length = 1000)
    private String identifiedErrors;
    
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;
    
    @Enumerated(EnumType.STRING)
    private ProcessingStatus processingStatus = ProcessingStatus.PENDING;
    
    private String processingError;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime uploadedAt;
    
    private LocalDateTime processedAt;
    
    public enum PaymentStatus {
        PENDING,
        PARTIALLY_PAID,
        PAID,
        OVERDUE,
        DISPUTED,
        WRITTEN_OFF
    }
    
    public enum ProcessingStatus {
        PENDING,
        PROCESSING,
        COMPLETED,
        FAILED
    }
}
