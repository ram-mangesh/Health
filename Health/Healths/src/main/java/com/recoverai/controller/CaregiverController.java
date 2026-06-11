package com.recoverai.controller;

import com.recoverai.response.ApiResponse;
import com.recoverai.entity.User;
import com.recoverai.entity.VitalReading;
import com.recoverai.entity.WoundImage;
import com.recoverai.entity.CaregiverProfile;
import com.recoverai.repository.UserRepository;
import com.recoverai.repository.VitalReadingRepository;
import com.recoverai.repository.WoundImageRepository;
import com.recoverai.repository.CaregiverProfileRepository;
import com.recoverai.repository.DailyCheckInRepository;
import com.recoverai.repository.MoodEntryRepository;
import com.recoverai.entity.DailyCheckIn;
import com.recoverai.entity.MoodEntry;
import com.recoverai.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/caregiver")
public class CaregiverController {

    @Autowired
    private CaregiverProfileRepository caregiverRepository;

    @Autowired
    private VitalReadingRepository vitalRepository;

    @Autowired
    private WoundImageRepository woundRepository;
    
    @Autowired
    private DailyCheckInRepository checkInRepository;

    @Autowired
    private MoodEntryRepository moodRepository;

    @GetMapping("/alerts")
    @PreAuthorize("hasRole('CAREGIVER')")
    @Operation(summary = "Get alerts for assigned patients")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCaregiverAlerts(@AuthenticationPrincipal UserPrincipal currentUser) {
        CaregiverProfile profile = caregiverRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Caregiver profile not found"));

        Set<Long> patientIds = profile.getAssignedPatients().stream()
                .map(User::getId)
                .collect(Collectors.toSet());

        if (patientIds.isEmpty()) {
            Map<String, Object> emptyAlerts = new HashMap<>();
            emptyAlerts.put("vitals", new ArrayList<>());
            emptyAlerts.put("wounds", new ArrayList<>());
            return ResponseEntity.ok(ApiResponse.success(emptyAlerts));
        }

        // Fetch abnormal vitals for ONLY assigned patients
        List<VitalReading> alerts = vitalRepository.getAllAbnormalVitals().stream()
                .filter(v -> patientIds.contains(v.getPatient().getId()))
                .collect(Collectors.toList());

        // Fetch urgent wounds for ONLY assigned patients
        List<WoundImage> wounds = woundRepository.findAllUrgentRecent().stream()
                .filter(w -> patientIds.contains(w.getPatient().getId()))
                .collect(Collectors.toList());

        // Fetch check-ins for ONLY assigned patients that require attention
        List<DailyCheckIn> checkIns = checkInRepository.findByRequiresAttention(true).stream()
                .filter(d -> patientIds.contains(d.getPatient().getId()))
                .collect(Collectors.toList());
        
        // Fetch mood entries for ONLY assigned patients that require attention
        List<MoodEntry> moods = moodRepository.findByRequiresProfessionalAttentionTrue().stream()
                .filter(m -> patientIds.contains(m.getPatient().getId()))
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("vitals", alerts);
        response.put("wounds", wounds);
        response.put("checkIns", checkIns);
        response.put("moods", moods);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/patients")
    @PreAuthorize("hasRole('CAREGIVER')")
    @Operation(summary = "Get all assigned patients", description = "Fetch all patients assigned to this caregiver")
    public ResponseEntity<ApiResponse<List<User>>> getAssignedPatients(@AuthenticationPrincipal UserPrincipal currentUser) {
        CaregiverProfile profile = caregiverRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Caregiver profile not found"));
        
        List<User> patients = new ArrayList<>(profile.getAssignedPatients());
        return ResponseEntity.ok(ApiResponse.success(patients));
    }
}
