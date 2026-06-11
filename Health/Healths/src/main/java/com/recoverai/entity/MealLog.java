package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "meal_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MealLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;
    
    @ManyToOne
    @JoinColumn(name = "plan_id")
    private NutritionPlan plan;
    
    @Column(nullable = false)
    private LocalDate logDate;
    
    @Column(nullable = false)
    private LocalTime mealTime;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MealType mealType;
    
    @Column(length = 2000)
    private String foodItems;
    
    private String photoUrl;
    
    // Nutrition info
    private Integer calories;
    
    private Integer proteinGrams;
    
    private Integer carbsGrams;
    
    private Integer fatGrams;
    
    private Integer fiberGrams;
    
    private Integer waterMl;
    
    private Integer portionSize; // 1-5 scale
    
    @Column(length = 500)
    private String notes;
    
    // AI analysis
    @Column(length = 1000)
    private String aiNutritionAnalysis;
    
    private Boolean meetsGoals;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    public enum MealType {
        BREAKFAST,
        MORNING_SNACK,
        LUNCH,
        AFTERNOON_SNACK,
        DINNER,
        EVENING_SNACK,
        OTHER
    }
}