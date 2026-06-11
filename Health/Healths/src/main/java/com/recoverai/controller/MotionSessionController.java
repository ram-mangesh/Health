package com.recoverai.controller;

import com.recoverai.request.MotionSessionRequest;
import com.recoverai.response.ApiResponse;
import com.recoverai.entity.MotionSession;
import com.recoverai.security.UserPrincipal;
import com.recoverai.service.MotionSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/motion")
@Tag(name = "AI Motion Tracking", description = "AI-powered exercise tracking and physical therapy guidance")
public class MotionSessionController {
    
    @Autowired
    private MotionSessionService motionService;
    
    @PostMapping("/session")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Start motion session", description = "Create a new motion tracking session")
    public ResponseEntity<ApiResponse<MotionSession>> createSession(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody MotionSessionRequest request) {
        
        MotionSession session = motionService.createSession(currentUser.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Session initiated", session));
    }
    
    @PostMapping("/session/{id}/video")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Upload session video", description = "Upload exercise video for AI analysis")
    public ResponseEntity<ApiResponse<MotionSession>> uploadVideo(
            @PathVariable Long id,
            @RequestParam("video") MultipartFile video) {
        
        MotionSession session = motionService.uploadVideo(id, video);
        return ResponseEntity.ok(ApiResponse.success("Video uploaded and processing started", session));
    }
    
    @GetMapping("/sessions/patient/{patientId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Get patient sessions", description = "Get all motion sessions for a patient")
    public ResponseEntity<ApiResponse<List<MotionSession>>> getPatientSessions(
            @PathVariable Long patientId) {
        
        List<MotionSession> sessions = motionService.getPatientSessions(patientId);
        return ResponseEntity.ok(ApiResponse.success(sessions));
    }
    
    @GetMapping("/sessions/average-accuracy")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR')")
    @Operation(summary = "Get average accuracy", description = "Get average form accuracy score for exercise type")
    public ResponseEntity<ApiResponse<Double>> getAverageAccuracy(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam MotionSession.ExerciseType type) {
        
        Double accuracy = motionService.getAverageAccuracy(currentUser.getId(), type);
        return ResponseEntity.ok(ApiResponse.success(accuracy));
    }
}
