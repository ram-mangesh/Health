package com.recoverai.controller;

import com.recoverai.entity.InsuranceClaim;
import com.recoverai.service.InsuranceClaimService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/insurance")
@CrossOrigin(origins = "*")
public class InsuranceClaimController {

    @Autowired
    private InsuranceClaimService insuranceClaimService;

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<InsuranceClaim>> getClaims(@PathVariable Long patientId) {
        return ResponseEntity.ok(insuranceClaimService.getClaimsByPatient(patientId));
    }

    @PostMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'CAREGIVER')")
    public ResponseEntity<InsuranceClaim> createClaim(@PathVariable Long patientId, @RequestBody InsuranceClaim claim) {
        return ResponseEntity.ok(insuranceClaimService.createClaim(patientId, claim));
    }

    @PatchMapping("/{claimId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InsuranceClaim> updateStatus(@PathVariable Long claimId, @RequestParam InsuranceClaim.ClaimStatus status) {
        return ResponseEntity.ok(insuranceClaimService.updateClaimStatus(claimId, status));
    }
}
