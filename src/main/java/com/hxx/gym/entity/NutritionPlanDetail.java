package com.hxx.gym.entity;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "nutrition_plan_detail")
public class NutritionPlanDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "plan_id")
    private Long planId;
    
    @Column(name = "day_of_week")
    private Integer dayOfWeek; // 1-7，周一到周日
    
    @Column(name = "meal_type")
    private String mealType; // BREAKFAST, LUNCH, DINNER, SNACK
    
    @Column(name = "food_suggestions")
    private String foodSuggestions;
    
    @Column(name = "calories")
    private Double calories;
    
    @Column(name = "protein")
    private Double protein;
    
    @Column(name = "carbohydrate")
    private Double carbohydrate;
    
    @Column(name = "fat")
    private Double fat;
    
    private String notes;
    
    @Column(name = "create_time")
    private Date createTime;
    
    @Column(name = "update_time")
    private Date updateTime;
}