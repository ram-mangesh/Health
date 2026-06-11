package com.recoverai.service;

import com.recoverai.request.CaregiverTaskRequest;
import com.recoverai.entity.CaregiverTask;
import com.recoverai.entity.CaregiverTask.TaskStatus;
import com.recoverai.entity.User;
import com.recoverai.exception.ResourceNotFoundException;
import com.recoverai.notification.NotificationService;
import com.recoverai.repository.CaregiverTaskRepository;
import com.recoverai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CaregiverTaskService {
    
    @Autowired
    private CaregiverTaskRepository taskRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    @Transactional
    public CaregiverTask createTask(CaregiverTaskRequest request) {
        User patient = userRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", request.getPatientId()));
        
        CaregiverTask task = new CaregiverTask();
        task.setPatient(patient);
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setTaskType(request.getTaskType());
        task.setPriority(request.getPriority());
        task.setDueDateTime(request.getDueDateTime());
        task.setStatus(TaskStatus.PENDING);
        
        if (request.getCaregiverId() != null) {
            User caregiver = userRepository.findById(request.getCaregiverId())
                    .orElseThrow(() -> new ResourceNotFoundException("Caregiver", "id", request.getCaregiverId()));
            task.setCaregiver(caregiver);
        }
        
        task = taskRepository.save(task);
        
        if (task.getCaregiver() != null) {
            notificationService.sendTaskReminder(task);
        }
        
        return task;
    }
    
    @Transactional
    public CaregiverTask claimTask(Long taskId, Long caregiverId) {
        CaregiverTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("CaregiverTask", "id", taskId));
        
        User caregiver = userRepository.findById(caregiverId)
                .orElseThrow(() -> new ResourceNotFoundException("Caregiver", "id", caregiverId));
        
        task.setCaregiver(caregiver);
        task.setStatus(TaskStatus.CLAIMED);
        
        task = taskRepository.save(task);
        notificationService.sendTaskReminder(task);
        
        return task;
    }
    
    @Transactional
    public CaregiverTask updateTaskStatus(Long taskId, TaskStatus status) {
        CaregiverTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("CaregiverTask", "id", taskId));
        
        task.setStatus(status);
        return taskRepository.save(task);
    }
    
    public List<CaregiverTask> getPatientTasks(Long patientId) {
        return taskRepository.findByPatientId(patientId);
    }
    
    public List<CaregiverTask> getCaregiverTasks(Long caregiverId) {
        return taskRepository.findByCaregiverId(caregiverId);
    }
}
