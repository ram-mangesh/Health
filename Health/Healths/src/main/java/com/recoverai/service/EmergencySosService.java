package com.recoverai.service;

import com.recoverai.entity.CaregiverProfile;
import com.recoverai.entity.User;
import com.recoverai.entity.EmergencyContact;
import com.recoverai.repository.CaregiverProfileRepository;
import com.recoverai.repository.UserRepository;
import com.recoverai.repository.EmergencyContactRepository;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Call;
import com.twilio.type.PhoneNumber;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmergencySosService {

    private static final Logger log = LoggerFactory.getLogger(EmergencySosService.class);

    @Value("${ai.twilio.account-sid}")
    private String twilioAccountSid;

    @Value("${ai.twilio.auth-token}")
    private String twilioAuthToken;

    @Value("${ai.twilio.phone-number}")
    private String twilioPhoneNumber;

    @Autowired
    private CaregiverProfileRepository caregiverRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmergencyContactRepository emergencyContactRepository;

    private boolean twilioInitialized = false;

    private void initializeTwilio() {
        if (!twilioInitialized && twilioAccountSid != null && twilioAuthToken != null) {
            try {
                Twilio.init(twilioAccountSid, twilioAuthToken);
                twilioInitialized = true;
                log.info("Twilio initialized for SOS Service");
            } catch (Exception e) {
                log.error("Failed to initialize Twilio for SOS: {}", e.getMessage());
            }
        }
    }

    public void triggerSos(Long patientId) {
        initializeTwilio();
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        // 1. Notify Caregivers
        List<CaregiverProfile> caregivers = caregiverRepository.findByAssignedPatientId(patientId);
        
        String alertMessage = "Emergency alert for patient " + patient.getFirstName() + " " + patient.getLastName() + 
                             ". They have triggered an SOS panic button. Please check the dashboard.";

        for (CaregiverProfile caregiver : caregivers) {
            String caregiverPhone = caregiver.getUser().getPhoneNumber();
            if (caregiverPhone != null && !caregiverPhone.isEmpty()) {
                makeSosCall(caregiverPhone, alertMessage);
            }
        }

        // 2. Notify Family/Emergency Contacts
        List<EmergencyContact> familyContacts = emergencyContactRepository.findByPatientId(patientId);
        for (EmergencyContact contact : familyContacts) {
            if (contact.getNotifyOnEmergency() && contact.getPhoneNumber() != null) {
                String familyMessage = "Family Alert: " + patient.getFirstName() + " has triggered a medical SOS. Help is being notified.";
                makeSosCall(contact.getPhoneNumber(), familyMessage);
            }
        }
    }

    private void makeSosCall(String toPhone, String message) {
        try {
            String formattedPhone = formatToE164(toPhone);
            
            // TwiML for Hindi & English emergency message
            String twiml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                           "<Response>\n" +
                           "    <Say voice=\"Google.hi-IN-Wavenet-B\" language=\"hi-IN\">" +
                           "        Emergency Alert! Patient ko turant apki zarurat hai. " + message + 
                           "    </Say>\n" +
                           "    <Pause length=\"1\"/>\n" +
                           "    <Say voice=\"alice\" language=\"en-US\">" + message + "</Say>\n" +
                           "</Response>";

            Call.creator(
                    new PhoneNumber(formattedPhone),
                    new PhoneNumber(twilioPhoneNumber),
                    new com.twilio.type.Twiml(twiml)
            ).create();
            
            log.info("SOS Call initiated to {}", formattedPhone);
        } catch (Exception e) {
            log.error("Failed to make SOS call: {}", e.getMessage());
        }
    }

    private String formatToE164(String phone) {
        String digits = phone.replaceAll("[^0-9]", "");
        if (digits.length() == 10) return "+91" + digits;
        if (digits.length() == 12 && digits.startsWith("91")) return "+" + digits;
        return phone.startsWith("+") ? phone : "+" + digits;
    }
}
