package com.recoverai.request;

import com.recoverai.entity.MoodEntry.MoodLevel;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MoodEntryRequest {
    
    @NotNull(message = "Mood level is required")
    private MoodLevel moodLevel;
    
    private String journalEntry;
    
    private String triggers;
    private String copingStrategies;
    
    @Min(1) @Max(10)
    private Integer stressLevel;
    
    @Min(1) @Max(10)
    private Integer energyLevel;
}
