package com.recoverai.controller;

import com.recoverai.response.ApiResponse;
import com.recoverai.entity.MedicalBill;
import com.recoverai.security.UserPrincipal;
import com.recoverai.service.MedicalBillService;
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
@RequestMapping("/billing")
@Tag(name = "Medical Bill Simplification", description = "AI-powered medical bill analysis and plain English explanation")
public class MedicalBillController {
    
    @Autowired
    private MedicalBillService billService;
    
    @PostMapping("/bill")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Upload medical bill", description = "Upload medical bill for AI simplification and error detection")
    public ResponseEntity<ApiResponse<MedicalBill>> uploadBill(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam("file") MultipartFile file) {
        
        MedicalBill bill = billService.uploadBill(currentUser.getId(), file);
        return ResponseEntity.ok(ApiResponse.success("Medical bill uploaded successfully", bill));
    }
    
    @GetMapping("/bills/patient/{patientId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'CAREGIVER')")
    @Operation(summary = "Get patient bills", description = "Get all medical bills for a patient")
    public ResponseEntity<ApiResponse<List<MedicalBill>>> getPatientBills(
            @PathVariable Long patientId) {
        
        List<MedicalBill> bills = billService.getPatientBills(patientId);
        return ResponseEntity.ok(ApiResponse.success(bills));
    }
    
    @GetMapping("/bill/{id}/dispute-template")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get dispute template", description = "Generate a template email for disputing billing errors")
    public ResponseEntity<ApiResponse<String>> getDisputeTemplate(@PathVariable Long id) {
        MedicalBill bill = billService.getBillById(id);
        
        String template = String.format(
            "Subject: Formal Dispute of Charges - Bill #%s\n\n" +
            "Dear Billing Department at %s,\n\n" +
            "I am writing to formally dispute several charges on my medical bill dated %s (Bill #%s).\n" +
            "Upon review, I have identified potential errors or duplicate charges including: %s\n\n" +
            "I request a thorough audit of these charges and an updated itemized statement.\n\n" +
            "Best Regards,\n%s %s\n(Patient ID: %d)",
            bill.getBillNumber(),
            bill.getProviderName() != null ? bill.getProviderName() : "[Provider Name]",
            bill.getBillDate() != null ? bill.getBillDate() : "[Date]",
            bill.getBillNumber(),
            bill.getIdentifiedErrors() != null ? bill.getIdentifiedErrors() : "[Detail identified errors]",
            bill.getPatient().getFirstName(),
            bill.getPatient().getLastName(),
            bill.getPatient().getId()
        );
        
        return ResponseEntity.ok(ApiResponse.success(template));
    }
}
