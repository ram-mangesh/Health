package com.recoverai.controller;

import com.recoverai.entity.RecoveryGoal;
import com.recoverai.security.UserPrincipal;
import com.recoverai.service.RecoveryGoalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/goals")
public class RecoveryGoalController {

    @Autowired
    private RecoveryGoalService goalService;

    @GetMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'CAREGIVER', 'DOCTOR')")
    public ResponseEntity<List<RecoveryGoal>> getGoals(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long patientId) {
        
        Long targetId = (patientId != null) ? patientId : currentUser.getId();
        return ResponseEntity.ok(goalService.getPatientGoals(targetId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR')")
    public ResponseEntity<RecoveryGoal> createGoal(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestBody RecoveryGoal goal) {
        
        return ResponseEntity.ok(goalService.createGoal(currentUser.getId(), goal));
    }

    @PatchMapping("/{goalId}/progress")
    @PreAuthorize("hasAnyRole('PATIENT', 'CAREGIVER')")
    public ResponseEntity<RecoveryGoal> updateProgress(
            @PathVariable Long goalId,
            @RequestBody Map<String, Object> progressData) {
        
        Integer progress = (Integer) progressData.get("progress");
        String currentValue = (String) progressData.get("currentValue");
        
        return ResponseEntity.ok(goalService.updateProgress(goalId, progress, currentValue));
    }
}
