package com.hxx.gym.entity;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "nutrition_plan")
public class NutritionPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "plan_name")
    private String planName;
    
    @Column(name = "plan_description")
    private String planDescription;
    
    @Column(name = "goal_type")
    private String goalType;
    
    @Column(name = "daily_calories")
    private Integer dailyCalories;
    
    @Column(name = "protein_intake")
    private Double proteinIntake;
    
    @Column(name = "carbohydrate_intake")
    private Double carbohydrateIntake;
    
    @Column(name = "fat_intake")
    private Double fatIntake;
    
    @Column(name = "start_date")
    private Date startDate;
    
    @Column(name = "end_date")
    private Date endDate;
    
    private String status;
    
    @Column(name = "create_time")
    private Date createTime;
    
    @Column(name = "update_time")
    private Date updateTime;
}