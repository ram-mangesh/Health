package com.recoverai.service;

import com.recoverai.request.DailyCheckInRequest;
import com.recoverai.ai.GeminiAIService;
import com.recoverai.entity.DailyCheckIn;
import com.recoverai.entity.User;
import com.recoverai.exception.BadRequestException;
import com.recoverai.exception.ResourceNotFoundException;
import com.recoverai.notification.NotificationService;
import com.recoverai.repository.DailyCheckInRepository;
import com.recoverai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DailyCheckInService {
    
    @Autowired
    private DailyCheckInRepository checkInRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private GeminiAIService geminiAIService;
    
    @Autowired
    private NotificationService notificationService;
    
    @Transactional
    public DailyCheckIn createCheckIn(Long patientId, DailyCheckInRequest request) {
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", patientId));
        
        LocalDate today = LocalDate.now();
        
        // Check if check-in already exists for today
        if (checkInRepository.existsByPatientIdAndCheckInDate(patientId, today)) {
            throw new BadRequestException("Check-in already completed for today");
        }
        
        DailyCheckIn checkIn = new DailyCheckIn();
        checkIn.setPatient(patient);
        checkIn.setCheckInDate(today);
        
        // Map request fields
        checkIn.setPainLevel(request.getPainLevel());
        checkIn.setPainLocation(request.getPainLocation());
        checkIn.setPainDescription(request.getPainDescription());
        checkIn.setMood(request.getMood());
        checkIn.setAnxietyLevel(request.getAnxietyLevel());
        checkIn.setSleepQuality(request.getSleepQuality());
        checkIn.setHoursSlept(request.getHoursSlept());
        checkIn.setStepsWalked(request.getStepsWalked());
        checkIn.setExerciseMinutes(request.getExerciseMinutes());
        checkIn.setEnergyLevel(request.getEnergyLevel());
        checkIn.setHasFever(request.getHasFever());
        checkIn.setTemperature(request.getTemperature());
        checkIn.setHasNausea(request.getHasNausea());
        checkIn.setHasDizziness(request.getHasDizziness());
        checkIn.setHasShortBreath(request.getHasShortBreath());
        checkIn.setOtherSymptoms(request.getOtherSymptoms());
        checkIn.setTookAllMedications(request.getTookAllMedications());
        checkIn.setMissedMedicationsReason(request.getMissedMedicationsReason());
        checkIn.setWoundCareCompleted(request.getWoundCareCompleted());
        checkIn.setWoundNotes(request.getWoundNotes());
        checkIn.setAppetite(request.getAppetite());
        checkIn.setMealsConsumed(request.getMealsConsumed());
        checkIn.setWaterIntakeMl(request.getWaterIntakeMl());
        
        // AI Analysis
        analyzeCheckIn(checkIn);
        
        return checkInRepository.save(checkIn);
    }
    
    private void analyzeCheckIn(DailyCheckIn checkIn) {
        try {
            // Build context for AI analysis
            StringBuilder context = new StringBuilder();
            context.append("Patient Daily Check-in Analysis:\n");
            context.append("Pain Level: ").append(checkIn.getPainLevel()).append("/10\n");
            context.append("Mood: ").append(checkIn.getMood()).append("\n");
            context.append("Sleep Quality: ").append(checkIn.getSleepQuality()).append("/10\n");
            context.append("Energy Level: ").append(checkIn.getEnergyLevel()).append("\n");
            
            if (checkIn.getHasFever() != null && checkIn.getHasFever()) {
                context.append("Has Fever: Yes, Temperature: ").append(checkIn.getTemperature()).append("°C\n");
            }
            if (checkIn.getHasNausea() != null && checkIn.getHasNausea()) {
                context.append("Has Nausea\n");
            }
            if (checkIn.getHasDizziness() != null && checkIn.getHasDizziness()) {
                context.append("Has Dizziness\n");
            }
            if (checkIn.getHasShortBreath() != null && checkIn.getHasShortBreath()) {
                context.append("Has Shortness of Breath\n");
            }
            
            context.append("\nProvide:\n");
            context.append("1. Risk assessment (any red flags?)\n");
            context.append("2. Personalized recommendations for recovery\n");
            context.append("3. Whether immediate medical attention is needed\n");
            
            String aiResponse = geminiAIService.analyzeText(context.toString());
            
            // Parse AI response
            checkIn.setAiRecommendations(aiResponse);
            
            // Determine if requires attention
            boolean requiresAttention = determineIfRequiresAttention(checkIn, aiResponse);
            checkIn.setRequiresAttention(requiresAttention);
            
            if (requiresAttention) {
                checkIn.setAiRiskAssessment("Patient shows concerning symptoms. Medical review recommended.");
                notificationService.sendHospitalAlert(checkIn.getPatient(), "DAILY CHECK-IN RED FLAG: " + aiResponse);
            }
            
        } catch (Exception e) {
            // Log error but don't fail the check-in
            System.err.println("AI analysis failed: " + e.getMessage());
            checkIn.setAiRecommendations("AI analysis temporarily unavailable");
        }
    }
    
    private boolean determineIfRequiresAttention(DailyCheckIn checkIn, String aiResponse) {
        // High pain level
        if (checkIn.getPainLevel() != null && checkIn.getPainLevel() >= 8) {
            return true;
        }
        
        // High fever
        if (checkIn.getTemperature() != null && checkIn.getTemperature() >= 38.5) {
            return true;
        }
        
        // Multiple severe symptoms
        int severeSymptoms = 0;
        if (Boolean.TRUE.equals(checkIn.getHasFever())) severeSymptoms++;
        if (Boolean.TRUE.equals(checkIn.getHasShortBreath())) severeSymptoms++;
        if (Boolean.TRUE.equals(checkIn.getHasDizziness())) severeSymptoms++;
        if (Boolean.TRUE.equals(checkIn.getHasNausea())) severeSymptoms++;
        
        if (severeSymptoms >= 2) {
            return true;
        }
        
        // Poor sleep and low mood combination
        if (checkIn.getSleepQuality() != null && checkIn.getSleepQuality() <= 3 &&
            checkIn.getMood() != null && 
            (checkIn.getMood() == DailyCheckIn.MoodLevel.VERY_LOW || 
             checkIn.getMood() == DailyCheckIn.MoodLevel.LOW)) {
            return true;
        }
        
        // Check AI response for keywords
        if (aiResponse != null) {
            String lowerResponse = aiResponse.toLowerCase();
            if (lowerResponse.contains("immediate attention") || 
                lowerResponse.contains("urgent") ||
                lowerResponse.contains("emergency") ||
                lowerResponse.contains("critical")) {
                return true;
            }
        }
        
        return false;
    }
    
    public DailyCheckIn getCheckInById(Long id) {
        return checkInRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DailyCheckIn", "id", id));
    }
    
    public List<DailyCheckIn> getPatientCheckIns(Long patientId) {
        return checkInRepository.findByPatientId(patientId);
    }
    
    public DailyCheckIn getTodayCheckIn(Long patientId) {
        LocalDate today = LocalDate.now();
        return checkInRepository.findByPatientIdAndCheckInDate(patientId, today)
                .orElse(null);
    }
    
    public List<DailyCheckIn> getCheckInsInDateRange(Long patientId, LocalDate startDate, LocalDate endDate) {
        return checkInRepository.findByPatientIdAndCheckInDateBetween(patientId, startDate, endDate);
    }
    
    public List<DailyCheckIn> getPatientCheckInsRequiringAttention() {
        return checkInRepository.findByRequiresAttention(true);
    }
}
