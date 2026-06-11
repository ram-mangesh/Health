package com.recoverai.service;

import lombok.extern.slf4j.Slf4j;

import com.recoverai.entity.User;
import com.recoverai.entity.WoundImage;
import com.recoverai.entity.WoundImage.HealingStatus;
import com.recoverai.entity.WoundImage.InfectionRisk;
import com.recoverai.entity.WoundImage.ProcessingStatus;
import com.recoverai.exception.ResourceNotFoundException;
import com.recoverai.notification.NotificationService;
import com.recoverai.repository.UserRepository;
import com.recoverai.repository.WoundImageRepository;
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
@Slf4j
public class WoundImageService {
    
    @Value("${storage.wound-images}")
    private String uploadDir;
    
    @Autowired
    private WoundImageRepository woundImageRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AIService aiService;
    
    @Autowired
    private NotificationService notificationService;
    
    @Transactional
    public WoundImage uploadWoundImage(Long patientId, 
                                       MultipartFile file,
                                       String woundLocation,
                                       WoundImage.WoundType woundType,
                                       String patientNotes) {
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", patientId));
        
        // Save image file
        String fileName = saveImage(file);
        String imagePath = uploadDir + File.separator + fileName;
        
        // Get previous image for comparison
        List<WoundImage> previousImages = woundImageRepository
                .findProgressionByLocation(patientId, woundLocation);
        WoundImage previousImage = previousImages.isEmpty() ? null : previousImages.get(0);
        
        // Create wound image record
        WoundImage woundImage = new WoundImage();
        woundImage.setPatient(patient);
        woundImage.setImagePath(imagePath);
        woundImage.setWoundLocation(woundLocation);
        woundImage.setWoundType(woundType);
        woundImage.setPatientNotes(patientNotes);
        woundImage.setPreviousImage(previousImage);
        woundImage.setProcessingStatus(ProcessingStatus.PENDING);
        
        woundImage = woundImageRepository.save(woundImage);
        
        // Process asynchronously
        processWoundImageAsync(woundImage);
        
        return woundImage;
    }
    
    private String saveImage(MultipartFile file) {
        try {
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                    : ".jpg";
            String fileName = UUID.randomUUID().toString() + extension;
            
            Path targetPath = Paths.get(uploadDir, fileName);
            Files.copy(file.getInputStream(), targetPath);
            
            return fileName;
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to save image: " + e.getMessage());
        }
    }
    
    @Transactional
    public void processWoundImageAsync(WoundImage woundImage) {
        try {
            woundImage.setProcessingStatus(ProcessingStatus.PROCESSING);
            woundImageRepository.save(woundImage);
            
            // Build description for AI analysis
            StringBuilder description = new StringBuilder();
            description.append("Wound Assessment:\n");
            description.append("Location: ").append(woundImage.getWoundLocation()).append("\n");
            description.append("Type: ").append(woundImage.getWoundType()).append("\n");
            
            if (woundImage.getPatientNotes() != null) {
                description.append("Patient Notes: ").append(woundImage.getPatientNotes()).append("\n");
            }
            
            if (woundImage.getPreviousImage() != null) {
                description.append("\nPrevious Assessment: ");
                description.append(woundImage.getPreviousImage().getHealingStatus()).append("\n");
            }
            
            // Get AI analysis using the new Ollama AIService
            String base64Image = encodeImageToBase64(woundImage.getImagePath());
            String aiAnalysis = aiService.analyzeWound(base64Image).block(); // Blocking for the async processing thread
            
            woundImage.setAiAnalysis(aiAnalysis);
            
            // Extract structured data from AI response
            analyzeWoundCharacteristics(woundImage, aiAnalysis);
            
            // Determine healing status
            determineHealingStatus(woundImage);
            
            // Assess infection risk
            assessInfectionRisk(woundImage);
            
            // Generate recommendations
            generateRecommendations(woundImage);
            
            woundImage.setProcessingStatus(ProcessingStatus.COMPLETED);
            woundImage.setProcessedAt(LocalDateTime.now());
            
            woundImageRepository.save(woundImage);
            
            // Send alert if immediate attention needed
            if (woundImage.getRequiresImmediateAttention()) {
                notificationService.sendWoundAlert(woundImage);
            }
            
        } catch (Exception e) {
            woundImage.setProcessingStatus(ProcessingStatus.FAILED);
            woundImage.setProcessingError(e.getMessage());
            woundImageRepository.save(woundImage);
        }
    }
    
    private void analyzeWoundCharacteristics(WoundImage woundImage, String aiAnalysis) {
        String lowerAnalysis = aiAnalysis.toLowerCase();
        
        // Detect concerning signs
        woundImage.setHasRedness(lowerAnalysis.contains("red") || lowerAnalysis.contains("redness"));
        woundImage.setHasSwelling(lowerAnalysis.contains("swell") || lowerAnalysis.contains("swollen"));
        woundImage.setHasPus(lowerAnalysis.contains("pus") || lowerAnalysis.contains("discharge"));
        woundImage.setHasDiscoloration(lowerAnalysis.contains("discolor") || 
                                       lowerAnalysis.contains("dark") || 
                                       lowerAnalysis.contains("black"));
        
        // Estimate dominant color
        if (lowerAnalysis.contains("pink")) {
            woundImage.setDominantColor("Pink (healthy granulation)");
        } else if (lowerAnalysis.contains("red")) {
            woundImage.setDominantColor("Red (inflammation)");
        } else if (lowerAnalysis.contains("yellow")) {
            woundImage.setDominantColor("Yellow (slough)");
        } else if (lowerAnalysis.contains("black")) {
            woundImage.setDominantColor("Black (necrosis)");
        } else if (woundImage.getPreviousImage() == null) {
            woundImage.setDominantColor("Baseline Record");
        }
    }
    
    private void determineHealingStatus(WoundImage woundImage) {
        WoundImage previous = woundImage.getPreviousImage();
        
        if (previous == null) {
            // First image, baseline assessment
            boolean hasSigns = Boolean.TRUE.equals(woundImage.getHasPus()) || 
                             Boolean.TRUE.equals(woundImage.getHasDiscoloration()) ||
                             Boolean.TRUE.equals(woundImage.getHasRedness()) ||
                             Boolean.TRUE.equals(woundImage.getHasSwelling());
                             
            if (hasSigns) {
                woundImage.setHealingStatus(HealingStatus.DETERIORATING);
                woundImage.setHealingPercentage(0);
            } else {
                // If AI says everything is clean in first photo, it's a perfect baseline
                woundImage.setHealingStatus(HealingStatus.NEARLY_HEALED);
                woundImage.setHealingPercentage(100);
            }
        } else {
            // Compare with previous image
            int improvementScore = 0;
            
            // Check if concerning signs have reduced
            if (Boolean.TRUE.equals(previous.getHasRedness()) && 
                Boolean.FALSE.equals(woundImage.getHasRedness())) {
                improvementScore += 2;
            }
            if (Boolean.TRUE.equals(previous.getHasSwelling()) && 
                Boolean.FALSE.equals(woundImage.getHasSwelling())) {
                improvementScore += 2;
            }
            if (Boolean.TRUE.equals(previous.getHasPus()) && 
                Boolean.FALSE.equals(woundImage.getHasPus())) {
                improvementScore += 3;
            }
            
            // Check if new concerning signs appeared
            if (Boolean.FALSE.equals(previous.getHasPus()) && 
                Boolean.TRUE.equals(woundImage.getHasPus())) {
                improvementScore -= 3;
            }
            if (Boolean.FALSE.equals(previous.getHasDiscoloration()) && 
                Boolean.TRUE.equals(woundImage.getHasDiscoloration())) {
                improvementScore -= 2;
            }
            
            // Determine status based on score
            if (improvementScore >= 4) {
                woundImage.setHealingStatus(HealingStatus.SIGNIFICANT_IMPROVEMENT);
                woundImage.setHealingPercentage(
                    Math.min(100, (previous.getHealingPercentage() != null ? 
                            previous.getHealingPercentage() : 0) + 20));
            } else if (improvementScore >= 2) {
                woundImage.setHealingStatus(HealingStatus.MODERATE_IMPROVEMENT);
                woundImage.setHealingPercentage(
                    Math.min(100, (previous.getHealingPercentage() != null ? 
                            previous.getHealingPercentage() : 0) + 10));
            } else if (improvementScore > 0) {
                woundImage.setHealingStatus(HealingStatus.SLIGHT_IMPROVEMENT);
                woundImage.setHealingPercentage(
                    Math.min(100, (previous.getHealingPercentage() != null ? 
                            previous.getHealingPercentage() : 0) + 5));
            } else if (improvementScore == 0) {
                woundImage.setHealingStatus(HealingStatus.NO_CHANGE);
                woundImage.setHealingPercentage(previous.getHealingPercentage());
            } else {
                woundImage.setHealingStatus(HealingStatus.DETERIORATING);
                woundImage.setHealingPercentage(
                    Math.max(0, (previous.getHealingPercentage() != null ? 
                            previous.getHealingPercentage() : 0) - 10));
            }
        }
    }
    
    private void assessInfectionRisk(WoundImage woundImage) {
        int riskScore = 0;
        StringBuilder riskFactors = new StringBuilder();
        
        if (Boolean.TRUE.equals(woundImage.getHasPus())) {
            riskScore += 3;
            riskFactors.append("Purulent discharge detected. ");
        }
        if (Boolean.TRUE.equals(woundImage.getHasRedness())) {
            riskScore += 2;
            riskFactors.append("Erythema present. ");
        }
        if (Boolean.TRUE.equals(woundImage.getHasSwelling())) {
            riskScore += 2;
            riskFactors.append("Edema observed. ");
        }
        if (Boolean.TRUE.equals(woundImage.getHasDiscoloration())) {
            riskScore += 2;
            riskFactors.append("Tissue discoloration. ");
        }
        if (woundImage.getHealingStatus() == HealingStatus.DETERIORATING) {
            riskScore += 2;
            riskFactors.append("Wound deteriorating. ");
        }
        
        // Determine risk level
        if (riskScore >= 7) {
            woundImage.setInfectionRisk(InfectionRisk.CRITICAL);
            woundImage.setRequiresImmediateAttention(true);
        } else if (riskScore >= 5) {
            woundImage.setInfectionRisk(InfectionRisk.HIGH);
            woundImage.setRequiresImmediateAttention(true);
        } else if (riskScore >= 3) {
            woundImage.setInfectionRisk(InfectionRisk.MODERATE);
        } else {
            woundImage.setInfectionRisk(InfectionRisk.LOW);
        }
        
        woundImage.setRiskFactors(riskFactors.toString().trim());
    }
    
    private void generateRecommendations(WoundImage woundImage) {
        StringBuilder recommendations = new StringBuilder();
        
        if (woundImage.getInfectionRisk() == InfectionRisk.CRITICAL || 
            woundImage.getInfectionRisk() == InfectionRisk.HIGH) {
            recommendations.append("URGENT: Seek immediate medical attention. ");
            recommendations.append("Signs of possible infection require professional evaluation. ");
        }
        
        if (Boolean.TRUE.equals(woundImage.getHasPus())) {
            recommendations.append("Keep wound clean and dry. ");
            recommendations.append("Do not squeeze or apply pressure. ");
        }
        
        if (Boolean.TRUE.equals(woundImage.getHasRedness()) || 
            Boolean.TRUE.equals(woundImage.getHasSwelling())) {
            recommendations.append("Elevate affected area if possible. ");
            recommendations.append("Apply cold compress for 15-20 minutes. ");
        }
        
        if (woundImage.getHealingStatus() == HealingStatus.MODERATE_IMPROVEMENT || 
            woundImage.getHealingStatus() == HealingStatus.SIGNIFICANT_IMPROVEMENT) {
            recommendations.append("Continue current wound care routine. ");
            recommendations.append("Good progress observed. ");
        }
        
        if (woundImage.getHealingStatus() == HealingStatus.DETERIORATING) {
            recommendations.append("Schedule appointment with healthcare provider. ");
            recommendations.append("Wound care plan may need adjustment. ");
        }
        
        recommendations.append("Change dressings as instructed. ");
        recommendations.append("Monitor for increased pain, warmth, or odor. ");
        
        woundImage.setRecommendations(recommendations.toString().trim());
    }
    
    public WoundImage getWoundImageById(Long id) {
        return woundImageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("WoundImage", "id", id));
    }
    
    public List<WoundImage> getPatientWoundImages(Long patientId) {
        return woundImageRepository.findByPatientId(patientId);
    }
    
    public List<WoundImage> getWoundProgression(Long patientId, String location) {
        return woundImageRepository.findProgressionByLocation(patientId, location);
    }
    
    public List<WoundImage> getWoundsRequiringAttention(Long patientId) {
        return woundImageRepository.findByPatientIdAndRequiresImmediateAttention(patientId, true);
    }
    
    private String encodeImageToBase64(String imagePath) {
        try {
            Path path = Paths.get(imagePath);
            byte[] imageBytes = Files.readAllBytes(path);
            return java.util.Base64.getEncoder().encodeToString(imageBytes);
        } catch (IOException e) {
            log.error("Failed to encode image to base64: {}", e.getMessage());
            return null;
        }
    }

    public List<WoundImage> getAllUrgentWoundImages() {
        return woundImageRepository.findByRequiresImmediateAttentionTrueOrderByCapturedAtDesc();
    }
}
