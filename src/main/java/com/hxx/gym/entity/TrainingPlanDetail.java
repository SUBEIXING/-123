package com.hxx.gym.entity;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "training_plan_detail")
public class TrainingPlanDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "plan_id")
    private Long planId;
    
    @Column(name = "day_of_week")
    private Integer dayOfWeek;
    
    @Column(name = "exercise_content", columnDefinition = "TEXT")
    private String exerciseContent;
    
    @Column(name = "exercise_type")
    private String exerciseType; // 训练类型：力量训练、有氧运动等
    
    private Integer duration; // 预计时长（分钟）
    
    private Integer sets; // 组数
    
    private Integer reps; // 次数
    
    private Double weight; // 重量（kg）
    
    @Column(name = "rest_time")
    private Integer restTime; // 休息时间（秒）
    
    private String notes; // 备注
    
    @Column(name = "is_completed")
    private Boolean isCompleted; // 是否已完成
    
    private String difficulty; // 难度级别：初级、中级、高级
    
    @Column(name = "calories_burned")
    private Double caloriesBurned; // 消耗的热量（千卡）
    
    @Column(name = "today_main_exercise")
    private String todayMainExercise; // 今天主要训练内容
    
    @Column(name = "create_time")
    private Date createTime;
    
    @Column(name = "update_time")
    private Date updateTime;
}