package com.recoverai.notification;

import com.google.firebase.messaging.*;
import com.recoverai.entity.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NotificationService {
    
    @Autowired(required = false)
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username:noreply@recoverai.com}")
    private String fromEmail;
    
    @Value("${ai.hospital.email:hospital-alerts@recoverai.com}")
    private String hospitalEmail;
    
    public void sendVitalAlert(VitalReading vital) {
        if (vital.getPatient().getFcmToken() != null) {
            String title = "⚠️ Vital Sign Alert";
            String body = "Abnormal vital signs detected: " + vital.getAbnormalityNotes();
            
            Map<String, String> data = new HashMap<>();
            data.put("type", "VITAL_ALERT");
            data.put("vitalId", vital.getId().toString());
            data.put("severity", vital.getAlertTriggered() ? "HIGH" : "MEDIUM");
            
            sendNotification(vital.getPatient().getFcmToken(), title, body, data);
        }
        
        // If critical, send email to doctor/hospital
        if (Boolean.TRUE.equals(vital.getAlertTriggered())) {
            sendHospitalAlert(vital.getPatient(), "CRITICAL VITALS: " + vital.getAbnormalityNotes());
        }
    }
    
    public void sendMedicineReminder(MedicineSchedule schedule, String doseTime) {
        if (schedule.getPatient().getFcmToken() == null) {
            return;
        }
        
        String title = "💊 Medicine Reminder";
        String body = String.format("Time to take %s - %s", 
                schedule.getMedicineName(), 
                schedule.getDosage());
        
        Map<String, String> data = new HashMap<>();
        data.put("type", "MEDICINE_REMINDER");
        data.put("scheduleId", schedule.getId().toString());
        data.put("doseTime", doseTime);
        
        sendNotification(schedule.getPatient().getFcmToken(), title, body, data);
    }
    
    public void sendTaskReminder(CaregiverTask task) {
        if (task.getCaregiver() != null && task.getCaregiver().getFcmToken() != null) {
            String title = "📋 Task Reminder";
            String body = String.format("Task due: %s for patient %s %s",
                    task.getTitle(),
                    task.getPatient().getFirstName(),
                    task.getPatient().getLastName());
            
            Map<String, String> data = new HashMap<>();
            data.put("type", "TASK_REMINDER");
            data.put("taskId", task.getId().toString());
            data.put("priority", task.getPriority().toString());
            
            sendNotification(task.getCaregiver().getFcmToken(), title, body, data);
            
            // Also send email to caregiver
            if (task.getCaregiver().getEmail() != null) {
                sendEmail(task.getCaregiver().getEmail(), title, body);
            }
        }
    }
    
    public void sendWoundAlert(WoundImage woundImage) {
        if (woundImage.getPatient().getFcmToken() != null) {
            String title = "🩹 Wound Assessment Alert";
            String body = "AI analysis suggests medical attention may be needed for wound at " + 
                    woundImage.getWoundLocation();
            
            Map<String, String> data = new HashMap<>();
            data.put("type", "WOUND_ALERT");
            data.put("woundImageId", woundImage.getId().toString());
            data.put("infectionRisk", woundImage.getInfectionRisk().toString());
            
            sendNotification(woundImage.getPatient().getFcmToken(), title, body, data);
        }
        
        if (woundImage.getRequiresImmediateAttention()) {
            sendHospitalAlert(woundImage.getPatient(), 
                "WOUND INFECTION RISK (" + woundImage.getInfectionRisk() + ") at " + woundImage.getWoundLocation());
        }
    }
    
    public void sendMoodAlert(MoodEntry moodEntry) {
        if (moodEntry.getPatient().getFcmToken() != null) {
            String title = "💙 Mental Health Check-in";
            String body = "Your recent mood entries suggest you might benefit from additional support";
            
            Map<String, String> data = new HashMap<>();
            data.put("type", "MOOD_ALERT");
            data.put("moodEntryId", moodEntry.getId().toString());
            
            sendNotification(moodEntry.getPatient().getFcmToken(), title, body, data);
        }
        
        if (moodEntry.getRequiresProfessionalAttention()) {
            sendHospitalAlert(moodEntry.getPatient(), 
                "MENTAL HEALTH CONCERN: " + moodEntry.getConcerningPatterns());
        }
    }

    public void sendHospitalAlert(User patient, String complicationDetails) {
        String subject = "🚨 URGENT: Complication Detected - Patient " + patient.getFirstName() + " " + patient.getLastName();
        String body = String.format(
            "Dear Medical Team,\n\n" +
            "A potential complication has been detected for patient %s %s (ID: %d).\n" +
            "Details: %s\n\n" +
            "Please review this patient's profile in the RecoverAI dashboard immediately.\n\n" +
            "Best Regards,\nRecoverAI Monitor",
            patient.getFirstName(), patient.getLastName(), patient.getId(), complicationDetails
        );
        
        sendEmail(hospitalEmail, subject, body);
    }

    public void sendEmail(String to, String subject, String body) {
        if (mailSender == null) {
            System.err.println("MailSender not configured, cannot send email to: " + to);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            System.out.println("Email sent successfully to: " + to);
        } catch (Exception e) {
            System.err.println("Failed to send email to " + to + ": " + e.getMessage());
        }
    }
    
    private void sendNotification(String fcmToken, String title, String body, Map<String, String> data) {
        try {
            Notification notification = Notification.builder()
                    .setTitle(title)
                    .setBody(body)
                    .build();
            
            Message message = Message.builder()
                    .setToken(fcmToken)
                    .setNotification(notification)
                    .putAllData(data)
                    .setAndroidConfig(AndroidConfig.builder()
                            .setPriority(AndroidConfig.Priority.HIGH)
                            .build())
                    .setApnsConfig(ApnsConfig.builder()
                            .setAps(Aps.builder()
                                    .setSound("default")
                                    .build())
                            .build())
                    .build();
            
            String response = FirebaseMessaging.getInstance().send(message);
            System.out.println("Successfully sent notification: " + response);
            
        } catch (Exception e) {
            System.err.println("Failed to send notification: " + e.getMessage());
        }
    }
    
    public void sendBulkNotification(List<String> tokens, String title, String body) {
        try {
            MulticastMessage message = MulticastMessage.builder()
                    .setNotification(Notification.builder()
                            .setTitle(title)
                            .setBody(body)
                            .build())
                    .addAllTokens(tokens)
                    .build();
            
            BatchResponse response = FirebaseMessaging.getInstance().sendMulticast(message);
            System.out.println("Successfully sent " + response.getSuccessCount() + " messages");
            
        } catch (Exception e) {
            System.err.println("Failed to send bulk notification: " + e.getMessage());
        }
    }
}
