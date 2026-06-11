package com.recoverai.service;

import com.recoverai.entity.RecoveryGoal;
import com.recoverai.entity.User;
import com.recoverai.repository.RecoveryGoalRepository;
import com.recoverai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class RecoveryGoalService {

    @Autowired
    private RecoveryGoalRepository goalRepository;

    @Autowired
    private UserRepository userRepository;

    public List<RecoveryGoal> getPatientGoals(Long patientId) {
        return goalRepository.findByPatientId(patientId);
    }

    @Transactional
    public RecoveryGoal createGoal(Long patientId, RecoveryGoal goal) {
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        
        goal.setPatient(patient);
        if (goal.getStartDate() == null) goal.setStartDate(LocalDate.now());
        if (goal.getStatus() == null) goal.setStatus(RecoveryGoal.GoalStatus.IN_PROGRESS);
        
        return goalRepository.save(goal);
    }

    @Transactional
    public RecoveryGoal updateProgress(Long goalId, Integer progress, String currentValue) {
        RecoveryGoal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new RuntimeException("Goal not found"));
        
        goal.setCurrentProgress(progress);
        goal.setCurrentValue(currentValue);
        
        if (progress >= 100) {
            goal.setStatus(RecoveryGoal.GoalStatus.COMPLETED);
            goal.setCompletedDate(LocalDate.now());
        } else {
            goal.setStatus(RecoveryGoal.GoalStatus.IN_PROGRESS);
        }
        
        return goalRepository.save(goal);
    }
}
