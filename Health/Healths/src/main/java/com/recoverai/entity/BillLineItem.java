package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "bill_line_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillLineItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "bill_id", nullable = false)
    private MedicalBill bill;
    
    private String serviceCode;
    
    @Column(length = 500)
    private String description;
    
    @Column(length = 500)
    private String simplifiedDescription; // AI-generated user-friendly description
    
    private Integer quantity;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal unitPrice;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal totalPrice;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal insuranceCovered;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal patientOwes;
    
    private Boolean isPotentiallyIncorrect = false;
    
    @Column(length = 500)
    private String errorReason;
}
