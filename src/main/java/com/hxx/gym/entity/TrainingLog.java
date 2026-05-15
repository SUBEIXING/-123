package com.hxx.gym.entity;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "training_log")
public class TrainingLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "plan_id")
    private Long planId;
    
    // 训练日期
    @Column(name = "training_date")
    private Date trainingDate;
    
    // 训练内容
    private String content;
    
    // 训练感受
    private String feeling;
    
    // 训练时长（分钟）
    private Integer duration;
    
    // 消耗热量
    private Integer caloriesBurned;
    
    // 训练照片URL
    private String photoUrl;
    
    // 分享状态
    private String shareStatus;
    
    @Column(name = "create_time")
    private Date createTime;
    
    @Column(name = "update_time")
    private Date updateTime;
}