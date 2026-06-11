package com.recoverai.controller;

import com.recoverai.response.ApiResponse;
import com.recoverai.entity.MedicalRecord;
import com.recoverai.security.UserPrincipal;
import com.recoverai.service.MedicalRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/patient/medical-records")
@Tag(name = "Medical Records", description = "Smart medical document ingestion with OCR and NLP")
public class MedicalRecordController {
    
    @Autowired
    private MedicalRecordService medicalRecordService;
    
    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Upload medical record", description = "Upload and process medical document with OCR and AI analysis")
    public ResponseEntity<ApiResponse<MedicalRecord>> uploadRecord(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long patientId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("recordType") MedicalRecord.RecordType recordType) {
        
        Long targetPatientId = patientId != null ? patientId : currentUser.getId();
        MedicalRecord record = medicalRecordService.uploadAndProcessRecord(
                targetPatientId, file, recordType, currentUser.getId());
        
        return ResponseEntity.ok(ApiResponse.success("Medical record uploaded and processing started", record));
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Get all medical records", description = "Retrieve all medical records for a patient")
    public ResponseEntity<ApiResponse<List<MedicalRecord>>> getAllRecords(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long patientId) {
        
        Long targetPatientId = patientId != null ? patientId : currentUser.getId();
        List<MedicalRecord> records = medicalRecordService.getPatientRecords(targetPatientId);
        return ResponseEntity.ok(ApiResponse.success(records));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Get medical record by ID", description = "Retrieve specific medical record with AI analysis")
    public ResponseEntity<ApiResponse<MedicalRecord>> getRecordById(@PathVariable Long id) {
        MedicalRecord record = medicalRecordService.getRecordById(id);
        return ResponseEntity.ok(ApiResponse.success(record));
    }
    
    @GetMapping("/by-type")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Get records by type", description = "Filter medical records by document type")
    public ResponseEntity<ApiResponse<List<MedicalRecord>>> getRecordsByType(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long patientId,
            @RequestParam MedicalRecord.RecordType recordType) {
        
        Long targetPatientId = patientId != null ? patientId : currentUser.getId();
        List<MedicalRecord> records = medicalRecordService.getPatientRecordsByType(targetPatientId, recordType);
        return ResponseEntity.ok(ApiResponse.success(records));
    }
}
