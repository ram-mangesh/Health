package com.recoverai.controller;

import com.recoverai.response.ApiResponse;
import com.recoverai.entity.VitalReading;
import com.recoverai.entity.WoundImage;
import com.recoverai.service.VitalReadingService;
import com.recoverai.service.WoundImageService;
import com.recoverai.service.DailyCheckInService;
import com.recoverai.service.MoodEntryService;
import com.recoverai.entity.DailyCheckIn;
import com.recoverai.entity.MoodEntry;
import com.recoverai.entity.User;
import com.recoverai.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/doctor")
@Tag(name = "Doctor Operations", description = "Endpoints for medical professional oversight")
public class DoctorController {

    @Autowired
    private VitalReadingService vitalService;

    @Autowired
    private WoundImageService woundService;
    
    @Autowired
    private DailyCheckInService checkInService;

    @Autowired
    private MoodEntryService moodService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/alerts")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get all patient alerts", description = "Fetch abnormal vitals and urgent wound images")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRecentAlerts() {
        List<VitalReading> abnormalVitals = vitalService.getAllAbnormalVitals();
        List<WoundImage> urgentWounds = woundService.getAllUrgentWoundImages();
        
        // Fetch check-ins and moods that require attention
        List<DailyCheckIn> urgentCheckIns = checkInService.getPatientCheckInsRequiringAttention();
        List<MoodEntry> urgentMoods = moodService.getEntriesRequiringAttentionOfAllPatients();

        Map<String, Object> alerts = new HashMap<>();
        alerts.put("vitals", abnormalVitals);
        alerts.put("wounds", urgentWounds);
        alerts.put("checkIns", urgentCheckIns);
        alerts.put("moods", urgentMoods);

        return ResponseEntity.ok(ApiResponse.success(alerts));
    }

    @GetMapping("/patients")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get all patients for prescription", description = "Fetch all active patients")
    public ResponseEntity<ApiResponse<List<User>>> getAllPatients() {
        List<User> patients = userRepository.findByRole(User.UserRole.PATIENT);
        return ResponseEntity.ok(ApiResponse.success(patients));
    }

    @GetMapping("/priority-queue")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get Priority-sorted Patient Queue", description = "Sorts patients into Critical, Urgent, and Stable queues")
    public ResponseEntity<ApiResponse<Map<String, List<Map<String, Object>>>>> getPatientPriorityQueue() {
        List<User> patients = userRepository.findByRole(User.UserRole.PATIENT);
        
        // Mock logic to categorize patients for demonstration
        List<Map<String, Object>> critical = patients.stream()
            .filter(p -> p.getId() % 5 == 0) // Mock logic
            .map(p -> createPatientQueueMap(p, "MISSED_MEDS", "High"))
            .collect(Collectors.toList());
            
        List<Map<String, Object>> urgent = patients.stream()
            .filter(p -> p.getId() % 3 == 0 && p.getId() % 5 != 0)
            .map(p -> createPatientQueueMap(p, "POOR_MOOD", "Medium"))
            .collect(Collectors.toList());
            
        List<Map<String, Object>> stable = patients.stream()
            .filter(p -> p.getId() % 3 != 0 && p.getId() % 5 != 0)
            .map(p -> createPatientQueueMap(p, "ON_TRACK", "Low"))
            .collect(Collectors.toList());

        Map<String, List<Map<String, Object>>> queue = new HashMap<>();
        queue.put("critical", critical);
        queue.put("urgent", urgent);
        queue.put("stable", stable);

        return ResponseEntity.ok(ApiResponse.success(queue));
    }

    private Map<String, Object> createPatientQueueMap(User p, String flag, String risk) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", p.getId());
        map.put("name", p.getFirstName() + " " + p.getLastName());
        map.put("flag", flag);
        map.put("riskLevel", risk);
        map.put("lastCheckIn", java.time.LocalDate.now().minusDays(1));
        return map;
    }
}
