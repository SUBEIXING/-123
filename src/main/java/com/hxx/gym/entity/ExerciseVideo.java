package com.hxx.gym.entity;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "exercise_video")
public class ExerciseVideo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // 动作名称
    private String exerciseName;
    
    // 视频标题
    private String videoTitle;
    
    // 视频描述
    private String description;
    
    // 视频URL
    private String videoUrl;
    
    // 视频时长（秒）
    private Integer duration;
    
    // 难度等级
    private String difficultyLevel;
    
    // 目标肌群
    private String targetMuscles;
    
    // 视频封面图URL
    private String coverImageUrl;
    
    // 观看次数
    private Integer viewCount;
    
    // 点赞次数
    private Integer likeCount;
    
    @Column(name = "create_time")
    private Date createTime;
    
    @Column(name = "update_time")
    private Date updateTime;
}