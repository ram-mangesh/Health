package com.recoverai.repository;

import com.recoverai.entity.Appointment;
import com.recoverai.entity.Appointment.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    
    List<Appointment> findByPatientId(Long patientId);
    
    List<Appointment> findByDoctorId(Long doctorId);
    
    List<Appointment> findByPatientIdAndAppointmentDateTimeAfter(Long patientId, LocalDateTime dateTime);
    
    List<Appointment> findByDoctorIdAndAppointmentDateTimeAfter(Long doctorId, LocalDateTime dateTime);
    
    @Query("SELECT a FROM Appointment a WHERE a.patient.id = :patientId " +
           "AND a.appointmentDateTime BETWEEN :start AND :end")
    List<Appointment> findPatientAppointmentsInRange(
        @Param("patientId") Long patientId, 
        @Param("start") LocalDateTime start, 
        @Param("end") LocalDateTime end);
    
    List<Appointment> findByDoctorIdAndAppointmentDateTimeBetween(Long doctorId, LocalDateTime start, LocalDateTime end);
    
    List<Appointment> findByStatus(AppointmentStatus status);
}
