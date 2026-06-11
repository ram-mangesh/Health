package com.recoverai.repository;

import com.recoverai.entity.CaregiverProfile;
import com.recoverai.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CaregiverProfileRepository extends JpaRepository<CaregiverProfile, Long> {
    Optional<CaregiverProfile> findByUser(User user);
    Optional<CaregiverProfile> findByUserId(Long userId);
    
    @Query("SELECT cp FROM CaregiverProfile cp JOIN cp.assignedPatients p WHERE p.id = :patientId")
    List<CaregiverProfile> findByAssignedPatientId(@Param("patientId") Long patientId);
}
