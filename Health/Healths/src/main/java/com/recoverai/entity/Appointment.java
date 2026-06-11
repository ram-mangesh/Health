package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Appointment {
    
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
    private LocalDateTime appointmentDateTime;
    
    private Integer durationMinutes = 30;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentType appointmentType;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status = AppointmentStatus.SCHEDULED;
    
    @Column(length = 1000)
    private String chiefComplaint;
    
    @Column(length = 2000)
    private String notes;
    
    @Column(length = 2000)
    private String doctorNotes;
    
    @Column(length = 1000)
    private String diagnosis;
    
    @Column(length = 1000)
    private String prescriptions;
    
    @Column(length = 1000)
    private String recommendations;
    
    @Column(length = 2000)
    private String appointmentChecklist; // Checklist items for the doctor (task 8)
    
    // Telemedicine
    private Boolean isTelemedicine = false;
    
    private String meetingLink;
    
    private String meetingId;
    
    private LocalDateTime actualStartTime;
    
    private LocalDateTime actualEndTime;
    
    // Reminders
    private Boolean reminderSent = false;
    
    private LocalDateTime reminderSentAt;
    
    // Follow-up
    private Boolean requiresFollowUp = false;
    
    private LocalDate followUpDate;
    
    @ManyToOne
    @JoinColumn(name = "follow_up_appointment_id")
    private Appointment followUpAppointment;
    
    // Payment
    private Double consultationFee;
    
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    private String cancellationReason;
    
    private LocalDateTime cancelledAt;
    
    public enum AppointmentType {
        INITIAL_CONSULTATION,
        FOLLOW_UP,
        POST_SURGERY_CHECKUP,
        ROUTINE_CHECKUP,
        EMERGENCY,
        THERAPY_SESSION,
        DIAGNOSTIC_TEST,
        VACCINATION,
        WOUND_CARE,
        MEDICATION_REVIEW
    }
    
    public enum AppointmentStatus {
        SCHEDULED,
        CONFIRMED,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED,
        NO_SHOW,
        RESCHEDULED
    }
    
    public enum PaymentStatus {
        PENDING,
        PAID,
        PARTIALLY_PAID,
        REFUNDED,
        WAIVED
    }
}