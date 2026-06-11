package com.recoverai.controller;

import com.recoverai.entity.CaregiverTask;
import com.recoverai.entity.MedicineSchedule;
import com.recoverai.entity.User;
import com.recoverai.repository.CaregiverTaskRepository;
import com.recoverai.repository.MedicineScheduleRepository;
import com.recoverai.repository.MotionSessionRepository;
import com.recoverai.repository.UserRepository;
import com.recoverai.security.UserPrincipal;
import com.recoverai.service.EmergencySosService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/patient")
public class PatientController {

    @Autowired
    private MedicineScheduleRepository medicineScheduleRepository;

    @Autowired
    private CaregiverTaskRepository caregiverTaskRepository;

    @Autowired
    private MotionSessionRepository motionSessionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmergencySosService sosService;

    @PostMapping("/sos")
    public ResponseEntity<?> triggerSos(@AuthenticationPrincipal UserPrincipal currentUser) {
        sosService.triggerSos(currentUser.getId());
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Emergency SOS Triggered. Caregivers are being called!");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard(@AuthenticationPrincipal UserPrincipal currentUser) {
        Long patientId = currentUser.getId();
        LocalDate today = LocalDate.now();

        // 1. Medications Today
        List<MedicineSchedule> schedules = medicineScheduleRepository.findActiveSchedules(patientId, today);
        int medsCount = schedules.size();

        // 2. Tasks Completed
        List<CaregiverTask> tasks = caregiverTaskRepository.findByPatientId(patientId);
        long completedTasks = tasks.stream()
                .filter(t -> t.getDueDateTime() != null && t.getDueDateTime().toLocalDate().equals(today))
                .filter(t -> t.getStatus() == CaregiverTask.TaskStatus.COMPLETED)
                .count();
        long totalTasks = tasks.stream()
                .filter(t -> t.getDueDateTime() != null && t.getDueDateTime().toLocalDate().equals(today))
                .count();

        // 3. Motion Goal (Real or Pending)
        boolean goalMet = motionSessionRepository.findByPatientId(patientId).stream()
                .anyMatch(s -> s.getRecordedAt().toLocalDate().equals(today) && s.getCaloriesBurned() != null && s.getCaloriesBurned() > 50);

        // 4. Next Reminder (Simulated logic based on active schedules)
        String nextReminder = medsCount > 0 ? "Check Logs" : "No Meds";
        String nextReminderDesc = medsCount > 0 ? schedules.get(0).getMedicineName() : "Take rest";

        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("medsCount", medsCount);
        dashboard.put("tasksCompleted", completedTasks + "/" + totalTasks);
        dashboard.put("nextReminder", nextReminder);
        dashboard.put("nextReminderDesc", nextReminderDesc);
        dashboard.put("motionGoal", goalMet ? "Completed" : "Pending");

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", dashboard);

        return ResponseEntity.ok(response);
    }
}
