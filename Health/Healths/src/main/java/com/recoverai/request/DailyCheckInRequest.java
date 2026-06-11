package com.recoverai.request;

import com.recoverai.entity.DailyCheckIn.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class DailyCheckInRequest {
    
    @Min(1) @Max(10)
    private Integer painLevel;
    private String painLocation;
    private String painDescription;
    
    private MoodLevel mood;
    
    @Min(1) @Max(10)
    private Integer anxietyLevel;
    
    @Min(1) @Max(10)
    private Integer sleepQuality;
    private Double hoursSlept;
    
    private Integer stepsWalked;
    private Integer exerciseMinutes;
    private EnergyLevel energyLevel;
    
    private Boolean hasFever;
    private Double temperature;
    private Boolean hasNausea;
    private Boolean hasDizziness;
    private Boolean hasShortBreath;
    private String otherSymptoms;
    
    private Boolean tookAllMedications;
    private String missedMedicationsReason;
    
    private Boolean woundCareCompleted;
    private String woundNotes;
    
    private AppetiteLevel appetite;
    private Integer mealsConsumed;
    private Integer waterIntakeMl;
}
