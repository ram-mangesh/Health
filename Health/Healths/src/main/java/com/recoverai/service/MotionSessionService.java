package com.recoverai.service;

import com.recoverai.ai.GeminiAIService;
import com.recoverai.request.MotionSessionRequest;
import com.recoverai.entity.MotionSession;
import com.recoverai.entity.MotionSession.ProcessingStatus;
import com.recoverai.entity.User;
import com.recoverai.exception.ResourceNotFoundException;
import com.recoverai.notification.NotificationService;
import com.recoverai.repository.MotionSessionRepository;
import com.recoverai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class MotionSessionService {
    
    @Value("${storage.motion-videos}")
    private String videoDir;
    
    @Autowired
    private MotionSessionRepository motionRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private GeminiAIService geminiAIService;
    
    @Autowired
    private NotificationService notificationService;
    
    @Transactional
    public MotionSession createSession(Long patientId, MotionSessionRequest request) {
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", patientId));
        
        MotionSession session = new MotionSession();
        session.setPatient(patient);
        session.setSessionName(request.getSessionName());
        session.setExerciseType(request.getExerciseType());
        session.setDurationSeconds(request.getDurationSeconds());
        session.setRepetitionsCompleted(request.getRepetitionsCompleted());
        session.setCaloriesBurned(request.getCaloriesBurned());
        session.setAverageHeartRate(request.getAverageHeartRate());
        session.setMaxHeartRate(request.getMaxHeartRate());
        session.setPerceivedDifficulty(request.getPerceivedDifficulty());
        session.setDetectedIssues(request.getDetectedIssues());
        session.setProcessingStatus(ProcessingStatus.PENDING);
        
        session = motionRepository.save(session);
        
        // Trigger AI analysis asynchronously
        processMotionAIAsync(session);
        
        return session;
    }
    
    @Transactional
    public MotionSession uploadVideo(Long sessionId, MultipartFile videoFile) {
        MotionSession session = motionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("MotionSession", "id", sessionId));
        
        String fileName = saveVideo(videoFile);
        session.setVideoPath(videoDir + File.separator + fileName);
        
        return motionRepository.save(session);
    }
    
    private String saveVideo(MultipartFile file) {
        try {
            File dir = new File(videoDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                    : ".mp4";
            String fileName = UUID.randomUUID().toString() + extension;
            
            Path targetPath = Paths.get(videoDir, fileName);
            Files.copy(file.getInputStream(), targetPath);
            
            return fileName;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save video: " + e.getMessage());
        }
    }
    
    @Transactional
    public void processMotionAIAsync(MotionSession session) {
        try {
            session.setProcessingStatus(ProcessingStatus.PROCESSING);
            motionRepository.save(session);
            
            // Build AI Prompts
            String aiFeedback = geminiAIService.analyzeMotionForm(
                session.getExerciseType().toString(), 
                session.getDetectedIssues()
            );
            
            session.setPoseAnalysis(aiFeedback);
            
            // Basic automated scoring based on detected issues or duration
            int accuracyScore = calculateFormScore(session, aiFeedback);
            session.setFormAccuracyScore(accuracyScore);
            
            // Detect concerning patterns
            boolean complicationDetected = detectComplications(session, aiFeedback);
            
            if (complicationDetected) {
                session.setHasImproperForm(true);
                notificationService.sendHospitalAlert(session.getPatient(), 
                    "MOTION COMPLICATION detected during " + session.getExerciseType() + 
                    ". AI Feedback: " + aiFeedback);
            }
            
            // Mark daily mandatory check (5 minutes = 300 seconds)
            if (session.getDurationSeconds() != null && session.getDurationSeconds() >= 300) {
                session.setHasCompletedSuccessfully(true);
            }
            
            session.setProcessingStatus(ProcessingStatus.COMPLETED);
            session.setProcessedAt(LocalDateTime.now());
            motionRepository.save(session);
            
        } catch (Exception e) {
            session.setProcessingStatus(ProcessingStatus.FAILED);
            session.setProcessingError(e.getMessage());
            motionRepository.save(session);
        }
    }
    
    private int calculateFormScore(MotionSession session, String aiFeedback) {
        // Mocked logic for accuracy score
        if (aiFeedback.toLowerCase().contains("excellent") || aiFeedback.toLowerCase().contains("perfect")) {
            return 95;
        } else if (aiFeedback.toLowerCase().contains("good")) {
            return 80;
        } else if (aiFeedback.toLowerCase().contains("adjust") || aiFeedback.toLowerCase().contains("careful")) {
            return 60;
        }
        return 50;
    }
    
    private boolean detectComplications(MotionSession session, String aiFeedback) {
        String lowerFeedback = aiFeedback.toLowerCase();
        // Check for pain, instability, or severe form issues
        return lowerFeedback.contains("pain") || 
               lowerFeedback.contains("instability") || 
               lowerFeedback.contains("unsafe") || 
               lowerFeedback.contains("stop immediately");
    }
    
    public List<MotionSession> getPatientSessions(Long patientId) {
        return motionRepository.findByPatientId(patientId);
    }
    
    public Double getAverageAccuracy(Long patientId, MotionSession.ExerciseType type) {
        return motionRepository.getAverageFormScore(patientId, type);
    }
}
