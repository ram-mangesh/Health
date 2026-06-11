package com.recoverai.controller;

import com.recoverai.entity.EmergencyContact;
import com.recoverai.service.EmergencyContactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/emergency-contacts")
@CrossOrigin(origins = "*")
public class EmergencyContactController {

    @Autowired
    private EmergencyContactService emergencyContactService;

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<EmergencyContact>> getContacts(@PathVariable Long patientId) {
        return ResponseEntity.ok(emergencyContactService.getEmergencyContacts(patientId));
    }

    @PostMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'CAREGIVER')")
    public ResponseEntity<EmergencyContact> addContact(@PathVariable Long patientId, @RequestBody EmergencyContact contact) {
        return ResponseEntity.ok(emergencyContactService.addEmergencyContact(patientId, contact));
    }

    @PutMapping("/{contactId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'CAREGIVER')")
    public ResponseEntity<EmergencyContact> updateContact(@PathVariable Long contactId, @RequestBody EmergencyContact contact) {
        return ResponseEntity.ok(emergencyContactService.updateEmergencyContact(contactId, contact));
    }

    @DeleteMapping("/{contactId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'CAREGIVER')")
    public ResponseEntity<Void> deleteContact(@PathVariable Long contactId) {
        emergencyContactService.deleteEmergencyContact(contactId);
        return ResponseEntity.noContent().build();
    }
}
