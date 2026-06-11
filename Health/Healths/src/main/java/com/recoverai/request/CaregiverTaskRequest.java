package com.recoverai.request;

import com.recoverai.entity.CaregiverTask.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CaregiverTaskRequest {
    
    @NotNull(message = "Patient ID is required")
    private Long patientId;
    
    @NotNull(message = "Caregiver ID is required")
    private Long caregiverId;
    
    @NotBlank(message = "Title is required")
    private String title;
    
    private String description;
    
    @NotNull(message = "Task type is required")
    private TaskType taskType;
    
    private Priority priority = Priority.MEDIUM;
    
    @NotNull(message = "Due date/time is required")
    private LocalDateTime dueDateTime;
    
    private Boolean requiresPhoto = false;
    private Boolean isRecurring = false;
    private RecurrencePattern recurrencePattern;
    private Integer recurrenceIntervalDays;
    private Boolean sendReminder = true;
    private Integer reminderMinutesBefore = 30;
}
