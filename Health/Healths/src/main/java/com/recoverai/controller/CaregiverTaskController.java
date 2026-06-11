package com.recoverai.controller;

import com.recoverai.request.CaregiverTaskRequest;
import com.recoverai.response.ApiResponse;
import com.recoverai.entity.CaregiverTask;
import com.recoverai.entity.CaregiverTask.TaskStatus;
import com.recoverai.security.UserPrincipal;
import com.recoverai.service.CaregiverTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/care-circle")
@Tag(name = "Caregiver Task System", description = "Help Ledger for micro-volunteering and care coordination")
public class CaregiverTaskController {
    
    @Autowired
    private CaregiverTaskService taskService;
    
    @PostMapping("/task")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Create caregiver task", description = "Post a new help request to the ledger")
    public ResponseEntity<ApiResponse<CaregiverTask>> createTask(
            @Valid @RequestBody CaregiverTaskRequest request) {
        
        CaregiverTask task = taskService.createTask(request);
        return ResponseEntity.ok(ApiResponse.success("Task created for the Care-Circle", task));
    }
    
    @PatchMapping("/task/{id}/claim")
    @PreAuthorize("hasRole('CAREGIVER')")
    @Operation(summary = "Claim task", description = "Caregiver claims a task from the ledger")
    public ResponseEntity<ApiResponse<CaregiverTask>> claimTask(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id) {
        
        CaregiverTask task = taskService.claimTask(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Task claimed and synced to your calendar", task));
    }
    
    @PatchMapping("/task/{id}/status")
    @PreAuthorize("hasAnyRole('PATIENT', 'CAREGIVER')")
    @Operation(summary = "Update task status", description = "Mark task as completed, cancelled, etc.")
    public ResponseEntity<ApiResponse<CaregiverTask>> updateTaskStatus(
            @PathVariable Long id,
            @RequestParam TaskStatus status) {
        
        CaregiverTask task = taskService.updateTaskStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Task status updated", task));
    }
    
    @GetMapping("/tasks/patient/{patientId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'CAREGIVER', 'DOCTOR')")
    @Operation(summary = "Get patient tasks", description = "Get all tasks in the care circle for a patient")
    public ResponseEntity<ApiResponse<List<CaregiverTask>>> getPatientTasks(
            @PathVariable Long patientId) {
        
        List<CaregiverTask> tasks = taskService.getPatientTasks(patientId);
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }
    
    @GetMapping("/tasks/caregiver/{caregiverId}")
    @PreAuthorize("hasAnyRole('CAREGIVER', 'DOCTOR')")
    @Operation(summary = "Get caregiver tasks", description = "Get all tasks assigned to a caregiver")
    public ResponseEntity<ApiResponse<List<CaregiverTask>>> getCaregiverTasks(
            @PathVariable Long caregiverId) {
        
        List<CaregiverTask> tasks = taskService.getCaregiverTasks(caregiverId);
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }
}
