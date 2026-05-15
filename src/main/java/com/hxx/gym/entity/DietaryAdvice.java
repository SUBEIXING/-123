package com.hxx.gym.entity;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "dietary_advice")
public class DietaryAdvice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id")
    private Long userId;
    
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
    
    @Column(name = "advice_content")
    private String adviceContent;
    
    @Column(name = "create_time")
    private Date createTime;
    
    @Column(name = "update_time")
    private Date updateTime;
}