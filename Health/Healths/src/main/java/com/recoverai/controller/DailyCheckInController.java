package com.recoverai.controller;

import com.recoverai.request.DailyCheckInRequest;
import com.recoverai.response.ApiResponse;
import com.recoverai.entity.DailyCheckIn;
import com.recoverai.security.UserPrincipal;
import com.recoverai.service.DailyCheckInService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/patient/check-in")
@Tag(name = "Daily Check-In", description = "Patient daily check-in and recovery tracking")
public class DailyCheckInController {
    
    @Autowired
    private DailyCheckInService checkInService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'CAREGIVER')")
    @Operation(summary = "Submit daily check-in", description = "Patient submits daily recovery check-in with AI analysis")
    public ResponseEntity<ApiResponse<DailyCheckIn>> submitCheckIn(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long patientId,
            @Valid @RequestBody DailyCheckInRequest request) {
        
        Long targetPatientId = patientId != null ? patientId : currentUser.getId();
        DailyCheckIn checkIn = checkInService.createCheckIn(targetPatientId, request);
        return ResponseEntity.ok(ApiResponse.success("Check-in completed successfully", checkIn));
    }
    
    @GetMapping("/today")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Get today's check-in", description = "Retrieve today's check-in status")
    public ResponseEntity<ApiResponse<DailyCheckIn>> getTodayCheckIn(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long patientId) {
        
        Long targetPatientId = patientId != null ? patientId : currentUser.getId();
        DailyCheckIn checkIn = checkInService.getTodayCheckIn(targetPatientId);
        
        if (checkIn == null) {
            return ResponseEntity.ok(ApiResponse.success("No check-in for today", null));
        }
        
        return ResponseEntity.ok(ApiResponse.success(checkIn));
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Get all check-ins", description = "Retrieve all check-ins for a patient")
    public ResponseEntity<ApiResponse<List<DailyCheckIn>>> getAllCheckIns(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long patientId) {
        
        Long targetPatientId = patientId != null ? patientId : currentUser.getId();
        List<DailyCheckIn> checkIns = checkInService.getPatientCheckIns(targetPatientId);
        return ResponseEntity.ok(ApiResponse.success(checkIns));
    }
    
    @GetMapping("/range")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Get check-ins in date range", description = "Retrieve check-ins within specified date range")
    public ResponseEntity<ApiResponse<List<DailyCheckIn>>> getCheckInsInRange(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long patientId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        Long targetPatientId = patientId != null ? patientId : currentUser.getId();
        List<DailyCheckIn> checkIns = checkInService.getCheckInsInDateRange(targetPatientId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(checkIns));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Get check-in by ID", description = "Retrieve specific check-in details")
    public ResponseEntity<ApiResponse<DailyCheckIn>> getCheckInById(@PathVariable Long id) {
        DailyCheckIn checkIn = checkInService.getCheckInById(id);
        return ResponseEntity.ok(ApiResponse.success(checkIn));
    }
}
