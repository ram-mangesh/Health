package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "nutrition_plans")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NutritionPlan {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;
    
    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy; // Doctor or nutritionist
    
    @Column(nullable = false)
    private String planName;
    
    @Column(length = 2000)
    private String description;
    
    @Column(length = 1000)
    private String dietaryGoals;
    
    @ElementCollection
    @CollectionTable(name = "dietary_restrictions", joinColumns = @JoinColumn(name = "plan_id"))
    @Column(name = "restriction")
    private Set<String> dietaryRestrictions = new HashSet<>(); // e.g., "No dairy", "Low sodium"
    
    @ElementCollection
    @CollectionTable(name = "food_allergies", joinColumns = @JoinColumn(name = "plan_id"))
    @Column(name = "allergy")
    private Set<String> foodAllergies = new HashSet<>();
    
    private LocalDate startDate;
    
    private LocalDate endDate;
    
    // Daily targets
    private Integer targetCalories;
    
    private Integer targetProteinGrams;
    
    private Integer targetCarbsGrams;
    
    private Integer targetFatGrams;
    
    private Integer targetFiberGrams;
    
    private Integer targetWaterMl;
    
    private Integer mealsPerDay = 3;
    
    private Integer snacksPerDay = 2;
    
    @Column(length = 2000)
    private String specialInstructions;
    
    @Column(length = 1000)
    private String supplementRecommendations;
    
    @Enumerated(EnumType.STRING)
    private PlanStatus status = PlanStatus.ACTIVE;
    
    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL)
    private Set<MealLog> mealLogs = new HashSet<>();
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    public enum PlanStatus {
        ACTIVE,
        PAUSED,
        COMPLETED,
        ARCHIVED
    }
}