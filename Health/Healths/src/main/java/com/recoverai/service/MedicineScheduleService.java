package com.recoverai.service;
import com.recoverai.entity.User;
import com.recoverai.request.MedicineScheduleRequest;
import com.recoverai.entity.MedicineSchedule;
import com.recoverai.entity.CaregiverProfile;
import com.recoverai.exception.ResourceNotFoundException;
import com.recoverai.repository.CaregiverProfileRepository;
import com.recoverai.repository.MedicineScheduleRepository;
import com.recoverai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MedicineScheduleService {
    
    @Autowired
    private MedicineScheduleRepository scheduleRepository;
    
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CaregiverProfileRepository caregiverProfileRepository;
    
    @Transactional
    public MedicineSchedule createSchedule(Long creatorId, MedicineScheduleRequest request) {
        User patient = userRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", request.getPatientId()));
        
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", creatorId));
        
        MedicineSchedule schedule = new MedicineSchedule();
        schedule.setPatient(patient);
        
        if (creator.getRole() == User.UserRole.DOCTOR) {
            schedule.setDoctor(creator);
        } else if (creator.getRole() == User.UserRole.CAREGIVER) {
            // If caregiver is creating it, we still might need a doctor reference in some cases,
            // but for now, we'll allow null doctor or use patient's primary if available.
            // For logic simplicity, we'll just not set doctor or allow it to be optional.
        }
        schedule.setMedicineName(request.getMedicineName());
        schedule.setDescription(request.getDescription());
        schedule.setDosage(request.getDosage());
        schedule.setMedicineType(request.getMedicineType());
        schedule.setTotalQuantity(request.getTotalQuantity());
        schedule.setRemainingQuantity(request.getTotalQuantity()); // Initialize as full
        schedule.setThresholdQuantity(request.getThresholdQuantity());
        schedule.setStartDate(request.getStartDate());
        schedule.setEndDate(request.getEndDate());
        
        schedule.setMorningDose(request.getMorningDose());
        schedule.setMorningTime(request.getMorningTime());
        schedule.setAfternoonDose(request.getAfternoonDose());
        schedule.setAfternoonTime(request.getAfternoonTime());
        schedule.setEveningDose(request.getEveningDose());
        schedule.setEveningTime(request.getEveningTime());
        schedule.setNightDose(request.getNightDose());
        schedule.setNightTime(request.getNightTime());
        
        if (request.getCustomDoseTimes() != null) {
            schedule.setCustomDoseTimes(request.getCustomDoseTimes());
        }
        
        schedule.setInstructions(request.getInstructions());
        schedule.setSideEffects(request.getSideEffects());
        
        schedule.setEnableAiCalling(request.getEnableAiCalling());
        schedule.setCallBeforeTime(request.getCallBeforeTime());
        schedule.setMaxCallAttempts(request.getMaxCallAttempts());
        schedule.setCallIntervalMinutes(request.getCallIntervalMinutes());
        schedule.setVoiceGender(request.getVoiceGender());
        schedule.setVoiceLanguage(request.getVoiceLanguage());
        
        schedule.setStatus(MedicineSchedule.ScheduleStatus.ACTIVE);
        schedule.setIsActive(true);
        
        return scheduleRepository.save(schedule);
    }
    
    @Transactional
    public MedicineSchedule updateSchedule(Long scheduleId, MedicineScheduleRequest request) {
        MedicineSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("MedicineSchedule", "id", scheduleId));
        
        schedule.setMedicineName(request.getMedicineName());
        schedule.setDescription(request.getDescription());
        schedule.setDosage(request.getDosage());
        schedule.setMedicineType(request.getMedicineType());
        schedule.setEndDate(request.getEndDate());
        
        schedule.setMorningDose(request.getMorningDose());
        schedule.setMorningTime(request.getMorningTime());
        schedule.setAfternoonDose(request.getAfternoonDose());
        schedule.setAfternoonTime(request.getAfternoonTime());
        schedule.setEveningDose(request.getEveningDose());
        schedule.setEveningTime(request.getEveningTime());
        schedule.setNightDose(request.getNightDose());
        schedule.setNightTime(request.getNightTime());
        
        if (request.getCustomDoseTimes() != null) {
            schedule.getCustomDoseTimes().clear();
            schedule.getCustomDoseTimes().addAll(request.getCustomDoseTimes());
        }
        
        schedule.setInstructions(request.getInstructions());
        schedule.setSideEffects(request.getSideEffects());
        
        schedule.setEnableAiCalling(request.getEnableAiCalling());
        schedule.setCallBeforeTime(request.getCallBeforeTime());
        schedule.setMaxCallAttempts(request.getMaxCallAttempts());
        schedule.setCallIntervalMinutes(request.getCallIntervalMinutes());
        schedule.setVoiceGender(request.getVoiceGender());
        schedule.setVoiceLanguage(request.getVoiceLanguage());
        
        return scheduleRepository.save(schedule);
    }
    
    public List<MedicineSchedule> getPatientSchedules(Long patientId) {
        return scheduleRepository.findByPatientId(patientId);
    }
    
    public List<MedicineSchedule> getActiveSchedules(Long patientId) {
        return scheduleRepository.findActiveSchedules(patientId, LocalDate.now());
    }
    
    public MedicineSchedule getScheduleById(Long id) {
        return scheduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MedicineSchedule", "id", id));
    }
    
    @Transactional
    public void pauseSchedule(Long scheduleId) {
        MedicineSchedule schedule = getScheduleById(scheduleId);
        schedule.setStatus(MedicineSchedule.ScheduleStatus.PAUSED);
        scheduleRepository.save(schedule);
    }
    
    @Transactional
    public void resumeSchedule(Long scheduleId) {
        MedicineSchedule schedule = getScheduleById(scheduleId);
        schedule.setStatus(MedicineSchedule.ScheduleStatus.ACTIVE);
        scheduleRepository.save(schedule);
    }
    
    @Transactional
    public void cancelSchedule(Long scheduleId) {
        MedicineSchedule schedule = getScheduleById(scheduleId);
        schedule.setStatus(MedicineSchedule.ScheduleStatus.CANCELLED);
        schedule.setIsActive(false);
        scheduleRepository.save(schedule);
    }
    
    @Transactional
    public void completeSchedule(Long scheduleId) {
        MedicineSchedule schedule = getScheduleById(scheduleId);
        schedule.setStatus(MedicineSchedule.ScheduleStatus.COMPLETED);
        schedule.setIsActive(false);
        scheduleRepository.save(schedule);
    }
    
    public List<MedicineSchedule> getDoctorSchedules(Long doctorId) {
        return scheduleRepository.findByDoctorId(doctorId);
    }
    
    public List<MedicineSchedule> getCaregiverSchedules(Long caregiverUserId) {
        CaregiverProfile profile = caregiverProfileRepository.findByUserId(caregiverUserId)
                .orElseThrow(() -> new ResourceNotFoundException("CaregiverProfile", "userId", caregiverUserId));
        
        List<Long> patientIds = profile.getAssignedPatients().stream()
                .map(User::getId)
                .collect(Collectors.toList());
        
        List<MedicineSchedule> allSchedules = new ArrayList<>();
        for (Long pid : patientIds) {
            allSchedules.addAll(scheduleRepository.findByPatientId(pid));
        }
        return allSchedules;
    }
}
