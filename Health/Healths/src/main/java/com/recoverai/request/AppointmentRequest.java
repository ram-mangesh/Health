package com.recoverai.request;

import com.recoverai.entity.Appointment.AppointmentType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AppointmentRequest {
    
    @NotNull(message = "Patient ID is required")
    private Long patientId;
    
    @NotNull(message = "Doctor ID is required")
    private Long doctorId;
    
    @NotNull(message = "Appointment date/time is required")
    private LocalDateTime appointmentDateTime;
    
    private Integer durationMinutes = 30;
    
    @NotNull(message = "Appointment type is required")
    private AppointmentType appointmentType;
    
    private String chiefComplaint;
    
    private String notes;
    
    private Boolean isTelemedicine = false;
}
