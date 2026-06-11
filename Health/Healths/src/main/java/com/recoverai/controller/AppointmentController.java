package com.recoverai.controller;

import com.recoverai.entity.Appointment;
import com.recoverai.entity.Appointment.AppointmentStatus;
import com.recoverai.request.AppointmentRequest;
import com.recoverai.response.ApiResponse;
import com.recoverai.security.UserPrincipal;
import com.recoverai.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.recoverai.repository.UserRepository;
import com.recoverai.entity.User;
import com.recoverai.entity.User.UserRole;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/appointments")
@Tag(name = "Appointment Scheduling", description = "Manage physical and telemedicine doctor appointments")
public class AppointmentController {
    
    @Autowired
    private AppointmentService appointmentService;
    
    @Autowired
    private UserRepository userRepository;
    
    @GetMapping("/doctors")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Get all doctors", description = "Fetch a list of all medical professionals for scheduling")
    public ResponseEntity<ApiResponse<List<User>>> getAllDoctors() {
        List<User> doctors = userRepository.findByRole(UserRole.DOCTOR);
        return ResponseEntity.ok(ApiResponse.success(doctors));
    }
    
    @PostMapping("/schedule")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR')")
    @Operation(summary = "Schedule appointment", description = "Schedule a new physical or telemedicine appointment")
    public ResponseEntity<ApiResponse<Appointment>> scheduleAppointment(
            @Valid @RequestBody AppointmentRequest request) {
        
        Appointment appointment = appointmentService.scheduleAppointment(request);
        return ResponseEntity.ok(ApiResponse.success("Appointment scheduled successfully", appointment));
    }
    
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR')")
    @Operation(summary = "Update appointment status", description = "Confirm, cancel, or complete an appointment")
    public ResponseEntity<ApiResponse<Appointment>> updateStatus(
            @PathVariable Long id,
            @RequestParam AppointmentStatus status,
            @RequestParam(required = false) String reason) {
        
        Appointment appointment = appointmentService.updateStatus(id, status, reason);
        return ResponseEntity.ok(ApiResponse.success("Appointment status updated", appointment));
    }
    
    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Get patient appointments", description = "Get all appointments for a patient")
    public ResponseEntity<ApiResponse<List<Appointment>>> getPatientAppointments(
            @PathVariable Long patientId) {
        
        List<Appointment> appointments = appointmentService.getPatientAppointments(patientId);
        return ResponseEntity.ok(ApiResponse.success(appointments));
    }
    
    @GetMapping("/doctor/{doctorId}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get doctor appointments", description = "Get all appointments for a doctor")
    public ResponseEntity<ApiResponse<List<Appointment>>> getDoctorAppointments(
            @PathVariable Long doctorId) {
        
        List<Appointment> appointments = appointmentService.getDoctorAppointments(doctorId);
        return ResponseEntity.ok(ApiResponse.success(appointments));
    }
    
    @GetMapping("/doctor/{doctorId}/day")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Get doctor appointments by day", description = "Get all appointments for a doctor on a specific date for queue calculation")
    public ResponseEntity<ApiResponse<List<Appointment>>> getDoctorAppointmentsByDay(
            @PathVariable Long doctorId,
            @RequestParam String date) {
        
        java.time.LocalDate localDate = java.time.LocalDate.parse(date);
        java.time.LocalDateTime start = localDate.atStartOfDay();
        java.time.LocalDateTime end = localDate.atTime(23, 59, 59);
        
        List<Appointment> appointments = appointmentService.getDoctorAppointmentsByDay(doctorId, start, end);
        return ResponseEntity.ok(ApiResponse.success(appointments));
    }

    @GetMapping("/upcoming")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR')")
    @Operation(summary = "Get upcoming appointments", description = "Get all scheduled/confirmed appointments from now")
    public ResponseEntity<ApiResponse<List<Appointment>>> getUpcomingAppointments(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        List<Appointment> appointments = appointmentService.getUpcomingAppointments(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(appointments));
    }
}
