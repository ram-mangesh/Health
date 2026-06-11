package com.recoverai.service;

import com.recoverai.entity.MedicineLog;
import com.recoverai.entity.MedicineLog.CallStatus;
import com.recoverai.entity.MedicineLog.DoseTime;
import com.recoverai.entity.MedicineLog.IntakeStatus;
import com.recoverai.entity.MedicineSchedule;
import com.recoverai.entity.User;
import com.recoverai.repository.MedicineLogRepository;
import com.recoverai.repository.MedicineScheduleRepository;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Call;
import com.twilio.twiml.VoiceResponse;
import com.twilio.twiml.voice.Say;
import com.twilio.twiml.voice.Say.Language;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class MedicineReminderService {
    
    private static final Logger log = LoggerFactory.getLogger(MedicineReminderService.class);
    
    @Value("${ai.twilio.account-sid}")
    private String twilioAccountSid;
    
    @Value("${ai.twilio.auth-token}")
    private String twilioAuthToken;
    
    @Value("${ai.twilio.phone-number}")
    private String twilioPhoneNumber;
    
    @Autowired
    private MedicineScheduleRepository scheduleRepository;
    
    @Autowired
    private MedicineLogRepository logRepository;
    
    private boolean twilioInitialized = false;
    
    private void initializeTwilio() {
        if (!twilioInitialized && twilioAccountSid != null && twilioAuthToken != null) {
            try {
                if (twilioAccountSid.startsWith("YOUR_")) {
                    log.warn("Twilio SID is still a placeholder! Call will fail.");
                }
                Twilio.init(twilioAccountSid, twilioAuthToken);
                twilioInitialized = true;
                log.info("Twilio initialized successfully with SID: {}", twilioAccountSid);
            } catch (Exception e) {
                log.error("Twilio initialization failed: {}", e.getMessage());
            }
        }
    }
    
    /**
     * Scheduled job to check for pending medicine reminders
     * Runs every 5 minutes
     */
    @Scheduled(cron = "${scheduling.medicine-reminder-cron:0 */5 * * * *}")
    @Transactional
    public void processMedicineReminders() {
        LocalDate today = LocalDate.now();
        
        // Step 1: Auto-complete expired schedules
        markExpiredSchedulesAsCompleted(today);

        // Step 2: Get all active schedules for today
        List<MedicineSchedule> activeSchedules = scheduleRepository.findAllActiveSchedulesWithCalling(today);
        
        for (MedicineSchedule schedule : activeSchedules) {
            processSchedule(schedule);
        }
    }

    private void markExpiredSchedulesAsCompleted(LocalDate today) {
        List<MedicineSchedule> expired = scheduleRepository.findExpiredSchedules(today);
        if (!expired.isEmpty()) {
            log.info(">>>> [ALARM] Auto-completing {} expired medicine schedules", expired.size());
            for (MedicineSchedule s : expired) {
                s.setStatus(MedicineSchedule.ScheduleStatus.COMPLETED);
                s.setIsActive(false);
            }
            scheduleRepository.saveAll(expired);
        }
    }
    
    private void processSchedule(MedicineSchedule schedule) {
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = LocalDate.now();
        LocalTime currentTime = now.toLocalTime();
        
        // Check each dose time
        List<DoseTime> doseTimes = new ArrayList<>();
        List<LocalTime> times = new ArrayList<>();
        
        if (Boolean.TRUE.equals(schedule.getMorningDose()) && schedule.getMorningTime() != null) {
            doseTimes.add(DoseTime.MORNING);
            times.add(schedule.getMorningTime());
        }
        if (Boolean.TRUE.equals(schedule.getAfternoonDose()) && schedule.getAfternoonTime() != null) {
            doseTimes.add(DoseTime.AFTERNOON);
            times.add(schedule.getAfternoonTime());
        }
        if (Boolean.TRUE.equals(schedule.getEveningDose()) && schedule.getEveningTime() != null) {
            doseTimes.add(DoseTime.EVENING);
            times.add(schedule.getEveningTime());
        }
        if (Boolean.TRUE.equals(schedule.getNightDose()) && schedule.getNightTime() != null) {
            doseTimes.add(DoseTime.NIGHT);
            times.add(schedule.getNightTime());
        }
        
        // Process each dose time
        for (int i = 0; i < times.size(); i++) {
            LocalTime doseTime = times.get(i);
            DoseTime doseType = doseTimes.get(i);
            
            // Check if it's time to call (within 5 minutes window)
            if (shouldMakeCall(currentTime, doseTime)) {
                LocalDateTime scheduledTime = LocalDateTime.of(today, doseTime);
                
                // Check if log exists
                MedicineLog log = logRepository
                        .findByScheduleIdAndScheduledTime(schedule.getId(), scheduledTime)
                        .orElse(null);
                
                if (log == null) {
                    // Create new log
                    log = createMedicineLog(schedule, scheduledTime, doseType);
                    log = logRepository.save(log);
                }
                
                // Make call if not already made and max attempts not reached
                if (!log.getAiCallMade() || 
                    (log.getCallStatus() == CallStatus.NO_ANSWER && 
                     log.getCallAttempts() < schedule.getMaxCallAttempts())) {
                    makeReminderCall(schedule, log);
                }
            }
        }
    }
    
    private boolean shouldMakeCall(LocalTime currentTime, LocalTime doseTime) {
        // Check if current time is within 5 minutes of dose time
        long minutesDiff = Math.abs(
            currentTime.toSecondOfDay() - doseTime.toSecondOfDay()
        ) / 60;
        
        return minutesDiff <= 5;
    }
    
    private MedicineLog createMedicineLog(MedicineSchedule schedule, 
                                          LocalDateTime scheduledTime, 
                                          DoseTime doseType) {
        MedicineLog log = new MedicineLog();
        log.setSchedule(schedule);
        log.setScheduledTime(scheduledTime);
        log.setDoseTime(doseType);
        log.setStatus(IntakeStatus.PENDING);
        log.setAiCallMade(false);
        log.setCallAttempts(0);
        log.setCallStatus(CallStatus.NOT_INITIATED);
        return log;
    }
    
    @Transactional
    public void makeReminderCall(MedicineSchedule schedule, MedicineLog callLog) {
        initializeTwilio();
        log.info(">>>> [ALARM] Call trigger starting for schedule ID: {}", schedule.getId());
        
        if (!twilioInitialized) {
            System.err.println("Twilio not initialized, cannot make call");
            return;
        }
        
        try {
            User patient = schedule.getPatient();
            if (patient == null) {
                log.error(">>>> [ALARM] Patient is NULL for schedule ID: {}", schedule.getId());
                return;
            }
            String patientPhone = patient.getPhoneNumber();
            log.info(">>>> [ALARM] Attempting call for UserID: {} with DB phone: '{}'", patient.getId(), patientPhone);
            
            if (patientPhone == null || patientPhone.trim().isEmpty()) {
                log.warn(">>>> [ALARM] Phone number is empty for user: {}", patient.getFirstName());
                return;
            }
            
            String formattedPhone = formatToE164(patientPhone);
            log.info(">>>> [ALARM] Formatted E.164 phone: {}", formattedPhone);
            
            // Make the call using direct TwiML instead of URL
            String twimlContent = generateTwiML(schedule, callLog);
            
            Call call = Call.creator(
                    new PhoneNumber(formattedPhone),
                    new PhoneNumber(twilioPhoneNumber),
                    new com.twilio.type.Twiml(twimlContent)
            ).create();
            
            log.info(">>>> [ALARM] Call successfully initiated! SID: {}", call.getSid());
            
            callLog.setAiCallMade(true);
            callLog.setCallAttempts(callLog.getCallAttempts() + 1);
            callLog.setCallStatus(CallStatus.CALLING);
            callLog.setCallSid(call.getSid());
            
            if (callLog.getFirstCallTime() == null) {
                callLog.setFirstCallTime(LocalDateTime.now());
            }
            callLog.setLastCallTime(LocalDateTime.now());
            
            logRepository.save(callLog);
            
        } catch (Exception e) {
            log.error(">>>> [ALARM] CRITICAL Twilio failure: {}. Check SID/Token in properties.", e.getMessage());
            if (callLog != null) {
                callLog.setCallStatus(CallStatus.FAILED);
                logRepository.save(callLog);
            }
        }
    }
    
    private String generateTwiML(MedicineSchedule schedule, MedicineLog log) {
        String message = generateReminderMessage(schedule, log);
        
        // Native Hindi Voice selection (Google Neural Voices for high-quality Devnagari reading)
        String neuralVoice = (schedule.getVoiceGender() == MedicineSchedule.VoiceGender.MALE) 
                                ? "Google.hi-IN-Wavenet-B" 
                                : "Google.hi-IN-Wavenet-A";
        
        // Direct TwiML generation using SSML to slow down the reading rate
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
               "<Response>\n" +
               "    <Say language=\"hi-IN\" voice=\"" + neuralVoice + "\">\n" +
               "        <prosody rate=\"85%\">" + message + "</prosody>\n" +
               "    </Say>\n" +
               "</Response>";
    }
    
    private String generateReminderMessage(MedicineSchedule schedule, MedicineLog log) {
        String timeOfDay = getTimeOfDayGreeting(log.getDoseTime());
        
        return String.format(
            "नमस्ते! यह Recover-AI की तरफ से दवा का रिमाइंडर है। " +
            "आपकी %s की दवा का समय हो गया है। " +
            "कृपया %s ले लें। " +
            "खुराक है: %s। " +
            "%s " +
            "अपना ख्याल रखें और जल्दी ठीक हो जाएं!",
            timeOfDay,
            schedule.getMedicineName(),
            schedule.getDosage() != null ? schedule.getDosage() : "डॉक्टर के बताए अनुसार",
            schedule.getInstructions() != null ? schedule.getInstructions() + "।" : ""
        );
    }
    
    private String getTimeOfDayGreeting(DoseTime doseTime) {
        if (doseTime == null) return "";
        
        switch (doseTime) {
            case MORNING: return "सुबह";
            case AFTERNOON: return "दोपहर";
            case EVENING: return "शाम";
            case NIGHT: return "रात";
            default: return "अभी";
        }
    }
    
    private Say.Voice getVoice(MedicineSchedule schedule) {
        if (schedule.getVoiceGender() == MedicineSchedule.VoiceGender.MALE) {
            return Say.Voice.MAN;
        }
        return Say.Voice.WOMAN;
    }
    
    private String formatToE164(String phone) {
        if (phone == null || phone.isEmpty()) return phone;
        
        // Remove all non-digit characters
        String digits = phone.replaceAll("[^0-9]", "");
        
        // Handle common Indian formats
        if (digits.length() == 10) {
            return "+91" + digits;
        } else if (digits.length() == 11 && digits.startsWith("0")) {
            return "+91" + digits.substring(1);
        } else if (digits.length() == 12 && digits.startsWith("91")) {
            return "+" + digits;
        }
        
        // If it already seems like a full international number but missing +
        if (digits.length() > 10 && !phone.startsWith("+")) {
            return "+" + digits;
        }
        
        return phone.startsWith("+") ? phone : "+" + digits;
    }
    
    private Language getTwilioLanguage(MedicineSchedule schedule) {
        if (schedule.getVoiceLanguage() == null) {
            return Language.EN_US;
        }
        
        switch (schedule.getVoiceLanguage()) {
            case ENGLISH_US: return Language.EN_US;
            case ENGLISH_UK: return Language.EN_GB;
            case HINDI: return Language.HI_IN;
            case SPANISH: return Language.ES_ES;
            case FRENCH: return Language.FR_FR;
            case GERMAN: return Language.DE_DE;
            case MANDARIN: return Language.ZH_CN;
            case BENGALI: return Language.BN_IN;
            case TELUGU: return Language.TE_IN;
            case MARATHI: return Language.MR_IN;
            case TAMIL: return Language.TA_IN;
            case ENGLISH_IN: return Language.EN_IN;
            default: return Language.EN_US;
        }
    }
    
    @Transactional
    public void confirmMedicineIntake(Long logId, boolean taken) {
        MedicineLog log = logRepository.findById(logId)
                .orElseThrow(() -> new RuntimeException("Medicine log not found"));
        
        if (taken) {
            LocalDateTime now = LocalDateTime.now();
            log.setActualTakenTime(now);
            log.setUserConfirmedIntake(true);
            
            // Determine if taken on time (within 30 minutes of scheduled time)
            long minutesDiff = Math.abs(
                java.time.Duration.between(log.getScheduledTime(), now).toMinutes()
            );
            
            if (minutesDiff <= 30) {
                log.setStatus(IntakeStatus.TAKEN_ON_TIME);
            } else {
                log.setStatus(IntakeStatus.TAKEN_LATE);
            }
        } else {
            log.setStatus(IntakeStatus.SKIPPED);
        }
        
        logRepository.save(log);
    }
}
