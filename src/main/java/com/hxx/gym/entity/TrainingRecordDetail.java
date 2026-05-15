package com.hxx.gym.entity;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "training_record_detail")
public class TrainingRecordDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "record_id")
    private Long recordId;
    
    @Column(name = "exercise_id")
    private Long exerciseId;
    
    // 自定义动作名称（如果exercise_id为空，则使用自定义动作）
    @Column(name = "custom_exercise_name")
    private String customExerciseName;
    
    // 动作类型（如：力量、有氧、拉伸等）
    private String exerciseType;
    
    // 肌肉群
    private String muscleGroup;
    
    // 组数
    private Integer sets;
    
    // 次数或时长（力量训练为次数，有氧为时长秒数）
    private Integer repsOrDuration;
    
    // 重量（力量训练使用）
    private Double weight;
    
    // 备注
    private String notes;
    
    @Column(name = "create_time")
    private Date createTime;
}