package com.recoverai.request;

import com.recoverai.entity.MedicineSchedule.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

@Data
public class MedicineScheduleRequest {
    
    @NotNull(message = "Patient ID is required")
    private Long patientId;
    
    @NotBlank(message = "Medicine name is required")
    private String medicineName;
    
    private String description;
    private String dosage;
    private MedicineType medicineType;
    
    private Integer totalQuantity;
    private Integer thresholdQuantity;
    
    @NotNull(message = "Start date is required")
    private LocalDate startDate;
    private LocalDate endDate;
    
    private Boolean morningDose = false;
    private LocalTime morningTime;
    
    private Boolean afternoonDose = false;
    private LocalTime afternoonTime;
    
    private Boolean eveningDose = false;
    private LocalTime eveningTime;
    
    private Boolean nightDose = false;
    private LocalTime nightTime;
    
    private Set<LocalTime> customDoseTimes;
    
    private String instructions;
    private String sideEffects;
    
    private Boolean enableAiCalling = true;
    private Boolean callBeforeTime = false;
    private Integer maxCallAttempts = 3;
    private Integer callIntervalMinutes = 5;
    
    private VoiceGender voiceGender = VoiceGender.FEMALE;
    private VoiceLanguage voiceLanguage = VoiceLanguage.ENGLISH_US;
}
