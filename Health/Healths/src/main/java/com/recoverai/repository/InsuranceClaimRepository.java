package com.recoverai.repository;

import com.recoverai.entity.InsuranceClaim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InsuranceClaimRepository extends JpaRepository<InsuranceClaim, Long> {
    List<InsuranceClaim> findByPatientId(Long patientId);
    List<InsuranceClaim> findByPatientIdOrderByClaimDateDesc(Long patientId);
    List<InsuranceClaim> findByStatus(InsuranceClaim.ClaimStatus status);
}
