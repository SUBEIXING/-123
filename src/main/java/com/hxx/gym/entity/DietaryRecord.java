package com.hxx.gym.entity;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "dietary_record")
public class DietaryRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "record_date")
    private Date recordDate;
    
    @Column(name = "meal_type")
    private String mealType; // BREAKFAST, LUNCH, DINNER, SNACK
    
    @Column(name = "food_name")
    private String foodName;
    
    @Column(name = "calories")
    private Double calories;
    
    @Column(name = "protein")
    private Double protein;
    
    @Column(name = "carbohydrate")
    private Double carbohydrate;
    
    @Column(name = "fat")
    private Double fat;
    
    @Column(name = "servings")
    private Double servings;
    
    @Column(name = "notes")
    private String notes;
    
    @Column(name = "create_time")
    private Date createTime;
    
    @Column(name = "update_time")
    private Date updateTime;
}