package com.recoverai.service;

import com.recoverai.request.MoodEntryRequest;
import com.recoverai.entity.MoodEntry;
import com.recoverai.service.AIService;
import com.recoverai.entity.User;
import com.recoverai.exception.ResourceNotFoundException;
import com.recoverai.notification.NotificationService;
import com.recoverai.repository.MoodEntryRepository;
import com.recoverai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MoodEntryService {
    
    @Autowired
    private MoodEntryRepository moodEntryRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AIService aiService;
    
    @Autowired
    private NotificationService notificationService;
    
    @Transactional
    public MoodEntry createMoodEntry(Long patientId, MoodEntryRequest request) {
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", patientId));
        
        MoodEntry moodEntry = new MoodEntry();
        moodEntry.setPatient(patient);
        moodEntry.setMoodLevel(request.getMoodLevel());
        moodEntry.setJournalEntry(request.getJournalEntry());
        moodEntry.setTriggers(request.getTriggers());
        moodEntry.setCopingStrategies(request.getCopingStrategies());
        moodEntry.setEnergyLevel(request.getEnergyLevel());
        moodEntry.setStressLevel(request.getStressLevel());
        moodEntry.setProcessingStatus(MoodEntry.ProcessingStatus.PENDING);
        
        moodEntry = moodEntryRepository.save(moodEntry);
        
        // Process sentiment asynchronously
        processSentimentAsync(moodEntry.getId());
        
        return moodEntry;
    }
    
    @Async
    @Transactional
    public void processSentimentAsync(Long entryId) {
        MoodEntry moodEntry = moodEntryRepository.findById(entryId).orElse(null);
        if (moodEntry == null || moodEntry.getJournalEntry() == null || moodEntry.getJournalEntry().isEmpty()) {
            return;
        }
        
        try {
            moodEntry.setProcessingStatus(MoodEntry.ProcessingStatus.PROCESSING);
            moodEntryRepository.save(moodEntry);
            
            // 1. Local Word Watchdog (Reliable even without AI)
            String entryLower = moodEntry.getJournalEntry().toLowerCase();
            boolean highRiskLocal = entryLower.contains("angry") || 
                                   entryLower.contains("bad") || 
                                   entryLower.contains("hurt") || 
                                   entryLower.contains("suicide") || 
                                   entryLower.contains("die");

            // 2. AI Processing
            String aiInsights = aiService.analyzeSentiment(moodEntry.getJournalEntry()).block();
            moodEntry.setAiInsights(aiInsights);
            
            // Basic detection logic (e.g., if sentiment contains certain keywords)
            boolean requiresAttention = highRiskLocal || 
                                       aiInsights.toLowerCase().contains("depressed") || 
                                       aiInsights.toLowerCase().contains("anxious") || 
                                       aiInsights.toLowerCase().contains("severe") ||
                                       aiInsights.toLowerCase().contains("danger");
            
            moodEntry.setProcessingStatus(MoodEntry.ProcessingStatus.COMPLETED);
            moodEntry.setProcessedAt(LocalDateTime.now());
            
            // Send alert if professional attention needed
            if (requiresAttention) {
                moodEntry.setRequiresProfessionalAttention(true);
                moodEntry.setConcerningPatterns("Sentiment analysis shows persistent low mood or concerning patterns.");
                notificationService.sendHospitalAlert(moodEntry.getPatient(), "MENTAL HEALTH RED FLAG: Persistent low mood detected in journal.");
            }
            
            moodEntryRepository.save(moodEntry);
        } catch (Exception e) {
            System.err.println("Sentiment analysis failed: " + e.getMessage());
            moodEntry.setProcessingStatus(MoodEntry.ProcessingStatus.FAILED);
            moodEntryRepository.save(moodEntry);
        }
    }
    
    public List<MoodEntry> getPatientMoodEntries(Long patientId) {
        return moodEntryRepository.findByPatientId(patientId);
    }
    
    public List<MoodEntry> getRecentMoodEntries(Long patientId) {
        return moodEntryRepository.findByPatientIdOrderByCreatedAtDesc(patientId);
    }
    
    public List<MoodEntry> getEntriesRequiringAttention(Long patientId) {
        // Mocked - in reality, join with patient or filter by repository
        return moodEntryRepository.findByPatientId(patientId).stream()
                .filter(MoodEntry::getRequiresProfessionalAttention)
                .toList();
    }
    
    public MoodEntry getMoodEntryById(Long id) {
        return moodEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MoodEntry", "id", id));
    }
    
    public List<MoodEntry> getMoodsByDateRange(Long patientId, LocalDateTime start, LocalDateTime end) {
        return moodEntryRepository.findByPatientIdAndCreatedAtBetween(patientId, start, end);
    }
    
    public List<MoodEntry> getEntriesRequiringAttentionOfAllPatients() {
        return moodEntryRepository.findByRequiresProfessionalAttentionTrue();
    }
}
