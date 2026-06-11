package com.recoverai.controller;

import com.recoverai.request.MoodEntryRequest;
import com.recoverai.response.ApiResponse;
import com.recoverai.entity.MoodEntry;
import com.recoverai.security.UserPrincipal;
import com.recoverai.service.MoodEntryService;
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
@RequestMapping("/patient/mood")
@Tag(name = "Mood & Sentiment", description = "AI-powered mood tracking and sentiment analysis")
public class MoodEntryController {
    
    @Autowired
    private MoodEntryService moodEntryService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'CAREGIVER')")
    @Operation(summary = "Create mood entry", description = "Submit mood entry with AI sentiment analysis")
    public ResponseEntity<ApiResponse<MoodEntry>> createMoodEntry(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long patientId,
            @Valid @RequestBody MoodEntryRequest request) {
        
        Long targetPatientId = patientId != null ? patientId : currentUser.getId();
        MoodEntry moodEntry = moodEntryService.createMoodEntry(targetPatientId, request);
        return ResponseEntity.ok(ApiResponse.success("Mood entry created successfully", moodEntry));
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Get all mood entries", description = "Retrieve all mood entries for a patient")
    public ResponseEntity<ApiResponse<List<MoodEntry>>> getAllMoodEntries(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long patientId) {
        
        Long targetPatientId = patientId != null ? patientId : currentUser.getId();
        List<MoodEntry> entries = moodEntryService.getPatientMoodEntries(targetPatientId);
        return ResponseEntity.ok(ApiResponse.success(entries));
    }
    
    @GetMapping("/recent")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Get recent mood entries", description = "Get recent mood history")
    public ResponseEntity<ApiResponse<List<MoodEntry>>> getRecentMoodEntries(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long patientId) {
        
        Long targetPatientId = patientId != null ? patientId : currentUser.getId();
        List<MoodEntry> entries = moodEntryService.getRecentMoodEntries(targetPatientId);
        return ResponseEntity.ok(ApiResponse.success(entries));
    }
    
    @GetMapping("/requiring-attention")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Get entries requiring attention", description = "Get mood entries flagged for professional attention")
    public ResponseEntity<ApiResponse<List<MoodEntry>>> getEntriesRequiringAttention(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long patientId) {
        
        Long targetPatientId = patientId != null ? patientId : currentUser.getId();
        List<MoodEntry> entries = moodEntryService.getEntriesRequiringAttention(targetPatientId);
        return ResponseEntity.ok(ApiResponse.success(entries));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Get mood entry by ID", description = "Retrieve specific mood entry with AI analysis")
    public ResponseEntity<ApiResponse<MoodEntry>> getMoodEntryById(@PathVariable Long id) {
        MoodEntry moodEntry = moodEntryService.getMoodEntryById(id);
        return ResponseEntity.ok(ApiResponse.success(moodEntry));
    }
}
