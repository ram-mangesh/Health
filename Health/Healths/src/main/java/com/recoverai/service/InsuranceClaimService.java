package com.recoverai.service;

import com.recoverai.entity.InsuranceClaim;
import com.recoverai.entity.User;
import com.recoverai.repository.InsuranceClaimRepository;
import com.recoverai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InsuranceClaimService {

    @Autowired
    private InsuranceClaimRepository insuranceClaimRepository;

    @Autowired
    private UserRepository userRepository;

    public List<InsuranceClaim> getClaimsByPatient(Long patientId) {
        return insuranceClaimRepository.findByPatientIdOrderByClaimDateDesc(patientId);
    }

    @Transactional
    public InsuranceClaim createClaim(Long patientId, InsuranceClaim claim) {
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        claim.setPatient(patient);
        return insuranceClaimRepository.save(claim);
    }

    @Transactional
    public InsuranceClaim updateClaimStatus(Long claimId, InsuranceClaim.ClaimStatus status) {
        InsuranceClaim claim = insuranceClaimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found"));
        claim.setStatus(status);
        return insuranceClaimRepository.save(claim);
    }
}
