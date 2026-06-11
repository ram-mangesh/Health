package com.recoverai.service;

import com.recoverai.entity.EmergencyContact;
import com.recoverai.repository.EmergencyContactRepository;
import com.recoverai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmergencyContactService {

    @Autowired
    private EmergencyContactRepository emergencyContactRepository;

    @Autowired
    private UserRepository userRepository;

    public List<EmergencyContact> getEmergencyContacts(Long patientId) {
        return emergencyContactRepository.findByPatientIdOrderByPriorityAsc(patientId);
    }

    @Transactional
    public EmergencyContact addEmergencyContact(Long patientId, EmergencyContact contact) {
        contact.setPatient(userRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found")));
        return emergencyContactRepository.save(contact);
    }

    @Transactional
    public void deleteEmergencyContact(Long contactId) {
        emergencyContactRepository.deleteById(contactId);
    }

    @Transactional
    public EmergencyContact updateEmergencyContact(Long contactId, EmergencyContact contactUpdate) {
        EmergencyContact existing = emergencyContactRepository.findById(contactId)
                .orElseThrow(() -> new RuntimeException("Contact not found"));
        
        existing.setFullName(contactUpdate.getFullName());
        existing.setPhoneNumber(contactUpdate.getPhoneNumber());
        existing.setEmail(contactUpdate.getEmail());
        existing.setRelationship(contactUpdate.getRelationship());
        existing.setPriority(contactUpdate.getPriority());
        existing.setNotifyOnEmergency(contactUpdate.getNotifyOnEmergency());
        
        return emergencyContactRepository.save(existing);
    }
}
