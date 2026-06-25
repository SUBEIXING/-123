package com.hxx.gym.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "training_progress_log")
public class TrainingProgressLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "plan_id", nullable = false)
    private Long planId;

    // 已用时间（秒）
    @Column(name = "elapsed_seconds")
    private Integer elapsedSeconds;

    // 已完成动作数
    @Column(name = "completed_count")
    private Integer completedCount;

    // 总动作数
    @Column(name = "total_count")
    private Integer totalCount;

    // 消耗卡路里
    @Column(name = "calories_burned")
    private Integer caloriesBurned;

    // 进度百分比
    @Column(name = "progress_percent")
    private Integer progressPercent;

    // 同步时间戳（客户端传的）
    @Column(name = "client_timestamp")
    private String clientTimestamp;

    // 创建时间（服务器端）
    @Column(name = "created_at")
    private Date createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = new Date();
        // 计算进度百分比
        if (totalCount != null && totalCount > 0 && completedCount != null) {
            this.progressPercent = (completedCount * 100) / totalCount;
        }
    }
}
