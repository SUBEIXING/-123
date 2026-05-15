package com.hxx.gym.entity;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "training_record")
public class TrainingRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "plan_id")
    private Long planId;
    
    @Column(name = "exercise_date")
    private Date exerciseDate;
    
    private Integer duration;
    private String intensity;
    
    @Column(name = "completion_rate")
    private Integer completionRate;
    
    private String notes;
    
    // 新增字段：训练类型
    private String trainingType;
    
    // 新增字段：消耗热量
    private Integer caloriesBurned;
    
    // 新增字段：训练感受
    private String feeling;
    
    @Column(name = "create_time")
    private Date createTime;
}