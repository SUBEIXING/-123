package com.hxx.gym.entity;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "training_feedback")
public class TrainingFeedback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "plan_id")
    private Long planId;
    
    @Column(name = "record_id")
    private Long recordId;
    
    // 训练难度评分（1-5）
    private Integer difficultyScore;
    
    // 训练效果评分（1-5）
    private Integer effectivenessScore;
    
    // 训练感受（如：轻松、适中、困难）
    private String feeling;
    
    // 建议和意见
    private String suggestions;
    
    // 反馈时间
    @Column(name = "feedback_date")
    private Date feedbackDate;
    
    @Column(name = "create_time")
    private Date createTime;
    
    @Column(name = "update_time")
    private Date updateTime;
}