package com.recoverai.request;

import com.recoverai.entity.MotionSession.DifficultyLevel;
import com.recoverai.entity.MotionSession.ExerciseType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MotionSessionRequest {
    
    @NotBlank(message = "Session name is required")
    private String sessionName;
    
    @NotNull(message = "Exercise type is required")
    private ExerciseType exerciseType;
    
    private Integer durationSeconds;
    
    private Integer repetitionsCompleted;
    
    private Integer caloriesBurned;
    
    private Integer averageHeartRate;
    
    private Integer maxHeartRate;
    
    private DifficultyLevel perceivedDifficulty;
    
    private String detectedIssues; // Raw issues from client-side AI (MediaPipe/TFLite)
}
