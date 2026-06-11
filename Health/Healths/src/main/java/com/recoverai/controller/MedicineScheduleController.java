package com.recoverai.controller;

import com.recoverai.request.MedicineScheduleRequest;
import com.recoverai.response.ApiResponse;
import com.recoverai.entity.MedicineSchedule;
import com.recoverai.entity.MedicineLog;
import com.recoverai.security.UserPrincipal;
import com.recoverai.service.MedicineScheduleService;
import com.recoverai.service.MedicineReminderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/medicine")
@Tag(name = "Medicine Schedule", description = "AI-powered medicine reminders with voice calling")
@Slf4j
public class MedicineScheduleController {
    
    @Autowired
    private MedicineScheduleService scheduleService;

    @Autowired
    private MedicineReminderService reminderService;
    
    @PostMapping("/schedule")
    @PreAuthorize("hasAnyRole('DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Create medicine schedule", description = "Doctor or Caregiver creates medicine schedule with AI calling")
    public ResponseEntity<ApiResponse<MedicineSchedule>> createSchedule(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody MedicineScheduleRequest request) {
        
        MedicineSchedule schedule = scheduleService.createSchedule(currentUser.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Medicine schedule created successfully", schedule));
    }
    
    @PutMapping("/schedule/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Update medicine schedule", description = "Update existing medicine schedule")
    public ResponseEntity<ApiResponse<MedicineSchedule>> updateSchedule(
            @PathVariable Long id,
            @Valid @RequestBody MedicineScheduleRequest request) {
        
        MedicineSchedule schedule = scheduleService.updateSchedule(id, request);
        return ResponseEntity.ok(ApiResponse.success("Schedule updated successfully", schedule));
    }
    
    @GetMapping("/schedule/patient/{patientId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Get patient schedules", description = "Get all medicine schedules for a patient")
    public ResponseEntity<ApiResponse<List<MedicineSchedule>>> getPatientSchedules(
            @PathVariable Long patientId) {
        
        List<MedicineSchedule> schedules = scheduleService.getPatientSchedules(patientId);
        return ResponseEntity.ok(ApiResponse.success(schedules));
    }
    
    @GetMapping("/schedule/doctor/{doctorId}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get doctor's prescribed schedules", description = "Get all medicines a doctor has prescribed")
    public ResponseEntity<ApiResponse<List<MedicineSchedule>>> getDoctorSchedules(
            @PathVariable Long doctorId) {
        
        List<MedicineSchedule> schedules = scheduleService.getDoctorSchedules(doctorId);
        return ResponseEntity.ok(ApiResponse.success(schedules));
    }

    @GetMapping("/schedule/caregiver/{caregiverId}")
    @PreAuthorize("hasRole('CAREGIVER')")
    @Operation(summary = "Get caregiver's patient schedules", description = "Get all medicines for patients assigned to this caregiver")
    public ResponseEntity<ApiResponse<List<MedicineSchedule>>> getCaregiverSchedules(
            @PathVariable Long caregiverId) {
        
        List<MedicineSchedule> schedules = scheduleService.getCaregiverSchedules(caregiverId);
        return ResponseEntity.ok(ApiResponse.success(schedules));
    }
    
    @GetMapping("/schedule/patient/{patientId}/active")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Get active schedules", description = "Get currently active medicine schedules")
    public ResponseEntity<ApiResponse<List<MedicineSchedule>>> getActiveSchedules(
            @PathVariable Long patientId) {
        
        List<MedicineSchedule> schedules = scheduleService.getActiveSchedules(patientId);
        return ResponseEntity.ok(ApiResponse.success(schedules));
    }
    
    @GetMapping("/schedule/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Get schedule by ID", description = "Get medicine schedule details")
    public ResponseEntity<ApiResponse<MedicineSchedule>> getScheduleById(@PathVariable Long id) {
        MedicineSchedule schedule = scheduleService.getScheduleById(id);
        return ResponseEntity.ok(ApiResponse.success(schedule));
    }
    
    @PatchMapping("/schedule/{id}/pause")
    @PreAuthorize("hasAnyRole('DOCTOR', 'PATIENT')")
    @Operation(summary = "Pause schedule", description = "Temporarily pause medicine schedule")
    public ResponseEntity<ApiResponse<String>> pauseSchedule(@PathVariable Long id) {
        scheduleService.pauseSchedule(id);
        return ResponseEntity.ok(ApiResponse.success("Schedule paused", null));
    }
    
    @PatchMapping("/schedule/{id}/resume")
    @PreAuthorize("hasAnyRole('DOCTOR', 'PATIENT')")
    @Operation(summary = "Resume schedule", description = "Resume paused medicine schedule")
    public ResponseEntity<ApiResponse<String>> resumeSchedule(@PathVariable Long id) {
        scheduleService.resumeSchedule(id);
        return ResponseEntity.ok(ApiResponse.success("Schedule resumed", null));
    }
    
    @PatchMapping("/schedule/{id}/cancel")
    @PreAuthorize("hasAnyRole('DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Cancel schedule", description = "Cancel medicine schedule")
    public ResponseEntity<ApiResponse<String>> cancelSchedule(@PathVariable Long id) {
        scheduleService.cancelSchedule(id);
        return ResponseEntity.ok(ApiResponse.success("Schedule cancelled", null));
    }
    
    @PatchMapping("/schedule/{id}/complete")
    @PreAuthorize("hasAnyRole('DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Complete schedule", description = "Mark schedule as completed")
    public ResponseEntity<ApiResponse<String>> completeSchedule(@PathVariable Long id) {
        scheduleService.completeSchedule(id);
        return ResponseEntity.ok(ApiResponse.success("Schedule completed", null));
    }

    @PostMapping("/schedule/{id}/test-call")
    @PreAuthorize("hasAnyRole('DOCTOR', 'PATIENT', 'CAREGIVER')")
    @Operation(summary = "Manual Test Call", description = "Instantly trigger a Twilio reminder call to test connectivity")
    public ResponseEntity<?> testTwilioCall(@PathVariable Long id) {
        log.info(">>>> [ALARM-CONTROLLER] Received manual trigger request for schedule ID: {}", id);
        MedicineSchedule schedule = scheduleService.getScheduleById(id);
        
        MedicineLog testLog = new MedicineLog();
        testLog.setSchedule(schedule);
        testLog.setScheduledTime(LocalDateTime.now());
        testLog.setDoseTime(MedicineLog.DoseTime.CUSTOM);
        testLog.setStatus(MedicineLog.IntakeStatus.PENDING);
        testLog.setResponseMethod(MedicineLog.ResponseMethod.AI_CALL);
        
        reminderService.makeReminderCall(schedule, testLog);
        log.info(">>>> [ALARM-CONTROLLER] Call task handed over to service for schedule ID: {}", id);
        return ResponseEntity.ok(Map.of("message", "Twilio Call Sent! (Check Logs)"));
    }
}
