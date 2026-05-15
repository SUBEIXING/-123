package com.hxx.gym.entity;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "training_progress")
public class TrainingProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "plan_id")
    private Long planId;
    
    // 训练进度（百分比）
    private Integer progress;
    
    // 已完成的训练天数
    @Column(name = "completed_days")
    private Integer completedDays;
    
    // 总训练天数
    @Column(name = "total_days")
    private Integer totalDays;
    
    // 最近训练日期
    @Column(name = "last_training_date")
    private Date lastTrainingDate;
    
    // 连续训练天数
    @Column(name = "consecutive_days")
    private Integer consecutiveDays;
    
    @Column(name = "create_time")
    private Date createTime;
    
    @Column(name = "update_time")
    private Date updateTime;
}