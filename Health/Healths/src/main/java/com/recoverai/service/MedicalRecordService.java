package com.recoverai.service;

import com.recoverai.ai.OCRService;
import com.recoverai.request.CaregiverTaskRequest;
import lombok.extern.slf4j.Slf4j;
import com.recoverai.request.MedicineScheduleRequest;
import com.recoverai.entity.CaregiverTask.TaskType;
import com.recoverai.entity.MedicalRecord;
import com.recoverai.entity.MedicalRecord.ProcessingStatus;
import com.recoverai.entity.MedicineSchedule.VoiceLanguage;
import com.recoverai.entity.User;
import com.recoverai.exception.ResourceNotFoundException;
import com.recoverai.repository.MedicalRecordRepository;
import com.recoverai.repository.UserRepository;
import com.recoverai.repository.CaregiverProfileRepository;
import com.recoverai.entity.CaregiverProfile;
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
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class MedicalRecordService {
    
    @Value("${storage.medical-records}")
    private String uploadDir;
    
    @Autowired
    private MedicalRecordRepository recordRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private OCRService ocrService;

    @Autowired
    private AIService aiService;
    
    @Autowired
    private MedicineScheduleService medicineScheduleService;
    
    @Autowired
    private CaregiverTaskService caregiverTaskService;
    
    @Autowired
    private CaregiverProfileRepository caregiverProfileRepository;
    
    @Transactional
    public MedicalRecord uploadAndProcessRecord(Long patientId, 
                                                MultipartFile file, 
                                                MedicalRecord.RecordType recordType,
                                                Long uploadedBy) {
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", patientId));
        
        // Save file
        String fileName = saveFile(file);
        String filePath = uploadDir + File.separator + fileName;
        
        // Create record
        MedicalRecord record = new MedicalRecord();
        record.setPatient(patient);
        record.setFileName(file.getOriginalFilename());
        record.setFilePath(filePath);
        record.setRecordType(recordType);
        record.setUploadedBy(uploadedBy);
        record.setProcessingStatus(ProcessingStatus.PENDING);
        record.setProcessed(false);
        
        record = recordRepository.save(record);
        
        // Process asynchronously
        processRecordAsync(record);
        
        return record;
    }
    
    private String saveFile(MultipartFile file) {
        try {
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                    : "";
            String fileName = UUID.randomUUID().toString() + extension;
            
            Path targetPath = Paths.get(uploadDir, fileName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            
            return fileName;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save file: " + e.getMessage());
        }
    }
    
    @Transactional
    public void processRecordAsync(MedicalRecord record) {
        try {
            record.setProcessingStatus(ProcessingStatus.PROCESSING);
            recordRepository.save(record);
            
            // Step 1: Extract text using OCR
            String extractedText = ocrService.extractText(record.getFilePath());
            record.setExtractedText(extractedText);
            
            if (extractedText == null || extractedText.trim().isEmpty()) {
                log.warn("OCR text extraction was empty, proceeding with AI Vision fallover...");
                extractedText = "[OCR text unavailable, using Vision AI to analyze image]";
            }
            
            // Step 2: AI analysis using real multimodal Ollama models
            String base64File = encodeFileToBase64(record.getFilePath());
            String nlpSummary = aiService.analyzeMedicalDocument(extractedText, base64File).block();
            record.setNlpSummary(nlpSummary);
            
            // Step 3: Extract structured information
            extractStructuredData(record, nlpSummary);
            
            // Step 4: Auto-populate schedules and tasks
            if (record.getRecordType() == MedicalRecord.RecordType.DISCHARGE_SUMMARY) {
                autoPopulatePlans(record, nlpSummary);
            }
            
            // Mark as completed
            record.setProcessed(true);
            record.setProcessingStatus(ProcessingStatus.COMPLETED);
            record.setProcessedAt(LocalDateTime.now());
            
            recordRepository.save(record);
            
        } catch (Exception e) {
            record.setProcessingStatus(ProcessingStatus.FAILED);
            record.setProcessingError("Processing failed: " + e.getMessage());
            recordRepository.save(record);
        }
    }
    
    private void extractStructuredData(MedicalRecord record, String nlpSummary) {
        String lowerSummary = nlpSummary.toLowerCase();
        
        // Extract diagnoses
        if (lowerSummary.contains("diagnosis")) {
            record.setDiagnoses(extractSection(nlpSummary, "diagnosis"));
        }
        
        // Extract medications
        if (lowerSummary.contains("medication") || lowerSummary.contains("prescription")) {
            record.setMedications(extractSection(nlpSummary, "medication"));
        }
        
        // Extract key findings
        record.setKeyFindings(extractSection(nlpSummary, "finding"));
    }
    
    private String extractSection(String text, String keyword) {
        int index = text.toLowerCase().indexOf(keyword.toLowerCase());
        if (index >= 0) {
            return text.substring(index, Math.min(text.length(), index + 300)).trim();
        }
        return null;
    }

    private void autoPopulatePlans(MedicalRecord record, String nlpSummary) {
        // Scan for medications and create schedules
        if (record.getMedications() != null) {
            String[] meds = record.getMedications().split("\n");
            for (String med : meds) {
                if (med.length() > 5) {
                    MedicineScheduleRequest req = new MedicineScheduleRequest();
                    req.setPatientId(record.getPatient().getId());
                    req.setMedicineName(med.trim().split(" ")[0]);
                    req.setDosage(med.trim());
                    req.setStartDate(LocalDate.now());
                    req.setEndDate(LocalDate.now().plusDays(30));
                    req.setMorningDose(true);
                    req.setMorningTime(LocalTime.of(8, 0));
                    req.setNightDose(true);
                    req.setNightTime(LocalTime.of(20, 0));
                    req.setVoiceLanguage(VoiceLanguage.ENGLISH_IN);
                    medicineScheduleService.createSchedule(record.getUploadedBy(), req);
                }
            }
        }
        
        // Scan for follow-up or wound care and create caregiver tasks
        if (nlpSummary.toLowerCase().contains("wound care") || nlpSummary.toLowerCase().contains("dressing")) {
            CaregiverTaskRequest taskReq = new CaregiverTaskRequest();
            taskReq.setPatientId(record.getPatient().getId());
            taskReq.setTitle("Wound Care / Dressing Change");
            taskReq.setDescription("Automated task from discharge papers: " + record.getFileName());
            taskReq.setTaskType(TaskType.WOUND_CARE);
            taskReq.setDueDateTime(LocalDateTime.now().plusHours(24));
            
            // Link to caregiver if available, otherwise database might fail
            List<CaregiverProfile> caregivers = caregiverProfileRepository.findByAssignedPatientId(record.getPatient().getId());
            if (!caregivers.isEmpty()) {
                taskReq.setCaregiverId(caregivers.get(0).getUser().getId());
            } else {
                // FALLBACK: Assign to patient themselves for now to avoid NOT NULL constraint
                taskReq.setCaregiverId(record.getPatient().getId());
            }
            
            caregiverTaskService.createTask(taskReq);
        }
    }
    
    public MedicalRecord getRecordById(Long id) {
        return recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MedicalRecord", "id", id));
    }
    
    public List<MedicalRecord> getPatientRecords(Long patientId) {
        return recordRepository.findByPatientId(patientId);
    }

    private String encodeFileToBase64(String filePath) {
        try {
            Path path = Paths.get(filePath);
            byte[] fileBytes = Files.readAllBytes(path);
            return java.util.Base64.getEncoder().encodeToString(fileBytes);
        } catch (IOException e) {
            return null;
        }
    }

    public List<MedicalRecord> getPatientRecordsByType(Long patientId, MedicalRecord.RecordType type) {
        return recordRepository.findByPatientIdAndRecordType(patientId, type);
    }
}
