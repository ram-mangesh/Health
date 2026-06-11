package com.recoverai.controller;

import com.recoverai.response.ApiResponse;
import com.recoverai.entity.WoundImage;
import com.recoverai.security.UserPrincipal;
import com.recoverai.service.WoundImageService;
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
@RequestMapping("/patient/wounds")
@Tag(name = "Wound Analysis", description = "AI-powered wound healing assessment and tracking")
public class WoundImageController {
    
    @Autowired
    private WoundImageService woundImageService;
    
    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('PATIENT', 'CAREGIVER', 'DOCTOR')")
    @Operation(summary = "Upload wound image", description = "Upload wound image for AI analysis and healing assessment")
    public ResponseEntity<ApiResponse<WoundImage>> uploadWoundImage(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long patientId,
            @RequestParam("image") MultipartFile image,
            @RequestParam String woundLocation,
            @RequestParam WoundImage.WoundType woundType,
            @RequestParam(required = false) String patientNotes) {
        
        Long targetPatientId = patientId != null ? patientId : currentUser.getId();
        WoundImage woundImage = woundImageService.uploadWoundImage(
                targetPatientId, image, woundLocation, woundType, patientNotes);
        
        return ResponseEntity.ok(ApiResponse.success("Wound image uploaded and processing started", woundImage));
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'CAREGIVER', 'DOCTOR')")
    @Operation(summary = "Get all wound images", description = "Retrieve all wound images for a patient")
    public ResponseEntity<ApiResponse<List<WoundImage>>> getAllWoundImages(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long patientId) {
        
        Long targetPatientId = patientId != null ? patientId : currentUser.getId();
        List<WoundImage> woundImages = woundImageService.getPatientWoundImages(targetPatientId);
        return ResponseEntity.ok(ApiResponse.success(woundImages));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'CAREGIVER', 'DOCTOR')")
    @Operation(summary = "Get wound image by ID", description = "Retrieve specific wound image with AI analysis")
    public ResponseEntity<ApiResponse<WoundImage>> getWoundImageById(@PathVariable Long id) {
        WoundImage woundImage = woundImageService.getWoundImageById(id);
        return ResponseEntity.ok(ApiResponse.success(woundImage));
    }
    
    @GetMapping("/progression")
    @PreAuthorize("hasAnyRole('PATIENT', 'CAREGIVER', 'DOCTOR')")
    @Operation(summary = "Get wound progression", description = "Track healing progression for a specific wound location")
    public ResponseEntity<ApiResponse<List<WoundImage>>> getWoundProgression(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long patientId,
            @RequestParam String location) {
        
        Long targetPatientId = patientId != null ? patientId : currentUser.getId();
        List<WoundImage> progression = woundImageService.getWoundProgression(targetPatientId, location);
        return ResponseEntity.ok(ApiResponse.success(progression));
    }
    
    @GetMapping("/requiring-attention")
    @PreAuthorize("hasAnyRole('PATIENT', 'CAREGIVER', 'DOCTOR')")
    @Operation(summary = "Get wounds requiring attention", description = "Get wounds flagged for immediate medical attention")
    public ResponseEntity<ApiResponse<List<WoundImage>>> getWoundsRequiringAttention(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long patientId) {
        
        Long targetPatientId = patientId != null ? patientId : currentUser.getId();
        List<WoundImage> wounds = woundImageService.getWoundsRequiringAttention(targetPatientId);
        return ResponseEntity.ok(ApiResponse.success(wounds));
    }
}
