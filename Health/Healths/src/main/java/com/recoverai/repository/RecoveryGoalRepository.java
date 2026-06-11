package com.recoverai.repository;

import com.recoverai.entity.RecoveryGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecoveryGoalRepository extends JpaRepository<RecoveryGoal, Long> {
    List<RecoveryGoal> findByPatientId(Long patientId);
    List<RecoveryGoal> findByPatientIdAndStatus(Long patientId, RecoveryGoal.GoalStatus status);
}
