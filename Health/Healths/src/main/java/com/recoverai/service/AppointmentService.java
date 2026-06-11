package com.recoverai.service;

import com.recoverai.request.AppointmentRequest;
import com.recoverai.entity.Appointment;
import com.recoverai.entity.Appointment.AppointmentStatus;
import com.recoverai.entity.User;
import com.recoverai.exception.ResourceNotFoundException;
import com.recoverai.repository.AppointmentRepository;
import com.recoverai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AppointmentService {
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Transactional
    public Appointment scheduleAppointment(AppointmentRequest request) {
        User patient = userRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", request.getPatientId()));
        
        User doctor = userRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", request.getDoctorId()));
        
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDateTime(request.getAppointmentDateTime());
        appointment.setDurationMinutes(request.getDurationMinutes());
        appointment.setAppointmentType(request.getAppointmentType());
        appointment.setChiefComplaint(request.getChiefComplaint());
        appointment.setNotes(request.getNotes());
        appointment.setIsTelemedicine(request.getIsTelemedicine());
        
        if (Boolean.TRUE.equals(request.getIsTelemedicine())) {
            appointment.setMeetingId(UUID.randomUUID().toString().substring(0, 8));
            appointment.setMeetingLink("https://meet.jit.si/RecoverAI-" + appointment.getMeetingId());
        }
        
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        return appointmentRepository.save(appointment);
    }
    
    @Transactional
    public Appointment updateStatus(Long id, AppointmentStatus status, String reason) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", id));
        
        appointment.setStatus(status);
        if (status == AppointmentStatus.CANCELLED) {
            appointment.setCancellationReason(reason);
            appointment.setCancelledAt(LocalDateTime.now());
        }
        return appointmentRepository.save(appointment);
    }
    
    public List<Appointment> getPatientAppointments(Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }
    
    public List<Appointment> getDoctorAppointments(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }
    
    public List<Appointment> getUpcomingAppointments(Long patientId) {
        return appointmentRepository.findByPatientIdAndAppointmentDateTimeAfter(patientId, LocalDateTime.now());
    }

    public List<Appointment> getDoctorAppointmentsByDay(Long doctorId, LocalDateTime start, LocalDateTime end) {
        return appointmentRepository.findByDoctorIdAndAppointmentDateTimeBetween(doctorId, start, end);
    }
}
