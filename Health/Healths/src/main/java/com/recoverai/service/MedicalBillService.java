package com.recoverai.service;

import com.recoverai.ai.OCRService;
import com.recoverai.entity.MedicalBill;
import com.recoverai.entity.MedicalBill.ProcessingStatus;
import com.recoverai.entity.User;
import com.recoverai.exception.ResourceNotFoundException;
import com.recoverai.repository.MedicalBillRepository;
import com.recoverai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.util.Base64;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class MedicalBillService {
    
    @Value("${storage.bills}")
    private String billDir;
    
    @Autowired
    private MedicalBillRepository billRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private OCRService ocrService;
    
    @Autowired
    private AIService aiService;
    
    @Transactional
    public MedicalBill uploadBill(Long patientId, MultipartFile file) {
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", patientId));
        
        String fileName = saveBillFile(file);
        
        MedicalBill bill = new MedicalBill();
        bill.setPatient(patient);
        bill.setBillNumber("BILL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        bill.setFilePath(billDir + File.separator + fileName);
        bill.setBillDate(LocalDate.now());
        bill.setProcessingStatus(ProcessingStatus.PENDING);
        
        bill = billRepository.save(bill);
        log.info("Bill entity created with ID: {} for patient: {}", bill.getId(), patientId);
        
        // Process asynchronously
        processBillAsync(bill);
        
        return bill;
    }
    
    private String saveBillFile(MultipartFile file) {
        try {
            File dir = new File(billDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                    : ".pdf";
            String fileName = UUID.randomUUID().toString() + extension;
            
            Path targetPath = Paths.get(billDir, fileName);
            Files.copy(file.getInputStream(), targetPath);
            log.info("File saved successfully to: {} (Size: {} bytes)", targetPath, file.getSize());
            
            return fileName;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save bill file: " + e.getMessage());
        }
    }
    
    @Transactional
    public void processBillAsync(MedicalBill bill) {
        try {
            bill.setProcessingStatus(ProcessingStatus.PROCESSING);
            billRepository.save(bill);
            
            // Step 1: Extract text using OCR
            log.info("Starting OCR extraction for bill: {}", bill.getId());
            String billText = ocrService.extractText(bill.getFilePath());
            log.info("OCR Extraction completed. Length: {}", billText != null ? billText.length() : 0);
            
            // Convert file to Base64 for Vision analysis
            String base64Image = null;
            try {
                Path path = Paths.get(bill.getFilePath());
                byte[] fileContent = Files.readAllBytes(path);
                base64Image = Base64.getEncoder().encodeToString(fileContent);
                log.info("Base64 conversion successful. String length: {}", base64Image.length());
            } catch (Exception e) {
                log.error("Failed to read file for AI Vision: {}", e.getMessage());
            }
            
            // Step 2: AI simplification with Vision support
            log.info("Sending request to AIService for bill: {}", bill.getId());
            String simplifiedSummary = aiService.simplifyBill(billText, base64Image).block();
            log.info("AI Simplification received. Summary length: {}", simplifiedSummary != null ? simplifiedSummary.length() : 0);
            bill.setSimplifiedSummary(simplifiedSummary);
            
            // Step 3: Parse structured data from AI response (Best effort)
            parseBillData(bill, simplifiedSummary, billText);
            
            bill.setProcessingStatus(ProcessingStatus.COMPLETED);
            bill.setProcessedAt(LocalDateTime.now());
            billRepository.save(bill);
            
        } catch (Exception e) {
            bill.setProcessingStatus(ProcessingStatus.FAILED);
            bill.setProcessingError(e.getMessage());
            billRepository.save(bill);
        }
    }
    
    private void parseBillData(MedicalBill bill, String aiSummary, String rawText) {
        // Simple regex-based parsing for currency values in rawText or AI summary
        bill.setTotalAmount(extractAmount(rawText, "Total", "Amount Due", "Balance"));
        bill.setInsuranceCovered(extractAmount(rawText, "Insurance", "Adjustment", "Coverage"));
        
        if (bill.getTotalAmount() != null) {
            BigDecimal patientResp = bill.getTotalAmount();
            if (bill.getInsuranceCovered() != null) {
                patientResp = patientResp.subtract(bill.getInsuranceCovered());
            }
            bill.setPatientResponsibility(patientResp);
            bill.setBalanceDue(patientResp);
        }
        
        // Extract flags from AI summary
        if (aiSummary.toLowerCase().contains("error") || 
            aiSummary.toLowerCase().contains("duplicate") || 
            aiSummary.toLowerCase().contains("incorrect")) {
            bill.setHasPotentialErrors(true);
            bill.setIdentifiedErrors("Potential billing errors detected by AI analysis.");
        }
    }
    
    private BigDecimal extractAmount(String text, String... keywords) {
        for (String keyword : keywords) {
            Pattern pattern = Pattern.compile(keyword + "[:\\s]*\\$?([\\d,]+\\.\\d{2})", Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(text);
            if (matcher.find()) {
                try {
                    return new BigDecimal(matcher.group(1).replace(",", ""));
                } catch (Exception e) {
                    continue;
                }
            }
        }
        return null;
    }
    
    public List<MedicalBill> getPatientBills(Long patientId) {
        return billRepository.findByPatientId(patientId);
    }
    
    public MedicalBill getBillById(Long id) {
        return billRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MedicalBill", "id", id));
    }
}
